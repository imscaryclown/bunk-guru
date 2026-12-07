package com.bunkguru.app.feature

import com.bunkguru.app.core.ui.components.ScreenLoadPhase
import com.bunkguru.app.core.ui.components.resolveScreenLoadPhase
import com.bunkguru.app.data.model.AttendanceResponse
import com.bunkguru.app.data.model.Profile
import com.bunkguru.app.data.model.ScheduleSlot
import com.bunkguru.app.data.model.Subject
import com.bunkguru.app.feature.calculator.CalculatorUiState
import com.bunkguru.app.feature.calculator.computeCalculatorUiState
import com.bunkguru.app.feature.history.CalendarHeatmapUiState
import com.bunkguru.app.feature.history.HistoryUiState
import com.bunkguru.app.feature.history.computeCalendarHeatmapUiState
import com.bunkguru.app.feature.history.computeHistoryUiState
import com.bunkguru.app.feature.profile.ProfileUiState
import com.bunkguru.app.feature.profile.computeProfileUiState
import com.bunkguru.app.feature.schedule.ScheduleUiState
import com.bunkguru.app.feature.schedule.computeScheduleUiState
import com.bunkguru.app.feature.subjects.SubjectsUiState
import com.bunkguru.app.feature.subjects.computeSubjectsUiState
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScreenLoadHydrationTest {

    @Test
    fun `resolveScreenLoadPhase maps unloaded, skeleton, and content phases`() {
        assertEquals(
            ScreenLoadPhase.UNLOADED,
            resolveScreenLoadPhase(isLoaded = false, showSkeleton = false),
        )
        assertEquals(
            ScreenLoadPhase.UNLOADED,
            resolveScreenLoadPhase(isLoaded = false, showSkeleton = true),
        )
        assertEquals(
            ScreenLoadPhase.SKELETON,
            resolveScreenLoadPhase(isLoaded = true, showSkeleton = true),
        )
        assertEquals(
            ScreenLoadPhase.CONTENT,
            resolveScreenLoadPhase(isLoaded = true, showSkeleton = false),
        )
    }

    @Test
    fun `default UI states start unloaded so placeholder empty states never flash`() {
        assertFalse(SubjectsUiState().isLoaded)
        assertFalse(ProfileUiState().isLoaded)
        assertFalse(ScheduleUiState().isLoaded)
        assertFalse(CalendarHeatmapUiState().isLoaded)
        assertFalse(HistoryUiState().isLoaded)
        assertFalse(CalculatorUiState().isLoaded)
    }

    @Test
    fun `computeSubjectsUiState hydrates subjects and gates skeleton on empty syncing cache`() {
        val syncingEmpty = computeSubjectsUiState(subjects = emptyList(), syncing = true)
        assertTrue(syncingEmpty.isLoaded)
        assertTrue(syncingEmpty.showSkeleton)

        val settledEmpty = computeSubjectsUiState(subjects = emptyList(), syncing = false)
        assertTrue(settledEmpty.isLoaded)
        assertFalse(settledEmpty.showSkeleton)

        val hydrated = computeSubjectsUiState(
            subjects = listOf(Subject(id = "sub-1", userId = "u-1", name = "Algorithms")),
            syncing = true,
        )
        assertTrue(hydrated.isLoaded)
        assertFalse(hydrated.showSkeleton)
        assertEquals(1, hydrated.subjects.size)
    }

    @Test
    fun `computeProfileUiState preserves dark mode preference and shows skeleton only when profile absent during sync`() {
        val syncingWithoutProfile = computeProfileUiState(
            profile = null,
            darkModePreference = true,
            syncing = true,
        )
        assertTrue(syncingWithoutProfile.isLoaded)
        assertTrue(syncingWithoutProfile.showSkeleton)
        assertEquals(true, syncingWithoutProfile.darkModePreference)

        val profile = Profile(
            id = "u-1",
            displayName = "Alfaaz",
            email = "alfaaz@example.com",
        )
        val hydrated = computeProfileUiState(
            profile = profile,
            darkModePreference = false,
            syncing = true,
        )
        assertTrue(hydrated.isLoaded)
        assertFalse(hydrated.showSkeleton)
        assertEquals("Alfaaz", hydrated.displayName)
        assertEquals(false, hydrated.darkModePreference)
    }

    @Test
    fun `computeScheduleUiState hydrates slots and shows skeleton when empty and syncing`() {
        val syncingEmpty = computeScheduleUiState(
            subjects = emptyList(),
            slots = emptyList(),
            syncing = true,
        )
        assertTrue(syncingEmpty.isLoaded)
        assertTrue(syncingEmpty.showSkeleton)

        val subject = Subject(id = "sub-1", userId = "u-1", name = "OS")
        val slot = ScheduleSlot(id = "slot-1", userId = "u-1", subjectId = "sub-1", dayOfWeek = 0)
        val hydrated = computeScheduleUiState(
            subjects = listOf(subject),
            slots = listOf(slot),
            syncing = false,
        )
        assertTrue(hydrated.isLoaded)
        assertFalse(hydrated.showSkeleton)
        assertEquals(1, hydrated.scheduleSlots.size)
    }

    @Test
    fun `computeCalendarHeatmapUiState and computeHistoryUiState hydrate entries and skeleton flags`() {
        val month = YearMonth.of(2026, 12)
        val syncingEmptyCal = computeCalendarHeatmapUiState(
            subjects = emptyList(),
            slots = emptyList(),
            responses = emptyMap(),
            currentMonth = month,
            syncing = true,
            isRefreshing = false,
        )
        assertTrue(syncingEmptyCal.isLoaded)
        assertTrue(syncingEmptyCal.showSkeleton)

        val syncingEmptyHist = computeHistoryUiState(
            profile = null,
            subjects = emptyList(),
            slots = emptyList(),
            responses = emptyMap(),
            expandedDates = emptySet(),
            syncing = true,
            isRefreshing = false,
        )
        assertTrue(syncingEmptyHist.isLoaded)
        assertTrue(syncingEmptyHist.showSkeleton)

        val subject = Subject(
            id = "sub-1",
            userId = "u-1",
            name = "DBMS",
            createdAt = "2026-11-01T08:00:00Z",
        )
        val slot = ScheduleSlot(
            id = "slot-1",
            userId = "u-1",
            subjectId = "sub-1",
            dayOfWeek = 1,
            time = "09:00",
            createdAt = "2026-11-01T08:00:00Z",
        )
        val responses = mapOf(
            "2026-12-01" to mapOf(
                "slot-1" to AttendanceResponse(
                    id = "r-1",
                    userId = "u-1",
                    slotId = "slot-1",
                    date = "2026-12-01",
                    lectureHappened = true,
                    attended = true,
                ),
            ),
        )

        val cal = computeCalendarHeatmapUiState(
            subjects = listOf(subject),
            slots = listOf(slot),
            responses = responses,
            currentMonth = month,
            syncing = false,
            isRefreshing = false,
        )
        assertTrue(cal.isLoaded)
        assertFalse(cal.showSkeleton)
        assertTrue(cal.groupedByDate.containsKey("2026-12-01"))
        assertEquals(1, cal.monthAttendedCount)
        assertTrue(cal.monthTotalCount >= 1)

        val hist = computeHistoryUiState(
            profile = Profile(id = "u-1", displayName = "Alfaaz"),
            subjects = listOf(subject),
            slots = listOf(slot),
            responses = responses,
            expandedDates = emptySet(),
            syncing = false,
            isRefreshing = false,
        )
        assertTrue(hist.isLoaded)
        assertFalse(hist.showSkeleton)
        assertTrue(hist.sortedDates.contains("2026-12-01"))
    }

    @Test
    fun `computeCalculatorUiState hydrates active subject immediately`() {
        val syncingEmpty = computeCalculatorUiState(
            subjects = emptyList(),
            selectedSubjectId = null,
            bunkCount = 0,
            attendCount = 0,
            syncing = true,
        )
        assertTrue(syncingEmpty.isLoaded)
        assertTrue(syncingEmpty.showSkeleton)

        val sub = Subject(
            id = "sub-1",
            userId = "u-1",
            name = "Networks",
            totalClasses = 10,
            attendedClasses = 8,
        )
        val hydrated = computeCalculatorUiState(
            subjects = listOf(sub),
            selectedSubjectId = null,
            bunkCount = 0,
            attendCount = 0,
            syncing = false,
        )
        assertTrue(hydrated.isLoaded)
        assertFalse(hydrated.showSkeleton)
        assertEquals("sub-1", hydrated.selectedSubjectId)
        assertNotNull(hydrated.activeSubject)
    }
}

