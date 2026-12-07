package com.bunkguru.app.feature.schedule

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bunkguru.app.core.domain.math.AttendanceMath
import com.bunkguru.app.core.domain.model.AttendanceStatus
import com.bunkguru.app.core.domain.util.TimeFormatter
import com.bunkguru.app.core.ui.components.BunkHapticEffect
import com.bunkguru.app.core.ui.components.CustomButton
import com.bunkguru.app.core.ui.components.CustomTextField
import com.bunkguru.app.core.ui.components.SheetDragHandle
import com.bunkguru.app.core.ui.components.performBunkHaptic
import com.bunkguru.app.core.ui.components.subjectIconForName
import com.bunkguru.app.core.ui.theme.BunkPalette
import com.bunkguru.app.core.ui.theme.BunkTheme
import com.bunkguru.app.core.ui.theme.InterFontFamily
import com.bunkguru.app.core.ui.theme.OutfitFontFamily
import com.bunkguru.app.core.ui.theme.rememberReducedMotion
import com.bunkguru.app.data.model.ScheduleSlot
import com.bunkguru.app.data.model.Subject
import java.util.Locale
import kotlin.math.min

@Composable
internal fun WeekDaySelectorStrip(
    weekDays: List<WeekDayPill>,
    selectedDay: Int,
    todayIndex: Int,
    slotCountsByDay: Map<Int, Int>,
    onSelectDay: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BunkTheme.colors
    val isDark = colors.isDark
    val view = LocalView.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        weekDays.forEach { pill ->
            val isActive = pill.dayIndex == selectedDay
            val isToday = pill.dayIndex == todayIndex
            val slotCount = slotCountsByDay[pill.dayIndex] ?: 0
            val pillShape = RoundedCornerShape(16.dp)

            val bgColor = when {
                isActive -> BunkPalette.PrimaryContainer
                isToday -> colors.primary.copy(alpha = if (isDark) 0.14f else 0.08f)
                else -> colors.bgSurface
            }
            val borderColor = when {
                isActive -> Color.Transparent
                isToday -> colors.primary.copy(alpha = 0.45f)
                isDark -> Color.White.copy(alpha = 0.06f)
                else -> BunkPalette.OutlineVariantLight.copy(alpha = 0.30f)
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(74.dp)
                    .then(
                        if (isActive) {
                            Modifier.shadow(
                                elevation = 8.dp,
                                shape = pillShape,
                                ambientColor = BunkPalette.PrimaryContainer.copy(alpha = 0.35f),
                                spotColor = BunkPalette.PrimaryContainer.copy(alpha = 0.35f),
                            )
                        } else {
                            Modifier
                        },
                    )
                    .clip(pillShape)
                    .background(bgColor)
                    .then(
                        if (borderColor != Color.Transparent) {
                            Modifier.border(
                                width = if (isToday) 1.5.dp else 1.dp,
                                color = borderColor,
                                shape = pillShape,
                            )
                        } else {
                            Modifier
                        },
                    )
                    .clickable {
                        view.performBunkHaptic(BunkHapticEffect.TICK)
                        onSelectDay(pill.dayIndex)
                    }
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = pill.label.uppercase(Locale.US),
                    fontFamily = InterFontFamily,
                    fontSize = 9.5.sp,
                    fontWeight = if (isActive || isToday) FontWeight.SemiBold else FontWeight.Medium,
                    letterSpacing = 0.3.sp,
                    color = when {
                        isActive -> BunkPalette.PrimaryFixed
                        isToday -> colors.primary
                        else -> colors.outline
                    },
                    maxLines = 1,
                )

                Text(
                    text = "${pill.dayOfMonth}",
                    fontFamily = OutfitFontFamily,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium,
                    color = when {
                        isActive -> Color.White
                        isToday -> colors.primary
                        else -> colors.textMain
                    },
                    maxLines = 1,
                )

                // Class density micro-dots (1..3)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.height(5.dp),
                ) {
                    if (slotCount > 0) {
                        val dotCount = min(slotCount, 3)
                        repeat(dotCount) {
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isActive) {
                                            Color.White.copy(alpha = 0.90f)
                                        } else {
                                            colors.primary.copy(alpha = 0.65f)
                                        },
                                    ),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun DayOverviewBanner(
    selectedDay: Int,
    todayIndex: Int,
    daySlots: List<ScheduleSlot>,
    onJumpToToday: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BunkTheme.colors
    val isDark = colors.isDark
    val view = LocalView.current
    val dayName = ScheduleUiState.DAY_NAMES.getOrElse(selectedDay) { "Monday" }
    val isToday = selectedDay == todayIndex

    val theoryCount = daySlots.count { it.slotType != "practical" }
    val practicalCount = daySlots.count { it.slotType == "practical" }

    val timeSpan = remember(daySlots) {
        if (daySlots.isEmpty()) {
            null
        } else {
            val first = TimeFormatter.formatTime(daySlots.first().time)
            val lastSlot = daySlots.last()
            val endRaw = lastSlot.endTime.ifBlank { lastSlot.time }
            val last = TimeFormatter.formatTime(endRaw)
            if (last.isNotBlank() && last != first) "$first – $last" else first
        }
    }

    val bannerShape = RoundedCornerShape(16.dp)
    val bannerBorder = if (isDark) {
        Color.White.copy(alpha = 0.05f)
    } else {
        BunkPalette.OutlineVariantLight.copy(alpha = 0.28f)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(bannerShape)
            .background(colors.bgSurface)
            .border(1.dp, bannerBorder, bannerShape)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = dayName,
                    fontFamily = OutfitFontFamily,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textMain,
                )
                if (isToday) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(colors.primary.copy(alpha = if (isDark) 0.18f else 0.10f))
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = "TODAY",
                            fontFamily = InterFontFamily,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.5.sp,
                            color = colors.primary,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (daySlots.isEmpty()) {
                    "Free day · No lectures scheduled"
                } else {
                    val countLabel = if (daySlots.size == 1) "1 class" else "${daySlots.size} classes"
                    if (timeSpan != null) "$countLabel · $timeSpan" else countLabel
                },
                fontFamily = InterFontFamily,
                fontSize = 11.5.sp,
                color = colors.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        if (!isToday) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.primary.copy(alpha = if (isDark) 0.16f else 0.10f))
                    .clickable {
                        view.performBunkHaptic(BunkHapticEffect.TICK)
                        onJumpToToday()
                    }
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
                Text(
                    text = "Today",
                    fontFamily = InterFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.primary,
                )
            }
        } else if (daySlots.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                if (theoryCount > 0) {
                    CountTypeBadge(
                        text = "${theoryCount}T",
                        color = colors.primary,
                    )
                }
                if (practicalCount > 0) {
                    CountTypeBadge(
                        text = "${practicalCount}P",
                        color = colors.secondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun CountTypeBadge(
    text: String,
    color: Color,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            fontFamily = InterFontFamily,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = color,
        )
    }
}

@Composable
internal fun ScheduleBreakChip(
    gapMinutes: Int,
) {
    val colors = BunkTheme.colors
    val label = formatDurationLabel(gapMinutes)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(colors.borderSubtle),
        )
        Box(
            modifier = Modifier
                .padding(horizontal = 10.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(colors.bgSurfaceContainer.copy(alpha = 0.75f))
                .padding(horizontal = 10.dp, vertical = 3.dp),
        ) {
            Text(
                text = "$label break",
                fontFamily = InterFontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = colors.outline,
            )
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(colors.borderSubtle),
        )
    }
}

