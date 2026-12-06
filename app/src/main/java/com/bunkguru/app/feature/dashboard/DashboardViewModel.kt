package com.bunkguru.app.feature.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bunkguru.app.core.common.AppResult
import com.bunkguru.app.core.common.UiEvent
import com.bunkguru.app.core.domain.math.AttendanceMath
import com.bunkguru.app.core.domain.util.TimeFormatter
import com.bunkguru.app.data.model.AttendanceResponse
import com.bunkguru.app.data.model.Profile
import com.bunkguru.app.data.model.ScheduleSlot
import com.bunkguru.app.data.model.Subject
import com.bunkguru.app.data.repository.AttendanceRepository
import com.bunkguru.app.data.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val attendanceRepository: AttendanceRepository,
    private val profileRepository: ProfileRepository,
) : ViewModel() {

    private val isRefreshing = MutableStateFlow(false)
    private val _events = Channel<UiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    // Emit minute ticks so pending/ongoing/ended status updates live without manual refresh
    private val minuteTicker = flow {
        while (true) {
            emit(LocalDateTime.now())
            val secondsRemaining = 60L - LocalTime.now().second
            delay(secondsRemaining * 1000L)
        }
    }

    val uiState: StateFlow<DashboardUiState> = combine(
        profileRepository.observeProfile(),
        attendanceRepository.observeSubjects(),
        attendanceRepository.observeScheduleSlots(),
        attendanceRepository.observeResponsesByDate(),
        attendanceRepository.isSyncing,
        isRefreshing,
        minuteTicker,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val profile = values[0] as Profile?
        @Suppress("UNCHECKED_CAST")
        val subjects = values[1] as List<Subject>
        @Suppress("UNCHECKED_CAST")
        val schedule = values[2] as List<ScheduleSlot>
        @Suppress("UNCHECKED_CAST")
        val responsesByDate =
            values[3] as Map<String, Map<String, AttendanceResponse>>
        val syncing = values[4] as Boolean
        val refreshing = values[5] as Boolean
        val now = values[6] as LocalDateTime

        computeDashboardUiState(
            profile = profile,
            subjects = subjects,
            schedule = schedule,
            responsesByDate = responsesByDate,
            syncing = syncing,
            refreshing = refreshing,
            now = now,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = createInitialUiState(),
    )

    private fun createInitialUiState(): DashboardUiState {
        val now = LocalDateTime.now()
        val subjects = attendanceRepository.currentSubjectsSnapshot()
        val schedule = attendanceRepository.currentScheduleSlotsSnapshot()
        val responses = attendanceRepository.currentResponsesByDateSnapshot()
        if (!profileRepository.isProfileCacheReadyNow() ||
            subjects == null ||
            schedule == null ||
            responses == null
        ) {
            val today = now.toLocalDate()
            return DashboardUiState(
                isLoaded = false,
                currentMonthShort = today.month
                    .getDisplayName(TextStyle.SHORT, Locale.US)
                    .uppercase(Locale.US),
                currentDayOfMonth = today.dayOfMonth,
            )
        }
        return computeDashboardUiState(
            profile = profileRepository.currentProfileSnapshot(),
            subjects = subjects,
            schedule = schedule,
            responsesByDate = responses,
            syncing = attendanceRepository.isSyncing.value,
            refreshing = isRefreshing.value,
            now = now,
        )
    }

    fun refreshFromCloud() {
        viewModelScope.launch {
            isRefreshing.value = true
            when (val result = attendanceRepository.syncFromCloud(force = true)) {
                is AppResult.Error -> {
                    _events.send(
                        UiEvent.ShowMessage(
                            message = result.message,
                            isSuccess = false,
                            retryAction = ::refreshFromCloud,
                        ),
                    )
                }

                is AppResult.Success -> Unit
            }
            isRefreshing.value = false
        }
    }

    fun respondToSlot(slotId: String, lectureHappened: Boolean, attended: Boolean) {
        viewModelScope.launch {
            when (
                val result = attendanceRepository.respondToSlot(
                    slotId = slotId,
                    lectureHappened = lectureHappened,
                    attended = attended,
                )
            ) {
                is AppResult.Error -> {
                    _events.send(UiEvent.ShowMessage(message = result.message, isSuccess = false))
                }

                is AppResult.Success -> Unit
            }
        }
    }

    fun respondMultipleSlots(
        slotIds: List<String>,
        lectureHappened: Boolean,
        attended: Boolean,
    ) {
        if (slotIds.isEmpty()) return
        viewModelScope.launch {
            when (
                val result = attendanceRepository.respondMultipleSlots(
                    slotIds = slotIds,
                    lectureHappened = lectureHappened,
                    attended = attended,
                )
            ) {
                is AppResult.Success -> {
                    val msg = when {
                        !lectureHappened -> "All ${slotIds.size} classes recorded as Cancelled ❌"
                        attended -> "All ${slotIds.size} classes recorded as Attended! 🎓"
                        else -> "All ${slotIds.size} classes recorded as Bunked! 😎"
                    }
                    _events.send(
                        UiEvent.ShowMessage(
                            message = msg,
                            isSuccess = lectureHappened && attended,
                        ),
                    )
                }

                is AppResult.Error -> {
                    _events.send(UiEvent.ShowMessage(message = result.message, isSuccess = false))
                }
            }
        }
    }
}

/**
 * Computes [DashboardUiState] cleanly from already-loaded local cache snapshots or reactive
 * Room emissions so initial render never flashes placeholder zeros.
 */
internal fun computeDashboardUiState(
    profile: Profile?,
    subjects: List<Subject>,
    schedule: List<ScheduleSlot>,
    responsesByDate: Map<String, Map<String, AttendanceResponse>>,
    syncing: Boolean,
    refreshing: Boolean,
    now: LocalDateTime,
): DashboardUiState {
    val showSkeleton = subjects.isEmpty() && syncing
    var totalClasses = 0
    var attendedClasses = 0
    for (s in subjects) {
        totalClasses += s.totalClasses + s.practicalTotal
        attendedClasses += s.attendedClasses + s.practicalAttended
    }

    val percentage = AttendanceMath.currentPercent(attendedClasses, totalClasses)
    val overallStatus = AttendanceMath.getStatus(attendedClasses, totalClasses)
    val needed = AttendanceMath.requiredClasses(attendedClasses, totalClasses)
    val canSkip = AttendanceMath.safeBunks(attendedClasses, totalClasses)

    val todayDate = now.toLocalDate()
    val todayDayIndex = TimeFormatter.dayOfWeekIndex(todayDate)
    val todayKey = TimeFormatter.dateKeyFor(todayDate)
    val nowMinutes = now.hour * 60 + now.minute
    val todayResponses = responsesByDate[todayKey].orEmpty()
    val subjectMap = subjects.associateBy { it.id }

    val pendingSlots = schedule.mapNotNull { slot ->
        if (slot.dayOfWeek != todayDayIndex) return@mapNotNull null
        val slotTime = TimeFormatter.parseLocalTime(slot.time) ?: return@mapNotNull null
        val slotMinutes = slotTime.hour * 60 + slotTime.minute
        if (nowMinutes < slotMinutes) return@mapNotNull null
        if (todayResponses.containsKey(slot.id)) return@mapNotNull null

        // Filter out slots created or imported after today's class start time
        val createdInstant = runCatching { Instant.parse(slot.createdAt) }.getOrNull()
        if (createdInstant != null) {
            val createdLocal = LocalDateTime.ofInstant(createdInstant, ZoneId.systemDefault())
            val occurredToday = LocalDateTime.of(todayDate, slotTime)
            if (createdLocal.isAfter(occurredToday)) {
                return@mapNotNull null
            }
        }

        val subject = subjectMap[slot.subjectId] ?: return@mapNotNull null
        PendingSlotItem(slot = slot, subject = subject)
    }

    val todaySlots = schedule
        .filter { it.dayOfWeek == todayDayIndex }
        .sortedBy { it.time }
        .map { slot ->
            val startTotal = TimeFormatter.parseMinutesOfDay(slot.time) ?: 0
            val endTotal = if (slot.endTime.isNotEmpty()) {
                TimeFormatter.parseMinutesOfDay(slot.endTime) ?: (startTotal + 50)
            } else {
                startTotal + 50
            }
            val hasPassed = nowMinutes > endTotal
            val isOngoing = nowMinutes in startTotal..endTotal
            val subject = subjectMap[slot.subjectId] ?: Subject(
                id = "",
                userId = "",
                name = "Unknown Subject",
                createdAt = now.toString(),
            )
            TodaySlotItem(
                slot = slot,
                subject = subject,
                isOngoing = isOngoing,
                hasPassed = hasPassed,
            )
        }

    val monthShort = todayDate.month.getDisplayName(TextStyle.SHORT, Locale.US)

    return DashboardUiState(
        profile = profile,
        isSyncing = syncing,
        isRefreshing = refreshing,
        showSkeleton = showSkeleton,
        isLoaded = true,
        totalClasses = totalClasses,
        attendedClasses = attendedClasses,
        percentage = percentage,
        overallStatus = overallStatus,
        neededClasses = needed,
        canSkipClasses = canSkip,
        pendingSlots = pendingSlots,
        todaySlots = todaySlots,
        currentMonthShort = monthShort.uppercase(Locale.US),
        currentDayOfMonth = todayDate.dayOfMonth,
    )
}
