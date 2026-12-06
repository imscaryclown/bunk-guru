package com.bunkguru.app.feature.history

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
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
import com.bunkguru.app.core.ui.components.RetroactiveEditSheet
import com.bunkguru.app.core.ui.components.SkeletonLoader
import com.bunkguru.app.core.ui.components.UserAvatar
import com.bunkguru.app.core.ui.components.performBunkHaptic
import com.bunkguru.app.core.ui.components.resolveHistoryStatusStyle
import com.bunkguru.app.core.ui.theme.BunkPalette
import com.bunkguru.app.core.ui.theme.BunkTheme
import com.bunkguru.app.core.ui.theme.InterFontFamily
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HistoryScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HistoryViewModel = hiltViewModel(),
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

    val colors = BunkTheme.colors
    val isDark = colors.isDark
    val todayKey = remember { TimeFormatter.dateKeyFor(LocalDate.now()) }
    val yesterdayKey = remember { TimeFormatter.dateKeyFor(LocalDate.now().minusDays(1)) }
    val dividerColor = if (isDark) {
        Color.White.copy(alpha = 0.05f)
    } else {
        Color(0xFF3F51B5).copy(alpha = 0.05f)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bgApp),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // AppBar matching history_screen.dart with back support + avatar + gradient title
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(start = 4.dp, end = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowBackIosNew,
                            contentDescription = "Back",
                            tint = colors.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    if (!uiState.isLoaded || uiState.showSkeleton) {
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
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Check-in History",
                        style = TextStyle(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 22.sp,
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF4F46E5), Color(0xFFB4136D)),
                            ),
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    HeaderIconButton(
                        icon = Icons.Rounded.Refresh,
                        size = 38.dp,
                        iconSize = 20.dp,
                        onClick = viewModel::refresh,
                        contentDescription = "Refresh History",
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(dividerColor),
                )
            }

            AnimatedScreenLoadContent(
                isLoaded = uiState.isLoaded,
                showSkeleton = uiState.showSkeleton,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                label = "historyLoadTransition",
                skeletonContent = {
                    HistorySkeletonBody(modifier = Modifier.fillMaxSize())
                },
            ) {
                if (uiState.sortedDates.isEmpty()) {
                    HistoryEmptyState(
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 20.dp,
                            top = 16.dp,
                            end = 20.dp,
                            bottom = 48.dp,
                        ),
                    ) {
                        items(uiState.sortedDates, key = { it }) { dateKey ->
                            val itemsForDate = uiState.groupedByDate[dateKey].orEmpty()
                            DateAccordionCard(
                                dateKey = dateKey,
                                todayKey = todayKey,
                                yesterdayKey = yesterdayKey,
                                items = itemsForDate,
                                isExpanded = dateKey in uiState.expandedDates,
                                isDark = isDark,
                                onToggle = { viewModel.toggleDateExpanded(dateKey) },
                                onClickEntry = { editingEntry = it },
                            )
                        }
                        item(key = "history_nav_bottom") {
                            Spacer(modifier = Modifier.navigationBarsPadding())
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(16.dp),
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
private fun HistorySkeletonBody(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(start = 20.dp, top = 16.dp, end = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        repeat(4) {
            SkeletonLoader(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp),
                cornerRadius = 16.dp,
            )
        }
    }
}

@Composable
private fun HistoryEmptyState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(BunkPalette.OutlineLight.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.History,
                contentDescription = null,
                tint = BunkPalette.OutlineLight,
                modifier = Modifier.size(36.dp),
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "No History Yet",
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 18.sp,
            color = BunkTheme.colors.textMain,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Once you start checking in, your logs show up here.",
            fontFamily = InterFontFamily,
            color = BunkPalette.OutlineLight,
            fontSize = 12.sp,
        )
    }
}

