package com.bunkguru.app.feature.history

import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.EventNote
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bunkguru.app.core.common.UiEvent
import com.bunkguru.app.core.domain.util.CalendarMonthStats
import com.bunkguru.app.core.domain.util.HistoryEntry
import com.bunkguru.app.core.domain.util.TimeFormatter
import com.bunkguru.app.core.ui.components.AnimatedScreenLoadContent
import com.bunkguru.app.core.ui.components.BunkHapticEffect
import com.bunkguru.app.core.ui.components.HeaderIconButton
import com.bunkguru.app.core.ui.components.HistoryStatusPillBadge
import com.bunkguru.app.core.ui.components.PageHeader
import com.bunkguru.app.core.ui.components.RetroactiveEditSheet
import com.bunkguru.app.core.ui.components.SkeletonLoader
import com.bunkguru.app.core.ui.components.performBunkHaptic
import com.bunkguru.app.core.ui.components.resolveHistoryStatusStyle
import com.bunkguru.app.core.ui.components.subjectIconForName
import com.bunkguru.app.core.ui.theme.BunkGuruTheme
import com.bunkguru.app.core.ui.theme.BunkMotion
import com.bunkguru.app.core.ui.theme.BunkPalette
import com.bunkguru.app.core.ui.theme.BunkTheme
import com.bunkguru.app.core.ui.theme.InterFontFamily
import com.bunkguru.app.core.ui.theme.OutfitFontFamily
import com.bunkguru.app.core.ui.theme.rememberReducedMotion
import com.bunkguru.app.data.model.AttendanceResponse
import com.bunkguru.app.data.model.ScheduleSlot
import com.bunkguru.app.data.model.Subject
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.ceil

