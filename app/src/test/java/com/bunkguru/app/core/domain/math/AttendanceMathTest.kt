package com.bunkguru.app.core.domain.math

import com.bunkguru.app.core.domain.model.AttendanceStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class AttendanceMathTest {

    @Test
    fun `currentPercent handles zero and normal ratios`() {
        assertEquals(0.0, AttendanceMath.currentPercent(0, 0), 0.0001)
        assertEquals(0.0, AttendanceMath.currentPercent(2, -1), 0.0001)
        assertEquals(75.0, AttendanceMath.currentPercent(3, 4), 0.0001)
        assertEquals(82.5, AttendanceMath.currentPercent(33, 40), 0.0001)
    }

    @Test
    fun `safeBunks matches exact 75 percent floor formula`() {
        assertEquals(0, AttendanceMath.safeBunks(0, 0))
        assertEquals(0, AttendanceMath.safeBunks(2, 4))
        assertEquals(0, AttendanceMath.safeBunks(3, 4))
        assertEquals(0, AttendanceMath.safeBunks(15, 20))
        assertEquals(1, AttendanceMath.safeBunks(16, 20))
        assertEquals(2, AttendanceMath.safeBunks(9, 10))
        assertEquals(8, AttendanceMath.safeBunks(40, 45))
    }

    @Test
    fun `requiredClasses matches exact 75 percent ceil formula`() {
        assertEquals(0, AttendanceMath.requiredClasses(0, 0))
        assertEquals(0, AttendanceMath.requiredClasses(3, 4))
        assertEquals(0, AttendanceMath.requiredClasses(9, 10))
        assertEquals(3, AttendanceMath.requiredClasses(0, 1))
        assertEquals(2, AttendanceMath.requiredClasses(1, 2))
        assertEquals(4, AttendanceMath.requiredClasses(2, 4))
        assertEquals(8, AttendanceMath.requiredClasses(10, 16))
    }

    @Test
    fun `custom threshold parameter adjusts bunks and required classes`() {
        assertEquals(0, AttendanceMath.safeBunks(8, 10, threshold = 0.80))
        assertEquals(1, AttendanceMath.safeBunks(9, 10, threshold = 0.80))
        assertEquals(5, AttendanceMath.safeBunks(16, 15, threshold = 0.80))
        assertEquals(5, AttendanceMath.requiredClasses(7, 10, threshold = 0.80))
    }

    @Test
    fun `status labels and messages match Flutter copy`() {
        assertEquals(AttendanceStatus.SAFE, AttendanceMath.getStatus(0, 0))
        assertEquals(AttendanceStatus.SAFE, AttendanceMath.getStatus(15, 20))
        assertEquals(AttendanceStatus.DANGER, AttendanceMath.getStatus(14, 20))

        assertEquals("ON TRACK", AttendanceMath.getStatusLabel(AttendanceStatus.SAFE))
        assertEquals("ON TRACK", AttendanceMath.getStatusLabel(AttendanceStatus.WARNING))
        assertEquals("DANGER ZONE", AttendanceMath.getStatusLabel(AttendanceStatus.DANGER))

        assertEquals("You can skip 1 class safely", AttendanceMath.getStatusMessage(16, 20))
        assertEquals("You can skip 2 classes safely", AttendanceMath.getStatusMessage(9, 10))
        assertEquals("Attend next 1 class to reach 75%", AttendanceMath.getStatusMessage(2, 3))
        assertEquals("Attend next 2 classes to reach 75%", AttendanceMath.getStatusMessage(1, 2))
    }
}
