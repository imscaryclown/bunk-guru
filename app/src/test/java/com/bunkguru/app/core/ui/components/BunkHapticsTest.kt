package com.bunkguru.app.core.ui.components

import android.os.Build
import android.view.HapticFeedbackConstants
import org.junit.Assert.assertEquals
import org.junit.Test

class BunkHapticsTest {

    @Test
    fun `resolveHapticConstant uses modern Android feedback constants on API 34+`() {
        assertEquals(
            HapticFeedbackConstants.KEYBOARD_TAP,
            resolveHapticConstant(BunkHapticEffect.TAP, Build.VERSION_CODES.UPSIDE_DOWN_CAKE),
        )
        assertEquals(
            HapticFeedbackConstants.CLOCK_TICK,
            resolveHapticConstant(BunkHapticEffect.TICK, Build.VERSION_CODES.UPSIDE_DOWN_CAKE),
        )
        assertEquals(
            HapticFeedbackConstants.SEGMENT_FREQUENT_TICK,
            resolveHapticConstant(BunkHapticEffect.SLIDER_STEP, Build.VERSION_CODES.UPSIDE_DOWN_CAKE),
        )
        assertEquals(
            HapticFeedbackConstants.TOGGLE_ON,
            resolveHapticConstant(BunkHapticEffect.TOGGLE_ON, Build.VERSION_CODES.UPSIDE_DOWN_CAKE),
        )
        assertEquals(
            HapticFeedbackConstants.TOGGLE_OFF,
            resolveHapticConstant(BunkHapticEffect.TOGGLE_OFF, Build.VERSION_CODES.UPSIDE_DOWN_CAKE),
        )
        assertEquals(
            HapticFeedbackConstants.CONFIRM,
            resolveHapticConstant(BunkHapticEffect.CONFIRM, Build.VERSION_CODES.UPSIDE_DOWN_CAKE),
        )
        assertEquals(
            HapticFeedbackConstants.REJECT,
            resolveHapticConstant(BunkHapticEffect.REJECT, Build.VERSION_CODES.UPSIDE_DOWN_CAKE),
        )
    }

    @Test
    fun `resolveHapticConstant uses Android R confirm and reject with safe slider fallback on API 30-33`() {
        assertEquals(
            HapticFeedbackConstants.CLOCK_TICK,
            resolveHapticConstant(BunkHapticEffect.SLIDER_STEP, Build.VERSION_CODES.R),
        )
        assertEquals(
            HapticFeedbackConstants.KEYBOARD_TAP,
            resolveHapticConstant(BunkHapticEffect.TOGGLE_ON, Build.VERSION_CODES.R),
        )
        assertEquals(
            HapticFeedbackConstants.CLOCK_TICK,
            resolveHapticConstant(BunkHapticEffect.TOGGLE_OFF, Build.VERSION_CODES.R),
        )
        assertEquals(
            HapticFeedbackConstants.CONFIRM,
            resolveHapticConstant(BunkHapticEffect.CONFIRM, Build.VERSION_CODES.R),
        )
        assertEquals(
            HapticFeedbackConstants.REJECT,
            resolveHapticConstant(BunkHapticEffect.REJECT, Build.VERSION_CODES.R),
        )
    }

    @Test
    fun `resolveHapticConstant falls back cleanly below Android R`() {
        assertEquals(
            HapticFeedbackConstants.CLOCK_TICK,
            resolveHapticConstant(BunkHapticEffect.SLIDER_STEP, Build.VERSION_CODES.O),
        )
        assertEquals(
            HapticFeedbackConstants.KEYBOARD_TAP,
            resolveHapticConstant(BunkHapticEffect.CONFIRM, Build.VERSION_CODES.O),
        )
        assertEquals(
            HapticFeedbackConstants.LONG_PRESS,
            resolveHapticConstant(BunkHapticEffect.REJECT, Build.VERSION_CODES.O),
        )
    }
}
