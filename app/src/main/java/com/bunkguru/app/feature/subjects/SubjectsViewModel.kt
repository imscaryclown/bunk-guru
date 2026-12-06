package com.bunkguru.app.feature.subjects

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bunkguru.app.core.common.AppResult
import com.bunkguru.app.core.common.UiEvent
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
class SubjectsViewModel @Inject constructor(
    private val attendanceRepository: AttendanceRepository,
) : ViewModel() {

    private val localState = MutableStateFlow(SubjectsUiState())
    private val _events = Channel<UiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    val uiState: StateFlow<SubjectsUiState> = combine(
        attendanceRepository.observeSubjects(),
        attendanceRepository.isSyncing,
        localState,
    ) { subjects, syncing, state ->
        computeSubjectsUiState(
            subjects = subjects,
            syncing = syncing,
            base = state,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = createInitialUiState(),
    )

    private fun createInitialUiState(): SubjectsUiState {
        val subjects = attendanceRepository.currentSubjectsSnapshot()
            ?: return SubjectsUiState(isLoaded = false)
        return computeSubjectsUiState(
            subjects = subjects,
            syncing = attendanceRepository.isSyncing.value,
            base = localState.value,
        )
    }

    fun addSubject(
        name: String,
        professor: String,
        totalClasses: Int,
        attendedClasses: Int,
        hasPractical: Boolean,
        isPracticalOnly: Boolean,
        practicalTotal: Int,
        practicalAttended: Int,
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        viewModelScope.launch {
            when (
                val result = attendanceRepository.addSubject(
                    name = cleanName,
                    professor = professor.trim(),
                    totalClasses = if (isPracticalOnly) 0 else totalClasses,
                    attendedClasses = if (isPracticalOnly) 0 else attendedClasses,
                    hasPractical = hasPractical,
                    isPracticalOnly = isPracticalOnly,
                    practicalTotal = practicalTotal,
                    practicalAttended = practicalAttended,
                )
            ) {
                is AppResult.Error -> _events.send(UiEvent.ShowMessage(result.message))
                is AppResult.Success -> Unit
            }
        }
    }

    fun updateSubject(
        subject: Subject,
        name: String,
        professor: String,
        totalClasses: Int,
        attendedClasses: Int,
        hasPractical: Boolean,
        isPracticalOnly: Boolean,
        practicalTotal: Int,
        practicalAttended: Int,
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        viewModelScope.launch {
            when (
                val result = attendanceRepository.updateSubject(
                    id = subject.id,
                    name = cleanName,
                    professor = professor.trim(),
                    totalClasses = if (isPracticalOnly) 0 else totalClasses,
                    attendedClasses = if (isPracticalOnly) 0 else attendedClasses,
                    hasPractical = hasPractical,
                    isPracticalOnly = isPracticalOnly,
                    practicalTotal = practicalTotal,
                    practicalAttended = practicalAttended,
                    icon = subject.icon,
                    color = subject.color,
                )
            ) {
                is AppResult.Error -> _events.send(UiEvent.ShowMessage(result.message))
                is AppResult.Success -> Unit
            }
        }
    }

    fun deleteSubject(subjectId: String) {
        viewModelScope.launch {
            when (val result = attendanceRepository.deleteSubject(subjectId)) {
                is AppResult.Error -> _events.send(UiEvent.ShowMessage(result.message))
                is AppResult.Success -> Unit
            }
        }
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

    fun clearGeneratedCode() {
        localState.update { it.copy(generatedShareCode = "", isGeneratingCode = false) }
    }

    fun loadBatchCode(code: String) {
        val trimmed = code.trim()
        if (trimmed.length < 5) {
            viewModelScope.launch {
                _events.send(UiEvent.ShowMessage("Please enter a valid code"))
            }
            return
        }
        viewModelScope.launch {
            localState.update { it.copy(isLoadingShareCode = true) }
            when (val result = attendanceRepository.fetchSharedBatch(trimmed)) {
                is AppResult.Success -> {
                    localState.update {
                        it.copy(
                            isLoadingShareCode = false,
                            pendingBatchSync = PendingBatchSync(
                                subjects = result.data.subjects,
                                schedule = result.data.schedule,
                            ),
                        )
                    }
                }
                is AppResult.Error -> {
                    localState.update { it.copy(isLoadingShareCode = false) }
                    _events.send(UiEvent.ShowMessage("Failed to load code: ${result.message}"))
                }
            }
        }
    }

    fun dismissBatchSync() {
        localState.update { it.copy(pendingBatchSync = null, isCommittingBatch = false) }
    }

    fun commitBatchSync(
        updatedSubjects: List<Subject>,
        schedule: List<com.bunkguru.app.data.model.ScheduleSlot>,
    ) {
        viewModelScope.launch {
            localState.update { it.copy(isCommittingBatch = true) }
            when (
                val result = attendanceRepository.commitSharedData(
                    importedSubjects = updatedSubjects,
                    importedSlots = schedule,
                    includeAttendanceStats = true,
                )
            ) {
                is AppResult.Success -> {
                    localState.update {
                        it.copy(
                            isCommittingBatch = false,
                            pendingBatchSync = null,
                            successDialogStats = updatedSubjects.size to schedule.size,
                        )
                    }
                }
                is AppResult.Error -> {
                    localState.update { it.copy(isCommittingBatch = false) }
                    _events.send(UiEvent.ShowMessage("Failed to join batch: ${result.message}"))
                }
            }
        }
    }

    fun dismissSuccessDialog() {
        localState.update { it.copy(successDialogStats = null) }
    }
}

internal fun computeSubjectsUiState(
    subjects: List<Subject>,
    syncing: Boolean,
    base: SubjectsUiState = SubjectsUiState(),
): SubjectsUiState = base.copy(
    subjects = subjects,
    isLoaded = true,
    showSkeleton = subjects.isEmpty() && syncing,
)
