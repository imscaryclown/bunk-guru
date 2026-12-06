package com.bunkguru.app.core.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.bunkguru.app.core.ui.theme.BunkTheme
import com.bunkguru.app.core.ui.theme.rememberReducedMotion

/**
 * Animated shimmer skeleton placeholder matching `lib/widgets/skeleton_loader.dart`.
 */
@Composable
fun SkeletonLoader(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 8.dp,
) {
    val colors = BunkTheme.colors
    if (rememberReducedMotion()) {
        Box(
            modifier = modifier
                .clip(RoundedCornerShape(cornerRadius))
                .background(colors.skeletonBase),
        )
        return
    }
    val transition = rememberInfiniteTransition(label = "skeletonShimmer")
    val shimmerOffset by transition.animateFloat(
        initialValue = -1f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmerOffset",
    )

    val shimmerBrush = Brush.linearGradient(
        colors = listOf(
            colors.skeletonBase,
            colors.skeletonHighlight,
            colors.skeletonBase,
        ),
        start = Offset(shimmerOffset * 300f, shimmerOffset * 300f),
        end = Offset((shimmerOffset + 1f) * 300f, (shimmerOffset + 1f) * 300f),
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(shimmerBrush),
    )
}

@Composable
fun SkeletonLoader(
    width: Dp,
    height: Dp,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 8.dp,
) {
    SkeletonLoader(
        modifier = modifier
            .width(width)
            .height(height),
        cornerRadius = cornerRadius,
    )
}
