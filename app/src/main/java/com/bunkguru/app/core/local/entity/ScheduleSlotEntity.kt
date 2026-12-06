package com.bunkguru.app.core.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.bunkguru.app.core.local.SyncStatus

@Entity(
    tableName = "schedule_slots",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE,
            onUpdate = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["userId"]),
        Index(value = ["subjectId"]),
        Index(value = ["dayOfWeek"]),
        Index(value = ["syncStatus"]),
    ],
)
data class ScheduleSlotEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val subjectId: String,
    val dayOfWeek: Int,
    val time: String,
    val endTime: String,
    val slotType: String,
    val room: String,
    val createdAt: String,
    val syncStatus: SyncStatus = SyncStatus.SYNCED,
)
