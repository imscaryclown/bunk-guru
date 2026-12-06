package com.bunkguru.app.core.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.bunkguru.app.core.local.entity.AttendanceResponseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceResponseDao {

    @Query("SELECT * FROM attendance_responses WHERE syncStatus != 'PENDING_DELETE'")
    fun observeActiveResponses(): Flow<List<AttendanceResponseEntity>>

    @Query("SELECT * FROM attendance_responses")
    suspend fun getAllResponses(): List<AttendanceResponseEntity>

    @Query("SELECT * FROM attendance_responses WHERE syncStatus != 'SYNCED'")
    suspend fun getPendingResponses(): List<AttendanceResponseEntity>

    @Query("SELECT * FROM attendance_responses WHERE slotId = :slotId AND date = :date LIMIT 1")
    suspend fun getBySlotAndDate(slotId: String, date: String): AttendanceResponseEntity?

    @Upsert
    suspend fun upsert(response: AttendanceResponseEntity)

    @Upsert
    suspend fun upsertAll(responses: List<AttendanceResponseEntity>)

    @Query("UPDATE attendance_responses SET id = :newId, createdAt = :createdAt, syncStatus = 'SYNCED' WHERE id = :oldId")
    suspend fun promoteLocalId(oldId: String, newId: String, createdAt: String)

    @Query("UPDATE attendance_responses SET syncStatus = 'SYNCED' WHERE id = :id")
    suspend fun markSynced(id: String)

    @Query("DELETE FROM attendance_responses WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM attendance_responses WHERE syncStatus = 'SYNCED' AND id NOT IN (:activeIds)")
    suspend fun deleteSyncedNotIn(activeIds: List<String>)

    @Query("DELETE FROM attendance_responses WHERE syncStatus = 'SYNCED'")
    suspend fun deleteAllSynced()

    @Query("DELETE FROM attendance_responses")
    suspend fun clearAll()
}
