package com.bunkguru.app.data.model

import com.bunkguru.app.core.local.SyncStatus

data class Profile(
    val id: String,
    val displayName: String = "Student",
    val email: String = "",
    val department: String = "",
    val university: String = "Galgotias University",
    val year: String = "1st Year",
    val avatarUrl: String = "",
    val syncStatus: SyncStatus = SyncStatus.SYNCED,
)

data class Subject(
    val id: String,
    val userId: String,
    val name: String = "Untitled Subject",
    val professor: String = "",
    val totalClasses: Int = 0,
    val attendedClasses: Int = 0,
    val hasPractical: Boolean = false,
    val isPracticalOnly: Boolean = false,
    val practicalTotal: Int = 0,
    val practicalAttended: Int = 0,
    val icon: String = "school",
    val color: String = "primary",
    val createdAt: String = "",
    val syncStatus: SyncStatus = SyncStatus.SYNCED,
) {
    val isPending: Boolean
        get() = syncStatus != SyncStatus.SYNCED

    val combinedTotal: Int
        get() = totalClasses + practicalTotal

    val combinedAttended: Int
        get() = attendedClasses + practicalAttended
}

data class ScheduleSlot(
    val id: String,
    val userId: String,
    val subjectId: String,
    val dayOfWeek: Int, // 0=Mon ... 6=Sun
    val time: String = "09:00",
    val endTime: String = "10:00",
    val slotType: String = "theory", // "theory" or "practical"
    val room: String = "",
    val createdAt: String = "",
    val syncStatus: SyncStatus = SyncStatus.SYNCED,
) {
    val isPending: Boolean
        get() = syncStatus != SyncStatus.SYNCED
}

data class AttendanceResponse(
    val id: String,
    val userId: String,
    val slotId: String,
    val date: String, // YYYY-MM-DD
    val lectureHappened: Boolean = true,
    val attended: Boolean = false,
    val createdAt: String = "",
    val syncStatus: SyncStatus = SyncStatus.SYNCED,
)

data class SharedBatchData(
    val subjects: List<Subject>,
    val schedule: List<ScheduleSlot>,
)
