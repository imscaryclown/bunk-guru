package com.bunkguru.app.feature.subjects

import com.bunkguru.app.data.model.ScheduleSlot
import com.bunkguru.app.data.model.Subject

data class SubjectsUiState(
    val subjects: List<Subject> = emptyList(),
    val isLoaded: Boolean = false,
    val showSkeleton: Boolean = false,
    val generatedShareCode: String = "",
    val isGeneratingCode: Boolean = false,
    val isLoadingShareCode: Boolean = false,
    val pendingBatchSync: PendingBatchSync? = null,
    val isCommittingBatch: Boolean = false,
    val successDialogStats: Pair<Int, Int>? = null, // (subjectCount, slotCount)
)

data class PendingBatchSync(
    val subjects: List<Subject>,
    val schedule: List<ScheduleSlot>,
)
