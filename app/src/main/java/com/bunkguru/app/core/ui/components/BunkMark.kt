package com.bunkguru.app.core.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.bunkguru.app.core.ui.theme.BunkGuruTheme
import com.bunkguru.app.core.ui.theme.BunkTheme
import com.bunkguru.app.core.ui.theme.LocalLaunchReady
import com.bunkguru.app.core.ui.theme.rememberReducedMotion
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.sin

private const val VIEW_MIN_X = 89f
private const val VIEW_MIN_Y = 92f
private const val VIEW_W = 110f
private const val VIEW_H = 94f
private const val BOUNCE_CYCLE_SECONDS = 0.92f

private const val CAP_PATH_DATA =
    "M141.72,97.02 Q144.00,96.00 146.28,97.02 L166.94,106.22 Q168.31,106.83 167.25,107.89 " +
        "L142.06,133.08 Q140.50,134.64 138.94,133.08 L129.18,123.32 " +
        "C124.94,119.08 118.58,125.44 122.82,129.68 L138.24,145.10 " +
        "Q140.50,147.36 142.76,145.10 L176.05,111.81 Q177.11,110.75 178.48,111.36 " +
        "L194.89,118.67 Q199.00,120.50 194.91,122.37 L175.00,131.50 L175.00,143.00 " +
        "Q175.00,146.50 171.75,147.81 L147.25,157.69 Q144.00,159.00 140.75,157.69 " +
        "L116.25,147.81 Q113.00,146.50 113.00,143.00 L113.00,131.50 L93.09,122.37 " +
        "Q89.00,120.50 93.11,118.67 Z"

private const val TASSEL_PATH_DATA =
    "M98.74,123.30 Q99.20,123.50 99.20,124.00 L99.20,139.50 " +
        "Q99.20,140.50 99.41,141.48 L101.42,150.74 Q101.80,152.50 100.00,152.50 " +
        "L95.00,152.50 Q93.20,152.50 93.58,150.74 L95.59,141.48 " +
        "Q95.80,140.50 95.80,139.50 L95.80,122.50 Q95.80,122.00 96.26,122.20 Z"

private const val BOOK_UPPER_PATH_DATA =
    "M99.50,165.00 C112.50,158.50 129.00,159.00 144.00,169.50 " +
        "C159.00,159.00 175.50,158.50 188.50,165.00 C191.60,165.60 191.60,169.80 188.50,170.40 " +
        "C175.50,163.90 159.00,164.40 144.00,174.90 C129.00,164.40 112.50,163.90 99.50,170.40 " +
        "C96.39,169.80 96.39,165.60 99.50,165.00 Z"

private const val BOOK_LOWER_PATH_DATA =
    "M93.50,175.00 C106.50,168.50 129.00,169.00 144.00,180.50 " +
        "C159.00,169.00 181.50,168.50 194.50,175.00 C197.60,175.60 197.60,179.80 194.50,180.40 " +
        "C181.50,173.90 159.00,174.40 144.00,185.90 C129.00,174.40 106.50,173.90 93.50,180.40 " +
        "C90.39,179.80 90.39,175.60 93.50,175.00 Z"

private val ParsedCapPath: Path by lazy { PathParser().parsePathString(CAP_PATH_DATA).toPath() }
private val ParsedTasselPath: Path by lazy { PathParser().parsePathString(TASSEL_PATH_DATA).toPath() }
private val ParsedBookUpperPath: Path by lazy { PathParser().parsePathString(BOOK_UPPER_PATH_DATA).toPath() }
private val ParsedBookLowerPath: Path by lazy { PathParser().parsePathString(BOOK_LOWER_PATH_DATA).toPath() }

/**
 * Living Compose counterpart to Bunk Guru's splash mark: sweeps a brief gleam across the
 * graduation cap and book on arrival (echoing the splash sweep), gently lifts and pulses while
 * syncing/refreshing, and settles with a subtle spring + final gleam when loading completes.
 */