@Composable
fun CalendarHeatmapScreen(
    onOpenHistory: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CalendarHeatmapViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var editingEntry by remember { mutableStateOf<HistoryEntry?>(null) }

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

    CalendarHeatmapContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onOpenHistory = onOpenHistory,
        onRefresh = viewModel::refresh,
        onChangeMonth = viewModel::changeMonth,
        onSelectDay = viewModel::selectDay,
        onJumpToToday = viewModel::jumpToToday,
        onEditEntry = { editingEntry = it },
        modifier = modifier,
    )

    editingEntry?.let { entry ->
        RetroactiveEditSheet(
            entry = entry,
            onDismiss = { editingEntry = null },
            onSelectStatus = { lectureHappened, attended ->
                viewModel.submitRetroactiveEdit(entry, lectureHappened, attended)
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CalendarHeatmapContent(
    uiState: CalendarHeatmapUiState,
    snackbarHostState: SnackbarHostState,
    onOpenHistory: () -> Unit,
    onRefresh: () -> Unit,
    onChangeMonth: (Long) -> Unit,
    onSelectDay: (LocalDate) -> Unit,
    onJumpToToday: () -> Unit,
    onEditEntry: (HistoryEntry) -> Unit,
    modifier: Modifier = Modifier,
    today: LocalDate = LocalDate.now(),
) {
    val colors = BunkTheme.colors
    val isDark = colors.isDark
    val view = LocalView.current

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
                title = "Calendar",
                subtitle = "Monthly continuity & check-in logs",
                padding = PaddingValues(start = 20.dp, top = 16.dp, end = 20.dp, bottom = 12.dp),
                trailing = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HeaderIconButton(
                            icon = Icons.Outlined.History,
                            onClick = onOpenHistory,
                            contentDescription = "Check-in History",
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        RefreshHeaderButton(
                            isRefreshing = uiState.isRefreshing,
                            onClick = onRefresh,
                        )
                    }
                },
            )

            AnimatedScreenLoadContent(
                isLoaded = uiState.isLoaded,
                showSkeleton = uiState.showSkeleton,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                label = "calendarLoadTransition",
                skeletonContent = {
                    CalendarSkeletonBody(
                        isDark = isDark,
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(start = 20.dp, top = 4.dp, end = 20.dp, bottom = 120.dp)
                            .navigationBarsPadding(),
                    )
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
                    val selectedKey = remember(uiState.selectedDate) {
                        TimeFormatter.dateKeyFor(uiState.selectedDate)
                    }
                    val selectedEntries = remember(uiState.groupedByDate, selectedKey) {
                        uiState.groupedByDate[selectedKey]
                            .orEmpty()
                            .sortedBy { it.slot.time }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(start = 20.dp, top = 4.dp, end = 20.dp, bottom = 120.dp)
                            .navigationBarsPadding(),
                    ) {
                        CalendarMainCard(
                            currentMonth = uiState.currentMonth,
                            selectedDate = uiState.selectedDate,
                            today = today,
                            monthDirection = uiState.monthDirection,
                            groupedByDate = uiState.groupedByDate,
                            onChangeMonth = onChangeMonth,
                            onSelectDay = onSelectDay,
                            onJumpToToday = onJumpToToday,
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        SelectedDayAgendaSection(
                            selectedDate = uiState.selectedDate,
                            today = today,
                            entries = selectedEntries,
                            onOpenHistory = onOpenHistory,
                            onEditEntry = onEditEntry,
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        MonthlyTelemetryBento(
                            stats = uiState.monthStats,
                            attendedCount = uiState.monthAttendedCount,
                            totalCount = uiState.monthTotalCount,
                            bunkedCount = uiState.monthBunkedCount,
                        )
                    }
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

@Composable
private fun RefreshHeaderButton(
    isRefreshing: Boolean,
    onClick: () -> Unit,
) {
    val colors = BunkTheme.colors
    val view = LocalView.current
    val reducedMotion = rememberReducedMotion()
    val shape = RoundedCornerShape(14.dp)

    val spinAngle = if (isRefreshing && !reducedMotion) {
        val infiniteTransition = rememberInfiniteTransition(label = "calendarRefreshSpin")
        val angle by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 850, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "refreshRotation",
        )
        angle
    } else {
        0f
    }

    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(shape)
            .background(colors.headerBtnBg)
            .border(width = 1.dp, color = colors.headerBtnBorder, shape = shape)
            .clickable(enabled = !isRefreshing) {
                view.performBunkHaptic(BunkHapticEffect.TAP)
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.Refresh,
            contentDescription = "Refresh Calendar",
            tint = colors.headerBtnIcon,
            modifier = Modifier
                .size(22.dp)
                .graphicsLayer { rotationZ = spinAngle },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CalendarMainCard(
    currentMonth: YearMonth,
    selectedDate: LocalDate,
    today: LocalDate,
    monthDirection: Int,
    groupedByDate: Map<String, List<HistoryEntry>>,
    onChangeMonth: (Long) -> Unit,
    onSelectDay: (LocalDate) -> Unit,
    onJumpToToday: () -> Unit,
) {
    val colors = BunkTheme.colors
    val isDark = colors.isDark
    val reducedMotion = rememberReducedMotion()
    val view = LocalView.current

    val monthNameFormatter = remember { DateTimeFormatter.ofPattern("MMMM", Locale.US) }
    val yearFormatter = remember { DateTimeFormatter.ofPattern("yyyy", Locale.US) }
    val cardShape = RoundedCornerShape(24.dp)
    val cardBorder = if (isDark) {
        Color.White.copy(alpha = 0.06f)
    } else {
        BunkPalette.OutlineVariantLight.copy(alpha = 0.32f)
    }
    val showTodayChip = currentMonth != YearMonth.from(today) || selectedDate != today

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (isDark) 8.dp else 6.dp,
                shape = cardShape,
                ambientColor = BunkPalette.PrimaryLight.copy(alpha = if (isDark) 0.10f else 0.05f),
                spotColor = BunkPalette.PrimaryLight.copy(alpha = if (isDark) 0.10f else 0.05f),
            )
            .clip(cardShape)
            .background(colors.bgSurface)
            .border(1.dp, cardBorder, cardShape)
            .padding(18.dp),
    ) {
        // Integrated Month Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = currentMonth.format(monthNameFormatter),
                    fontFamily = OutfitFontFamily,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = (-0.3).sp,
                    color = colors.textMain,
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = currentMonth.format(yearFormatter),
                    fontFamily = OutfitFontFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Normal,
                    color = colors.outline,
                )
                AnimatedVisibility(
                    visible = showTodayChip,
                    enter = if (reducedMotion) fadeIn(snap()) else fadeIn(tween(180)),
                    exit = if (reducedMotion) fadeOut(snap()) else fadeOut(tween(140)),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(colors.primary.copy(alpha = if (isDark) 0.16f else 0.10f))
                                .clickable {
                                    view.performBunkHaptic(BunkHapticEffect.TICK)
                                    onJumpToToday()
                                }
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = "Today",
                                fontFamily = InterFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.primary,
                            )
                        }
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MonthStepperButton(
                    icon = Icons.Rounded.ChevronLeft,
                    contentDescription = "Previous Month",
                    onClick = { onChangeMonth(-1) },
                )
                MonthStepperButton(
                    icon = Icons.Rounded.ChevronRight,
                    contentDescription = "Next Month",
                    onClick = { onChangeMonth(1) },
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Weekday Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN").forEachIndexed { idx, label ->
                Text(
                    text = label,
                    fontFamily = InterFontFamily,
                    color = if (idx >= 5) colors.outline.copy(alpha = 0.72f) else colors.outline,
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.sp,
                    letterSpacing = 0.4.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Animated Month Grid
        AnimatedContent(
            targetState = currentMonth,
            transitionSpec = {
                if (reducedMotion || monthDirection == 0) {
                    fadeIn(snap()) togetherWith fadeOut(snap())
                } else {
                    val enterDir = if (monthDirection > 0) 1 else -1
                    (slideInHorizontally(tween(240, easing = BunkMotion.GentleEasing)) { w ->
                        enterDir * (w / 5)
                    } + fadeIn(tween(200))) togetherWith (slideOutHorizontally(
                        tween(200, easing = BunkMotion.GentleEasing),
                    ) { w ->
                        -enterDir * (w / 6)
                    } + fadeOut(tween(150)))
                }
            },
            label = "calendarMonthGrid",
        ) { month ->
            MonthCellsGrid(
                month = month,
                selectedDate = selectedDate,
                today = today,
                groupedByDate = groupedByDate,
                onSelectDay = onSelectDay,
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(colors.borderSubtle),
        )
        Spacer(modifier = Modifier.height(12.dp))

        // Clean Legend
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            LegendChip(
                color = if (isDark) Color(0xFF166534) else Color(0xFF16A34A),
                borderColor = if (isDark) Color(0xFF22C55E).copy(alpha = 0.45f) else Color.Transparent,
                label = "Attended",
            )
            LegendChip(
                color = if (isDark) Color(0xFF78350F).copy(alpha = 0.55f) else Color(0xFFFEF3C7),
                borderColor = Color(0xFFF59E0B).copy(alpha = 0.50f),
                label = "Partial",
            )
            LegendChip(
                color = if (isDark) Color(0xFF7F1D1D).copy(alpha = 0.68f) else Color(0xFFEF4444),
                borderColor = if (isDark) Color(0xFFEF4444).copy(alpha = 0.50f) else Color.Transparent,
                label = "Bunked",
            )
            LegendChip(
                color = if (isDark) {
                    BunkPalette.PrimaryContainer.copy(alpha = 0.24f)
                } else {
                    BunkPalette.PrimaryFixed.copy(alpha = 0.55f)
                },
                borderColor = colors.primary.copy(alpha = 0.30f),
                label = "Upcoming",
            )
            LegendChip(
                color = colors.bgSurfaceLow,
                borderColor = colors.outlineVariant.copy(alpha = 0.35f),
                label = "Free",
            )
        }
    }
}

@Composable
private fun MonthStepperButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
) {
    val colors = BunkTheme.colors
    val view = LocalView.current
    val shape = RoundedCornerShape(11.dp)
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(shape)
            .background(colors.bgSurfaceLow)
            .border(1.dp, colors.borderSubtle, shape)
            .clickable {
                view.performBunkHaptic(BunkHapticEffect.TICK)
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = colors.textMain,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun MonthCellsGrid(
    month: YearMonth,
    selectedDate: LocalDate,
    today: LocalDate,
    groupedByDate: Map<String, List<HistoryEntry>>,
    onSelectDay: (LocalDate) -> Unit,
) {
    val firstDay = month.atDay(1)
    val startingOffset = firstDay.dayOfWeek.value - 1
    val totalDays = month.lengthOfMonth()
    val totalCells = startingOffset + totalDays
    val rows = ceil(totalCells / 7.0).toInt()

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        for (rowIndex in 0 until rows) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                for (col in 0 until 7) {
                    val cellIndex = rowIndex * 7 + col
                    if (cellIndex < startingOffset || cellIndex >= startingOffset + totalDays) {
                        Spacer(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f),
                        )
                    } else {
                        val dayNum = cellIndex - startingOffset + 1
                        val targetDate = month.atDay(dayNum)
                        val dateKey = TimeFormatter.dateKeyFor(targetDate)
                        val entries = groupedByDate[dateKey].orEmpty()

                        CalendarDayCell(
                            date = targetDate,
                            today = today,
                            isSelected = targetDate == selectedDate,
                            entries = entries,
                            onClick = { onSelectDay(targetDate) },
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    date: LocalDate,
    today: LocalDate,
    isSelected: Boolean,
    entries: List<HistoryEntry>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BunkTheme.colors
    val isDark = colors.isDark
    val view = LocalView.current
    val isToday = date == today
    val isFuture = date.isAfter(today)

    var cellColor = colors.bgSurfaceLow
    var textColor = colors.outline
    var innerBorderColor = Color.Transparent
    var hasSolidFill = false

    if (isFuture && entries.isNotEmpty()) {
        cellColor = if (isDark) {
            BunkPalette.PrimaryContainer.copy(alpha = 0.24f)
        } else {
            BunkPalette.PrimaryFixed.copy(alpha = 0.55f)
        }
        textColor = if (isDark) BunkPalette.PrimaryDark else BunkPalette.PrimaryLight
        innerBorderColor = colors.primary.copy(alpha = 0.28f)
    } else if (entries.isNotEmpty()) {
        var hasClass = false
        var attended = 0
        var missedOrBunked = 0

        for (entry in entries) {
            val resp = entry.response
            if (resp != null && !entry.isMissed) {
                if (resp.lectureHappened) {
                    hasClass = true
                    if (resp.attended) attended++ else missedOrBunked++
                }
            } else if (entry.isMissed) {
                hasClass = true
                missedOrBunked++
            }
        }

        if (hasClass) {
            when {
                missedOrBunked == 0 && attended > 0 -> {
                    cellColor = if (isDark) Color(0xFF166534) else Color(0xFF16A34A)
                    textColor = Color.White
                    innerBorderColor = if (isDark) Color(0xFF22C55E).copy(alpha = 0.45f) else Color.Transparent
                    hasSolidFill = true
                }
                attended == 0 && missedOrBunked > 0 -> {
                    cellColor = if (isDark) Color(0xFF7F1D1D).copy(alpha = 0.72f) else Color(0xFFEF4444)
                    textColor = if (isDark) Color(0xFFFCA5A5) else Color.White
                    innerBorderColor = if (isDark) Color(0xFFEF4444).copy(alpha = 0.50f) else Color.Transparent
                    hasSolidFill = !isDark
                }
                else -> {
                    cellColor = if (isDark) Color(0xFF78350F).copy(alpha = 0.55f) else Color(0xFFFEF3C7)
                    textColor = if (isDark) Color(0xFFFCD34D) else Color(0xFFB45309)
                    innerBorderColor = Color(0xFFF59E0B).copy(alpha = 0.50f)
                }
            }
        } else {
            // Cancelled or unlogged past slots without missed backfill
            cellColor = colors.bgSurfaceContainer
            textColor = colors.textMuted
        }
    }

    if (isToday && !hasSolidFill && entries.isEmpty()) {
        textColor = colors.primary
        cellColor = colors.primary.copy(alpha = if (isDark) 0.14f else 0.08f)
    }

    val outerShape = RoundedCornerShape(12.dp)
    val innerShape = RoundedCornerShape(if (isSelected) 9.dp else 11.dp)

    Box(
        modifier = modifier
            .clip(outerShape)
            .then(
                if (isSelected) {
                    Modifier
                        .border(2.dp, colors.primary, outerShape)
                        .padding(3.dp)
                } else {
                    Modifier
                },
            )
            .clip(innerShape)
            .background(cellColor)
            .then(
                if (innerBorderColor != Color.Transparent) {
                    Modifier.border(1.dp, innerBorderColor, innerShape)
                } else {
                    Modifier
                },
            )
            .clickable {
                view.performBunkHaptic(BunkHapticEffect.TICK)
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "${date.dayOfMonth}",
                fontFamily = InterFontFamily,
                color = textColor,
                fontSize = 12.5.sp,
                maxLines = 1,
                softWrap = false,
                fontWeight = when {
                    isToday || isSelected -> FontWeight.SemiBold
                    entries.isNotEmpty() -> FontWeight.Medium
                    else -> FontWeight.Normal
                },
            )
            if (isToday) {
                Spacer(modifier = Modifier.height(1.5.dp))
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(
                            if (hasSolidFill) Color.White.copy(alpha = 0.90f) else colors.primary,
                        ),
                )
            }
        }
    }
}

@Composable
private fun LegendChip(
    color: Color,
    borderColor: Color,
    label: String,
) {
    val colors = BunkTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
                .then(
                    if (borderColor != Color.Transparent) {
                        Modifier.border(1.dp, borderColor, RoundedCornerShape(3.dp))
                    } else {
                        Modifier
                    },
                ),
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            fontFamily = InterFontFamily,
            fontSize = 11.sp,
            color = colors.textMuted,
            fontWeight = FontWeight.Normal,
        )
    }
}

@Composable
private fun MonthlyTelemetryBento(
    stats: CalendarMonthStats,
    attendedCount: Int,
    totalCount: Int,
    bunkedCount: Int,
) {
    val colors = BunkTheme.colors
    val isDark = colors.isDark
    val cardShape = RoundedCornerShape(20.dp)
    val cardBorder = if (isDark) {
        Color.White.copy(alpha = 0.06f)
    } else {
        BunkPalette.OutlineVariantLight.copy(alpha = 0.30f)
    }

    val hasLogs = totalCount > 0
    val isSafe = !hasLogs || stats.monthlyPercent >= 75.0
    val statusColor = when {
        !hasLogs -> colors.outline
        isSafe -> colors.greenText
        else -> colors.redText
    }
    val statusLabel = when {
        !hasLogs -> "NO LOGS"
        isSafe -> "ON TRACK"
        else -> "BELOW 75%"
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Featured Monthly Rate Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(colors.bgSurface)
                .border(1.dp, cardBorder, cardShape)
                .padding(18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "MONTHLY ATTENDANCE",
                    fontFamily = InterFontFamily,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.8.sp,
                    color = colors.outline,
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(statusColor.copy(alpha = 0.12f))
                        .padding(horizontal = 9.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = statusLabel,
                        fontFamily = InterFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.4.sp,
                        color = statusColor,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    text = if (hasLogs) {
                        "${String.format(Locale.US, "%.1f", stats.monthlyPercent)}%"
                    } else {
                        "—"
                    },
                    fontFamily = OutfitFontFamily,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (hasLogs) statusColor else colors.textMain,
                )
                Text(
                    text = if (hasLogs) {
                        "$attendedCount/$totalCount attended · $bunkedCount missed"
                    } else {
                        "No classes logged this month"
                    },
                    fontFamily = InterFontFamily,
                    fontSize = 12.sp,
                    color = colors.textMuted,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Track with 75% threshold tick
            val fraction = if (hasLogs) (stats.monthlyPercent / 100.0).toFloat().coerceIn(0f, 1f) else 0f
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(colors.bgSurfaceContainer),
            ) {
                if (fraction > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(4.dp))
                            .background(statusColor),
                    )
                }
                // 75% marker line
                Row(modifier = Modifier.fillMaxSize()) {
                    Spacer(modifier = Modifier.weight(0.75f))
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .fillMaxHeight()
                            .background(colors.bgSurface.copy(alpha = 0.9f)),
                    )
                    Spacer(modifier = Modifier.weight(0.25f))
                }
            }
        }

        // Two-column Bento Stats
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TelemetryMiniCard(
                icon = Icons.Rounded.EventAvailable,
                iconTint = colors.primary,
                title = "Days Active",
                value = "${stats.daysActive}",
                caption = if (stats.daysActive == 1) "day logged" else "days logged",
                modifier = Modifier.weight(1f),
            )
            TelemetryMiniCard(
                icon = Icons.Rounded.LocalFireDepartment,
                iconTint = Color(0xFFF59E0B),
                title = "Best Streak",
                value = "${stats.bestStreak}d",
                caption = "clean attendance run",
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun TelemetryMiniCard(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    value: String,
    caption: String,
    modifier: Modifier = Modifier,
) {
    val colors = BunkTheme.colors
    val isDark = colors.isDark
    val shape = RoundedCornerShape(18.dp)
    val borderColor = if (isDark) {
        Color.White.copy(alpha = 0.06f)
    } else {
        BunkPalette.OutlineVariantLight.copy(alpha = 0.30f)
    }

    Column(
        modifier = modifier
            .clip(shape)
            .background(colors.bgSurface)
            .border(1.dp, borderColor, shape)
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(iconTint.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(17.dp),
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                fontFamily = InterFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = colors.textMuted,
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = value,
            fontFamily = OutfitFontFamily,
            fontSize = 24.sp,
            fontWeight = FontWeight.Medium,
            color = colors.textMain,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = caption,
            fontFamily = InterFontFamily,
            fontSize = 11.sp,
            color = colors.outline,
        )
    }
}

@Composable
private fun SelectedDayAgendaSection(
    selectedDate: LocalDate,
    today: LocalDate,
    entries: List<HistoryEntry>,
    onOpenHistory: () -> Unit,
    onEditEntry: (HistoryEntry) -> Unit,
) {
    val colors = BunkTheme.colors
    val isDark = colors.isDark
    val view = LocalView.current

    val dateFormatter = remember { DateTimeFormatter.ofPattern("EEE, d MMM", Locale.US) }
    val heading = when (selectedDate) {
        today -> "Today · ${selectedDate.format(dateFormatter)}"
        today.minusDays(1) -> "Yesterday · ${selectedDate.format(dateFormatter)}"
        today.plusDays(1) -> "Tomorrow · ${selectedDate.format(dateFormatter)}"
        else -> selectedDate.format(DateTimeFormatter.ofPattern("EEEE, d MMM", Locale.US))
    }

    var attended = 0
    var heldTotal = 0
    var upcomingCount = 0
    for (entry in entries) {
        if (entry.isFuture) {
            upcomingCount++
        } else if (entry.response != null) {
            if (entry.isMissed) {
                heldTotal++
            } else if (entry.response.lectureHappened) {
                heldTotal++
                if (entry.response.attended) attended++
            }
        }
    }

    val summaryPill = when {
        entries.isEmpty() -> "Free day"
        heldTotal > 0 -> "$attended/$heldTotal attended"
        upcomingCount > 0 -> "$upcomingCount upcoming"
        else -> "${entries.size} logged"
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = heading,
                    fontFamily = InterFontFamily,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textMain,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (entries.any { !it.isFuture }) {
                        "Tap any past class to update its status"
                    } else {
                        summaryPill
                    },
                    fontFamily = InterFontFamily,
                    fontSize = 12.sp,
                    color = colors.textMuted,
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.bgSurfaceContainer)
                    .clickable {
                        view.performBunkHaptic(BunkHapticEffect.TAP)
                        onOpenHistory()
                    }
                    .padding(horizontal = 11.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = summaryPill,
                    fontFamily = InterFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textMain,
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (entries.isEmpty()) {
            val emptyShape = RoundedCornerShape(18.dp)
            val emptyBorder = if (isDark) {
                Color.White.copy(alpha = 0.05f)
            } else {
                BunkPalette.OutlineVariantLight.copy(alpha = 0.28f)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(emptyShape)
                    .background(colors.bgSurface)
                    .border(1.dp, emptyBorder, emptyShape)
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.bgSurfaceLow),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.EventNote,
                        contentDescription = null,
                        tint = colors.outline,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "No Classes Scheduled",
                        fontFamily = InterFontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.textMain,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Select another date on the calendar to inspect logs.",
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        color = colors.textMuted,
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                entries.forEach { entry ->
                    AgendaEntryCard(
                        entry = entry,
                        onClick = { onEditEntry(entry) },
                    )
                }
            }
        }
    }
}

@Composable
private fun AgendaEntryCard(
    entry: HistoryEntry,
    onClick: () -> Unit,
) {
    val colors = BunkTheme.colors
    val isDark = colors.isDark
    val view = LocalView.current
    val style = resolveHistoryStatusStyle(entry)
    val cardShape = RoundedCornerShape(16.dp)
    val cardBorder = if (isDark) {
        Color.White.copy(alpha = 0.06f)
    } else {
        BunkPalette.OutlineVariantLight.copy(alpha = 0.30f)
    }
    val typeLabel = if (entry.slot.slotType == "practical") "Practical" else "Theory"
    val timeText = buildString {
        append(TimeFormatter.formatTime(entry.slot.time))
        append(" · ")
        append(typeLabel)
        if (entry.slot.room.isNotBlank()) {
            append(" · ")
            append(entry.slot.room)
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(colors.bgSurface)
            .border(1.dp, cardBorder, cardShape)
            .clickable(enabled = !entry.isFuture) {
                view.performBunkHaptic(BunkHapticEffect.TAP)
                onClick()
            }
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .fillMaxHeight()
                .background(style.timelineDotColor),
        )
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(style.color.copy(alpha = 0.10f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = subjectIconForName(entry.subject.icon),
                    contentDescription = null,
                    tint = style.color,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.subject.name,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = colors.textMain,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = timeText,
                    fontFamily = InterFontFamily,
                    color = colors.textMuted,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            HistoryStatusPillBadge(style = style)
            if (!entry.isFuture) {
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = "Edit check-in",
                    tint = colors.outline.copy(alpha = 0.70f),
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

@Composable
private fun CalendarSkeletonBody(
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = BunkTheme.colors
    val cardShape = RoundedCornerShape(24.dp)
    val cardBorder = if (isDark) {
        Color.White.copy(alpha = 0.05f)
    } else {
        BunkPalette.OutlineVariantLight.copy(alpha = 0.30f)
    }

    Column(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(colors.bgSurface)
                .border(1.dp, cardBorder, cardShape)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SkeletonLoader(width = 140.dp, height = 24.dp, cornerRadius = 8.dp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SkeletonLoader(width = 34.dp, height = 34.dp, cornerRadius = 11.dp)
                    SkeletonLoader(width = 34.dp, height = 34.dp, cornerRadius = 11.dp)
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            repeat(5) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    repeat(7) {
                        SkeletonLoader(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f),
                            cornerRadius = 11.dp,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            SkeletonLoader(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp),
                cornerRadius = 6.dp,
            )
        }
        Spacer(modifier = Modifier.height(18.dp))
        SkeletonLoader(width = 148.dp, height = 18.dp, cornerRadius = 6.dp)
        Spacer(modifier = Modifier.height(10.dp))
        SkeletonLoader(
            modifier = Modifier
                .fillMaxWidth()
                .height(74.dp),
            cornerRadius = 16.dp,
        )
        Spacer(modifier = Modifier.height(20.dp))
        SkeletonLoader(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp),
            cornerRadius = 20.dp,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SkeletonLoader(
                modifier = Modifier
                    .weight(1f)
                    .height(92.dp),
                cornerRadius = 18.dp,
            )
            SkeletonLoader(
                modifier = Modifier
                    .weight(1f)
                    .height(92.dp),
                cornerRadius = 18.dp,
            )
        }
    }
}

private fun sampleCalendarUiState(showSkeleton: Boolean = false): CalendarHeatmapUiState {
    val sampleToday = LocalDate.of(2026, 12, 7)
    val sampleMonth = YearMonth.of(2026, 12)
    val subAlgo = Subject(id = "s1", userId = "u1", name = "Design & Analysis of Algorithms", icon = "account_tree")
    val subDbms = Subject(id = "s2", userId = "u1", name = "Database Management Systems", icon = "computer")
    val slot1 = ScheduleSlot(id = "sl1", userId = "u1", subjectId = "s1", dayOfWeek = 0, time = "09:00", room = "LH-102")
    val slot2 = ScheduleSlot(id = "sl2", userId = "u1", subjectId = "s2", dayOfWeek = 0, time = "11:00", slotType = "practical", room = "Lab-4")
    val grouped = mapOf(
        "2026-12-01" to listOf(
            HistoryEntry("2026-12-01", slot1, subAlgo, AttendanceResponse("r1", "u1", "sl1", "2026-12-01", true, true)),
        ),
        "2026-12-02" to listOf(
            HistoryEntry("2026-12-02", slot1, subAlgo, AttendanceResponse("r2", "u1", "sl1", "2026-12-02", true, true)),
            HistoryEntry("2026-12-02", slot2, subDbms, AttendanceResponse("r3", "u1", "sl2", "2026-12-02", true, false)),
        ),
        "2026-12-03" to listOf(
            HistoryEntry("2026-12-03", slot1, subAlgo, AttendanceResponse("r4", "u1", "sl1", "2026-12-03", true, false)),
        ),
        "2026-12-07" to listOf(
            HistoryEntry("2026-12-07", slot1, subAlgo, AttendanceResponse("r5", "u1", "sl1", "2026-12-07", true, true)),
            HistoryEntry("2026-12-07", slot2, subDbms, AttendanceResponse("r6", "u1", "sl2", "2026-12-07", true, false)),
        ),
        "2026-12-10" to listOf(
            HistoryEntry("2026-12-10", slot1, subAlgo, null, isFuture = true),
        ),
    )
    return CalendarHeatmapUiState(
        currentMonth = sampleMonth,
        selectedDate = sampleToday,
        groupedByDate = grouped,
        monthStats = CalendarMonthStats(daysActive = 4, bestStreak = 2, monthlyPercent = 78.6),
        monthAttendedCount = 11,
        monthTotalCount = 14,
        monthBunkedCount = 3,
        isLoaded = true,
        showSkeleton = showSkeleton,
    )
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun CalendarLightPreview() {
    BunkGuruTheme(darkTheme = false) {
        CalendarHeatmapContent(
            uiState = sampleCalendarUiState(),
            snackbarHostState = remember { SnackbarHostState() },
            onOpenHistory = {},
            onRefresh = {},
            onChangeMonth = {},
            onSelectDay = {},
            onJumpToToday = {},
            onEditEntry = {},
            today = LocalDate.of(2026, 12, 7),
        )
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CalendarDarkPreview() {
    BunkGuruTheme(darkTheme = true) {
        CalendarHeatmapContent(
            uiState = sampleCalendarUiState(),
            snackbarHostState = remember { SnackbarHostState() },
            onOpenHistory = {},
            onRefresh = {},
            onChangeMonth = {},
            onSelectDay = {},
            onJumpToToday = {},
            onEditEntry = {},
            today = LocalDate.of(2026, 12, 7),
        )
    }
}
