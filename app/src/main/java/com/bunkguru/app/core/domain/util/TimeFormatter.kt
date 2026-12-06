package com.bunkguru.app.core.domain.util

import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Date/time utilities backed by `java.time` (core library desugaring).
 */
object TimeFormatter {

    private val inputFormatters = listOf(
        DateTimeFormatter.ofPattern("H:mm", Locale.US),
        DateTimeFormatter.ofPattern("H:mm:ss", Locale.US),
    )

    private val output12HourFormatter = DateTimeFormatter.ofPattern("h:mm a", Locale.US)

    /**
     * Converts a 24-hour time string (`"09:00"`, `"14:30"`, `"08:05:00"`) into `"9:00 AM"` / `"2:30 PM"`.
     * Returns the original [timeStr] if parsing fails.
     */
    fun formatTime(timeStr: String): String {
        val parsed = parseLocalTime(timeStr) ?: return timeStr
        return parsed.format(output12HourFormatter).uppercase(Locale.US)
    }

    fun parseLocalTime(timeStr: String): LocalTime? {
        val trimmed = timeStr.trim()
        for (formatter in inputFormatters) {
            runCatching { LocalTime.parse(trimmed, formatter) }
                .getOrNull()
                ?.let { return it }
        }
        return null
    }

    fun parseMinutesOfDay(timeStr: String): Int? {
        val time = parseLocalTime(timeStr) ?: return null
        return time.hour * 60 + time.minute
    }

    fun todayDateKey(): String = LocalDate.now().toString()

    fun dateKeyFor(date: LocalDate): String = date.toString()

    /**
     * Maps [LocalDate] to `0 = Monday ... 6 = Sunday`, matching `ScheduleSlot.dayOfWeek`.
     */
    fun dayOfWeekIndex(date: LocalDate): Int = date.dayOfWeek.value - 1
}
