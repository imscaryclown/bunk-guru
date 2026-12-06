package com.bunkguru.app.feature.dashboard

import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.snap
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bunkguru.app.core.common.UiEvent
import com.bunkguru.app.core.domain.model.AttendanceStatus
import com.bunkguru.app.core.ui.components.BunkAppBar
import com.bunkguru.app.core.ui.components.BunkHapticEffect
import com.bunkguru.app.core.ui.components.SkeletonLoader
import com.bunkguru.app.core.ui.components.UserAvatar
import com.bunkguru.app.core.ui.components.performBunkHaptic
import com.bunkguru.app.core.ui.components.rememberDebouncedSkeleton
import com.bunkguru.app.core.ui.theme.BunkGuruTheme
import com.bunkguru.app.core.ui.theme.BunkMotion
import com.bunkguru.app.core.ui.theme.BunkTheme
import com.bunkguru.app.core.ui.theme.LocalLaunchReady
import com.bunkguru.app.core.ui.theme.rememberReducedMotion
import com.bunkguru.app.data.model.Profile
import com.bunkguru.app.data.model.ScheduleSlot
import com.bunkguru.app.data.model.Subject
import kotlinx.coroutines.delay

internal enum class DashboardRenderPhase {
    UNLOADED,
    SKELETON,
    CONTENT,
}

internal fun resolveDashboardRenderPhase(
    isLoaded: Boolean,
    showSkeleton: Boolean,
): DashboardRenderPhase = when {
    !isLoaded -> DashboardRenderPhase.UNLOADED
    showSkeleton -> DashboardRenderPhase.SKELETON
    else -> DashboardRenderPhase.CONTENT
}