@Composable
internal fun ScheduleSlotCard(
    slot: ScheduleSlot,
    subject: Subject?,
    accentColor: Color,
    isToday: Boolean,
    nowMinutes: Int,
    onClick: () -> Unit,
) {
    val colors = BunkTheme.colors
    val isDark = colors.isDark
    val view = LocalView.current
    val reducedMotion = rememberReducedMotion()

    val startMin = TimeFormatter.parseMinutesOfDay(slot.time)
    val endMin = if (slot.endTime.isNotBlank()) {
        TimeFormatter.parseMinutesOfDay(slot.endTime)
    } else {
        startMin?.plus(50)
    }
    val durationMinutes = if (startMin != null && endMin != null && endMin > startMin) {
        endMin - startMin
    } else {
        null
    }

    val isOngoing = isToday && startMin != null && endMin != null && nowMinutes in startMin..endMin
    val hasPassed = isToday && endMin != null && nowMinutes > endMin

    val cardShape = RoundedCornerShape(18.dp)
    val borderColor = when {
        isOngoing -> colors.primary.copy(alpha = 0.48f)
        isDark -> Color.White.copy(alpha = 0.06f)
        else -> BunkPalette.OutlineVariantLight.copy(alpha = 0.30f)
    }

    val isPractical = slot.slotType == "practical"
    val timeRange = if (slot.endTime.isNotEmpty()) {
        "${TimeFormatter.formatTime(slot.time)} – ${TimeFormatter.formatTime(slot.endTime)}"
    } else {
        TimeFormatter.formatTime(slot.time)
    }

    val liveDotAlpha = if (isOngoing && !reducedMotion) {
        val pulseTransition = rememberInfiniteTransition(label = "scheduleLiveDot")
        val alpha by pulseTransition.animateFloat(
            initialValue = 0.35f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 800),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "liveDotAlpha",
        )
        alpha
    } else {
        1f
    }

    val stripeColor = if (hasPassed) colors.outlineVariant else accentColor
    val effectiveAccent = if (hasPassed) colors.outline else accentColor

    val attendanceBadge = remember(subject) {
        if (subject == null) {
            null
        } else {
            val total = if (subject.isPracticalOnly) {
                subject.practicalTotal
            } else {
                subject.totalClasses + if (subject.hasPractical) subject.practicalTotal else 0
            }
            val attended = if (subject.isPracticalOnly) {
                subject.practicalAttended
            } else {
                subject.attendedClasses + if (subject.hasPractical) subject.practicalAttended else 0
            }
            if (total <= 0) {
                null
            } else {
                val pct = AttendanceMath.currentPercent(attended, total)
                val status = AttendanceMath.getStatus(attended, total)
                pct to status
            }
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (hasPassed) 0.72f else 1f)
            .then(
                if (isOngoing) {
                    Modifier.shadow(
                        elevation = 8.dp,
                        shape = cardShape,
                        ambientColor = colors.primary.copy(alpha = 0.16f),
                        spotColor = colors.primary.copy(alpha = 0.16f),
                    )
                } else {
                    Modifier
                },
            )
            .clip(cardShape)
            .background(colors.bgSurface)
            .border(if (isOngoing) 1.5.dp else 1.dp, borderColor, cardShape)
            .clickable {
                view.performBunkHaptic(BunkHapticEffect.TAP)
                onClick()
            }
            .height(IntrinsicSize.Min),
    ) {
        // Left 4.dp semantic accent bar
        Box(
            modifier = Modifier
                .width(4.dp)
                .fillMaxHeight()
                .background(stripeColor),
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 14.dp, top = 14.dp, end = 14.dp, bottom = 14.dp),
        ) {
            // Top Row: Time Range, Duration & Status Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = if (isOngoing) colors.primary else colors.outline,
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = timeRange,
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (isOngoing) colors.primary else colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (durationMinutes != null) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(colors.bgSurfaceLow)
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = formatDurationLabel(durationMinutes),
                                fontFamily = InterFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.outline,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (isOngoing) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(colors.greenBg.copy(alpha = 0.14f))
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .alpha(liveDotAlpha)
                                    .clip(CircleShape)
                                    .background(colors.greenText),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "LIVE",
                                fontFamily = InterFontFamily,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.greenText,
                            )
                        }
                    } else if (attendanceBadge != null) {
                        val (pct, status) = attendanceBadge
                        val statusColor = if (status == AttendanceStatus.DANGER) {
                            colors.redText
                        } else {
                            colors.greenText
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(7.dp))
                                .background(statusColor.copy(alpha = 0.10f))
                                .padding(horizontal = 7.dp, vertical = 3.dp),
                        ) {
                            Text(
                                text = "${String.format(Locale.US, "%.0f", pct)}%",
                                fontFamily = InterFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = statusColor,
                            )
                        }
                    }

                    val typeColor = if (isPractical) colors.secondary else colors.primary
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(7.dp))
                            .background(typeColor.copy(alpha = if (isDark) 0.18f else 0.10f))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    ) {
                        Text(
                            text = if (isPractical) "Lab" else "Theory",
                            fontFamily = InterFontFamily,
                            color = typeColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.2.sp,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(11.dp))

            // Main Row: Subject Icon + Title + Room/Prof Metadata
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(effectiveAccent.copy(alpha = 0.11f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = subjectIconForName(subject?.icon ?: "school"),
                        contentDescription = null,
                        tint = effectiveAccent,
                        modifier = Modifier.size(21.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = subject?.name ?: "Unknown Subject",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        lineHeight = 19.sp,
                        color = colors.textMain,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = colors.outline,
                            modifier = Modifier.size(13.dp),
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = slot.room.ifBlank { "Room TBD" },
                            fontFamily = InterFontFamily,
                            color = colors.textMuted,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        val professor = subject?.professor.orEmpty()
                        if (professor.isNotBlank()) {
                            Text(
                                text = " · ",
                                fontFamily = InterFontFamily,
                                color = colors.outline,
                                fontSize = 11.5.sp,
                            )
                            Icon(
                                imageVector = Icons.Outlined.PersonOutline,
                                contentDescription = null,
                                tint = colors.outline,
                                modifier = Modifier.size(13.dp),
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = professor,
                                fontFamily = InterFontFamily,
                                color = colors.textMuted,
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatDurationLabel(minutes: Int): String {
    val h = minutes / 60
    val m = minutes % 60
    return when {
        h > 0 && m > 0 -> "${h}h ${m}m"
        h > 0 -> "${h}h"
        else -> "${m}m"
    }
}

@Composable
internal fun ScheduleAddActionButton(
    expanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BunkTheme.colors
    val isDark = colors.isDark
    val view = LocalView.current
    val reducedMotion = rememberReducedMotion()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1.0f,
        animationSpec = if (reducedMotion) snap() else tween(durationMillis = 110, easing = EaseInOut),
        label = "scheduleAddScale",
    )
    val horizontalPadding by animateDpAsState(
        targetValue = if (expanded) 18.dp else 15.dp,
        animationSpec = if (reducedMotion) snap() else tween(durationMillis = 220),
        label = "scheduleAddPadding",
    )

    val shape = RoundedCornerShape(18.dp)
    val gradient = if (isDark) {
        Brush.linearGradient(listOf(Color(0xFF5B52F0), Color(0xFF9333EA)))
    } else {
        Brush.linearGradient(listOf(Color(0xFF4F46E5), Color(0xFF7C3AED)))
    }
    val rimBrush = Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = 0.34f),
            Color.White.copy(alpha = 0.08f),
        ),
    )

    Row(
        modifier = modifier
            .height(52.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = 12.dp,
                shape = shape,
                ambientColor = BunkPalette.PrimaryContainer.copy(alpha = 0.40f),
                spotColor = BunkPalette.BrandPurple.copy(alpha = 0.35f),
            )
            .clip(shape)
            .background(gradient)
            .border(1.dp, rimBrush, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
            ) {
                view.performBunkHaptic(BunkHapticEffect.TAP)
                onClick()
            }
            .padding(horizontal = horizontalPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = "Add Time Slot",
            tint = Color.White,
            modifier = Modifier.size(22.dp),
        )
        AnimatedVisibility(
            visible = expanded,
            enter = if (reducedMotion) {
                fadeIn(snap())
            } else {
                fadeIn(tween(180)) + expandHorizontally(tween(220))
            },
            exit = if (reducedMotion) {
                fadeOut(snap())
            } else {
                fadeOut(tween(140)) + shrinkHorizontally(tween(180))
            },
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Add Slot",
                    fontFamily = InterFontFamily,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.2.sp,
                    color = Color.White,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
internal fun EmptyScheduleState(
    selectedDayName: String,
    hasSubjects: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = BunkTheme.colors
    val isDark = colors.isDark
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val cardShape = RoundedCornerShape(22.dp)
    val cardBorder = if (isDark) {
        Color.White.copy(alpha = 0.06f)
    } else {
        BunkPalette.OutlineVariantLight.copy(alpha = 0.30f)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(animationSpec = tween(320)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(colors.bgSurface)
                    .border(1.dp, cardBorder, cardShape)
                    .padding(horizontal = 24.dp, vertical = 38.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.primary.copy(alpha = if (isDark) 0.16f else 0.10f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(32.dp),
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "No Classes on $selectedDayName",
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 18.sp,
                    color = colors.textMain,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (hasSubjects) {
                        "Tap Add Slot below to schedule a lecture or lab."
                    } else {
                        "Add subjects first or import your timetable with AI."
                    },
                    fontFamily = InterFontFamily,
                    color = colors.textMuted,
                    fontSize = 12.5.sp,
                )
            }
        }
    }
}

@Composable
internal fun AddSlotSheet(
    subjects: List<Subject>,
    initialDay: Int,
    onDismiss: () -> Unit,
    onAdd: (
        subjectId: String,
        dayOfWeek: Int,
        startTime: String,
        endTime: String,
        slotType: String,
        room: String,
    ) -> Unit,
) {
    SlotEditorModalSheet(
        title = "Add Time Slot",
        subtitle = "Schedule a lecture or lab on your weekly timetable",
        subjects = subjects,
        initialSubjectId = subjects.firstOrNull()?.id.orEmpty(),
        initialDay = initialDay,
        initialType = "theory",
        initialStartTime = "09:00",
        initialEndTime = "10:00",
        initialRoom = "",
        isEdit = false,
        onDismiss = onDismiss,
        onSubmit = { subId, day, start, end, type, room ->
            onAdd(subId, day, start, end, type, room)
            onDismiss()
        },
        onDelete = null,
    )
}

@Composable
internal fun EditSlotSheet(
    slot: ScheduleSlot,
    subjects: List<Subject>,
    onDismiss: () -> Unit,
    onSave: (
        subjectId: String,
        dayOfWeek: Int,
        startTime: String,
        endTime: String,
        slotType: String,
        room: String,
    ) -> Unit,
    onDelete: () -> Unit,
) {
    SlotEditorModalSheet(
        title = "Edit Time Slot",
        subtitle = "Adjust subject, timing, or classroom details",
        subjects = subjects,
        initialSubjectId = slot.subjectId,
        initialDay = slot.dayOfWeek,
        initialType = slot.slotType,
        initialStartTime = slot.time,
        initialEndTime = slot.endTime.ifBlank { "10:00" },
        initialRoom = slot.room,
        isEdit = true,
        onDismiss = onDismiss,
        onSubmit = { subId, day, start, end, type, room ->
            onSave(subId, day, start, end, type, room)
            onDismiss()
        },
        onDelete = onDelete,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SlotEditorModalSheet(
    title: String,
    subtitle: String,
    subjects: List<Subject>,
    initialSubjectId: String,
    initialDay: Int,
    initialType: String,
    initialStartTime: String,
    initialEndTime: String,
    initialRoom: String,
    isEdit: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (
        subjectId: String,
        dayOfWeek: Int,
        startTime: String,
        endTime: String,
        slotType: String,
        room: String,
    ) -> Unit,
    onDelete: (() -> Unit)?,
) {
    val colors = BunkTheme.colors
    val isDark = colors.isDark
    val view = LocalView.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedSubjectId by remember(initialSubjectId) { mutableStateOf(initialSubjectId) }
    var selectedDay by remember(initialDay) { mutableIntStateOf(initialDay.coerceIn(0, 6)) }
    var selectedType by remember(initialType) { mutableStateOf(initialType) }
    var startTime by remember(initialStartTime) { mutableStateOf(initialStartTime) }
    var endTime by remember(initialEndTime) { mutableStateOf(initialEndTime) }
    var room by remember(initialRoom) { mutableStateOf(initialRoom) }
    var subjectMenuExpanded by remember { mutableStateOf(false) }
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val selectedSubject = subjects.firstOrNull { it.id == selectedSubjectId } ?: subjects.firstOrNull()
    val maxHeight = (LocalConfiguration.current.screenHeightDp * 0.88f).dp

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
                .imePadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 22.dp, top = 12.dp, end = 22.dp, bottom = 24.dp),
        ) {
            SheetDragHandle(isDark = isDark)
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = title,
                fontFamily = OutfitFontFamily,
                fontSize = 22.sp,
                fontWeight = FontWeight.Medium,
                color = colors.textMain,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subtitle,
                fontFamily = InterFontFamily,
                fontSize = 12.5.sp,
                color = colors.textMuted,
            )
            Spacer(modifier = Modifier.height(18.dp))

            // Subject dropdown
            SheetFieldLabel("SUBJECT")
            Spacer(modifier = Modifier.height(6.dp))
            Box(modifier = Modifier.fillMaxWidth()) {
                DropdownSelectorBox(
                    label = selectedSubject?.name ?: "Select subject",
                    icon = subjectIconForName(selectedSubject?.icon ?: "school"),
                    onClick = { subjectMenuExpanded = true },
                )
                DropdownMenu(
                    expanded = subjectMenuExpanded,
                    onDismissRequest = { subjectMenuExpanded = false },
                    containerColor = if (isDark) Color(0xFF1D2022) else Color.White,
                ) {
                    subjects.forEach { subject ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = subject.name,
                                    fontFamily = InterFontFamily,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = colors.textMain,
                                )
                            },
                            onClick = {
                                view.performBunkHaptic(BunkHapticEffect.TICK)
                                selectedSubjectId = subject.id
                                subjectMenuExpanded = false
                            },
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))

            // Single-tap Day Selector Pills
            SheetFieldLabel("DAY OF WEEK")
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ScheduleUiState.DAY_LABELS.forEachIndexed { index, label ->
                    val isSelected = selectedDay == index
                    val dayShape = RoundedCornerShape(11.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(dayShape)
                            .background(
                                if (isSelected) {
                                    BunkPalette.PrimaryContainer
                                } else {
                                    colors.bgSurfaceContainer
                                },
                            )
                            .clickable {
                                view.performBunkHaptic(BunkHapticEffect.TICK)
                                selectedDay = index
                            }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            fontFamily = InterFontFamily,
                            fontSize = 11.5.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (isSelected) Color.White else colors.textMuted,
                            maxLines = 1,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))

            // Class Type Segmented Chips
            SheetFieldLabel("CLASS TYPE")
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SlotTypeChip(
                    label = "Theory",
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    selected = selectedType != "practical",
                    accentColor = colors.primary,
                    onClick = { selectedType = "theory" },
                    modifier = Modifier.weight(1f),
                )
                SlotTypeChip(
                    label = "Practical / Lab",
                    icon = Icons.Rounded.Science,
                    selected = selectedType == "practical",
                    accentColor = colors.secondary,
                    onClick = { selectedType = "practical" },
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(modifier = Modifier.height(14.dp))

            // Interactive Time Pickers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                TimeSelectorTile(
                    label = "START TIME",
                    time24 = startTime,
                    onClick = { showStartPicker = true },
                    modifier = Modifier.weight(1f),
                )
                TimeSelectorTile(
                    label = "END TIME",
                    time24 = endTime,
                    onClick = { showEndPicker = true },
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(modifier = Modifier.height(14.dp))

            CustomTextField(
                value = room,
                onValueChange = { room = it },
                hintText = "e.g. LH-302 or Lab 4",
                labelText = "ROOM / LOCATION",
                prefixIcon = {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = colors.outline,
                        modifier = Modifier.size(19.dp),
                    )
                },
            )
            Spacer(modifier = Modifier.height(22.dp))

            if (!isEdit) {
                CustomButton(
                    color = BunkPalette.PrimaryContainer,
                    hapticEffect = BunkHapticEffect.CONFIRM,
                    onClick = {
                        if (selectedSubjectId.isEmpty()) return@CustomButton
                        onSubmit(selectedSubjectId, selectedDay, startTime, endTime, selectedType, room)
                    },
                ) {
                    Text(
                        text = "Add Time Slot",
                        color = Color.White,
                        fontWeight = FontWeight.Medium,
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CustomButton(
                        color = Color(0xFFEF4444).copy(alpha = if (isDark) 0.14f else 0.08f),
                        border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.25f)),
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = "Delete",
                            color = Color(0xFFEF4444),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                        )
                    }

                    CustomButton(
                        color = BunkPalette.PrimaryContainer,
                        hapticEffect = BunkHapticEffect.CONFIRM,
                        onClick = {
                            if (selectedSubjectId.isEmpty()) return@CustomButton
                            onSubmit(selectedSubjectId, selectedDay, startTime, endTime, selectedType, room)
                        },
                        modifier = Modifier.weight(2f),
                    ) {
                        Text(
                            text = "Save Changes",
                            color = Color.White,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                        )
                    }
                }
            }
        }
    }

    if (showStartPicker) {
        val parsed = TimeFormatter.parseLocalTime(startTime)
        SlotTimePickerDialog(
            title = "Select Start Time",
            initialHour = parsed?.hour ?: 9,
            initialMinute = parsed?.minute ?: 0,
            onDismiss = { showStartPicker = false },
            onConfirm = { h, m ->
                startTime = String.format(Locale.US, "%02d:%02d", h, m)
                if (!isEdit) {
                    val nextH = (h + 1).coerceAtMost(23)
                    endTime = String.format(Locale.US, "%02d:%02d", nextH, m)
                }
                showStartPicker = false
            },
        )
    }

    if (showEndPicker) {
        val parsed = TimeFormatter.parseLocalTime(endTime)
        SlotTimePickerDialog(
            title = "Select End Time",
            initialHour = parsed?.hour ?: 10,
            initialMinute = parsed?.minute ?: 0,
            onDismiss = { showEndPicker = false },
            onConfirm = { h, m ->
                endTime = String.format(Locale.US, "%02d:%02d", h, m)
                showEndPicker = false
            },
        )
    }

    if (showDeleteConfirm && onDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = colors.bgSurface,
            titleContentColor = colors.textMain,
            textContentColor = colors.textMuted,
            title = {
                Text(
                    text = "Delete Slot?",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to remove this time slot from your schedule?",
                    fontFamily = InterFontFamily,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        view.performBunkHaptic(BunkHapticEffect.REJECT)
                        showDeleteConfirm = false
                        onDismiss()
                        onDelete()
                    },
                ) {
                    Text(
                        text = "Delete",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFEF4444),
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(
                        text = "Cancel",
                        fontFamily = InterFontFamily,
                        color = colors.textMuted,
                    )
                }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SlotTimePickerDialog(
    title: String,
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit,
) {
    val colors = BunkTheme.colors
    val view = LocalView.current
    val state = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = false,
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.bgSurface,
        titleContentColor = colors.textMain,
        title = {
            Text(
                text = title,
                fontFamily = OutfitFontFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
            )
        },
        text = {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                TimePicker(
                    state = state,
                    colors = TimePickerDefaults.colors(
                        clockDialColor = colors.bgSurfaceContainer,
                        selectorColor = BunkPalette.PrimaryContainer,
                        timeSelectorSelectedContainerColor = BunkPalette.PrimaryContainer.copy(alpha = 0.16f),
                        timeSelectorSelectedContentColor = colors.primary,
                        timeSelectorUnselectedContainerColor = colors.bgSurfaceLow,
                        timeSelectorUnselectedContentColor = colors.textMain,
                        periodSelectorSelectedContainerColor = BunkPalette.PrimaryContainer.copy(alpha = 0.16f),
                        periodSelectorSelectedContentColor = colors.primary,
                    ),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    view.performBunkHaptic(BunkHapticEffect.CONFIRM)
                    onConfirm(state.hour, state.minute)
                },
            ) {
                Text(
                    text = "Set Time",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.primary,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Cancel",
                    fontFamily = InterFontFamily,
                    color = colors.textMuted,
                )
            }
        },
    )
}

