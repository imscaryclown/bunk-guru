package com.bunkguru.app.core.domain.model

/**
 * Overall or per-subject attendance health state based on the 75% threshold rule.
 */
enum class AttendanceStatus {
    SAFE,
    WARNING,
    DANGER,
}
