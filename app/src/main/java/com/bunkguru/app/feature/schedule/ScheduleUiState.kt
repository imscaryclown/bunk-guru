package com.bunkguru.app.feature.schedule

import com.bunkguru.app.core.domain.util.TimeFormatter
import com.bunkguru.app.data.model.ScheduleSlot
import com.bunkguru.app.data.model.Subject
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

data class WeekDayPill(
    val dayIndex: Int,
    val label: String,
    val dayOfMonth: Int,
)

data class ScheduleUiState(
    val selectedDay: Int = TimeFormatter.dayOfWeekIndex(LocalDate.now()),
    val dayDirection: Int = 0,
    val weekDays: List<WeekDayPill> = buildCurrentWeekDays(),
    val subjects: List<Subject> = emptyList(),
    val scheduleSlots: List<ScheduleSlot> = emptyList(),
    val isRefreshing: Boolean = false,
    val isLoaded: Boolean = false,
    val showSkeleton: Boolean = false,
    val generatedShareCode: String = "",
    val isGeneratingCode: Boolean = false,
    val isLoadingShareCode: Boolean = false,
    val successDialogStats: Pair<Int, Int>? = null, // (subjectCount, slotCount)
) {
    val selectedDaySlots: List<ScheduleSlot>
        get() = scheduleSlots
            .filter { it.dayOfWeek == selectedDay }
            .sortedBy { it.time }

    val slotCountsByDay: Map<Int, Int>
        get() = scheduleSlots.groupingBy { it.dayOfWeek }.eachCount()

    companion object {
        val DAY_LABELS = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        val DAY_NAMES = listOf(
            "Monday",
            "Tuesday",
            "Wednesday",
            "Thursday",
            "Friday",
            "Saturday",
            "Sunday",
        )

        fun buildCurrentWeekDays(today: LocalDate = LocalDate.now()): List<WeekDayPill> {
            val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            return List(7) { index ->
                val date = monday.plusDays(index.toLong())
                WeekDayPill(
                    dayIndex = index,
                    label = DAY_LABELS[index],
                    dayOfMonth = date.dayOfMonth,
                )
            }
        }
    }
}
