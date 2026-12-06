package com.bunkguru.app.navigation

import android.content.Context
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import coil3.SingletonImageLoader
import coil3.request.ImageRequest
import com.bunkguru.app.core.ui.components.BunkNavTab
import com.bunkguru.app.core.ui.components.FloatingGlassNavBar
import com.bunkguru.app.core.ui.theme.BunkMotion
import com.bunkguru.app.core.ui.theme.BunkTheme
import com.bunkguru.app.core.ui.theme.LocalLaunchReady
import com.bunkguru.app.core.ui.theme.rememberReducedMotion
import com.bunkguru.app.feature.dashboard.DashboardScreen
import com.bunkguru.app.feature.dashboard.DashboardViewModel
import com.bunkguru.app.feature.history.CalendarHeatmapScreen
import com.bunkguru.app.feature.history.CalendarHeatmapViewModel
import com.bunkguru.app.feature.profile.ProfileScreen
import com.bunkguru.app.feature.profile.ProfileViewModel
import com.bunkguru.app.feature.schedule.ScheduleScreen
import com.bunkguru.app.feature.schedule.ScheduleViewModel
import com.bunkguru.app.feature.subjects.SubjectsScreen
import com.bunkguru.app.feature.subjects.SubjectsViewModel
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * Floating-pill bottom-bar host using a nested Navigation Compose graph with saved tab state
 * (eliminating Flutter's heavy 5-screen `IndexedStack` memory footprint) while keeping tab
 * ViewModels and profile avatar warmed up in the background after Dashboard renders.
 */
@Composable
fun MainShellScreen(
    onOpenCalculator: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenTimetableImport: () -> Unit,
    onOpenSubjectImport: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BunkTheme.colors
    val reducedMotion = rememberReducedMotion()
    val launchReady = LocalLaunchReady.current
    val context = LocalContext.current
    val density = LocalDensity.current
    val hazeState = remember { HazeState() }
    val tabNavController = rememberNavController()
    val backStackEntry by tabNavController.currentBackStackEntryAsState()
    val currentDest = backStackEntry?.destination

    // Scope all 5 tab ViewModels to MainShellRoute so tab data stays pre-loaded and synced
    // while the user stays on the Dashboard, without mounting all 5 Compose UI trees at once.
    val dashboardViewModel: DashboardViewModel = hiltViewModel()
    val subjectsViewModel: SubjectsViewModel = hiltViewModel()
    val scheduleViewModel: ScheduleViewModel = hiltViewModel()
    val calendarViewModel: CalendarHeatmapViewModel = hiltViewModel()
    val profileViewModel: ProfileViewModel = hiltViewModel()

    LaunchedEffect(launchReady) {
        if (!launchReady) return@LaunchedEffect
        // Let the Dashboard entrance settle before warming sibling tab flows and avatar bitmap.
        delay(180L)
        launch { subjectsViewModel.uiState.collect {} }
        launch { scheduleViewModel.uiState.collect {} }
        launch { calendarViewModel.uiState.collect {} }
        launch {
            profileViewModel.uiState
                .map { it.profile?.avatarUrl }
                .distinctUntilChanged()
                .collect { avatarUrl ->
                    prefetchAvatarImages(context = context, density = density, avatarUrl = avatarUrl)
                }
        }
    }

    val selectedTab = when {
        currentDest?.hasRoute<SubjectsTabRoute>() == true -> BunkNavTab.SUBJECTS
        currentDest?.hasRoute<ScheduleTabRoute>() == true -> BunkNavTab.SCHEDULE
        currentDest?.hasRoute<CalendarTabRoute>() == true -> BunkNavTab.CALENDAR
        currentDest?.hasRoute<ProfileTabRoute>() == true -> BunkNavTab.PROFILE
        else -> BunkNavTab.HOME
    }

    val navigateToTab: (BunkNavTab) -> Unit = { tab ->
        tabNavController.navigate(tab.toRoute()) {
            popUpTo(tabNavController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bgApp),
    ) {
        NavHost(
            navController = tabNavController,
            startDestination = HomeTabRoute,
            enterTransition = {
                if (reducedMotion) {
                    EnterTransition.None
                } else {
                    fadeIn(tween(durationMillis = 180, easing = BunkMotion.GentleEasing))
                }
            },
            exitTransition = {
                if (reducedMotion) {
                    ExitTransition.None
                } else {
                    fadeOut(tween(durationMillis = 140, easing = BunkMotion.GentleEasing))
                }
            },
            popEnterTransition = {
                if (reducedMotion) {
                    EnterTransition.None
                } else {
                    fadeIn(tween(durationMillis = 180, easing = BunkMotion.GentleEasing))
                }
            },
            popExitTransition = {
                if (reducedMotion) {
                    ExitTransition.None
                } else {
                    fadeOut(tween(durationMillis = 140, easing = BunkMotion.GentleEasing))
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = hazeState),
        ) {
            composable<HomeTabRoute> {
                DashboardScreen(
                    onOpenProfileTab = { navigateToTab(BunkNavTab.PROFILE) },
                    onOpenScheduleTab = { navigateToTab(BunkNavTab.SCHEDULE) },
                    onOpenHistoryTab = { navigateToTab(BunkNavTab.CALENDAR) },
                    onOpenCalculator = onOpenCalculator,
                    viewModel = dashboardViewModel,
                )
            }
            composable<SubjectsTabRoute> {
                SubjectsScreen(
                    onOpenSubjectImport = onOpenSubjectImport,
                    viewModel = subjectsViewModel,
                )
            }
            composable<ScheduleTabRoute> {
                ScheduleScreen(
                    onOpenTimetableImport = onOpenTimetableImport,
                    viewModel = scheduleViewModel,
                )
            }
            composable<CalendarTabRoute> {
                CalendarHeatmapScreen(
                    onOpenHistory = onOpenHistory,
                    viewModel = calendarViewModel,
                )
            }
            composable<ProfileTabRoute> {
                ProfileScreen(
                    onOpenAbout = onOpenAbout,
                    onBatchSyncedNavigateDashboard = { navigateToTab(BunkNavTab.HOME) },
                    viewModel = profileViewModel,
                )
            }
        }

        FloatingGlassNavBar(
            selectedTab = selectedTab,
            onTabSelected = navigateToTab,
            hazeState = hazeState,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

private fun prefetchAvatarImages(
    context: Context,
    density: Density,
    avatarUrl: String?,
) {
    if (avatarUrl.isNullOrBlank() || !avatarUrl.startsWith("http")) return
    val imageLoader = SingletonImageLoader.get(context)
    listOf(32.dp, 76.dp).forEach { diameter ->
        val px = with(density) { diameter.roundToPx() }.coerceAtLeast(1)
        imageLoader.enqueue(
            ImageRequest.Builder(context)
                .data(avatarUrl)
                .size(px, px)
                .build(),
        )
    }
}
