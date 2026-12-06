package com.bunkguru.app.core.domain.util

import com.bunkguru.app.data.model.AttendanceResponse
import com.bunkguru.app.data.model.ScheduleSlot
import com.bunkguru.app.data.model.Subject
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AttendanceHistoryProcessorTest {

    private val zone = ZoneOffset.UTC

    private val subject = Subject(
        id = "sub-1",
        userId = "user-1",
        name = "Data Structures",
        createdAt = "2026-09-01T00:00:00Z",
    )

    private val mondaySlot = ScheduleSlot(
        id = "slot-mon",
        userId = "user-1",
        subjectId = "sub-1",
        dayOfWeek = 0, // Monday
        time = "09:00",
        endTime = "10:00",
        slotType = "theory",
        room = "310",
    )

    private val tuesdaySlot = ScheduleSlot(
        id = "slot-tue",
        userId = "user-1",
        subjectId = "sub-1",
        dayOfWeek = 1, // Tuesday
        time = "11:00",
        endTime = "12:00",
        slotType = "practical",
        room = "Lab 1",
    )

    @Test
    fun `backfills missed classes within past 7 days without duplicating logged slots`() {
        // Wednesday 2026-09-09 15:00 -> Monday 2026-09-07 09:00 logged; Tuesday 2026-09-08 11:00 unlogged -> missed
        val now = LocalDateTime.of(2026, 9, 9, 15, 0)
        val loggedMonday = AttendanceResponse(
            id = "resp-1",
            userId = "user-1",
            slotId = "slot-mon",
            date = "2026-09-07",
            lectureHappened = true,
            attended = true,
        )
        val responses = mapOf(
            "2026-09-07" to mapOf("slot-mon" to loggedMonday),
        )

        val entries = AttendanceHistoryProcessor.buildExplicitAndBackfilledEntries(
            responsesByDate = responses,
            slots = listOf(mondaySlot, tuesdaySlot),
            subjects = listOf(subject),
            now = now,
            zoneId = zone,
        )

        val mondayEntries = entries.filter { it.dateKey == "2026-09-07" && it.slot.id == "slot-mon" }
        assertEquals(1, mondayEntries.size)
        assertFalse(mondayEntries.first().isMissed)

        val tuesdayMissed = entries.filter { it.dateKey == "2026-09-08" && it.slot.id == "slot-tue" }
        assertEquals(1, tuesdayMissed.size)
        assertTrue(tuesdayMissed.first().isMissed)
    }

    @Test
    fun `calendar month entries include future scheduled placeholders and compute streak metrics`() {
        val now = LocalDateTime.of(2026, 9, 9, 15, 0) // Wed Sept 9
        val responses = mapOf(
            "2026-09-07" to mapOf(
                "slot-mon" to AttendanceResponse(
                    id = "r1",
                    userId = "u1",
                    slotId = "slot-mon",
                    date = "2026-09-07",
                    lectureHappened = true,
                    attended = true,
                ),
            ),
            "2026-09-08" to mapOf(
                "slot-tue" to AttendanceResponse(
                    id = "r2",
                    userId = "u1",
                    slotId = "slot-tue",
                    date = "2026-09-08",
                    lectureHappened = true,
                    attended = true,
                ),
            ),
        )

        val base = AttendanceHistoryProcessor.buildExplicitAndBackfilledEntries(
            responsesByDate = responses,
            slots = listOf(mondaySlot, tuesdaySlot),
            subjects = listOf(subject),
            now = now,
            zoneId = zone,
        )
        val grouped = AttendanceHistoryProcessor.buildMonthCalendarEntries(
            baseEntries = base,
            month = YearMonth.of(2026, 9),
            slots = listOf(mondaySlot, tuesdaySlot),
            subjects = listOf(subject),
            now = now,
            zoneId = zone,
        )

        // Monday 2026-09-14 is a future class in September
        val futureMon = grouped["2026-09-14"].orEmpty()
        assertEquals(1, futureMon.size)
        assertTrue(futureMon.first().isFuture)
        assertNull(futureMon.first().response)

        val metrics = AttendanceHistoryProcessor.computeCalendarMetrics(grouped, YearMonth.of(2026, 9))
        assertEquals(2, metrics.daysActive)
        assertEquals(2, metrics.bestStreak)
        assertEquals(100.0, metrics.monthlyPercent, 0.01)
    }
}
