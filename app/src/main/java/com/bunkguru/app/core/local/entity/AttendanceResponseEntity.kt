package com.bunkguru.app.core.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.bunkguru.app.core.local.SyncStatus

@Entity(
    tableName = "attendance_responses",
    foreignKeys = [
        ForeignKey(
            entity = ScheduleSlotEntity::class,
            parentColumns = ["id"],
            childColumns = ["slotId"],
            onDelete = ForeignKey.CASCADE,
            onUpdate = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["userId"]),
        Index(value = ["slotId"]),
        Index(value = ["date"]),
        Index(value = ["slotId", "date"], unique = true),
        Index(value = ["syncStatus"]),
    ],
)
data class AttendanceResponseEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val slotId: String,
    val date: String,
    val lectureHappened: Boolean,
    val attended: Boolean,
    val createdAt: String,
    val syncStatus: SyncStatus = SyncStatus.SYNCED,
)
