package com.bunkguru.app.feature.schedule

import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bunkguru.app.core.common.UiEvent
import com.bunkguru.app.core.domain.util.TimeFormatter
import com.bunkguru.app.core.ui.components.AnimatedScreenLoadContent
import com.bunkguru.app.core.ui.components.BatchImportSuccessDialog
import com.bunkguru.app.core.ui.components.BatchShareSheet
import com.bunkguru.app.core.ui.components.BunkHapticEffect
import com.bunkguru.app.core.ui.components.HeaderIconButton
import com.bunkguru.app.core.ui.components.PageHeader
import com.bunkguru.app.core.ui.components.SkeletonLoader
import com.bunkguru.app.core.ui.components.performBunkHaptic
import com.bunkguru.app.core.ui.theme.BunkGuruTheme
import com.bunkguru.app.core.ui.theme.BunkMotion
import com.bunkguru.app.core.ui.theme.BunkPalette
import com.bunkguru.app.core.ui.theme.BunkTheme
import com.bunkguru.app.core.ui.theme.rememberReducedMotion
import com.bunkguru.app.data.model.ScheduleSlot
import com.bunkguru.app.data.model.Subject
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.delay

private val SLOT_ACCENT_COLORS = listOf(
    BunkPalette.PrimaryContainer,
    BunkPalette.SecondaryLight,
    Color(0xFF006A7C),
)

