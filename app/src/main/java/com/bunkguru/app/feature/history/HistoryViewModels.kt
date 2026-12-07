package com.bunkguru.app.feature.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bunkguru.app.core.common.AppResult
import com.bunkguru.app.core.common.DefaultDispatcher
import com.bunkguru.app.core.common.UiEvent
import com.bunkguru.app.core.domain.util.AttendanceHistoryProcessor
import com.bunkguru.app.core.domain.util.CalendarMonthStats
import com.bunkguru.app.core.domain.util.HistoryEntry
import com.bunkguru.app.data.model.AttendanceResponse
import com.bunkguru.app.data.model.Profile
import com.bunkguru.app.data.model.ScheduleSlot
import com.bunkguru.app.data.model.Subject
import com.bunkguru.app.data.repository.AttendanceRepository
import com.bunkguru.app.data.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CalendarHeatmapUiState(
    val currentMonth: YearMonth = YearMonth.now(),
    val selectedDate: LocalDate = LocalDate.now(),
    val monthDirection: Int = 0,
    val groupedByDate: Map<String, List<HistoryEntry>> = emptyMap(),
    val monthStats: CalendarMonthStats = CalendarMonthStats(0, 0, 0.0),
    val monthAttendedCount: Int = 0,
    val monthTotalCount: Int = 0,
    val monthBunkedCount: Int = 0,
    val isRefreshing: Boolean = false,
    val isLoaded: Boolean = false,
    val showSkeleton: Boolean = false,
)