@Composable
private fun DateAccordionCard(
    dateKey: String,
    todayKey: String,
    yesterdayKey: String,
    items: List<HistoryEntry>,
    isExpanded: Boolean,
    isDark: Boolean,
    onToggle: () -> Unit,
    onClickEntry: (HistoryEntry) -> Unit,
) {
    val view = LocalView.current
    val rawLabel = when (dateKey) {
        todayKey -> "Today"
        yesterdayKey -> "Yesterday"
        else -> runCatching {
            LocalDate.parse(dateKey).format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.US))
        }.getOrDefault(dateKey)
    }

    val attended = items.count { !it.isMissed && it.response?.attended == true }
    val bunked = items.count {
        !it.isMissed && it.response != null && !it.response.attended && it.response.lectureHappened
    }
    val missed = items.count { it.isMissed }

    val summaryParts = buildList {
        if (attended > 0) add("$attended attended")
        if (bunked > 0) add("$bunked bunked")
        if (missed > 0) add("$missed missed")
    }
    val summaryText = if (summaryParts.isNotEmpty()) summaryParts.joinToString(", ") else "No entries"

    val rotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = tween(200),
        label = "accordionChevron",
    )

    val cardShape = RoundedCornerShape(16.dp)
    val cardBorder = if (isDark) {
        Color.White.copy(alpha = 0.05f)
    } else {
        BunkPalette.OutlineVariantLight.copy(alpha = 0.30f)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .clip(cardShape)
            .background(if (isDark) Color(0xFF242729) else Color.White)
            .border(1.dp, cardBorder, cardShape),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    view.performBunkHaptic(BunkHapticEffect.TICK)
                    onToggle()
                }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = rawLabel.uppercase(Locale.US),
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    letterSpacing = 0.5.sp,
                    color = BunkTheme.colors.textMain,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = summaryText,
                    fontFamily = InterFontFamily,
                    color = BunkPalette.OutlineLight,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Normal,
                )
            }
            Icon(
                imageVector = Icons.Filled.ExpandMore,
                contentDescription = null,
                tint = BunkTheme.colors.outline,
                modifier = Modifier
                    .size(20.dp)
                    .graphicsLayer { rotationZ = rotation },
            )
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically(tween(250)) + fadeIn(tween(200)),
            exit = shrinkVertically(tween(200)) + fadeOut(tween(150)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (isDark) {
                            Color.Black.copy(alpha = 0.10f)
                        } else {
                            BunkPalette.BgSurfaceLowLight.copy(alpha = 0.40f)
                        },
                    )
                    .padding(16.dp)
                    .height(IntrinsicSize.Min),
            ) {
                // Vertical timeline line
                Box(
                    modifier = Modifier
                        .padding(start = 6.dp, top = 4.dp, bottom = 4.dp)
                        .width(1.5.dp)
                        .fillMaxHeight()
                        .background(
                            if (isDark) {
                                Color.White.copy(alpha = 0.10f)
                            } else {
                                Color(0xFF3F51B5).copy(alpha = 0.08f)
                            },
                        ),
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp),
                ) {
                    items.forEach { entry ->
                        TimelineLogCard(
                            entry = entry,
                            isDark = isDark,
                            onClick = { onClickEntry(entry) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TimelineLogCard(
    entry: HistoryEntry,
    isDark: Boolean,
    onClick: () -> Unit,
) {
    val view = LocalView.current
    val style = resolveHistoryStatusStyle(entry)
    val cardShape = RoundedCornerShape(16.dp)
    val cardBorder = if (isDark) {
        Color.White.copy(alpha = 0.03f)
    } else {
        BunkPalette.OutlineVariantLight.copy(alpha = 0.15f)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
    ) {
        // Timeline dot centered horizontally on the vertical line (-17.dp from card left)
        Box(
            modifier = Modifier
                .offset(x = (-18).dp, y = 15.dp)
                .size(10.dp)
                .clip(CircleShape)
                .background(style.timelineDotColor)
                .border(
                    width = 1.5.dp,
                    color = if (isDark) Color(0xFF1D2022) else Color.White,
                    shape = CircleShape,
                ),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(if (isDark) Color(0xFF1D2022) else Color.White)
                .border(1.dp, cardBorder, cardShape)
                .clickable {
                    view.performBunkHaptic(BunkHapticEffect.TAP)
                    onClick()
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = BunkPalette.OutlineLight,
                        modifier = Modifier.size(10.dp),
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    val typeLabel = if (entry.slot.slotType == "practical") "Practical" else "Theory"
                    Text(
                        text = "${TimeFormatter.formatTime(entry.slot.time)} · $typeLabel",
                        fontFamily = InterFontFamily,
                        color = BunkPalette.OutlineLight,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Normal,
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            HistoryStatusPillBadge(style = style)
        }
    }
}
