package com.bunkguru.app.core.ui.components

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View

/**
 * Semantic tactile feedback profiles mapped cleanly to Android [HapticFeedbackConstants]
 * with API-level fallbacks so interactions feel crisp across Android 8.0–15+ hardware.
 */
enum class BunkHapticEffect {
    TAP,
    TICK,
    SLIDER_STEP,
    TOGGLE_ON,
    TOGGLE_OFF,
    CONFIRM,
    REJECT,
}

internal fun resolveHapticConstant(
    effect: BunkHapticEffect,
    sdkInt: Int = Build.VERSION.SDK_INT,
): Int = when (effect) {
    BunkHapticEffect.TAP -> HapticFeedbackConstants.KEYBOARD_TAP
    BunkHapticEffect.TICK -> HapticFeedbackConstants.CLOCK_TICK
    BunkHapticEffect.SLIDER_STEP -> if (sdkInt >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        HapticFeedbackConstants.SEGMENT_FREQUENT_TICK
    } else {
        HapticFeedbackConstants.CLOCK_TICK
    }
    BunkHapticEffect.TOGGLE_ON -> if (sdkInt >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        HapticFeedbackConstants.TOGGLE_ON
    } else {
        HapticFeedbackConstants.KEYBOARD_TAP
    }
    BunkHapticEffect.TOGGLE_OFF -> if (sdkInt >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        HapticFeedbackConstants.TOGGLE_OFF
    } else {
        HapticFeedbackConstants.CLOCK_TICK
    }
    BunkHapticEffect.CONFIRM -> if (sdkInt >= Build.VERSION_CODES.R) {
        HapticFeedbackConstants.CONFIRM
    } else {
        HapticFeedbackConstants.KEYBOARD_TAP
    }
    BunkHapticEffect.REJECT -> if (sdkInt >= Build.VERSION_CODES.R) {
        HapticFeedbackConstants.REJECT
    } else {
        HapticFeedbackConstants.LONG_PRESS
    }
}

fun View.performBunkHaptic(effect: BunkHapticEffect) {
    performHapticFeedback(resolveHapticConstant(effect))
}
