package com.bunkguru.app.core.domain.util

import com.bunkguru.app.data.model.AttendanceResponse
import com.bunkguru.app.data.model.ScheduleSlot
import com.bunkguru.app.data.model.Subject
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.YearMonth
import java.time.ZoneId
import java.util.Locale
import kotlin.math.max

data class HistoryEntry(
    val dateKey: String,
    val slot: ScheduleSlot,
    val subject: Subject,
    val response: AttendanceResponse?,
    val isMissed: Boolean = false,
    val isFuture: Boolean = false,
)

data class CalendarMonthStats(
    val daysActive: Int,
    val bestStreak: Int,
    val monthlyPercent: Double,
)

/**
 * Shared attendance history & 7-day missed backfill calculator used by both
 * [com.bunkguru.app.feature.history.CalendarHeatmapScreen] and
 * [com.bunkguru.app.feature.history.HistoryScreen].
 */
object AttendanceHistoryProcessor {

    fun buildExplicitAndBackfilledEntries(
        responsesByDate: Map<String, Map<String, AttendanceResponse>>,
        slots: List<ScheduleSlot>,
        subjects: List<Subject>,
        now: LocalDateTime = LocalDateTime.now(),
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): List<HistoryEntry> {
        val slotsById = slots.associateBy { it.id }
        val subjectsById = subjects.associateBy { it.id }
        val items = mutableListOf<HistoryEntry>()

        // 1. Explicit check-in responses
        for ((dateKey, dayResponses) in responsesByDate) {
            for ((slotId, response) in dayResponses) {
                val slot = slotsById[slotId] ?: continue
                val subject = subjectsById[slot.subjectId] ?: continue
                items += HistoryEntry(
                    dateKey = dateKey,
                    slot = slot,
                    subject = subject,
                    response = response,
                    isMissed = false,
                    isFuture = false,
                )
            }
        }

        // 2. Backfill unlogged past classes across the last 7 days as "Missed"
        val today = now.toLocalDate()
        val slotsByDay = slots.groupBy { it.dayOfWeek }
        for (daysAgo in 0L until 7L) {
            val targetDate = today.minusDays(daysAgo)
            val dateKey = TimeFormatter.dateKeyFor(targetDate)
            val dayOfWeek = TimeFormatter.dayOfWeekIndex(targetDate)
            val daySlots = slotsByDay[dayOfWeek].orEmpty()

            for (slot in daySlots) {
                if (responsesByDate[dateKey]?.containsKey(slot.id) == true) continue
                val localTime = TimeFormatter.parseLocalTime(slot.time) ?: continue
                val slotTime = LocalDateTime.of(targetDate, localTime)
                if (!slotTime.isBefore(now)) continue

                val subject = subjectsById[slot.subjectId] ?: continue
                val createdAt = parseTimestamp(subject.createdAt, zoneId)
                if (slotTime.isAfter(createdAt)) {
                    items += HistoryEntry(
                        dateKey = dateKey,
                        slot = slot,
                        subject = subject,
                        response = AttendanceResponse(
                            id = "",
                            userId = "",
                            slotId = slot.id,
                            date = dateKey,
                            lectureHappened = true,
                            attended = false,
                            createdAt = "",
                        ),
                        isMissed = true,
                        isFuture = false,
                    )
                }
            }
        }

        return items
    }

    fun sortHistoryDescending(entries: List<HistoryEntry>): List<HistoryEntry> =
        entries.sortedWith(
            compareByDescending<HistoryEntry> { it.dateKey }
                .thenByDescending { it.slot.time },
        )

