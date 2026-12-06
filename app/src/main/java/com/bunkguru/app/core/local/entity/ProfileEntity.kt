package com.bunkguru.app.core.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.bunkguru.app.core.local.SyncStatus

@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey
    val id: String,
    val displayName: String,
    val email: String,
    val department: String,
    val university: String,
    val year: String,
    val avatarUrl: String,
    val syncStatus: SyncStatus = SyncStatus.SYNCED,
)
