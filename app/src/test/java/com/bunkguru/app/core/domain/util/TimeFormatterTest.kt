package com.bunkguru.app.core.domain.util

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TimeFormatterTest {

    @Test
    fun `formatTime formats 24h strings to 12h AM PM`() {
        assertEquals("12:00 AM", TimeFormatter.formatTime("00:00"))
        assertEquals("9:05 AM", TimeFormatter.formatTime("09:05"))
        assertEquals("8:30 AM", TimeFormatter.formatTime("8:30"))
        assertEquals("12:00 PM", TimeFormatter.formatTime("12:00"))
        assertEquals("1:45 PM", TimeFormatter.formatTime("13:45"))
        assertEquals("11:59 PM", TimeFormatter.formatTime("23:59:30"))
        assertEquals("TBD", TimeFormatter.formatTime("TBD"))
    }

    @Test
    fun `parseMinutesOfDay parses valid time and rejects invalid input`() {
        assertEquals(570, TimeFormatter.parseMinutesOfDay("09:30"))
        assertEquals(0, TimeFormatter.parseMinutesOfDay("00:00"))
        assertEquals(1439, TimeFormatter.parseMinutesOfDay("23:59"))
        assertNull(TimeFormatter.parseMinutesOfDay("invalid"))
    }

    @Test
    fun `dayOfWeekIndex maps Monday to 0 and Sunday to 6`() {
        assertEquals(0, TimeFormatter.dayOfWeekIndex(LocalDate.of(2026, 11, 30))) // Monday
        assertEquals(4, TimeFormatter.dayOfWeekIndex(LocalDate.of(2026, 12, 4)))  // Friday
        assertEquals(6, TimeFormatter.dayOfWeekIndex(LocalDate.of(2026, 12, 6)))  // Sunday
        assertEquals("2026-12-02", TimeFormatter.dateKeyFor(LocalDate.of(2026, 12, 2)))
    }
}
