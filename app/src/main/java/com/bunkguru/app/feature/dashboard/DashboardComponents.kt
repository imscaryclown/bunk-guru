package com.bunkguru.app.feature.dashboard

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bunkguru.app.core.domain.model.AttendanceStatus
import com.bunkguru.app.core.domain.util.TimeFormatter
import com.bunkguru.app.core.ui.components.AttendanceRing
import com.bunkguru.app.core.ui.components.BunkHapticEffect
import com.bunkguru.app.core.ui.components.CustomButton
import com.bunkguru.app.core.ui.components.performBunkHaptic
import com.bunkguru.app.core.ui.components.subjectIconForName
import com.bunkguru.app.core.ui.theme.BunkPalette
import com.bunkguru.app.core.ui.theme.BunkTheme
import com.bunkguru.app.core.ui.theme.InterFontFamily

@Composable
internal fun MainAttendanceCard(
    percentage: Double,
    status: AttendanceStatus,
    total: Int,
    attended: Int,
    needed: Int,
    canSkip: Int,
) {
    val colors = BunkTheme.colors
    val isDark = colors.isDark
    val cardShape = RoundedCornerShape(20.dp)
    val cardBg = if (isDark) Color.White.copy(alpha = 0.03f) else BunkPalette.BgSurfaceLight
    val cardBorder = if (isDark) {
        Color.White.copy(alpha = 0.05f)
    } else {
        BunkPalette.OutlineVariantLight.copy(alpha = 0.30f)
    }
    val statusGlowColor = if (percentage < 75.0 && total > 0) {
        Color(0xFFDC2626)
    } else {
        Color(0xFF16A34A)
    }
    val glowAlpha = if (isDark) 0.10f else 0.05f

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = cardShape,
                ambientColor = BunkPalette.PrimaryLight.copy(alpha = 0.08f),
                spotColor = BunkPalette.PrimaryLight.copy(alpha = 0.08f),
            )
            .clip(cardShape)
            .background(cardBg)
            .border(1.dp, cardBorder, cardShape)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(contentAlignment = Alignment.Center) {
            // Top-right ambient indigo glow
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 20.dp, y = (-20).dp)
                    .size(120.dp)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                BunkPalette.PrimaryLight.copy(alpha = glowAlpha),
                                Color.Transparent,
                            ),
                        ),
                        shape = CircleShape,
                    ),
            )
            // Bottom-left ambient status glow
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = (-20).dp, y = 20.dp)
                    .size(90.dp)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                statusGlowColor.copy(alpha = glowAlpha),
                                Color.Transparent,
                            ),
                        ),
                        shape = CircleShape,
                    ),
            )

            AttendanceRing(
                percentage = percentage,
                status = status,
                size = 160.dp,
                strokeWidth = 12.dp,
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MiniStatBox(
                label = "TOTAL",
                value = total.toString(),
                highlightColor = null,
                modifier = Modifier.weight(1f),
            )
            MiniStatBox(
                label = "ATTENDED",
                value = attended.toString(),
                highlightColor = Color(0xFF16A34A),
                modifier = Modifier.weight(1f),
            )
            MiniStatBox(
                label = "MISSED",
                value = (total - attended).toString(),
                highlightColor = BunkPalette.RedBg,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (percentage < 75.0 && total > 0) {
            val bannerShape = RoundedCornerShape(12.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(bannerShape)
                    .background(BunkPalette.ErrorContainer.copy(alpha = 0.80f))
                    .border(1.dp, BunkPalette.RedBg.copy(alpha = 0.20f), bannerShape)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Filled.Warning,
                    contentDescription = null,
                    tint = BunkPalette.RedBg,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Attend next $needed classes safely",
                    fontFamily = InterFontFamily,
                    color = BunkPalette.OnErrorContainer,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    modifier = Modifier.weight(1f),
                )
            }
        } else if (canSkip >= 0 && total > 0) {
            val bannerShape = RoundedCornerShape(12.dp)
            val bannerBg = if (isDark) {
                Color(0xFF22C55E).copy(alpha = 0.10f)
            } else {
                Color(0xFFF0FDF4).copy(alpha = 0.80f)
            }
            val bannerBorder = if (isDark) {
                Color(0xFF22C55E).copy(alpha = 0.20f)
            } else {
                Color(0xFFBBF7D0)
            }
            val bannerTextColor = if (isDark) Color(0xFF86EFAC) else Color(0xFF166534)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(bannerShape)
                    .background(bannerBg)
                    .border(1.dp, bannerBorder, bannerShape)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF22C55E)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "You can skip $canSkip classes safely",
                    fontFamily = InterFontFamily,
                    color = bannerTextColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun MiniStatBox(
    label: String,
    value: String,
    highlightColor: Color?,
    modifier: Modifier = Modifier,
) {
    val isDark = BunkTheme.colors.isDark
    val shape = RoundedCornerShape(16.dp)
    val bgColor = if (isDark) Color.White.copy(alpha = 0.05f) else BunkPalette.BgSurfaceLowLight
    val borderColor = if (isDark) {
        Color.White.copy(alpha = 0.05f)
    } else {
        BunkPalette.OutlineVariantLight.copy(alpha = 0.20f)
    }
    val valueColor = highlightColor ?: if (isDark) Color.White else Color.Black

    Column(
        modifier = modifier
            .clip(shape)
            .background(bgColor)
            .border(1.dp, borderColor, shape)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label,
            fontFamily = InterFontFamily,
            color = highlightColor ?: BunkPalette.OutlineLight,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.5.sp,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            fontFamily = InterFontFamily,
            color = valueColor,
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
internal fun PendingPromptsSection(
    pending: List<PendingSlotItem>,
    onRespondSingle: (slotId: String, lectureHappened: Boolean, attended: Boolean) -> Unit,
    onRespondAll: (slotIds: List<String>, lectureHappened: Boolean, attended: Boolean) -> Unit,
) {
    val isDark = BunkTheme.colors.isDark
    val slotIds = pending.map { it.slot.id }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.PendingActions,
                contentDescription = null,
                tint = BunkPalette.PrimaryLight,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Pending Check-ins",
                fontFamily = InterFontFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = BunkTheme.colors.textMain,
            )
            Spacer(modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(BunkPalette.PrimaryLight)
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            ) {
                Text(
                    text = "${pending.size}",
                    fontFamily = InterFontFamily,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (pending.size > 1) {
            val bulkShape = RoundedCornerShape(14.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(bulkShape)
                    .background(if (isDark) Color(0xFF1E2124) else Color(0xFFF1F5F9))
                    .border(1.dp, BunkPalette.PrimaryLight.copy(alpha = 0.12f), bulkShape)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.DoneAll,
                        contentDescription = null,
                        tint = BunkPalette.PrimaryLight,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Mark all ${pending.size} pending classes:",
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (isDark) Color.White.copy(alpha = 0.70f) else Color(0xFF475569),
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CheckInActionButton(
                        label = "Cancel All",
                        icon = Icons.Filled.Close,
                        bgColor = if (isDark) Color.White.copy(alpha = 0.08f) else Color.White,
                        fgColor = if (isDark) Color.White.copy(alpha = 0.70f) else BunkPalette.OutlineLight,
                        border = BorderStroke(
                            1.dp,
                            if (isDark) Color.White.copy(alpha = 0.12f) else Color(0xFFCBD5E1),
                        ),
                        onClick = { onRespondAll(slotIds, false, false) },
                        modifier = Modifier.weight(1f),
                    )
                    CheckInActionButton(
                        label = "Bunk All",
                        icon = Icons.Filled.FlightTakeoff,
                        bgColor = BunkPalette.RedBg.copy(alpha = 0.12f),
                        fgColor = BunkPalette.RedBg,
                        border = BorderStroke(1.dp, BunkPalette.RedBg.copy(alpha = 0.25f)),
                        onClick = { onRespondAll(slotIds, true, false) },
                        modifier = Modifier.weight(1f),
                    )
                    CheckInActionButton(
                        label = "Attend All",
                        icon = Icons.Filled.CheckCircle,
                        bgColor = Color(0xFF22C55E).copy(alpha = 0.12f),
                        fgColor = Color(0xFF16A34A),
                        border = BorderStroke(1.dp, Color(0xFF22C55E).copy(alpha = 0.25f)),
                        hapticEffect = BunkHapticEffect.CONFIRM,
                        onClick = { onRespondAll(slotIds, true, true) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        pending.forEach { item ->
            val cardShape = RoundedCornerShape(16.dp)
            val cardBg = if (isDark) Color(0xFF242729) else Color.White
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .shadow(
                        elevation = 4.dp,
                        shape = cardShape,
                        ambientColor = BunkPalette.PrimaryLight.copy(alpha = 0.04f),
                        spotColor = BunkPalette.PrimaryLight.copy(alpha = 0.04f),
                    )
                    .clip(cardShape)
                    .background(cardBg)
                    .border(1.dp, BunkPalette.PrimaryLight.copy(alpha = 0.15f), cardShape),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(BunkPalette.PrimaryFixed.copy(alpha = 0.30f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = subjectIconForName(item.subject.icon),
                            contentDescription = null,
                            tint = BunkPalette.PrimaryLight,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.subject.name,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            color = BunkTheme.colors.textMain,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Schedule,
                                contentDescription = null,
                                tint = BunkPalette.OutlineLight,
                                modifier = Modifier.size(12.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            val timeText = TimeFormatter.formatTime(item.slot.time) +
                                if (item.slot.room.isNotEmpty()) " · ${item.slot.room}" else ""
                            Text(
                                text = timeText,
                                fontFamily = InterFontFamily,
                                color = BunkPalette.OutlineLight,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Normal,
                            )
                        }
                    }
                }

                HorizontalDivider(
                    thickness = 1.dp,
                    color = BunkPalette.OutlineLight.copy(alpha = 0.10f),
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CheckInActionButton(
                        label = "Cancelled",
                        icon = Icons.Filled.Close,
                        bgColor = if (isDark) {
                            Color.White.copy(alpha = 0.06f)
                        } else {
                            BunkPalette.BgSurfaceContainerLight
                        },
                        fgColor = if (isDark) Color.White.copy(alpha = 0.70f) else BunkPalette.OutlineLight,
                        border = null,
                        onClick = { onRespondSingle(item.slot.id, false, false) },
                        modifier = Modifier.weight(1f),
                    )
                    CheckInActionButton(
                        label = "Bunked",
                        icon = Icons.Filled.FlightTakeoff,
                        bgColor = BunkPalette.RedBg.copy(alpha = 0.10f),
                        fgColor = BunkPalette.RedBg,
                        border = null,
                        onClick = { onRespondSingle(item.slot.id, true, false) },
                        modifier = Modifier.weight(1f),
                    )
                    CheckInActionButton(
                        label = "Attended",
                        icon = Icons.Filled.CheckCircle,
                        bgColor = Color(0xFF22C55E).copy(alpha = 0.10f),
                        fgColor = Color(0xFF16A34A),
                        border = null,
                        hapticEffect = BunkHapticEffect.CONFIRM,
                        onClick = { onRespondSingle(item.slot.id, true, true) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun CheckInActionButton(
    label: String,
    icon: ImageVector,
    bgColor: Color,
    fgColor: Color,
    border: BorderStroke?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    hapticEffect: BunkHapticEffect = BunkHapticEffect.TAP,
) {
    CustomButton(
        onClick = onClick,
        modifier = modifier,
        color = bgColor,
        border = border,
        borderRadius = 10.dp,
        padding = PaddingValues(vertical = 9.dp, horizontal = 4.dp),
        hapticEffect = hapticEffect,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = fgColor,
            modifier = Modifier.size(15.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            fontFamily = InterFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = fgColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun TodayScheduleSection(
    todaySlots: List<TodaySlotItem>,
    monthShort: String,
    dayOfMonth: Int,
    onOpenScheduleTab: () -> Unit,
) {
    val colors = BunkTheme.colors
    val isDark = colors.isDark
    val view = LocalView.current

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Today's Schedule",
                style = compactInterStyle(
                    fontSize = 18.sp,
                    lineHeight = 22.sp,
                    color = colors.textMain,
                    fontWeight = FontWeight.Medium,
                ),
            )
            Text(
                text = "Full Week",
                style = compactInterStyle(
                    fontSize = 14.sp,
                    lineHeight = 18.sp,
                    color = BunkPalette.PrimaryLight,
                ),
                modifier = Modifier.clickable {
                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    onOpenScheduleTab()
                },
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (todaySlots.isEmpty()) {
            val emptyShape = RoundedCornerShape(20.dp)
            val emptyBg = if (isDark) Color.White.copy(alpha = 0.03f) else BunkPalette.BgSurfaceLight
            val emptyBorder = if (isDark) {
                Color.White.copy(alpha = 0.05f)
            } else {
                BunkPalette.OutlineVariantLight.copy(alpha = 0.30f)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 4.dp,
                        shape = emptyShape,
                        ambientColor = Color.Black.copy(alpha = 0.02f),
                        spotColor = Color.Black.copy(alpha = 0.02f),
                    )
                    .clip(emptyShape)
                    .background(emptyBg)
                    .border(1.dp, emptyBorder, emptyShape)
                    .padding(vertical = 32.dp, horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val calShape = RoundedCornerShape(16.dp)
                Column(
                    modifier = Modifier
                        .size(56.dp)
                        .shadow(2.dp, calShape)
                        .clip(calShape)
                        .background(if (isDark) Color(0xFF2D3133) else Color.White)
                        .border(
                            1.dp,
                            if (isDark) {
                                Color.White.copy(alpha = 0.10f)
                            } else {
                                BunkPalette.OutlineVariantLight.copy(alpha = 0.20f)
                            },
                            calShape,
                        ),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(BunkPalette.RedBg)
                            .padding(vertical = 2.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = monthShort,
                            fontFamily = InterFontFamily,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "$dayOfMonth",
                            fontFamily = InterFontFamily,
                            color = if (isDark) Color.White else Color.Black,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "No Classes Today",
                    fontFamily = InterFontFamily,
                    color = if (isDark) Color.White else Color.Black,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Enjoy your free day!",
                    fontFamily = InterFontFamily,
                    color = BunkPalette.OutlineLight,
                    fontSize = 14.sp,
                )
            }
        } else {
            val accentCycle = listOf(
                BunkPalette.PrimaryLight,
                BunkPalette.SecondaryLight,
                Color(0xFF006A7C),
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 340.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                todaySlots.forEachIndexed { index, item ->
                    val accentColor = accentCycle[index % accentCycle.size]
                    TodaySlotCard(
                        item = item,
                        accentColor = accentColor,
                        onClick = {
                            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                            onOpenScheduleTab()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun TodaySlotCard(
    item: TodaySlotItem,
    accentColor: Color,
    onClick: () -> Unit,
) {
    val colors = BunkTheme.colors
    val isDark = colors.isDark
    val slot = item.slot
    val subject = item.subject
    val isPassed = item.hasPassed
    val cardShape = RoundedCornerShape(16.dp)
    val cardBg = if (isDark) Color(0xFF212426) else BunkPalette.BgSurfaceLight
    val borderColor = when {
        item.isOngoing -> BunkPalette.PrimaryLight.copy(alpha = 0.30f)
        isPassed && isDark -> Color.White.copy(alpha = 0.06f)
        isPassed -> BunkPalette.OutlineVariantLight.copy(alpha = 0.50f)
        isDark -> Color.White.copy(alpha = 0.05f)
        else -> BunkPalette.OutlineVariantLight.copy(alpha = 0.25f)
    }

    val pulseTransition = rememberInfiniteTransition(label = "ongoingDot")
    val dotAlpha by pulseTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "ongoingDotAlpha",
    )

    val stripeColor = when {
        isPassed && isDark -> Color.White.copy(alpha = 0.16f)
        isPassed -> BunkPalette.OutlineVariantLight
        else -> accentColor
    }
    val iconBoxBg = when {
        isPassed && isDark -> Color.White.copy(alpha = 0.06f)
        isPassed -> BunkPalette.OutlineVariantLight.copy(alpha = 0.30f)
        else -> accentColor.copy(alpha = 0.10f)
    }
    val iconTint = if (isPassed) colors.outline else accentColor
    val titleColor = if (isPassed) colors.textMain.copy(alpha = 0.72f) else colors.textMain
    val timeColor = if (isPassed) colors.textMain.copy(alpha = 0.72f) else colors.textMain
    val typeColor = when {
        isPassed && isDark -> colors.outline
        isPassed -> Color(0xFF6B6A7B)
        else -> BunkPalette.PrimaryLight
    }

    val cardModifier = Modifier
        .fillMaxWidth()
        .then(
            if (item.isOngoing) {
                Modifier.shadow(
                    elevation = 6.dp,
                    shape = cardShape,
                    ambientColor = BunkPalette.PrimaryLight.copy(alpha = 0.12f),
                    spotColor = BunkPalette.PrimaryLight.copy(alpha = 0.12f),
                )
            } else {
                Modifier
            },
        )
        .clip(cardShape)
        .background(cardBg)
        .border(1.dp, borderColor, cardShape)
        .clickable(onClick = onClick)

    Row(
        modifier = cardModifier.height(IntrinsicSize.Min),
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .fillMaxHeight()
                .background(stripeColor),
        )

        Row(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBoxBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = subjectIconForName(subject.icon),
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp),
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = subject.name,
                    style = compactInterStyle(
                        fontSize = 14.sp,
                        lineHeight = 17.sp,
                        color = titleColor,
                        fontWeight = FontWeight.Medium,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = BunkPalette.OutlineLight,
                        modifier = Modifier.size(12.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = slot.room.ifEmpty { "TBD" },
                        style = compactInterStyle(10.sp, 12.sp, BunkPalette.OutlineLight),
                        maxLines = 1,
                    )
                    Text(
                        text = "•",
                        style = compactInterStyle(10.sp, 12.sp, BunkPalette.OutlineLight),
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                    Text(
                        text = if (slot.slotType == "practical") "Practical" else "Theory",
                        style = compactInterStyle(10.sp, 12.sp, typeColor, FontWeight.Medium),
                        maxLines = 1,
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = TimeFormatter.formatTime(slot.time),
                    style = compactInterStyle(12.sp, 14.sp, timeColor, FontWeight.Medium),
                    maxLines = 1,
                    softWrap = false,
                )
                if (slot.endTime.isNotEmpty()) {
                    Text(
                        text = "to ${TimeFormatter.formatTime(slot.endTime)}",
                        style = compactInterStyle(9.sp, 11.sp, BunkPalette.OutlineLight),
                        maxLines = 1,
                        softWrap = false,
                    )
                }
                if (isPassed) {
                    Row(
                        modifier = Modifier.padding(top = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Done,
                            contentDescription = null,
                            tint = BunkPalette.OutlineLight,
                            modifier = Modifier.size(10.dp),
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "Ended",
                            style = compactInterStyle(
                                fontSize = 9.sp,
                                lineHeight = 11.sp,
                                color = BunkPalette.OutlineLight,
                                fontWeight = FontWeight.Medium,
                            ),
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                } else if (item.isOngoing) {
                    Row(
                        modifier = Modifier.padding(top = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .alpha(dotAlpha)
                                .clip(CircleShape)
                                .background(BunkPalette.PrimaryLight),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Ongoing",
                            style = compactInterStyle(
                                fontSize = 9.sp,
                                lineHeight = 11.sp,
                                color = BunkPalette.PrimaryLight,
                                fontWeight = FontWeight.Medium,
                            ),
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun QuickActionsSection(
    onOpenCalculator: () -> Unit,
    onOpenHistoryTab: () -> Unit,
) {
    val colors = BunkTheme.colors
    val isDark = colors.isDark

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Quick Actions",
            fontFamily = InterFontFamily,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            color = colors.textMain,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            QuickActionCard(
                icon = Icons.Filled.Calculate,
                iconTint = BunkPalette.PrimaryLight,
                title = "Bunk Calculator",
                subtitle = "WHAT-IF SIMULATOR",
                isDark = isDark,
                onClick = onOpenCalculator,
                modifier = Modifier.weight(1f),
            )
            QuickActionCard(
                icon = Icons.Filled.Analytics,
                iconTint = BunkPalette.SecondaryLight,
                title = "View History",
                subtitle = "ACTIVITY TIMELINE",
                isDark = isDark,
                onClick = onOpenHistoryTab,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun QuickActionCard(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val view = LocalView.current
    val shape = RoundedCornerShape(16.dp)
    val bgColor = if (isDark) Color.White.copy(alpha = 0.03f) else BunkPalette.BgSurfaceLight
    val borderColor = if (isDark) {
        Color.White.copy(alpha = 0.05f)
    } else {
        BunkPalette.OutlineVariantLight.copy(alpha = 0.30f)
    }

    Column(
        modifier = modifier
            .clip(shape)
            .background(bgColor)
            .border(1.dp, borderColor, shape)
            .clickable {
                view.performBunkHaptic(BunkHapticEffect.TAP)
                onClick()
            }
            .padding(16.dp),
        horizontalAlignment = Alignment.Start,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(28.dp),
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = title,
            fontFamily = InterFontFamily,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = BunkTheme.colors.textMain,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = subtitle,
            fontFamily = InterFontFamily,
            color = BunkPalette.OutlineLight,
            fontSize = 9.sp,
            fontWeight = FontWeight.Normal,
            letterSpacing = 0.5.sp,
        )
    }
}

private val CompactNoPadStyle = PlatformTextStyle(includeFontPadding = false)
private val CompactTrimStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.Both,
)

private fun compactInterStyle(
    fontSize: TextUnit,
    lineHeight: TextUnit,
    color: Color,
    fontWeight: FontWeight = FontWeight.Normal,
): TextStyle = TextStyle(
    fontFamily = InterFontFamily,
    fontSize = fontSize,
    lineHeight = lineHeight,
    fontWeight = fontWeight,
    color = color,
    platformStyle = CompactNoPadStyle,
    lineHeightStyle = CompactTrimStyle,
)
