package com.bunkguru.app.core.ui.theme

import android.animation.ValueAnimator
import android.content.Context
import android.provider.Settings
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

/**
 * Shared motion timings, curves, and reduced-motion utilities across Bunk Guru.
 */
object BunkMotion {
    /** Total minimum splash hold so the 1070ms rising emblem + 180ms settle beat completes cleanly. */
    const val SplashHoldMs = 1_250L

    /** Fallback splash fade duration when system animations are turned off. */
    const val SplashExitFadeMs = 160L

    /** Radial iris reveal duration when transitioning from the system splash into the app. */
    const val SplashExitIrisMs = 700L

    /** Short settle buffer so fast cache syncs do not flicker the Home skeleton. */
    const val HomeSkeletonDebounceMs = 180L

    /** Smooth crossfade between Dashboard skeleton and loaded Home content. */
    const val HomeCrossfadeInMs = 320
    const val HomeCrossfadeOutMs = 200

    /** Staggered entrance rhythm for initial Dashboard cards. */
    const val HomeCardEntranceMs = 420
    const val HomeCardStaggerMs = 70L

    /** Standard fast/medium/emphasized curves matching Melo's calm deceleration feel. */
    val GentleEasing: Easing = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)
    val StandardEasing: Easing = FastOutSlowInEasing

    fun <T> homeFadeInSpec(): FiniteAnimationSpec<T> =
        tween(durationMillis = HomeCrossfadeInMs, easing = GentleEasing)

    fun <T> homeFadeOutSpec(): FiniteAnimationSpec<T> =
        tween(durationMillis = HomeCrossfadeOutMs, easing = GentleEasing)

    fun <T> homeEntranceSpec(): FiniteAnimationSpec<T> =
        tween(durationMillis = HomeCardEntranceMs, easing = StandardEasing)

    /** Returns [spec] normally, or an instant [snap] cut when animations are disabled. */
    @Composable
    @ReadOnlyComposable
    fun <T> orCut(spec: FiniteAnimationSpec<T>): FiniteAnimationSpec<T> =
        if (rememberReducedMotion()) snap() else spec

    fun isReducedMotionEnabled(context: Context): Boolean {
        if (!ValueAnimator.areAnimatorsEnabled()) return true
        val scale = runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            )
        }.getOrDefault(1f)
        return scale == 0f
    }
}

val LocalReducedMotion = staticCompositionLocalOf { false }

/** True once the splash exit transition has handed off to the app UI. */
val LocalLaunchReady = staticCompositionLocalOf { true }

@Composable
@ReadOnlyComposable
fun rememberReducedMotion(): Boolean {
    if (LocalReducedMotion.current) return true
    val context = LocalContext.current
    return BunkMotion.isReducedMotionEnabled(context)
}