    fun buildMonthCalendarEntries(
        baseEntries: List<HistoryEntry>,
        month: YearMonth,
        slots: List<ScheduleSlot>,
        subjects: List<Subject>,
        now: LocalDateTime = LocalDateTime.now(),
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): Map<String, List<HistoryEntry>> {
        val grouped = linkedMapOf<String, MutableList<HistoryEntry>>()
        val presentKeys = hashSetOf<Pair<String, String>>()
        for (entry in baseEntries) {
            grouped.getOrPut(entry.dateKey) { mutableListOf() }.add(entry)
            presentKeys.add(entry.dateKey to entry.slot.id)
        }

        val subjectsById = subjects.associateBy { it.id }
        val slotsByDay = slots.groupBy { it.dayOfWeek }
        val today = now.toLocalDate()
        val daysInMonth = month.lengthOfMonth()

        for (day in 1..daysInMonth) {
            val targetDate = month.atDay(day)
            val dateKey = TimeFormatter.dateKeyFor(targetDate)
            val dayOfWeek = TimeFormatter.dayOfWeekIndex(targetDate)
            val daySlots = slotsByDay[dayOfWeek].orEmpty()

            for (slot in daySlots) {
                if ((dateKey to slot.id) in presentKeys) continue
                val subject = subjectsById[slot.subjectId] ?: continue
                val localTime = TimeFormatter.parseLocalTime(slot.time) ?: continue
                val slotTime = LocalDateTime.of(targetDate, localTime)
                val createdAt = parseTimestamp(subject.createdAt, zoneId)
                if (!slotTime.isAfter(createdAt)) continue

                val isFutureSlot = targetDate.isAfter(today) ||
                    (targetDate == today && slotTime.isAfter(now))
                grouped.getOrPut(dateKey) { mutableListOf() }.add(
                    HistoryEntry(
                        dateKey = dateKey,
                        slot = slot,
                        subject = subject,
                        response = null,
                        isMissed = false,
                        isFuture = isFutureSlot,
                    ),
                )
            }
        }

        return grouped
    }

    fun computeCalendarMetrics(
        groupedByDate: Map<String, List<HistoryEntry>>,
        month: YearMonth,
    ): CalendarMonthStats {
        var bestStreak = 0
        var tempStreak = 0

        for (dateKey in groupedByDate.keys.sorted()) {
            val dayEntries = groupedByDate[dateKey].orEmpty()
            val attendedAny = dayEntries.any { entry ->
                entry.response != null && !entry.isMissed && entry.response.attended
            }
            val missedAny = dayEntries.any { entry ->
                entry.isMissed ||
                    (entry.response != null && !entry.response.attended && entry.response.lectureHappened)
            }

            if (attendedAny && !missedAny) {
                tempStreak += 1
                bestStreak = max(bestStreak, tempStreak)
            } else if (missedAny) {
                tempStreak = 0
            }
        }

        val monthPrefix = String.format(Locale.US, "%04d-%02d", month.year, month.monthValue)
        var daysActive = 0
        var totalClasses = 0
        var attendedClasses = 0

        for ((dateKey, entries) in groupedByDate) {
            if (!dateKey.startsWith(monthPrefix)) continue
            if (entries.any { it.response != null }) {
                daysActive += 1
            }
            for (entry in entries) {
                val resp = entry.response
                if (resp != null && !entry.isMissed) {
                    if (resp.lectureHappened) {
                        totalClasses += 1
                        if (resp.attended) attendedClasses += 1
                    }
                } else if (entry.isMissed) {
                    totalClasses += 1
                }
            }
        }

        val monthlyPercent = if (totalClasses > 0) {
            (attendedClasses.toDouble() / totalClasses.toDouble()) * 100.0
        } else {
            0.0
        }

        return CalendarMonthStats(
            daysActive = daysActive,
            bestStreak = bestStreak,
            monthlyPercent = monthlyPercent,
        )
    }

    internal fun parseTimestamp(raw: String, zoneId: ZoneId): LocalDateTime {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) {
            return LocalDateTime.ofInstant(Instant.EPOCH, zoneId)
        }
        runCatching { Instant.parse(trimmed) }.getOrNull()?.let {
            return LocalDateTime.ofInstant(it, zoneId)
        }
        runCatching { OffsetDateTime.parse(trimmed) }.getOrNull()?.let {
            return LocalDateTime.ofInstant(it.toInstant(), zoneId)
        }
        runCatching { LocalDateTime.parse(trimmed) }.getOrNull()?.let {
            return it
        }
        runCatching { LocalDate.parse(trimmed.take(10)) }.getOrNull()?.let {
            return it.atStartOfDay()
        }
        return LocalDateTime.ofInstant(Instant.EPOCH, zoneId)
    }
}
