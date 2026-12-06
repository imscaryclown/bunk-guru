package com.bunkguru.app.feature.calculator

import com.bunkguru.app.core.domain.math.AttendanceMath
import com.bunkguru.app.core.domain.model.AttendanceStatus
import com.bunkguru.app.data.model.Subject

data class CalculatorScenario(
    val emoji: String,
    val title: String,
    val subtitle: String,
    val bunkCount: Int,
    val attendCount: Int,
)

data class SubjectChipItem(
    val subject: Subject,
    val attended: Int,
    val total: Int,
    val percent: Double,
    val status: AttendanceStatus,
)

data class CalculatorUiState(
    val subjects: List<SubjectChipItem> = emptyList(),
    val selectedSubjectId: String? = null,
    val activeSubject: SubjectChipItem? = null,
    val bunkCount: Int = 0,
    val attendCount: Int = 0,
    val isLoaded: Boolean = false,
    val showSkeleton: Boolean = false,
) {
    val newTotal: Int
        get() = (activeSubject?.total ?: 0) + bunkCount + attendCount

    val newAttended: Int
        get() = (activeSubject?.attended ?: 0) + attendCount

    val newPercent: Double
        get() = if (newTotal > 0) (newAttended.toDouble() / newTotal.toDouble()) * 100.0 else 0.0

    val percentDiff: Double
        get() = newPercent - (activeSubject?.percent ?: 0.0)

    val predictedStatus: AttendanceStatus
        get() = AttendanceMath.getStatus(newAttended, newTotal)

    val safeBunksRemaining: Int
        get() = AttendanceMath.safeBunks(newAttended, newTotal)

    val requiredToRecover: Int
        get() = AttendanceMath.requiredClasses(newAttended, newTotal)

    companion object {
        val QUICK_SCENARIOS = listOf(
            CalculatorScenario("😴", "Skip 1 class", "Just one day off", bunkCount = 1, attendCount = 0),
            CalculatorScenario("🏖️", "Skip 3 classes", "Mini vacation", bunkCount = 3, attendCount = 0),
            CalculatorScenario("💀", "Skip 5 classes", "Living dangerously", bunkCount = 5, attendCount = 0),
            CalculatorScenario("📚", "Attend 5 more", "Recovery mode", bunkCount = 0, attendCount = 5),
        )
    }
}
