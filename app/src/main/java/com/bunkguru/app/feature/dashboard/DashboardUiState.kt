package com.bunkguru.app.feature.dashboard

import com.bunkguru.app.core.domain.model.AttendanceStatus
import com.bunkguru.app.data.model.Profile
import com.bunkguru.app.data.model.ScheduleSlot
import com.bunkguru.app.data.model.Subject

data class TodaySlotItem(
    val slot: ScheduleSlot,
    val subject: Subject,
    val isOngoing: Boolean,
    val hasPassed: Boolean,
)

data class PendingSlotItem(
    val slot: ScheduleSlot,
    val subject: Subject,
)

data class DashboardUiState(
    val profile: Profile? = null,
    val isSyncing: Boolean = false,
    val isRefreshing: Boolean = false,
    val showSkeleton: Boolean = false,
    val isLoaded: Boolean = false,
    val totalClasses: Int = 0,
    val attendedClasses: Int = 0,
    val percentage: Double = 0.0,
    val overallStatus: AttendanceStatus = AttendanceStatus.SAFE,
    val neededClasses: Int = 0,
    val canSkipClasses: Int = 0,
    val pendingSlots: List<PendingSlotItem> = emptyList(),
    val todaySlots: List<TodaySlotItem> = emptyList(),
    val currentMonthShort: String = "",
    val currentDayOfMonth: Int = 1,
)
