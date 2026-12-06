package com.bunkguru.app.feature.dashboard

import com.bunkguru.app.core.domain.model.AttendanceStatus
import com.bunkguru.app.data.model.AttendanceResponse
import com.bunkguru.app.data.model.Profile
import com.bunkguru.app.data.model.ScheduleSlot
import com.bunkguru.app.data.model.Subject
import com.bunkguru.app.feature.auth.AuthGateState
import com.bunkguru.app.feature.auth.computeAuthGateState
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DashboardStartupStateTest {

    @Test
    fun `default DashboardUiState starts unloaded to prevent zero-data flash`() {
        val initial = DashboardUiState()
        assertFalse(initial.isLoaded)
        assertFalse(initial.showSkeleton)
        assertEquals(0, initial.totalClasses)
        assertTrue(initial.todaySlots.isEmpty())
    }

    @Test
    fun `computeDashboardUiState hydrates totals, status, and sorted today slots from cache`() {
        // 2026-12-03 is a Thursday -> dayOfWeekIndex = 3
        val now = LocalDateTime.of(2026, 12, 3, 10, 30)
        val subjects = listOf(
            Subject(
                id = "sub-1",
                userId = "u-1",
                name = "Algorithms",
                totalClasses = 10,
                attendedClasses = 8,
                practicalTotal = 2,
                practicalAttended = 2,
            ),
            Subject(
                id = "sub-2",
                userId = "u-1",
                name = "Networks",
                totalClasses = 8,
                attendedClasses = 6,
            ),
        )
        val slots = listOf(
            ScheduleSlot(
                id = "slot-2",
                userId = "u-1",
                subjectId = "sub-2",
                dayOfWeek = 3,
                time = "11:00",
                endTime = "12:00",
                createdAt = "2026-11-01T08:00:00Z",
            ),
            ScheduleSlot(
                id = "slot-1",
                userId = "u-1",
                subjectId = "sub-1",
                dayOfWeek = 3,
                time = "09:00",
                endTime = "10:00",
                createdAt = "2026-11-01T08:00:00Z",
            ),
        )
        val responses = mapOf(
            "2026-12-03" to mapOf(
                "slot-1" to AttendanceResponse(
                    id = "resp-1",
                    userId = "u-1",
                    slotId = "slot-1",
                    date = "2026-12-03",
                    lectureHappened = true,
                    attended = true,
                ),
            ),
        )

        val state = computeDashboardUiState(
            profile = Profile(id = "u-1", displayName = "Test Student"),
            subjects = subjects,
            schedule = slots,
            responsesByDate = responses,
            syncing = false,
            refreshing = false,
            now = now,
        )

        assertTrue(state.isLoaded)
        assertFalse(state.showSkeleton)
        assertEquals(20, state.totalClasses)
        assertEquals(16, state.attendedClasses)
        assertEquals(80.0, state.percentage, 0.001)
        assertEquals(AttendanceStatus.SAFE, state.overallStatus)
        assertEquals("DEC", state.currentMonthShort)
        assertEquals(3, state.currentDayOfMonth)
        assertEquals(listOf("slot-1", "slot-2"), state.todaySlots.map { it.slot.id })
        assertTrue(state.todaySlots[0].hasPassed)
        assertFalse(state.todaySlots[1].hasPassed)
        assertTrue(state.pendingSlots.isEmpty())
    }

    @Test
    fun `computeDashboardUiState shows skeleton while syncing empty cache`() {
        val now = LocalDateTime.of(2026, 12, 3, 9, 0)
        val syncingState = computeDashboardUiState(
            profile = null,
            subjects = emptyList(),
            schedule = emptyList(),
            responsesByDate = emptyMap(),
            syncing = true,
            refreshing = false,
            now = now,
        )
        assertTrue(syncingState.isLoaded)
        assertTrue(syncingState.showSkeleton)

        val settledEmptyState = computeDashboardUiState(
            profile = null,
            subjects = emptyList(),
            schedule = emptyList(),
            responsesByDate = emptyMap(),
            syncing = false,
            refreshing = false,
            now = now,
        )
        assertTrue(settledEmptyState.isLoaded)
        assertFalse(settledEmptyState.showSkeleton)
    }

    @Test
    fun `computeAuthGateState keeps splash initializing until authenticated caches finish loading`() {
        assertEquals(
            AuthGateState.Initializing,
            computeAuthGateState(
                isInitializing = false,
                isAuthenticated = true,
                isNetworkRefreshFailure = false,
                localCacheReady = false,
                hasCachedProfile = true,
            ),
        )
        assertEquals(
            AuthGateState.Authenticated,
            computeAuthGateState(
                isInitializing = false,
                isAuthenticated = true,
                isNetworkRefreshFailure = false,
                localCacheReady = true,
                hasCachedProfile = true,
            ),
        )
        assertEquals(
            AuthGateState.Initializing,
            computeAuthGateState(
                isInitializing = false,
                isAuthenticated = false,
                isNetworkRefreshFailure = true,
                localCacheReady = false,
                hasCachedProfile = true,
            ),
        )
        assertEquals(
            AuthGateState.Authenticated,
            computeAuthGateState(
                isInitializing = false,
                isAuthenticated = false,
                isNetworkRefreshFailure = true,
                localCacheReady = true,
                hasCachedProfile = true,
            ),
        )
        assertEquals(
            AuthGateState.Unauthenticated,
            computeAuthGateState(
                isInitializing = false,
                isAuthenticated = false,
                isNetworkRefreshFailure = false,
                localCacheReady = false,
                hasCachedProfile = false,
            ),
        )
    }
}