/** Tracks whether Home cards have already played their launch entrance this session. */
private var dashboardEnteredThisLaunch = false

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onOpenProfileTab: () -> Unit,
    onOpenScheduleTab: () -> Unit,
    onOpenHistoryTab: () -> Unit,
    onOpenCalculator: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            if (event is UiEvent.ShowMessage) {
                val result = snackbarHostState.showSnackbar(
                    message = event.message,
                    actionLabel = if (event.retryAction != null) "Retry" else null,
                    duration = SnackbarDuration.Short,
                )
                if (result == SnackbarResult.ActionPerformed) {
                    event.retryAction?.invoke()
                }
            }
        }
    }

    DashboardScreenContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onRefresh = viewModel::refreshFromCloud,
        onRespondSlot = viewModel::respondToSlot,
        onRespondMultipleSlots = viewModel::respondMultipleSlots,
        onOpenProfileTab = onOpenProfileTab,
        onOpenScheduleTab = onOpenScheduleTab,
        onOpenHistoryTab = onOpenHistoryTab,
        onOpenCalculator = onOpenCalculator,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DashboardScreenContent(
    uiState: DashboardUiState,
    snackbarHostState: SnackbarHostState,
    onRefresh: () -> Unit,
    onRespondSlot: (slotId: String, lectureHappened: Boolean, attended: Boolean) -> Unit,
    onRespondMultipleSlots: (slotIds: List<String>, lectureHappened: Boolean, attended: Boolean) -> Unit,
    onOpenProfileTab: () -> Unit,
    onOpenScheduleTab: () -> Unit,
    onOpenHistoryTab: () -> Unit,
    onOpenCalculator: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BunkTheme.colors
    val view = LocalView.current
    val reducedMotion = rememberReducedMotion()
    val isInspection = LocalInspectionMode.current
    val launchReady = LocalLaunchReady.current

    val showDebouncedSkeleton = rememberDebouncedSkeleton(uiState.showSkeleton)

    val renderPhase = resolveDashboardRenderPhase(
        isLoaded = uiState.isLoaded,
        showSkeleton = showDebouncedSkeleton,
    )

    if (renderPhase == DashboardRenderPhase.UNLOADED) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(colors.bgApp),
        )
        return
    }

    var animateEntrance by remember {
        mutableStateOf(!reducedMotion && !isInspection && !dashboardEnteredThisLaunch)
    }
    LaunchedEffect(renderPhase, launchReady, animateEntrance) {
        if (animateEntrance && launchReady && renderPhase == DashboardRenderPhase.CONTENT) {
            delay(60L)
            dashboardEnteredThisLaunch = true
            delay(700L)
            animateEntrance = false
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bgApp),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            BunkAppBar(
                isLoading = uiState.isSyncing || uiState.isRefreshing,
                leading = {
                    if (renderPhase == DashboardRenderPhase.SKELETON && uiState.profile == null) {
                        SkeletonLoader(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape),
                            cornerRadius = 16.dp,
                        )
                    } else {
                        UserAvatar(
                            displayName = uiState.profile?.displayName,
                            avatarUrl = uiState.profile?.avatarUrl,
                            radius = 16.dp,
                            onClick = {
                                view.performBunkHaptic(BunkHapticEffect.TAP)
                                onOpenProfileTab()
                            },
                        )
                    }
                },
            )

            AnimatedContent(
                targetState = renderPhase,
                transitionSpec = {
                    if (reducedMotion) {
                        fadeIn(snap()) togetherWith fadeOut(snap())
                    } else {
                        (fadeIn(BunkMotion.homeFadeInSpec()) +
                            scaleIn(
                                initialScale = 0.985f,
                                animationSpec = BunkMotion.homeFadeInSpec(),
                            )) togetherWith fadeOut(BunkMotion.homeFadeOutSpec())
                    }
                },
                modifier = Modifier.weight(1f),
                label = "dashboardLoadingTransition",
            ) { phase ->
                when (phase) {
                    DashboardRenderPhase.SKELETON -> DashboardSkeletonBody()
                    DashboardRenderPhase.CONTENT -> {
                        val hasPending = uiState.pendingSlots.isNotEmpty()
                        val attendanceIndex = if (hasPending) 1 else 0
                        val scheduleIndex = if (hasPending) 2 else 1
                        val actionsIndex = if (hasPending) 3 else 2

                        PullToRefreshBox(
                            isRefreshing = uiState.isRefreshing,
                            onRefresh = {
                                view.performBunkHaptic(BunkHapticEffect.TICK)
                                onRefresh()
                            },
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(
                                    start = 20.dp,
                                    top = 16.dp,
                                    end = 20.dp,
                                    bottom = 120.dp,
                                ),
                            ) {
                                if (hasPending) {
                                    item(key = "pending_prompts") {
                                        Box(
                                            modifier = Modifier.dashboardFadeEntrance(
                                                entering = animateEntrance,
                                                ready = launchReady,
                                                index = 0,
                                            ),
                                        ) {
                                            PendingPromptsSection(
                                                pending = uiState.pendingSlots,
                                                onRespondSingle = onRespondSlot,
                                                onRespondAll = onRespondMultipleSlots,
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(24.dp))
                                    }
                                }

                                item(key = "main_attendance_card") {
                                    Box(
                                        modifier = Modifier.dashboardFadeEntrance(
                                            entering = animateEntrance,
                                            ready = launchReady,
                                            index = attendanceIndex,
                                        ),
                                    ) {
                                        MainAttendanceCard(
                                            percentage = uiState.percentage,
                                            status = uiState.overallStatus,
                                            total = uiState.totalClasses,
                                            attended = uiState.attendedClasses,
                                            needed = uiState.neededClasses,
                                            canSkip = uiState.canSkipClasses,
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(24.dp))
                                }

                                item(key = "today_schedule") {
                                    Box(
                                        modifier = Modifier.dashboardFadeEntrance(
                                            entering = animateEntrance,
                                            ready = launchReady,
                                            index = scheduleIndex,
                                        ),
                                    ) {
                                        TodayScheduleSection(
                                            todaySlots = uiState.todaySlots,
                                            monthShort = uiState.currentMonthShort,
                                            dayOfMonth = uiState.currentDayOfMonth,
                                            onOpenScheduleTab = onOpenScheduleTab,
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(24.dp))
                                }

                                item(key = "quick_actions") {
                                    Box(
                                        modifier = Modifier.dashboardFadeEntrance(
                                            entering = animateEntrance,
                                            ready = launchReady,
                                            index = actionsIndex,
                                        ),
                                    ) {
                                        QuickActionsSection(
                                            onOpenCalculator = onOpenCalculator,
                                            onOpenHistoryTab = onOpenHistoryTab,
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(16.dp))
                                }

                                item(key = "nav_bar_clearance") {
                                    Spacer(modifier = Modifier.navigationBarsPadding())
                                }
                            }
                        }
                    }

                    DashboardRenderPhase.UNLOADED -> Unit
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 88.dp, start = 20.dp, end = 20.dp),
        )
    }
}

/** Staggers a Home section fading and gently rising into place once [ready] is true. */
@Composable
private fun Modifier.dashboardFadeEntrance(
    entering: Boolean,
    ready: Boolean,
    index: Int,
): Modifier {
    if (!entering) return this
    val progress = remember { Animatable(0f) }
    LaunchedEffect(ready) {
        if (!ready) return@LaunchedEffect
        if (index > 0) delay(index * BunkMotion.HomeCardStaggerMs)
        progress.animateTo(1f, BunkMotion.homeEntranceSpec())
    }
    return graphicsLayer {
        val p = progress.value
        alpha = p
        val scale = 0.96f + 0.04f * p
        scaleX = scale
        scaleY = scale
        translationY = (1f - p) * 18.dp.toPx()
    }
}

@Composable
private fun DashboardSkeletonBody(modifier: Modifier = Modifier) {
    val colors = BunkTheme.colors

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(colors.bgSurface)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SkeletonLoader(width = 160.dp, height = 160.dp, cornerRadius = 80.dp)
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                repeat(3) {
                    SkeletonLoader(
                        modifier = Modifier
                            .weight(1f)
                            .height(60.dp),
                        cornerRadius = 16.dp,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            SkeletonLoader(width = 120.dp, height = 20.dp, cornerRadius = 4.dp)
            SkeletonLoader(width = 60.dp, height = 16.dp, cornerRadius = 4.dp)
        }
        Spacer(modifier = Modifier.height(12.dp))
        SkeletonLoader(
            modifier = Modifier
                .fillMaxWidth()
                .height(90.dp),
            cornerRadius = 16.dp,
        )
        Spacer(modifier = Modifier.height(12.dp))
        SkeletonLoader(
            modifier = Modifier
                .fillMaxWidth()
                .height(90.dp),
            cornerRadius = 16.dp,
        )

        Spacer(modifier = Modifier.height(24.dp))
        SkeletonLoader(width = 100.dp, height = 20.dp, cornerRadius = 4.dp)
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SkeletonLoader(
                modifier = Modifier
                    .weight(1f)
                    .height(100.dp),
                cornerRadius = 16.dp,
            )
            SkeletonLoader(
                modifier = Modifier
                    .weight(1f)
                    .height(100.dp),
                cornerRadius = 16.dp,
            )
        }
    }
}

