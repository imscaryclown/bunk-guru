package com.bunkguru.app.core.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.bunkguru.app.core.local.SyncStatus

@Entity(
    tableName = "subjects",
    indices = [
        Index(value = ["userId"]),
        Index(value = ["syncStatus"]),
    ],
)
data class SubjectEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val name: String,
    val professor: String,
    val totalClasses: Int,
    val attendedClasses: Int,
    val hasPractical: Boolean,
    val isPracticalOnly: Boolean,
    val practicalTotal: Int,
    val practicalAttended: Int,
    val icon: String,
    val color: String,
    val createdAt: String,
    val syncStatus: SyncStatus = SyncStatus.SYNCED,
)