@Composable
fun BunkMark(
    isLoading: Boolean,
    modifier: Modifier = Modifier,
    height: Dp = 28.dp,
) {
    val isDark = BunkTheme.colors.isDark
    val reducedMotion = rememberReducedMotion() || LocalInspectionMode.current
    val launchReady = LocalLaunchReady.current

    val startColor = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
    val endColor = if (isDark) Color(0xFFC084FC) else Color(0xFF9333EA)

    val clock = remember { mutableFloatStateOf(0f) }
    var pulsing by remember { mutableStateOf(false) }
    var releasedLift by remember { mutableFloatStateOf(0f) }
    val settle = remember { Animatable(1f) }
    val gleam = remember { Animatable(-1f) }

    LaunchedEffect(isLoading, reducedMotion) {
        if (reducedMotion) {
            pulsing = false
            settle.snapTo(1f)
            gleam.snapTo(-1f)
        } else if (isLoading) {
            settle.snapTo(1f)
            pulsing = true
            val startNanos = withFrameNanos { it }
            while (true) {
                clock.floatValue = (withFrameNanos { it } - startNanos) / 1_000_000_000f
            }
        } else if (pulsing) {
            releasedLift = capLiftAmount(clock.floatValue)
            pulsing = false
            settle.snapTo(0f)
            launch {
                gleam.snapTo(0f)
                gleam.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
                gleam.snapTo(-1f)
            }
            settle.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 280f))
        }
    }

    // Echo the splash light sweep shortly after the iris clears.
    LaunchedEffect(launchReady, reducedMotion) {
        if (reducedMotion || !launchReady) return@LaunchedEffect
        delay(280)
        gleam.snapTo(0f)
        gleam.animateTo(1f, tween(1_000, easing = FastOutSlowInEasing))
        gleam.snapTo(-1f)
    }

    Canvas(
        modifier = modifier
            .height(height)
            .aspectRatio(VIEW_W / VIEW_H)
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen },
    ) {
        val sx = size.width / VIEW_W
        val sy = size.height / VIEW_H
        val alpha = if (reducedMotion && isLoading) 0.65f else 1f
        val liftFraction = when {
            reducedMotion -> 0f
            pulsing -> capLiftAmount(clock.floatValue)
            settle.isRunning -> lerp(releasedLift, 0f, settle.value)
            else -> 0f
        }
        val sweep = when {
            gleam.value >= 0f -> gleam.value
            pulsing -> (clock.floatValue / 1.4f) % 1f
            else -> -1f
        }

        val fillBrush = Brush.linearGradient(
            colors = listOf(startColor.copy(alpha = alpha), endColor.copy(alpha = alpha)),
            start = Offset(0f, 0f),
            end = Offset(size.width, size.height),
        )

        withTransform({
            scale(sx, sy, pivot = Offset.Zero)
            translate(-VIEW_MIN_X, -VIEW_MIN_Y)
        }) {
            drawPath(ParsedBookUpperPath, brush = fillBrush)
            drawPath(ParsedBookLowerPath, brush = fillBrush)
            withTransform({
                translate(left = 0f, top = -liftFraction * 4.5f)
            }) {
                drawPath(ParsedCapPath, brush = fillBrush)
                drawPath(ParsedTasselPath, brush = fillBrush)
            }
        }

        if (sweep in 0f..1f) {
            val x = lerp(-0.45f, 1.45f, sweep) * size.width
            val shineBrush = Brush.linearGradient(
                0f to Color.Transparent,
                0.5f to Color.White.copy(alpha = if (isDark) 0.60f else 0.45f),
                1f to Color.Transparent,
                start = Offset(x - size.width * 0.24f, size.height),
                end = Offset(x + size.width * 0.24f, 0f),
            )
            drawRect(brush = shineBrush, blendMode = BlendMode.SrcAtop)
        }
    }
}

private fun capLiftAmount(seconds: Float): Float {
    val wave = 0.5f - 0.5f * sin(2f * PI.toFloat() * seconds / BOUNCE_CYCLE_SECONDS + PI.toFloat() / 2f)
    return wave * min(1f, seconds / 0.25f)
}

@Preview(showBackground = true)
@Composable
private fun BunkMarkLightPreview() {
    BunkGuruTheme(darkTheme = false) {
        BunkMark(isLoading = false, height = 48.dp)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF191C1E)
@Composable
private fun BunkMarkDarkPreview() {
    BunkGuruTheme(darkTheme = true) {
        BunkMark(isLoading = false, height = 48.dp)
    }
}
