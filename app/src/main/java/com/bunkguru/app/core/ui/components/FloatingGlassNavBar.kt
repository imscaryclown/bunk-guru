package com.bunkguru.app.core.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CalendarViewMonth
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bunkguru.app.core.ui.theme.BunkTheme
import com.bunkguru.app.core.ui.theme.InterFontFamily
import dev.chrisbanes.haze.HazeDefaults
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

private val NavEaseOutCubic = CubicBezierEasing(0.215f, 0.61f, 0.355f, 1.0f)

enum class BunkNavTab(
    val label: String,
    val icon: ImageVector,
) {
    HOME("HOME", Icons.Filled.Dashboard),
    SUBJECTS("SUBJECTS", Icons.AutoMirrored.Filled.MenuBook),
    SCHEDULE("SCHEDULE", Icons.Filled.CalendarMonth),
    CALENDAR("CALENDAR", Icons.Filled.CalendarViewMonth),
    PROFILE("PROFILE", Icons.Filled.Person),
}

/**
 * Floating frosted-glass pill bottom navigation bar matching `lib/screens/main_shell.dart`.
 * Uses hardware-accelerated Haze blur (`20.dp`) with graceful fallback on older APIs.
 */
@Composable
fun FloatingGlassNavBar(
    selectedTab: BunkNavTab,
    onTabSelected: (BunkNavTab) -> Unit,
    hazeState: HazeState,
    modifier: Modifier = Modifier,
) {
    val colors = BunkTheme.colors
    val isDark = colors.isDark
    val view = LocalView.current
    val pillShape = RoundedCornerShape(40.dp)

    val glassBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF1E1E22).copy(alpha = 0.85f),
                Color(0xFF121214).copy(alpha = 0.70f),
            ),
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.82f),
                Color.White.copy(alpha = 0.60f),
            ),
        )
    }

    val fallbackColor = if (isDark) {
        Color(0xFF1A1A1E).copy(alpha = 0.92f)
    } else {
        Color.White.copy(alpha = 0.92f)
    }

    val borderColor = if (isDark) {
        Color.White.copy(alpha = 0.14f)
    } else {
        Color.White.copy(alpha = 0.75f)
    }

    val shadowColor = if (isDark) {
        Color.Black.copy(alpha = 0.50f)
    } else {
        Color.Black.copy(alpha = 0.12f)
    }

    val hazeStyle = remember(isDark) {
        HazeStyle(
            backgroundColor = Color.Transparent,
            tints = listOf(HazeTint(brush = glassBrush)),
            blurRadius = 20.dp,
            noiseFactor = 0f,
            fallbackTint = HazeTint(color = fallbackColor),
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .navigationBarsPadding()
            .padding(bottom = 6.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp)
                .shadow(
                    elevation = 16.dp,
                    shape = pillShape,
                    ambientColor = shadowColor,
                    spotColor = shadowColor,
                )
                .clip(pillShape)
                .hazeEffect(state = hazeState, style = hazeStyle) {
                    blurEnabled = HazeDefaults.blurEnabled()
                }
                .border(width = 1.2.dp, color = borderColor, shape = pillShape)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BunkNavTab.entries.forEach { tab ->
                val isActive = tab == selectedTab
                val horizontalPadding by animateDpAsState(
                    targetValue = if (isActive) 14.dp else 10.dp,
                    animationSpec = tween(durationMillis = 250, easing = NavEaseOutCubic),
                    label = "navItemPadding",
                )
                val pillBackground by animateColorAsState(
                    targetValue = when {
                        isActive && isDark -> colors.primary.copy(alpha = 0.22f)
                        isActive -> colors.primary.copy(alpha = 0.12f)
                        else -> Color.Transparent
                    },
                    animationSpec = tween(durationMillis = 250, easing = NavEaseOutCubic),
                    label = "navItemBg",
                )
                val contentColor = if (isActive) colors.primary else colors.outline

                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(pillBackground)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            view.performBunkHaptic(BunkHapticEffect.TAP)
                            onTabSelected(tab)
                        }
                        .padding(horizontal = horizontalPadding, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = contentColor,
                        modifier = Modifier.size(21.dp),
                    )
                    Spacer(modifier = Modifier.height(1.dp))
                    Text(
                        text = tab.label,
                        style = TextStyle(
                            fontFamily = InterFontFamily,
                            fontSize = 8.5.sp,
                            lineHeight = 9.5.sp,
                            fontWeight = if (isActive) FontWeight.Medium else FontWeight.Normal,
                            letterSpacing = 0.3.sp,
                            color = contentColor,
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                            lineHeightStyle = LineHeightStyle(
                                alignment = LineHeightStyle.Alignment.Center,
                                trim = LineHeightStyle.Trim.Both,
                            ),
                        ),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
