package com.bunkguru.app.feature.dashboard

import com.bunkguru.app.core.ui.theme.BunkMotion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DashboardPhaseAndMotionTest {

    @Test
    fun `resolveDashboardRenderPhase maps unloaded, skeleton, and loaded states`() {
        assertEquals(
            DashboardRenderPhase.UNLOADED,
            resolveDashboardRenderPhase(isLoaded = false, showSkeleton = false),
        )
        assertEquals(
            DashboardRenderPhase.UNLOADED,
            resolveDashboardRenderPhase(isLoaded = false, showSkeleton = true),
        )
        assertEquals(
            DashboardRenderPhase.SKELETON,
            resolveDashboardRenderPhase(isLoaded = true, showSkeleton = true),
        )
        assertEquals(
            DashboardRenderPhase.CONTENT,
            resolveDashboardRenderPhase(isLoaded = true, showSkeleton = false),
        )
    }

    @Test
    fun `splash hold covers full 1070ms vector rise with settle beat`() {
        assertTrue(BunkMotion.SplashHoldMs > 1_070L)
        assertTrue(BunkMotion.SplashExitIrisMs > 0L)
        assertTrue(BunkMotion.SplashExitFadeMs > 0L)
        assertTrue(BunkMotion.HomeSkeletonDebounceMs > 0L)
    }
}
