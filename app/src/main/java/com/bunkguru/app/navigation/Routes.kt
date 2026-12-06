package com.bunkguru.app.navigation

import com.bunkguru.app.core.ui.components.BunkNavTab
import kotlinx.serialization.Serializable

/**
 * Type-safe Navigation Compose destinations matching every route in Flutter `main.dart`.
 */
@Serializable
data object LoginRoute

@Serializable
data object SignupRoute

@Serializable
data object ForgotPasswordRoute

@Serializable
data object MainShellRoute

// Nested tab routes inside MainShell
@Serializable
data object HomeTabRoute

@Serializable
data object SubjectsTabRoute

@Serializable
data object ScheduleTabRoute

@Serializable
data object CalendarTabRoute

@Serializable
data object ProfileTabRoute

// Root push routes
@Serializable
data object CalculatorRoute

@Serializable
data object AboutRoute

@Serializable
data object HistoryRoute

@Serializable
data object TimetableImportRoute

@Serializable
data class TimetableReviewRoute(val slotsJson: String)

@Serializable
data object SubjectImportRoute

@Serializable
data class SubjectReviewRoute(val subjectsJson: String)

fun BunkNavTab.toRoute(): Any = when (this) {
    BunkNavTab.HOME -> HomeTabRoute
    BunkNavTab.SUBJECTS -> SubjectsTabRoute
    BunkNavTab.SCHEDULE -> ScheduleTabRoute
    BunkNavTab.CALENDAR -> CalendarTabRoute
    BunkNavTab.PROFILE -> ProfileTabRoute
}
