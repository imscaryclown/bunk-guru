package com.bunkguru.app.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bunkguru.app.core.domain.util.HistoryEntry
import com.bunkguru.app.core.domain.util.TimeFormatter
import com.bunkguru.app.core.ui.theme.BunkPalette
import com.bunkguru.app.core.ui.theme.BunkTheme
import com.bunkguru.app.core.ui.theme.InterFontFamily
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

data class HistoryStatusStyle(
    val label: String,
    val color: Color,
    val badgeBg: Color,
    val icon: ImageVector,
    val timelineDotColor: Color,
)

@Composable
fun resolveHistoryStatusStyle(entry: HistoryEntry): HistoryStatusStyle {
    val isDark = BunkTheme.colors.isDark
    val defaultBg = if (isDark) Color.White.copy(alpha = 0.05f) else BunkPalette.BgSurfaceLowLight

    return when {
        entry.isFuture -> HistoryStatusStyle(
            label = "Upcoming",
            color = BunkPalette.OutlineLight,
            badgeBg = Color.Gray.copy(alpha = 0.10f),
            icon = Icons.Filled.Schedule,
            timelineDotColor = BunkPalette.OutlineLight,
        )
        entry.response == null -> HistoryStatusStyle(
            label = "Unlogged",
            color = BunkPalette.OutlineLight,
            badgeBg = Color.Gray.copy(alpha = 0.10f),
            icon = Icons.AutoMirrored.Filled.HelpOutline,
            timelineDotColor = BunkPalette.OutlineLight,
        )
        entry.isMissed -> HistoryStatusStyle(
            label = "Missed",
            color = BunkPalette.OutlineLight,
            badgeBg = Color.Gray.copy(alpha = 0.10f),
            icon = Icons.Filled.PendingActions,
            timelineDotColor = BunkPalette.OutlineLight.copy(alpha = 0.50f),
        )
        entry.response.lectureHappened -> {
            if (entry.response.attended) {
                HistoryStatusStyle(
                    label = "Attended",
                    color = BunkPalette.GreenText,
                    badgeBg = BunkPalette.GreenBg.copy(alpha = 0.10f),
                    icon = Icons.Filled.CheckCircle,
                    timelineDotColor = BunkPalette.GreenBg,
                )
            } else {
                HistoryStatusStyle(
                    label = "Bunked",
                    color = BunkPalette.RedBg,
                    badgeBg = BunkPalette.RedBg.copy(alpha = 0.10f),
                    icon = Icons.Filled.Cancel,
                    timelineDotColor = BunkPalette.RedBg,
                )
            }
        }
        else -> HistoryStatusStyle(
            label = "No Class",
            color = BunkPalette.OutlineLight,
            badgeBg = defaultBg,
            icon = Icons.Filled.EventBusy,
            timelineDotColor = BunkPalette.OutlineLight,
        )
    }
}

@Composable
fun HistoryStatusPillBadge(style: HistoryStatusStyle) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(style.badgeBg)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = style.icon,
            contentDescription = null,
            tint = style.color,
            modifier = Modifier.size(12.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = style.label.uppercase(Locale.US),
            fontFamily = InterFontFamily,
            color = style.color,
            fontWeight = FontWeight.Medium,
            fontSize = 8.5.sp,
            letterSpacing = 0.2.sp,
        )
    }
}

/**
 * Shared retroactive check-in correction bottom sheet used by Calendar Heatmap and History.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RetroactiveEditSheet(
    entry: HistoryEntry,
    onDismiss: () -> Unit,
    onSelectStatus: (newLectureHappened: Boolean, newAttended: Boolean) -> Unit,
) {
    val isDark = BunkTheme.colors.isDark
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val readableDate = runCatching {
        LocalDate.parse(entry.dateKey)
            .format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.US))
    }.getOrDefault(entry.dateKey)

    val currentStatus = when {
        entry.response == null -> "unlogged"
        entry.isMissed -> "missed"
        entry.response.attended -> "attended"
        entry.response.lectureHappened -> "bunked"
        else -> "no_class"
    }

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
                .navigationBarsPadding()
                .padding(start = 20.dp, top = 12.dp, end = 20.dp, bottom = 24.dp),
        ) {
            SheetDragHandle(isDark = isDark)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = entry.subject.name,
                fontFamily = InterFontFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = BunkTheme.colors.textMain,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "$readableDate • ${TimeFormatter.formatTime(entry.slot.time)}",
                fontFamily = InterFontFamily,
                color = BunkPalette.OutlineLight,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
            )
            Spacer(modifier = Modifier.height(20.dp))

            RetroactiveOptionCard(
                label = "I Attended",
                icon = Icons.Filled.CheckCircle,
                activeColor = BunkPalette.GreenText,
                activeBg = BunkPalette.GreenBg.copy(alpha = 0.08f),
                isSelected = currentStatus == "attended",
                hapticEffect = BunkHapticEffect.CONFIRM,
                onClick = {
                    onDismiss()
                    onSelectStatus(true, true)
                },
            )
            Spacer(modifier = Modifier.height(12.dp))
            RetroactiveOptionCard(
                label = "I Bunked",
                icon = Icons.Filled.Cancel,
                activeColor = BunkPalette.RedBg,
                activeBg = BunkPalette.RedBg.copy(alpha = 0.08f),
                isSelected = currentStatus == "bunked",
                onClick = {
                    onDismiss()
                    onSelectStatus(true, false)
                },
            )
            Spacer(modifier = Modifier.height(12.dp))
            RetroactiveOptionCard(
                label = "No Class Held",
                icon = Icons.Filled.EventBusy,
                activeColor = BunkPalette.OutlineLight,
                activeBg = BunkPalette.OutlineLight.copy(alpha = 0.08f),
                isSelected = currentStatus == "no_class",
                onClick = {
                    onDismiss()
                    onSelectStatus(false, false)
                },
            )
        }
    }
}

@Composable
private fun RetroactiveOptionCard(
    label: String,
    icon: ImageVector,
    activeColor: Color,
    activeBg: Color,
    isSelected: Boolean,
    hapticEffect: BunkHapticEffect = BunkHapticEffect.TAP,
    onClick: () -> Unit,
) {
    val isDark = BunkTheme.colors.isDark
    val view = LocalView.current
    val shape = RoundedCornerShape(16.dp)
    val bgColor = when {
        isSelected -> activeBg
        isDark -> Color(0xFF242729)
        else -> BunkPalette.BgSurfaceLowLight
    }
    val borderColor = when {
        isSelected -> activeColor
        isDark -> Color.White.copy(alpha = 0.05f)
        else -> BunkPalette.OutlineVariantLight.copy(alpha = 0.30f)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(bgColor)
            .border(if (isSelected) 2.dp else 1.dp, borderColor, shape)
            .clickable {
                view.performBunkHaptic(hapticEffect)
                onClick()
            }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isSelected) activeColor else BunkPalette.OutlineLight,
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            fontFamily = InterFontFamily,
            fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
            color = if (isSelected) activeColor else BunkTheme.colors.textMain,
            fontSize = 14.5.sp,
            modifier = Modifier.weight(1f),
        )
        if (isSelected) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = activeColor,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
