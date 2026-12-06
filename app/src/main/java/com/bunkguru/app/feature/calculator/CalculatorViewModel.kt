package com.bunkguru.app.feature.calculator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bunkguru.app.core.common.UiEvent
import com.bunkguru.app.core.domain.math.AttendanceMath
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
class CalculatorViewModel @Inject constructor(
    private val attendanceRepository: AttendanceRepository,
) : ViewModel() {

    private val localState = MutableStateFlow(CalculatorLocalState())
    private val _events = Channel<UiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    val uiState: StateFlow<CalculatorUiState> = combine(
        attendanceRepository.observeSubjects(),
        attendanceRepository.isSyncing,
        localState,
    ) { subjects, syncing, local ->
        computeCalculatorUiState(
            subjects = subjects,
            selectedSubjectId = local.selectedSubjectId,
            bunkCount = local.bunkCount,
            attendCount = local.attendCount,
            syncing = syncing,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = createInitialUiState(),
    )

    private fun createInitialUiState(): CalculatorUiState {
        val subjects = attendanceRepository.currentSubjectsSnapshot()
            ?: return CalculatorUiState(isLoaded = false)
        val local = localState.value
        return computeCalculatorUiState(
            subjects = subjects,
            selectedSubjectId = local.selectedSubjectId,
            bunkCount = local.bunkCount,
            attendCount = local.attendCount,
            syncing = attendanceRepository.isSyncing.value,
        )
    }

    fun selectSubject(subjectId: String) {
        localState.update {
            it.copy(
                selectedSubjectId = subjectId,
                bunkCount = 0,
                attendCount = 0,
            )
        }
    }

    fun setBunkCount(count: Int) {
        localState.update { it.copy(bunkCount = count.coerceIn(0, 20)) }
    }

    fun setAttendCount(count: Int) {
        localState.update { it.copy(attendCount = count.coerceIn(0, 20)) }
    }

    fun applyScenario(scenario: CalculatorScenario) {
        localState.update {
            it.copy(
                bunkCount = scenario.bunkCount,
                attendCount = scenario.attendCount,
            )
        }
        viewModelScope.launch {
            val plural = if (scenario.attendCount != 1 || scenario.bunkCount != 1) "es" else ""
            _events.send(
                UiEvent.ShowMessage(
                    "Configured: Skip ${scenario.bunkCount} & Attend ${scenario.attendCount} class$plural",
                ),
            )
        }
    }

    private data class CalculatorLocalState(
        val selectedSubjectId: String? = null,
        val bunkCount: Int = 0,
        val attendCount: Int = 0,
    )
}

internal fun computeCalculatorUiState(
    subjects: List<Subject>,
    selectedSubjectId: String?,
    bunkCount: Int,
    attendCount: Int,
    syncing: Boolean,
): CalculatorUiState {
    val chips = subjects.map { it.toChipItem() }
    val resolvedId = when {
        chips.isEmpty() -> null
        selectedSubjectId != null && chips.any { it.subject.id == selectedSubjectId } -> selectedSubjectId
        else -> chips.first().subject.id
    }
    val active = chips.firstOrNull { it.subject.id == resolvedId }
    return CalculatorUiState(
        subjects = chips,
        selectedSubjectId = resolvedId,
        activeSubject = active,
        bunkCount = bunkCount,
        attendCount = attendCount,
        isLoaded = true,
        showSkeleton = chips.isEmpty() && syncing,
    )
}

private fun Subject.toChipItem(): SubjectChipItem {
    val attended = if (isPracticalOnly) {
        practicalAttended
    } else {
        attendedClasses + if (hasPractical) practicalAttended else 0
    }
    val total = if (isPracticalOnly) {
        practicalTotal
    } else {
        totalClasses + if (hasPractical) practicalTotal else 0
    }
    return SubjectChipItem(
        subject = this,
        attended = attended,
        total = total,
        percent = AttendanceMath.currentPercent(attended, total),
        status = AttendanceMath.getStatus(attended, total),
    )
}
