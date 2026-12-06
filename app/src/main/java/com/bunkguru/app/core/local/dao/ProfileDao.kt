package com.bunkguru.app.core.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.bunkguru.app.core.local.entity.ProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {

    @Query("SELECT * FROM profiles LIMIT 1")
    fun observeProfile(): Flow<ProfileEntity?>

    @Query("SELECT * FROM profiles LIMIT 1")
    suspend fun getProfile(): ProfileEntity?

    @Query("SELECT * FROM profiles WHERE syncStatus != 'SYNCED' LIMIT 1")
    suspend fun getPendingProfile(): ProfileEntity?

    @Upsert
    suspend fun upsert(profile: ProfileEntity)

    @Query("UPDATE profiles SET syncStatus = 'SYNCED' WHERE id = :id")
    suspend fun markSynced(id: String)

    @Query("DELETE FROM profiles")
    suspend fun clearAll()
}
