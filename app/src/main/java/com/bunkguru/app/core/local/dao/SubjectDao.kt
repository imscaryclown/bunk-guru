package com.bunkguru.app.core.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.bunkguru.app.core.local.entity.SubjectEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SubjectDao {

    @Query("SELECT * FROM subjects WHERE syncStatus != 'PENDING_DELETE' ORDER BY createdAt ASC")
    fun observeActiveSubjects(): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM subjects WHERE syncStatus != 'PENDING_DELETE' ORDER BY createdAt ASC")
    suspend fun getActiveSubjects(): List<SubjectEntity>

    @Query("SELECT * FROM subjects")
    suspend fun getAllSubjects(): List<SubjectEntity>

    @Query("SELECT * FROM subjects WHERE syncStatus != 'SYNCED' ORDER BY createdAt ASC")
    suspend fun getPendingSubjects(): List<SubjectEntity>

    @Query("SELECT * FROM subjects WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): SubjectEntity?

    @Upsert
    suspend fun upsert(subject: SubjectEntity)

    @Upsert
    suspend fun upsertAll(subjects: List<SubjectEntity>)

    @Query("UPDATE subjects SET id = :newId, createdAt = :createdAt, syncStatus = 'SYNCED' WHERE id = :oldId")
    suspend fun promoteLocalId(oldId: String, newId: String, createdAt: String)

    @Query("UPDATE subjects SET syncStatus = 'SYNCED' WHERE id = :id")
    suspend fun markSynced(id: String)

    @Query("DELETE FROM subjects WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM subjects WHERE syncStatus = 'SYNCED' AND id NOT IN (:activeIds)")
    suspend fun deleteSyncedNotIn(activeIds: List<String>)

    @Query("DELETE FROM subjects WHERE syncStatus = 'SYNCED'")
    suspend fun deleteAllSynced()

    @Query("DELETE FROM subjects")
    suspend fun clearAll()
}