@Composable
private fun TimeSelectorTile(
    label: String,
    time24: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BunkTheme.colors
    val view = LocalView.current
    val shape = RoundedCornerShape(14.dp)

    Column(modifier = modifier) {
        SheetFieldLabel(label)
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(colors.bgSurfaceContainer)
                .border(1.dp, colors.borderSubtle, shape)
                .clickable {
                    view.performBunkHaptic(BunkHapticEffect.TAP)
                    onClick()
                }
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Schedule,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = TimeFormatter.formatTime(time24),
                fontFamily = InterFontFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = colors.textMain,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun SheetFieldLabel(text: String) {
    Text(
        text = text,
        fontFamily = InterFontFamily,
        fontSize = 10.5.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.6.sp,
        color = BunkTheme.colors.outline,
    )
}

@Composable
private fun DropdownSelectorBox(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    val colors = BunkTheme.colors
    val view = LocalView.current
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.bgSurfaceContainer)
            .border(1.dp, colors.borderSubtle, shape)
            .clickable {
                view.performBunkHaptic(BunkHapticEffect.TAP)
                onClick()
            }
            .padding(horizontal = 14.dp, vertical = 13.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = label,
                fontFamily = InterFontFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = colors.textMain,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            imageVector = Icons.Filled.KeyboardArrowDown,
            contentDescription = null,
            tint = colors.outline,
        )
    }
}

@Composable
private fun SlotTypeChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BunkTheme.colors
    CustomButton(
        color = if (selected) accentColor.copy(alpha = 0.12f) else colors.bgSurfaceContainer,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) accentColor else colors.borderSubtle,
        ),
        borderRadius = 12.dp,
        padding = PaddingValues(vertical = 10.dp, horizontal = 10.dp),
        hapticEffect = BunkHapticEffect.TICK,
        onClick = onClick,
        modifier = modifier,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) accentColor else colors.textMuted,
            modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            fontFamily = InterFontFamily,
            color = if (selected) accentColor else colors.textMuted,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            fontSize = 13.sp,
            maxLines = 1,
        )
    }
}
