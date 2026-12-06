package com.bunkguru.app.core.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.bunkguru.app.core.local.entity.ScheduleSlotEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ScheduleSlotDao {

    @Query("SELECT * FROM schedule_slots WHERE syncStatus != 'PENDING_DELETE' ORDER BY time ASC")
    fun observeActiveSlots(): Flow<List<ScheduleSlotEntity>>

    @Query("SELECT * FROM schedule_slots WHERE syncStatus != 'PENDING_DELETE' ORDER BY time ASC")
    suspend fun getActiveSlots(): List<ScheduleSlotEntity>

    @Query("SELECT * FROM schedule_slots")
    suspend fun getAllSlots(): List<ScheduleSlotEntity>

    @Query("SELECT * FROM schedule_slots WHERE syncStatus != 'SYNCED' ORDER BY time ASC")
    suspend fun getPendingSlots(): List<ScheduleSlotEntity>

    @Query("SELECT * FROM schedule_slots WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ScheduleSlotEntity?

    @Query("SELECT * FROM schedule_slots WHERE subjectId = :subjectId")
    suspend fun getBySubjectId(subjectId: String): List<ScheduleSlotEntity>

    @Query("UPDATE schedule_slots SET syncStatus = 'PENDING_DELETE' WHERE subjectId = :subjectId AND syncStatus != 'PENDING_CREATE'")
    suspend fun markPendingDeleteBySubjectId(subjectId: String)

    @Query("DELETE FROM schedule_slots WHERE subjectId = :subjectId AND syncStatus = 'PENDING_CREATE'")
    suspend fun deleteLocalCreatedBySubjectId(subjectId: String)

    @Upsert
    suspend fun upsert(slot: ScheduleSlotEntity)

    @Upsert
    suspend fun upsertAll(slots: List<ScheduleSlotEntity>)

    @Query("UPDATE schedule_slots SET id = :newId, createdAt = :createdAt, syncStatus = 'SYNCED' WHERE id = :oldId")
    suspend fun promoteLocalId(oldId: String, newId: String, createdAt: String)

    @Query("UPDATE schedule_slots SET syncStatus = 'SYNCED' WHERE id = :id")
    suspend fun markSynced(id: String)

    @Query("DELETE FROM schedule_slots WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM schedule_slots WHERE syncStatus = 'SYNCED' AND id NOT IN (:activeIds)")
    suspend fun deleteSyncedNotIn(activeIds: List<String>)

    @Query("DELETE FROM schedule_slots WHERE syncStatus = 'SYNCED'")
    suspend fun deleteAllSynced()

    @Query("DELETE FROM schedule_slots")
    suspend fun clearAll()
}
