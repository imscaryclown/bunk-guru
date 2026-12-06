package com.bunkguru.app.feature.history

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bunkguru.app.core.common.UiEvent
import com.bunkguru.app.core.domain.util.HistoryEntry
import com.bunkguru.app.core.domain.util.TimeFormatter
import com.bunkguru.app.core.ui.components.AnimatedScreenLoadContent
import com.bunkguru.app.core.ui.components.BunkHapticEffect
import com.bunkguru.app.core.ui.components.HeaderIconButton
import com.bunkguru.app.core.ui.components.HistoryStatusPillBadge
import com.bunkguru.app.core.ui.components.PageHeader
import com.bunkguru.app.core.ui.components.RetroactiveEditSheet
import com.bunkguru.app.core.ui.components.SheetDragHandle
import com.bunkguru.app.core.ui.components.SkeletonLoader
import com.bunkguru.app.core.ui.components.performBunkHaptic
import com.bunkguru.app.core.ui.components.resolveHistoryStatusStyle
import com.bunkguru.app.core.ui.theme.BunkPalette
import com.bunkguru.app.core.ui.theme.BunkTheme
import com.bunkguru.app.core.ui.theme.InterFontFamily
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
    var detailSheetDate by remember { mutableStateOf<Pair<String, List<HistoryEntry>>?>(null) }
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

    val colors = BunkTheme.colors
    val isDark = colors.isDark
    val monthFormatter = remember { DateTimeFormatter.ofPattern("MMMM yyyy", Locale.US) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bgApp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, top = 16.dp, end = 20.dp, bottom = 120.dp)
                .navigationBarsPadding(),
        ) {
            PageHeader(
                title = "Attendance Calendar",
                subtitle = "Track attendance continuity and history",
                padding = PaddingValues(bottom = 16.dp),
                trailing = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HeaderIconButton(
                            icon = Icons.Outlined.History,
                            onClick = onOpenHistory,
                            contentDescription = "Check-in History",
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        HeaderIconButton(
                            icon = Icons.Rounded.Refresh,
                            onClick = viewModel::refresh,
                            contentDescription = "Refresh Calendar",
                        )
                    }
                },
            )

            // Month Selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HeaderIconButton(
                    icon = Icons.Rounded.ChevronLeft,
                    size = 38.dp,
                    iconSize = 22.dp,
                    onClick = { viewModel.changeMonth(-1) },
                    contentDescription = "Previous Month",
                )
                Text(
                    text = uiState.currentMonth.format(monthFormatter),
                    fontFamily = InterFontFamily,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textMain,
                )
                HeaderIconButton(
                    icon = Icons.Rounded.ChevronRight,
                    size = 38.dp,
                    iconSize = 22.dp,
                    onClick = { viewModel.changeMonth(1) },
                    contentDescription = "Next Month",
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            AnimatedScreenLoadContent(
                isLoaded = uiState.isLoaded,
                showSkeleton = uiState.showSkeleton,
                modifier = Modifier.fillMaxWidth(),
                label = "calendarLoadTransition",
                skeletonContent = {
                    CalendarSkeletonBody(isDark = isDark)
                },
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Calendar Grid
                    CalendarHeatmapGrid(
                        month = uiState.currentMonth,
                        groupedByDate = uiState.groupedByDate,
                        isDark = isDark,
                        onSelectDay = { dateKey, entries ->
                            detailSheetDate = dateKey to entries
                        },
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Legend
                    CalendarLegend(isDark = isDark)

                    Spacer(modifier = Modifier.height(32.dp))

                    // Stats Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CalendarStatBox(
                            title = "Days Active",
                            value = "${uiState.monthStats.daysActive}",
                            isDark = isDark,
                            modifier = Modifier.weight(1f),
                        )
                        CalendarStatBox(
                            title = "Best Streak",
                            value = "${uiState.monthStats.bestStreak}🔥",
                            isDark = isDark,
                            modifier = Modifier.weight(1f),
                        )
                        CalendarStatBox(
                            title = "Monthly",
                            value = "${String.format(Locale.US, "%.1f", uiState.monthStats.monthlyPercent)}%",
                            isDark = isDark,
                            modifier = Modifier.weight(1f),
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

    detailSheetDate?.let { (dateKey, entries) ->
        DayDetailBottomSheet(
            dateKey = dateKey,
            entries = entries,
            onDismiss = { detailSheetDate = null },
            onSelectEntry = { entry ->
                detailSheetDate = null
                editingEntry = entry
            },
        )
    }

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

@Composable
private fun CalendarSkeletonBody(isDark: Boolean) {
    val cardShape = RoundedCornerShape(20.dp)
    val cardBorder = if (isDark) {
        Color.White.copy(alpha = 0.05f)
    } else {
        BunkPalette.OutlineVariantLight.copy(alpha = 0.30f)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(if (isDark) Color(0xFF242729) else Color.White)
                .border(1.dp, cardBorder, cardShape)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            repeat(5) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    repeat(7) {
                        SkeletonLoader(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f),
                            cornerRadius = 8.dp,
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
        ) {
            SkeletonLoader(width = 220.dp, height = 14.dp, cornerRadius = 4.dp)
        }
        Spacer(modifier = Modifier.height(32.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            repeat(3) {
                SkeletonLoader(
                    modifier = Modifier
                        .weight(1f)
                        .height(74.dp),
                    cornerRadius = 16.dp,
                )
            }
        }
    }
}

@Composable
private fun CalendarHeatmapGrid(
    month: YearMonth,
    groupedByDate: Map<String, List<HistoryEntry>>,
    isDark: Boolean,
    onSelectDay: (String, List<HistoryEntry>) -> Unit,
) {
    val firstDay = month.atDay(1)
    val startingOffset = firstDay.dayOfWeek.value - 1 // 0 = Mon .. 6 = Sun
    val totalDays = month.lengthOfMonth()
    val totalCells = startingOffset + totalDays
    val rows = ceil(totalCells / 7.0).toInt()
    val today = LocalDate.now()

    val cardShape = RoundedCornerShape(20.dp)
    val cardBorder = if (isDark) {
        Color.White.copy(alpha = 0.05f)
    } else {
        BunkPalette.OutlineVariantLight.copy(alpha = 0.30f)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(if (isDark) Color(0xFF242729) else Color.White)
            .border(1.dp, cardBorder, cardShape)
            .padding(16.dp),
    ) {
        // Weekday headers
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("M", "T", "W", "T", "F", "S", "S").forEach { label ->
                Text(
                    text = label,
                    fontFamily = InterFontFamily,
                    color = BunkPalette.OutlineLight,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (rowIndex in 0 until rows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    for (col in 0 until 7) {
                        val cellIndex = rowIndex * 7 + col
                        if (cellIndex < startingOffset || cellIndex >= startingOffset + totalDays) {
                            Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                        } else {
                            val dayNum = cellIndex - startingOffset + 1
                            val targetDate = month.atDay(dayNum)
                            val dateKey = TimeFormatter.dateKeyFor(targetDate)
                            val entries = groupedByDate[dateKey].orEmpty()

                            CalendarDayCell(
                                date = targetDate,
                                today = today,
                                entries = entries,
                                isDark = isDark,
                                onClick = {
                                    if (entries.isNotEmpty()) {
                                        onSelectDay(dateKey, entries)
                                    }
                                },
                                modifier = Modifier.weight(1f).aspectRatio(1f),
                            )
                        }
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
    entries: List<HistoryEntry>,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val view = LocalView.current
    val isToday = date == today
    val isFuture = date.isAfter(today)

    var cellColor = if (isDark) Color(0xFF2D3133) else Color(0xFFF3F4F6)
    var textColor = if (isDark) Color.White.copy(alpha = 0.60f) else Color(0xFF6B7280)
    var borderWidth = 0.dp
    var borderColor = Color.Transparent

    if (isToday) {
        borderWidth = 2.dp
        borderColor = if (isDark) BunkPalette.PrimaryDark else BunkPalette.PrimaryLight
        textColor = borderColor
    }

    if (isFuture && entries.isNotEmpty()) {
        cellColor = if (isDark) Color(0xFF1E293B).copy(alpha = 0.60f) else Color(0xFFEEF2FF)
        textColor = if (isDark) Color(0xFF93C5FD) else BunkPalette.PrimaryLight
        borderWidth = if (isToday) 2.dp else 1.dp
        borderColor = when {
            isToday && isDark -> BunkPalette.PrimaryDark
            isToday -> BunkPalette.PrimaryLight
            isDark -> Color(0xFF3B82F6).copy(alpha = 0.40f)
            else -> Color(0xFF818CF8).copy(alpha = 0.50f)
        }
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
                    cellColor = Color(0xFF22C55E)
                    textColor = Color.White
                }
                attended == 0 && missedOrBunked > 0 -> {
                    cellColor = Color(0xFFEF4444)
                    textColor = Color.White
                }
                else -> {
                    cellColor = Color(0xFF86EFAC)
                    textColor = Color(0xFF14532D)
                }
            }
        }
    }

    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(cellColor)
            .then(if (borderWidth > 0.dp) Modifier.border(borderWidth, borderColor, shape) else Modifier)
            .clickable {
                if (entries.isNotEmpty()) {
                    view.performBunkHaptic(BunkHapticEffect.TICK)
                }
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "${date.dayOfMonth}",
            fontFamily = InterFontFamily,
            color = textColor,
            fontSize = 12.sp,
            fontWeight = if (isToday || entries.isNotEmpty()) FontWeight.Medium else FontWeight.Normal,
        )
    }
}

@Composable
private fun CalendarLegend(isDark: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LegendSwatch(
            color = if (isDark) Color(0xFF2D3133) else Color(0xFFF3F4F6),
            label = "No Class",
        )
        Spacer(modifier = Modifier.width(12.dp))
        LegendSwatch(color = Color(0xFFEF4444), label = "Bunked")
        Spacer(modifier = Modifier.width(12.dp))
        LegendSwatch(color = Color(0xFF86EFAC), label = "Partial")
        Spacer(modifier = Modifier.width(12.dp))
        LegendSwatch(color = Color(0xFF22C55E), label = "Attended")
    }
}

@Composable
private fun LegendSwatch(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            fontFamily = InterFontFamily,
            fontSize = 11.sp,
            color = BunkPalette.OutlineLight,
            fontWeight = FontWeight.Normal,
        )
    }
}

@Composable
private fun CalendarStatBox(
    title: String,
    value: String,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(16.dp)
    val borderColor = if (isDark) {
        Color.White.copy(alpha = 0.05f)
    } else {
        BunkPalette.OutlineVariantLight.copy(alpha = 0.30f)
    }

    Column(
        modifier = modifier
            .clip(shape)
            .background(if (isDark) Color(0xFF242729) else Color.White)
            .border(1.dp, borderColor, shape)
            .padding(vertical = 16.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = title,
            fontFamily = InterFontFamily,
            color = BunkPalette.OutlineLight,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            fontFamily = InterFontFamily,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            color = BunkTheme.colors.textMain,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DayDetailBottomSheet(
    dateKey: String,
    entries: List<HistoryEntry>,
    onDismiss: () -> Unit,
    onSelectEntry: (HistoryEntry) -> Unit,
) {
    val isDark = BunkTheme.colors.isDark
    val view = LocalView.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val dateLabel = runCatching {
        LocalDate.parse(dateKey).format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.US))
    }.getOrDefault(dateKey)

    var attended = 0
    var total = 0
    for (entry in entries) {
        if (!entry.isFuture && entry.response != null) {
            if (entry.isMissed) {
                total++
            } else if (entry.response.lectureHappened) {
                total++
                if (entry.response.attended) attended++
            }
        }
    }

    val summaryText = if (total > 0) {
        val pct = (attended.toDouble() / total.toDouble()) * 100.0
        "$attended/$total attended (${String.format(Locale.US, "%.1f", pct)}%)"
    } else {
        "No attendance logged"
    }

    val maxHeight = (LocalConfiguration.current.screenHeightDp * 0.70f).dp

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null,
        containerColor = if (isDark) Color(0xFF1D2022) else Color.White,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = maxHeight)
                .navigationBarsPadding()
                .padding(start = 20.dp, top = 12.dp, end = 20.dp, bottom = 24.dp),
        ) {
            SheetDragHandle(isDark = isDark)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = dateLabel,
                fontFamily = InterFontFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = BunkTheme.colors.textMain,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = summaryText,
                fontFamily = InterFontFamily,
                color = BunkPalette.OutlineLight,
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
            )
            Spacer(modifier = Modifier.height(20.dp))

            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(entries, key = { "${it.dateKey}_${it.slot.id}" }) { entry ->
                    val style = resolveHistoryStatusStyle(entry)
                    val cardShape = RoundedCornerShape(16.dp)
                    val cardBorder = if (isDark) {
                        Color.White.copy(alpha = 0.05f)
                    } else {
                        BunkPalette.OutlineVariantLight.copy(alpha = 0.15f)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(cardShape)
                            .background(if (isDark) Color(0xFF242729) else Color.White)
                            .border(1.dp, cardBorder, cardShape)
                            .clickable(enabled = !entry.isFuture) {
                                view.performBunkHaptic(BunkHapticEffect.TAP)
                                onSelectEntry(entry)
                            }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.subject.name,
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = BunkTheme.colors.textMain,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            val slotTypeLabel = if (entry.slot.slotType == "practical") {
                                "Practical"
                            } else {
                                "Theory"
                            }
                            Text(
                                text = "${TimeFormatter.formatTime(entry.slot.time)} · $slotTypeLabel",
                                fontFamily = InterFontFamily,
                                color = BunkPalette.OutlineLight,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Normal,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        HistoryStatusPillBadge(style = style)
                    }
                }
            }
        }
    }
}
