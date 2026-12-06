package com.bunkguru.app.core.domain.math

import com.bunkguru.app.core.domain.model.AttendanceStatus
import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Pure domain attendance math matching `lib/core/utils/attendance_math.dart`.
 * The threshold defaults to 0.75 (75%) and is parameterized for custom targets.
 * Uses exact decimal arithmetic for threshold inequalities/floors/ceils to avoid IEEE-754 drift.
 */
object AttendanceMath {

    const val DEFAULT_THRESHOLD: Double = 0.75

    fun currentPercent(attended: Int, total: Int): Double {
        if (total <= 0) return 0.0
        return (attended.toDouble() / total.toDouble()) * 100.0
    }

    /**
     * Maximum classes you can skip while staying at or above [threshold].
     */
    fun safeBunks(
        attended: Int,
        total: Int,
        threshold: Double = DEFAULT_THRESHOLD,
    ): Int {
        if (total <= 0 || threshold <= 0.0 || threshold >= 1.0) return 0
        val t = BigDecimal.valueOf(threshold)
        val a = BigDecimal.valueOf(attended.toLong())
        val n = BigDecimal.valueOf(total.toLong())
        val surplus = a.subtract(t.multiply(n))
        if (surplus <= BigDecimal.ZERO) return 0
        return surplus.divide(t, 0, RoundingMode.FLOOR).toInt().coerceAtLeast(0)
    }

    /**
     * Minimum consecutive classes to attend to reach [threshold].
     */
    fun requiredClasses(
        attended: Int,
        total: Int,
        threshold: Double = DEFAULT_THRESHOLD,
    ): Int {
        if (total <= 0 || threshold <= 0.0 || threshold >= 1.0) return 0
        val t = BigDecimal.valueOf(threshold)
        val a = BigDecimal.valueOf(attended.toLong())
        val n = BigDecimal.valueOf(total.toLong())
        val deficit = t.multiply(n).subtract(a)
        if (deficit <= BigDecimal.ZERO) return 0
        val gap = BigDecimal.ONE.subtract(t)
        return deficit.divide(gap, 0, RoundingMode.CEILING).toInt().coerceAtLeast(0)
    }

    /**
     * Status: `SAFE` when total <= 0 or attended / total >= threshold, otherwise `DANGER`.
     */
    fun getStatus(
        attended: Int,
        total: Int,
        threshold: Double = DEFAULT_THRESHOLD,
    ): AttendanceStatus {
        if (total <= 0) return AttendanceStatus.SAFE
        val t = BigDecimal.valueOf(threshold)
        val a = BigDecimal.valueOf(attended.toLong())
        val n = BigDecimal.valueOf(total.toLong())
        return if (a >= t.multiply(n)) {
            AttendanceStatus.SAFE
        } else {
            AttendanceStatus.DANGER
        }
    }

    fun getStatusLabel(status: AttendanceStatus): String = when (status) {
        AttendanceStatus.SAFE,
        AttendanceStatus.WARNING,
        -> "ON TRACK"
        AttendanceStatus.DANGER -> "DANGER ZONE"
    }

    fun getStatusMessage(
        attended: Int,
        total: Int,
        threshold: Double = DEFAULT_THRESHOLD,
    ): String {
        return when (getStatus(attended, total, threshold)) {
            AttendanceStatus.SAFE,
            AttendanceStatus.WARNING,
            -> {
                val bunks = safeBunks(attended, total, threshold)
                "You can skip $bunks class${if (bunks != 1) "es" else ""} safely"
            }

            AttendanceStatus.DANGER -> {
                val needed = requiredClasses(attended, total, threshold)
                val targetPct = (threshold * 100.0).toInt()
                "Attend next $needed class${if (needed != 1) "es" else ""} to reach $targetPct%"
            }
        }
    }
}