private fun sampleDashboardUiState(showSkeleton: Boolean = false): DashboardUiState {
    val subject = Subject(
        id = "sub-1",
        userId = "u-1",
        name = "Algorithms",
        totalClasses = 24,
        attendedClasses = 20,
    )
    return DashboardUiState(
        profile = Profile(id = "u-1", displayName = "Alfaaz"),
        isSyncing = showSkeleton,
        showSkeleton = showSkeleton,
        isLoaded = true,
        totalClasses = 24,
        attendedClasses = 20,
        percentage = 83.33,
        overallStatus = AttendanceStatus.SAFE,
        canSkipClasses = 2,
        todaySlots = listOf(
            TodaySlotItem(
                slot = ScheduleSlot(
                    id = "slot-1",
                    userId = "u-1",
                    subjectId = "sub-1",
                    dayOfWeek = 0,
                    time = "10:00",
                    endTime = "11:00",
                    room = "LH-204",
                ),
                subject = subject,
                isOngoing = true,
                hasPassed = false,
            ),
        ),
        currentMonthShort = "DEC",
        currentDayOfMonth = 6,
    )
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun DashboardLoadedLightPreview() {
    BunkGuruTheme(darkTheme = false) {
        DashboardScreenContent(
            uiState = sampleDashboardUiState(),
            snackbarHostState = remember { SnackbarHostState() },
            onRefresh = {},
            onRespondSlot = { _, _, _ -> },
            onRespondMultipleSlots = { _, _, _ -> },
            onOpenProfileTab = {},
            onOpenScheduleTab = {},
            onOpenHistoryTab = {},
            onOpenCalculator = {},
        )
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DashboardLoadedDarkPreview() {
    BunkGuruTheme(darkTheme = true) {
        DashboardScreenContent(
            uiState = sampleDashboardUiState(),
            snackbarHostState = remember { SnackbarHostState() },
            onRefresh = {},
            onRespondSlot = { _, _, _ -> },
            onRespondMultipleSlots = { _, _, _ -> },
            onOpenProfileTab = {},
            onOpenScheduleTab = {},
            onOpenHistoryTab = {},
            onOpenCalculator = {},
        )
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun DashboardSkeletonPreview() {
    BunkGuruTheme(darkTheme = false) {
        DashboardScreenContent(
            uiState = sampleDashboardUiState(showSkeleton = true),
            snackbarHostState = remember { SnackbarHostState() },
            onRefresh = {},
            onRespondSlot = { _, _, _ -> },
            onRespondMultipleSlots = { _, _, _ -> },
            onOpenProfileTab = {},
            onOpenScheduleTab = {},
            onOpenHistoryTab = {},
            onOpenCalculator = {},
        )
    }
}
