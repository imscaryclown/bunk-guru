package com.bunkguru.app.core.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bunkguru.app.core.domain.model.AttendanceStatus
import com.bunkguru.app.core.ui.theme.BunkPalette
import com.bunkguru.app.core.ui.theme.BunkTheme
import com.bunkguru.app.core.ui.theme.LocalLaunchReady
import com.bunkguru.app.core.ui.theme.rememberReducedMotion
import java.util.Locale

private val EaseOutCubic = CubicBezierEasing(0.215f, 0.61f, 0.355f, 1.0f)

/**
 * Animated circular progress indicator replicating `lib/widgets/attendance_ring.dart`.
 */
@Composable
fun AttendanceRing(
    percentage: Double,
    status: AttendanceStatus,
    modifier: Modifier = Modifier,
    size: Dp = 180.dp,
    strokeWidth: Dp = 14.dp,
    animateReady: Boolean = LocalLaunchReady.current,
) {
    val colors = BunkTheme.colors
    val reducedMotion = rememberReducedMotion() || LocalInspectionMode.current
    val clampedTarget = percentage.toFloat().coerceIn(0f, 100f)
    val animatedProgress = remember { Animatable(if (reducedMotion) clampedTarget else 0f) }

    LaunchedEffect(clampedTarget, animateReady, reducedMotion) {
        if (reducedMotion) {
            animatedProgress.snapTo(clampedTarget)
            return@LaunchedEffect
        }
        if (!animateReady) return@LaunchedEffect
        animatedProgress.animateTo(
            targetValue = clampedTarget,
            animationSpec = tween(durationMillis = 1000, easing = EaseOutCubic),
        )
    }

    val isLow = status == AttendanceStatus.DANGER || (percentage < 75.0 && percentage > 0.0)
    val statusColor = if (isLow) BunkPalette.RedText else BunkPalette.GreenText
    val label = if (isLow) "DANGER ZONE" else "ON TRACK"
    val gradientColors = if (isLow) {
        listOf(BunkPalette.RedGradientStart, BunkPalette.RedText)
    } else {
        listOf(BunkPalette.GreenBg, BunkPalette.GreenText)
    }
    val trackColor = colors.bgSurfaceVariant

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = strokeWidth.toPx()
            val radius = (this.size.minDimension - strokePx) / 2f
            val center = Offset(this.size.width / 2f, this.size.height / 2f)

            drawCircle(
                color = trackColor,
                radius = radius,
                center = center,
                style = Stroke(width = strokePx),
            )

            val currentPercent = animatedProgress.value
            if (currentPercent > 0f) {
                val arcTopLeft = Offset(center.x - radius, center.y - radius)
                val arcSize = Size(radius * 2f, radius * 2f)
                val sweepAngle = (currentPercent / 100f) * 360f
                val sweepBrush = Brush.sweepGradient(
                    0.0f to gradientColors[0],
                    0.92f to gradientColors[1],
                    1.0f to gradientColors[0],
                    center = center,
                )

                // Rotate -90 deg so sweep gradient starts cleanly at 12 o'clock.
                rotate(degrees = -90f, pivot = center) {
                    drawArc(
                        brush = sweepBrush,
                        startAngle = 0f,
                        sweepAngle = sweepAngle,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round),
                    )
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = String.format(Locale.US, "%.2f%%", percentage),
                style = MaterialTheme.typography.displayLarge.copy(
                    color = statusColor,
                    fontWeight = FontWeight.Medium,
                    fontSize = (size.value * 0.16f).sp,
                    lineHeight = (size.value * 0.19f).sp,
                ),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    color = colors.textMuted,
                    letterSpacing = 1.5.sp,
                    fontSize = (size.value * 0.06f).sp,
                ),
            )
        }
    }
}
