package com.bunkguru.app.feature.profile

import com.bunkguru.app.data.model.Profile
import com.bunkguru.app.data.model.SharedBatchData

data class ProfileUiState(
    val profile: Profile? = null,
    val authEmail: String = "",
    val darkModePreference: Boolean? = null,
    val isLoaded: Boolean = false,
    val showSkeleton: Boolean = false,
    val isUploadingAvatar: Boolean = false,
    val generatedShareCode: String = "",
    val isGeneratingCode: Boolean = false,
    val isLoadingShareCode: Boolean = false,
    val pendingBatchSync: SharedBatchData? = null,
    val isScanningAttendance: Boolean = false,
    val scanMessage: Pair<String, Boolean>? = null,
    val scannedAttendanceOverrides: Map<String, Pair<Int, Int>>? = null,
    val isCommittingBatch: Boolean = false,
    val successDialogStats: Pair<Int, Int>? = null,
    val subjectCount: Int = 0,
    val weeklySlotCount: Int = 0,
    val overallPercent: Double? = null,
    val isSyncing: Boolean = false,
    val isCloudConnected: Boolean = false,
) {
    val displayName: String
        get() = profile?.displayName?.takeIf { it.isNotBlank() }
            ?: authEmail.substringBefore('@').takeIf { it.isNotBlank() }
            ?: "Student"

    val effectiveEmail: String
        get() = profile?.email?.takeIf { it.isNotBlank() }
            ?: authEmail.takeIf { it.isNotBlank() }
            ?: "student@university.edu"

    val effectiveUniversity: String
        get() = profile?.university?.takeIf { it.isNotBlank() } ?: "Galgotias University"

    val effectiveDepartment: String
        get() = profile?.department?.takeIf { it.isNotBlank() } ?: "Computer Science"

    val effectiveYear: String
        get() = profile?.year?.takeIf { it.isNotBlank() } ?: "1st Year"
}
