package com.bunkguru.app.core.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.snap
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.bunkguru.app.core.ui.theme.BunkMotion
import com.bunkguru.app.core.ui.theme.rememberReducedMotion
import kotlinx.coroutines.delay

enum class ScreenLoadPhase {
    UNLOADED,
    SKELETON,
    CONTENT,
}

fun resolveScreenLoadPhase(
    isLoaded: Boolean,
    showSkeleton: Boolean,
): ScreenLoadPhase = when {
    !isLoaded -> ScreenLoadPhase.UNLOADED
    showSkeleton -> ScreenLoadPhase.SKELETON
    else -> ScreenLoadPhase.CONTENT
}

/**
 * Debounces hiding a loading skeleton so fast cache/sync updates do not flicker on screen.
 */
@Composable
fun rememberDebouncedSkeleton(showSkeleton: Boolean): Boolean {
    val reducedMotion = rememberReducedMotion()
    var showDebouncedSkeleton by remember { mutableStateOf(showSkeleton) }

    LaunchedEffect(showSkeleton, reducedMotion) {
        if (showSkeleton || reducedMotion) {
            showDebouncedSkeleton = showSkeleton
        } else if (showDebouncedSkeleton) {
            delay(BunkMotion.HomeSkeletonDebounceMs)
            showDebouncedSkeleton = false
        }
    }

    return showDebouncedSkeleton
}

/**
 * Smoothly transitions a screen body between unloaded placeholder, shimmer skeleton, and
 * hydrated content using the shared motion curves in [BunkMotion].
 */
@Composable
fun AnimatedScreenLoadContent(
    isLoaded: Boolean,
    showSkeleton: Boolean,
    modifier: Modifier = Modifier,
    label: String = "screenLoadTransition",
    skeletonContent: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    val reducedMotion = rememberReducedMotion()
    val debouncedSkeleton = rememberDebouncedSkeleton(showSkeleton)
    val phase = resolveScreenLoadPhase(
        isLoaded = isLoaded,
        showSkeleton = debouncedSkeleton,
    )

    if (phase == ScreenLoadPhase.UNLOADED) {
        Box(modifier = modifier)
        return
    }

    AnimatedContent(
        targetState = phase,
        transitionSpec = {
            if (reducedMotion) {
                fadeIn(snap()) togetherWith fadeOut(snap())
            } else {
                (fadeIn(BunkMotion.homeFadeInSpec()) +
                    scaleIn(
                        initialScale = 0.985f,
                        animationSpec = BunkMotion.homeFadeInSpec(),
                    )) togetherWith fadeOut(BunkMotion.homeFadeOutSpec())
            }
        },
        modifier = modifier,
        label = label,
    ) { renderPhase ->
        when (renderPhase) {
            ScreenLoadPhase.SKELETON -> skeletonContent()
            ScreenLoadPhase.CONTENT -> content()
            ScreenLoadPhase.UNLOADED -> Unit
        }
    }
}