@Composable
fun ScheduleScreen(
    onOpenTimetableImport: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ScheduleViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showAddSheet by remember { mutableStateOf(false) }
    var editingSlot by remember { mutableStateOf<ScheduleSlot?>(null) }
    var showShareSheet by remember { mutableStateOf(false) }
    var nowMinutes by remember {
        val now = LocalTime.now()
        mutableIntStateOf(now.hour * 60 + now.minute)
    }

    val isInspection = LocalInspectionMode.current
    LaunchedEffect(isInspection) {
        if (isInspection) return@LaunchedEffect
        while (true) {
            val now = LocalTime.now()
            nowMinutes = now.hour * 60 + now.minute
            val secondsRemaining = 60L - now.second
            delay(secondsRemaining * 1000L)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            if (event is UiEvent.ShowMessage) {
                snackbarHostState.showSnackbar(
                    message = event.message,
                    duration = SnackbarDuration.Short,
                )
            }
        }
    }

    LaunchedEffect(uiState.successDialogStats) {
        if (uiState.successDialogStats != null) {
            showShareSheet = false
        }
    }

    ScheduleScreenContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        todayIndex = TimeFormatter.dayOfWeekIndex(LocalDate.now()),
        nowMinutes = nowMinutes,
        onOpenTimetableImport = onOpenTimetableImport,
        onOpenShareSheet = {
            viewModel.clearGeneratedCode()
            showShareSheet = true
        },
        onSelectDay = viewModel::selectDay,
        onRefresh = viewModel::refresh,
        onOpenAddSlot = {
            if (uiState.subjects.isEmpty()) {
                viewModel.notifyMissingSubjects()
            } else {
                showAddSheet = true
            }
        },
        onClickSlot = { editingSlot = it },
        modifier = modifier,
    )

    if (showAddSheet) {
        AddSlotSheet(
            subjects = uiState.subjects,
            initialDay = uiState.selectedDay,
            onDismiss = { showAddSheet = false },
            onAdd = viewModel::addSlot,
        )
    }

    editingSlot?.let { slot ->
        EditSlotSheet(
            slot = slot,
            subjects = uiState.subjects,
            onDismiss = { editingSlot = null },
            onSave = { subjectId, dayOfWeek, startTime, endTime, slotType, room ->
                viewModel.updateSlot(
                    slotId = slot.id,
                    subjectId = subjectId,
                    dayOfWeek = dayOfWeek,
                    time = startTime,
                    endTime = endTime,
                    slotType = slotType,
                    room = room,
                )
            },
            onDelete = { viewModel.deleteSlot(slot.id) },
        )
    }

    if (showShareSheet) {
        BatchShareSheet(
            generatedCode = uiState.generatedShareCode,
            isGenerating = uiState.isGeneratingCode,
            isLoadingShareCode = uiState.isLoadingShareCode,
            onLoadCode = viewModel::loadBatchSchedule,
            onGenerateCode = viewModel::generateShareCode,
            onDismiss = { showShareSheet = false },
        )
    }

    uiState.successDialogStats?.let { (subCount, slotCount) ->
        BatchImportSuccessDialog(
            title = "Batch Joined Successfully!",
            subtitle = "Your course tracker and timetable are now synced with this batch.",
            subjectCount = subCount,
            slotCount = slotCount,
            onDone = viewModel::dismissSuccessDialog,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ScheduleScreenContent(
    uiState: ScheduleUiState,
    snackbarHostState: SnackbarHostState,
    todayIndex: Int,
    nowMinutes: Int,
    onOpenTimetableImport: () -> Unit,
    onOpenShareSheet: () -> Unit,
    onSelectDay: (Int) -> Unit,
    onRefresh: () -> Unit,
    onOpenAddSlot: () -> Unit,
    onClickSlot: (ScheduleSlot) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BunkTheme.colors
    val view = LocalView.current
    val reducedMotion = rememberReducedMotion()
    var isAddButtonExpanded by remember(uiState.selectedDay) { mutableStateOf(true) }

    val subjectsById = remember(uiState.subjects) {
        uiState.subjects.associateBy { it.id }
    }
    val slotCountsByDay = remember(uiState.scheduleSlots) {
        uiState.slotCountsByDay
    }
    val totalWeeklySlots = uiState.scheduleSlots.size
    val subtitle = if (totalWeeklySlots > 0) {
        "$totalWeeklySlots weekly slots across ${uiState.subjects.size} subjects"
    } else {
        "Organize your weekly classes & labs"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bgApp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            PageHeader(
                title = "This Week",
                subtitle = subtitle,
                padding = PaddingValues(start = 20.dp, top = 16.dp, end = 20.dp, bottom = 12.dp),
                trailing = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HeaderIconButton(
                            icon = Icons.Outlined.FileDownload,
                            onClick = onOpenTimetableImport,
                            contentDescription = "Import Timetable",
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        HeaderIconButton(
                            icon = Icons.Outlined.PeopleOutline,
                            onClick = onOpenShareSheet,
                            contentDescription = "Share Timetable",
                        )
                    }
                },
            )

            WeekDaySelectorStrip(
                weekDays = uiState.weekDays,
                selectedDay = uiState.selectedDay,
                todayIndex = todayIndex,
                slotCountsByDay = slotCountsByDay,
                onSelectDay = onSelectDay,
            )

            Spacer(modifier = Modifier.height(12.dp))

            AnimatedScreenLoadContent(
                isLoaded = uiState.isLoaded,
                showSkeleton = uiState.showSkeleton,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                label = "scheduleLoadTransition",
                skeletonContent = {
                    ScheduleSkeletonBody(modifier = Modifier.fillMaxSize())
                },
            ) {
                PullToRefreshBox(
                    isRefreshing = uiState.isRefreshing,
                    onRefresh = {
                        view.performBunkHaptic(BunkHapticEffect.TICK)
                        onRefresh()
                    },
                    modifier = Modifier.fillMaxSize(),
                ) {
                    AnimatedContent(
                        targetState = uiState.selectedDay,
                        transitionSpec = {
                            if (reducedMotion || uiState.dayDirection == 0) {
                                fadeIn(snap()) togetherWith fadeOut(snap())
                            } else {
                                val dir = if (uiState.dayDirection > 0) 1 else -1
                                (slideInHorizontally(
                                    tween(220, easing = BunkMotion.GentleEasing),
                                ) { w -> dir * (w / 6) } + fadeIn(tween(180))) togetherWith
                                    (slideOutHorizontally(
                                        tween(180, easing = BunkMotion.GentleEasing),
                                    ) { w -> -dir * (w / 7) } + fadeOut(tween(140)))
                            }
                        },
                        modifier = Modifier.fillMaxSize(),
                        label = "scheduleDayTimeline",
                    ) { dayIndex ->
                        val daySlots = remember(uiState.scheduleSlots, dayIndex) {
                            uiState.scheduleSlots
                                .filter { it.dayOfWeek == dayIndex }
                                .sortedBy { it.time }
                        }
                        val isToday = dayIndex == todayIndex

                        Column(modifier = Modifier.fillMaxSize()) {
                            DayOverviewBanner(
                                selectedDay = dayIndex,
                                todayIndex = todayIndex,
                                daySlots = daySlots,
                                onJumpToToday = { onSelectDay(todayIndex) },
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            if (daySlots.isEmpty()) {
                                LaunchedEffect(dayIndex) {
                                    if (dayIndex == uiState.selectedDay) {
                                        isAddButtonExpanded = true
                                    }
                                }
                                EmptyScheduleState(
                                    selectedDayName = ScheduleUiState.DAY_NAMES.getOrElse(dayIndex) { "Today" },
                                    hasSubjects = uiState.subjects.isNotEmpty(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                )
                            } else {
                                val listState = rememberLazyListState()
                                val atTop by remember {
                                    derivedStateOf {
                                        listState.firstVisibleItemIndex == 0 &&
                                            listState.firstVisibleItemScrollOffset < 24
                                    }
                                }
                                LaunchedEffect(atTop, dayIndex, uiState.selectedDay) {
                                    if (dayIndex == uiState.selectedDay) {
                                        isAddButtonExpanded = atTop
                                    }
                                }
                                LazyColumn(
                                    state = listState,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    contentPadding = PaddingValues(
                                        start = 20.dp,
                                        top = 10.dp,
                                        end = 20.dp,
                                        bottom = 120.dp,
                                    ),
                                ) {
                                    itemsIndexed(daySlots, key = { _, slot -> slot.id }) { index, slot ->
                                        if (index > 0) {
                                            val prevSlot = daySlots[index - 1]
                                            val prevEnd = TimeFormatter.parseMinutesOfDay(
                                                prevSlot.endTime.ifBlank { prevSlot.time },
                                            )
                                            val nextStart = TimeFormatter.parseMinutesOfDay(slot.time)
                                            val gap = if (prevEnd != null && nextStart != null) {
                                                nextStart - prevEnd
                                            } else {
                                                0
                                            }
                                            if (gap >= 15) {
                                                ScheduleBreakChip(gapMinutes = gap)
                                            } else {
                                                Spacer(modifier = Modifier.height(10.dp))
                                            }
                                        }

                                        ScheduleSlotCard(
                                            slot = slot,
                                            subject = subjectsById[slot.subjectId],
                                            accentColor = SLOT_ACCENT_COLORS[index % SLOT_ACCENT_COLORS.size],
                                            isToday = isToday,
                                            nowMinutes = nowMinutes,
                                            onClick = { onClickSlot(slot) },
                                        )
                                    }
                                    item(key = "schedule_nav_clearance") {
                                        Spacer(modifier = Modifier.navigationBarsPadding())
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        ScheduleAddActionButton(
            expanded = isAddButtonExpanded,
            onClick = onOpenAddSlot,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(bottom = 90.dp, end = 20.dp),
        )

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 88.dp, start = 20.dp, end = 20.dp),
        )
    }
}

@Composable
private fun ScheduleSkeletonBody(modifier: Modifier = Modifier) {
    val colors = BunkTheme.colors
    val cardShape = RoundedCornerShape(18.dp)

    Column(
        modifier = modifier.padding(start = 20.dp, top = 4.dp, end = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SkeletonLoader(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),
            cornerRadius = 16.dp,
        )
        repeat(3) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(colors.bgSurface)
                    .padding(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SkeletonLoader(width = 130.dp, height = 16.dp, cornerRadius = 6.dp)
                    SkeletonLoader(width = 56.dp, height = 20.dp, cornerRadius = 8.dp)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SkeletonLoader(width = 42.dp, height = 42.dp, cornerRadius = 12.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        SkeletonLoader(width = 180.dp, height = 16.dp, cornerRadius = 6.dp)
                        Spacer(modifier = Modifier.height(6.dp))
                        SkeletonLoader(width = 120.dp, height = 12.dp, cornerRadius = 4.dp)
                    }
                }
            }
        }
    }
}

private fun sampleScheduleUiState(): ScheduleUiState {
    val subAlgo = Subject(
        id = "s1",
        userId = "u1",
        name = "Design & Analysis of Algorithms",
        professor = "Dr. Sharma",
        totalClasses = 24,
        attendedClasses = 21,
        icon = "account_tree",
    )
    val subDbms = Subject(
        id = "s2",
        userId = "u1",
        name = "Database Management Systems",
        professor = "Prof. Verma",
        totalClasses = 18,
        attendedClasses = 12,
        hasPractical = true,
        practicalTotal = 6,
        practicalAttended = 5,
        icon = "computer",
    )
    val subOs = Subject(
        id = "s3",
        userId = "u1",
        name = "Operating Systems Lab",
        professor = "Dr. Rao",
        isPracticalOnly = true,
        practicalTotal = 10,
        practicalAttended = 9,
        icon = "code",
    )
    val slots = listOf(
        ScheduleSlot(
            id = "sl1",
            userId = "u1",
            subjectId = "s1",
            dayOfWeek = 0,
            time = "09:00",
            endTime = "10:00",
            slotType = "theory",
            room = "LH-204",
        ),
        ScheduleSlot(
            id = "sl2",
            userId = "u1",
            subjectId = "s2",
            dayOfWeek = 0,
            time = "10:00",
            endTime = "11:00",
            slotType = "theory",
            room = "LH-108",
        ),
        ScheduleSlot(
            id = "sl3",
            userId = "u1",
            subjectId = "s3",
            dayOfWeek = 0,
            time = "12:00",
            endTime = "14:00",
            slotType = "practical",
            room = "Sys-Lab 2",
        ),
        ScheduleSlot(
            id = "sl4",
            userId = "u1",
            subjectId = "s1",
            dayOfWeek = 2,
            time = "11:00",
            endTime = "12:00",
            slotType = "theory",
            room = "LH-204",
        ),
    )
    return ScheduleUiState(
        selectedDay = 0,
        weekDays = ScheduleUiState.buildCurrentWeekDays(LocalDate.of(2026, 12, 7)),
        subjects = listOf(subAlgo, subDbms, subOs),
        scheduleSlots = slots,
        isLoaded = true,
    )
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun ScheduleLightPreview() {
    BunkGuruTheme(darkTheme = false) {
        ScheduleScreenContent(
            uiState = sampleScheduleUiState(),
            snackbarHostState = remember { SnackbarHostState() },
            todayIndex = 0,
            nowMinutes = 10 * 60 + 25,
            onOpenTimetableImport = {},
            onOpenShareSheet = {},
            onSelectDay = {},
            onRefresh = {},
            onOpenAddSlot = {},
            onClickSlot = {},
        )
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ScheduleDarkPreview() {
    BunkGuruTheme(darkTheme = true) {
        ScheduleScreenContent(
            uiState = sampleScheduleUiState(),
            snackbarHostState = remember { SnackbarHostState() },
            todayIndex = 0,
            nowMinutes = 10 * 60 + 25,
            onOpenTimetableImport = {},
            onOpenShareSheet = {},
            onSelectDay = {},
            onRefresh = {},
            onOpenAddSlot = {},
            onClickSlot = {},
        )
    }
}
