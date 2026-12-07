package com.bunkguru.app.feature.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bunkguru.app.core.common.AppResult
import com.bunkguru.app.core.common.UiEvent
import com.bunkguru.app.data.model.ScheduleSlot
import com.bunkguru.app.data.model.Subject
import com.bunkguru.app.data.repository.AttendanceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ScheduleViewModel @Inject constructor(
    private val attendanceRepository: AttendanceRepository,
) : ViewModel() {

    private val localState = MutableStateFlow(ScheduleUiState())
    private val _events = Channel<UiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    val uiState: StateFlow<ScheduleUiState> = combine(
        attendanceRepository.observeSubjects(),
        attendanceRepository.observeScheduleSlots(),
        attendanceRepository.isSyncing,
        localState,
    ) { subjects, slots, syncing, state ->
        computeScheduleUiState(
            subjects = subjects,
            slots = slots,
            syncing = syncing,
            base = state,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = createInitialUiState(),
    )

    private fun createInitialUiState(): ScheduleUiState {
        val subjects = attendanceRepository.currentSubjectsSnapshot()
        val slots = attendanceRepository.currentScheduleSlotsSnapshot()
        if (subjects == null || slots == null) {
            return ScheduleUiState(isLoaded = false)
        }
        return computeScheduleUiState(
            subjects = subjects,
            slots = slots,
            syncing = attendanceRepository.isSyncing.value,
            base = localState.value,
        )
    }

    fun selectDay(dayIndex: Int) {
        val clamped = dayIndex.coerceIn(0, 6)
        localState.update { state ->
            val dir = when {
                clamped > state.selectedDay -> 1
                clamped < state.selectedDay -> -1
                else -> 0
            }
            state.copy(selectedDay = clamped, dayDirection = dir)
        }
    }

    fun refresh() {
        if (localState.value.isRefreshing) return
        viewModelScope.launch {
            localState.update { it.copy(isRefreshing = true) }
            when (val result = attendanceRepository.syncFromCloud(force = true)) {
                is AppResult.Error -> _events.send(UiEvent.ShowMessage(result.message))
                is AppResult.Success -> Unit
            }
            localState.update { it.copy(isRefreshing = false) }
        }
    }

    fun notifyMissingSubjects() {
        viewModelScope.launch {
            _events.send(UiEvent.ShowMessage("Add subjects first under the SUBJECTS tab!"))
        }
    }

    fun addSlot(
        subjectId: String,
        dayOfWeek: Int,
        time: String,
        endTime: String,
        slotType: String,
        room: String,
    ) {
        if (subjectId.isEmpty()) return
        viewModelScope.launch {
            when (
                val result = attendanceRepository.addScheduleSlot(
                    subjectId = subjectId,
                    dayOfWeek = dayOfWeek,
                    time = time.trim(),
                    endTime = endTime.trim(),
                    slotType = slotType,
                    room = room.trim(),
                )
            ) {
                is AppResult.Error -> _events.send(UiEvent.ShowMessage(result.message))
                is AppResult.Success -> Unit
            }
        }
    }

    fun updateSlot(
        slotId: String,
        subjectId: String,
        dayOfWeek: Int,
        time: String,
        endTime: String,
        slotType: String,
        room: String,
    ) {
        viewModelScope.launch {
            when (
                val result = attendanceRepository.updateScheduleSlot(
                    id = slotId,
                    subjectId = subjectId,
                    dayOfWeek = dayOfWeek,
                    time = time.trim(),
                    endTime = endTime.trim(),
                    slotType = slotType,
                    room = room.trim(),
                )
            ) {
                is AppResult.Error -> _events.send(UiEvent.ShowMessage(result.message))
                is AppResult.Success -> Unit
            }
        }
    }

    fun deleteSlot(slotId: String) {
        viewModelScope.launch {
            when (val result = attendanceRepository.deleteScheduleSlot(slotId)) {
                is AppResult.Error -> _events.send(UiEvent.ShowMessage(result.message))
                is AppResult.Success -> Unit
            }
        }
    }

    fun clearGeneratedCode() {
        localState.update { it.copy(generatedShareCode = "", isGeneratingCode = false) }
    }

    fun generateShareCode() {
        viewModelScope.launch {
            localState.update { it.copy(isGeneratingCode = true) }
            when (val result = attendanceRepository.generateShareCode()) {
                is AppResult.Success -> {
                    localState.update {
                        it.copy(isGeneratingCode = false, generatedShareCode = result.data)
                    }
                }
                is AppResult.Error -> {
                    localState.update { it.copy(isGeneratingCode = false) }
                    _events.send(UiEvent.ShowMessage(result.message))
                }
            }
        }
    }

    fun loadBatchSchedule(code: String) {
        val trimmed = code.trim()
        if (trimmed.length < 5) {
            viewModelScope.launch {
                _events.send(UiEvent.ShowMessage("Please enter a valid code"))
            }
            return
        }
        viewModelScope.launch {
            localState.update { it.copy(isLoadingShareCode = true) }
            when (val fetched = attendanceRepository.fetchSharedBatch(trimmed)) {
                is AppResult.Error -> {
                    localState.update { it.copy(isLoadingShareCode = false) }
                    _events.send(UiEvent.ShowMessage("Failed to load code: ${fetched.message}"))
                }
                is AppResult.Success -> {
                    val data = fetched.data
                    when (
                        val commitResult = attendanceRepository.commitSharedData(
                            importedSubjects = data.subjects,
                            importedSlots = data.schedule,
                            includeAttendanceStats = false,
                        )
                    ) {
                        is AppResult.Error -> {
                            localState.update { it.copy(isLoadingShareCode = false) }
                            _events.send(
                                UiEvent.ShowMessage("Failed to load code: ${commitResult.message}"),
                            )
                        }
                        is AppResult.Success -> {
                            localState.update {
                                it.copy(
                                    isLoadingShareCode = false,
                                    successDialogStats = data.subjects.size to data.schedule.size,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    fun dismissSuccessDialog() {
        localState.update { it.copy(successDialogStats = null) }
    }
}

internal fun computeScheduleUiState(
    subjects: List<Subject>,
    slots: List<ScheduleSlot>,
    syncing: Boolean,
    base: ScheduleUiState = ScheduleUiState(),
): ScheduleUiState = base.copy(
    subjects = subjects,
    scheduleSlots = slots,
    isLoaded = true,
    showSkeleton = subjects.isEmpty() && slots.isEmpty() && syncing,
)
