package com.bunkguru.app.core.local

import androidx.room.TypeConverter

/**
 * Offline-first synchronization state tracked per local Room record.
 */
enum class SyncStatus {
    SYNCED,
    PENDING_CREATE,
    PENDING_UPDATE,
    PENDING_DELETE,
}

class Converters {
    @TypeConverter
    fun fromSyncStatus(status: SyncStatus): String = status.name

    @TypeConverter
    fun toSyncStatus(raw: String): SyncStatus =
        runCatching { SyncStatus.valueOf(raw) }.getOrDefault(SyncStatus.SYNCED)
}