@HiltViewModel
class CalendarHeatmapViewModel @Inject constructor(
    private val attendanceRepository: AttendanceRepository,
    @DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher,
) : ViewModel() {

    private val localState = MutableStateFlow(CalendarLocalState())
    private val _events = Channel<UiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    val uiState: StateFlow<CalendarHeatmapUiState> = combine(
        attendanceRepository.observeSubjects(),
        attendanceRepository.observeScheduleSlots(),
        attendanceRepository.observeResponsesByDate(),
        attendanceRepository.isSyncing,
        localState,
    ) { subjects, slots, responses, syncing, local ->
        computeCalendarHeatmapUiState(
            subjects = subjects,
            slots = slots,
            responses = responses,
            currentMonth = local.currentMonth,
            syncing = syncing,
            isRefreshing = local.isRefreshing,
            selectedDate = local.selectedDate,
            monthDirection = local.monthDirection,
        )
    }
        .flowOn(defaultDispatcher)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = createInitialUiState(),
        )

    private fun createInitialUiState(): CalendarHeatmapUiState {
        val subjects = attendanceRepository.currentSubjectsSnapshot()
        val slots = attendanceRepository.currentScheduleSlotsSnapshot()
        val responses = attendanceRepository.currentResponsesByDateSnapshot()
        val local = localState.value
        if (subjects == null || slots == null || responses == null) {
            return CalendarHeatmapUiState(
                currentMonth = local.currentMonth,
                selectedDate = local.selectedDate,
                monthDirection = local.monthDirection,
                isLoaded = false,
            )
        }
        return computeCalendarHeatmapUiState(
            subjects = subjects,
            slots = slots,
            responses = responses,
            currentMonth = local.currentMonth,
            syncing = attendanceRepository.isSyncing.value,
            isRefreshing = local.isRefreshing,
            selectedDate = local.selectedDate,
            monthDirection = local.monthDirection,
        )
    }

    fun changeMonth(deltaMonths: Long) {
        if (deltaMonths == 0L) return
        localState.update { state ->
            val nextMonth = state.currentMonth.plusMonths(deltaMonths)
            val today = LocalDate.now()
            val nextSelected = if (nextMonth == YearMonth.from(today)) {
                today
            } else {
                nextMonth.atDay(1)
            }
            state.copy(
                currentMonth = nextMonth,
                selectedDate = nextSelected,
                monthDirection = if (deltaMonths > 0) 1 else -1,
            )
        }
    }

    fun selectDay(date: LocalDate) {
        localState.update { state ->
            val targetMonth = YearMonth.from(date)
            val direction = when {
                targetMonth.isAfter(state.currentMonth) -> 1
                targetMonth.isBefore(state.currentMonth) -> -1
                else -> state.monthDirection
            }
            state.copy(
                currentMonth = targetMonth,
                selectedDate = date,
                monthDirection = direction,
            )
        }
    }

    fun jumpToToday() {
        val today = LocalDate.now()
        val todayMonth = YearMonth.from(today)
        localState.update { state ->
            val direction = when {
                todayMonth.isAfter(state.currentMonth) -> 1
                todayMonth.isBefore(state.currentMonth) -> -1
                else -> 0
            }
            state.copy(
                currentMonth = todayMonth,
                selectedDate = today,
                monthDirection = direction,
            )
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

    fun submitRetroactiveEdit(
        entry: HistoryEntry,
        newLectureHappened: Boolean,
        newAttended: Boolean,
    ) {
        viewModelScope.launch {
            when (
                val result = attendanceRepository.updateResponse(
                    date = entry.dateKey,
                    slotId = entry.slot.id,
                    oldResponse = if (entry.isMissed) null else entry.response,
                    newLectureHappened = newLectureHappened,
                    newAttended = newAttended,
                )
            ) {
                is AppResult.Error -> _events.send(UiEvent.ShowMessage(result.message))
                is AppResult.Success -> Unit
            }
        }
    }

    private data class CalendarLocalState(
        val currentMonth: YearMonth = YearMonth.now(),
        val selectedDate: LocalDate = LocalDate.now(),
        val monthDirection: Int = 0,
        val isRefreshing: Boolean = false,
    )
}

data class HistoryUiState(
    val profile: Profile? = null,
    val sortedDates: List<String> = emptyList(),
    val groupedByDate: Map<String, List<HistoryEntry>> = emptyMap(),
    val expandedDates: Set<String> = emptySet(),
    val isRefreshing: Boolean = false,
    val isLoaded: Boolean = false,
    val showSkeleton: Boolean = false,
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val attendanceRepository: AttendanceRepository,
    private val profileRepository: ProfileRepository,
    @DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher,
) : ViewModel() {

    private val localState = MutableStateFlow(HistoryLocalState())
    private val _events = Channel<UiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    val uiState: StateFlow<HistoryUiState> = combine(
        profileRepository.observeProfile(),
        attendanceRepository.observeSubjects(),
        attendanceRepository.observeScheduleSlots(),
        attendanceRepository.observeResponsesByDate(),
        attendanceRepository.isSyncing,
        localState,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val profile = values[0] as Profile?
        @Suppress("UNCHECKED_CAST")
        val subjects = values[1] as List<Subject>
        @Suppress("UNCHECKED_CAST")
        val slots = values[2] as List<ScheduleSlot>
        @Suppress("UNCHECKED_CAST")
        val responses = values[3] as Map<String, Map<String, AttendanceResponse>>
        val syncing = values[4] as Boolean
        val local = values[5] as HistoryLocalState

        computeHistoryUiState(
            profile = profile,
            subjects = subjects,
            slots = slots,
            responses = responses,
            expandedDates = local.expandedDates,
            syncing = syncing,
            isRefreshing = local.isRefreshing,
        )
    }
        .flowOn(defaultDispatcher)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = createInitialUiState(),
        )

    private fun createInitialUiState(): HistoryUiState {
        val subjects = attendanceRepository.currentSubjectsSnapshot()
        val slots = attendanceRepository.currentScheduleSlotsSnapshot()
        val responses = attendanceRepository.currentResponsesByDateSnapshot()
        if (!profileRepository.isProfileCacheReadyNow() ||
            subjects == null ||
            slots == null ||
            responses == null
        ) {
            return HistoryUiState(isLoaded = false)
        }
        val local = localState.value
        return computeHistoryUiState(
            profile = profileRepository.currentProfileSnapshot(),
            subjects = subjects,
            slots = slots,
            responses = responses,
            expandedDates = local.expandedDates,
            syncing = attendanceRepository.isSyncing.value,
            isRefreshing = local.isRefreshing,
        )
    }

    fun toggleDateExpanded(dateKey: String) {
        localState.update { state ->
            val updated = state.expandedDates.toMutableSet()
            if (!updated.add(dateKey)) {
                updated.remove(dateKey)
            }
            state.copy(expandedDates = updated)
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

    fun submitRetroactiveEdit(
        entry: HistoryEntry,
        newLectureHappened: Boolean,
        newAttended: Boolean,
    ) {
        viewModelScope.launch {
            when (
                val result = attendanceRepository.updateResponse(
                    date = entry.dateKey,
                    slotId = entry.slot.id,
                    oldResponse = if (entry.isMissed) null else entry.response,
                    newLectureHappened = newLectureHappened,
                    newAttended = newAttended,
                )
            ) {
                is AppResult.Error -> _events.send(UiEvent.ShowMessage(result.message))
                is AppResult.Success -> Unit
            }
        }
    }

    private data class HistoryLocalState(
        val expandedDates: Set<String> = emptySet(),
        val isRefreshing: Boolean = false,
    )
}

internal fun computeCalendarHeatmapUiState(
    subjects: List<Subject>,
    slots: List<ScheduleSlot>,
    responses: Map<String, Map<String, AttendanceResponse>>,
    currentMonth: YearMonth,
    syncing: Boolean,
    isRefreshing: Boolean,
    selectedDate: LocalDate = LocalDate.now(),
    monthDirection: Int = 0,
): CalendarHeatmapUiState {
    val baseEntries = AttendanceHistoryProcessor.buildExplicitAndBackfilledEntries(
        responsesByDate = responses,
        slots = slots,
        subjects = subjects,
    )
    val grouped = AttendanceHistoryProcessor.buildMonthCalendarEntries(
        baseEntries = baseEntries,
        month = currentMonth,
        slots = slots,
        subjects = subjects,
    )
    val stats = AttendanceHistoryProcessor.computeCalendarMetrics(grouped, currentMonth)

    val monthPrefix = String.format(Locale.US, "%04d-%02d", currentMonth.year, currentMonth.monthValue)
    var monthTotal = 0
    var monthAttended = 0
    var monthBunked = 0
    for ((dateKey, entries) in grouped) {
        if (!dateKey.startsWith(monthPrefix)) continue
        for (entry in entries) {
            val resp = entry.response
            if (resp != null && !entry.isMissed) {
                if (resp.lectureHappened) {
                    monthTotal += 1
                    if (resp.attended) monthAttended += 1 else monthBunked += 1
                }
            } else if (entry.isMissed) {
                monthTotal += 1
                monthBunked += 1
            }
        }
    }

    return CalendarHeatmapUiState(
        currentMonth = currentMonth,
        selectedDate = selectedDate,
        monthDirection = monthDirection,
        groupedByDate = grouped,
        monthStats = stats,
        monthAttendedCount = monthAttended,
        monthTotalCount = monthTotal,
        monthBunkedCount = monthBunked,
        isRefreshing = isRefreshing,
        isLoaded = true,
        showSkeleton = subjects.isEmpty() && slots.isEmpty() && responses.isEmpty() && syncing,
    )
}

internal fun computeHistoryUiState(
    profile: Profile?,
    subjects: List<Subject>,
    slots: List<ScheduleSlot>,
    responses: Map<String, Map<String, AttendanceResponse>>,
    expandedDates: Set<String>,
    syncing: Boolean,
    isRefreshing: Boolean,
): HistoryUiState {
    val raw = AttendanceHistoryProcessor.buildExplicitAndBackfilledEntries(
        responsesByDate = responses,
        slots = slots,
        subjects = subjects,
    )
    val sorted = AttendanceHistoryProcessor.sortHistoryDescending(raw)
    val grouped = sorted.groupBy { it.dateKey }
    val sortedDates = grouped.keys.sortedDescending()

    return HistoryUiState(
        profile = profile,
        sortedDates = sortedDates,
        groupedByDate = grouped,
        expandedDates = expandedDates,
        isRefreshing = isRefreshing,
        isLoaded = true,
        showSkeleton = subjects.isEmpty() && slots.isEmpty() && responses.isEmpty() && syncing,
    )
}
