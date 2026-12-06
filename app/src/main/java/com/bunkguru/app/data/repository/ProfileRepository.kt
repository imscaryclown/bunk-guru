package com.bunkguru.app.data.repository

import com.bunkguru.app.core.common.AppResult
import com.bunkguru.app.core.common.IoDispatcher
import com.bunkguru.app.core.datastore.UserPreferencesDataStore
import com.bunkguru.app.core.local.SyncStatus
import com.bunkguru.app.core.local.dao.ProfileDao
import com.bunkguru.app.core.local.entity.ProfileEntity
import com.bunkguru.app.core.network.SupabaseDataSource
import com.bunkguru.app.core.sync.CloudSyncEngine
import com.bunkguru.app.core.sync.SyncScheduler
import com.bunkguru.app.data.model.Profile
import com.bunkguru.app.data.model.toDomain
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withContext

@Singleton
class ProfileRepository @Inject constructor(
    private val profileDao: ProfileDao,
    private val supabase: SupabaseDataSource,
    private val preferences: UserPreferencesDataStore,
    private val syncEngine: CloudSyncEngine,
    private val syncScheduler: SyncScheduler,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {
    private sealed interface ProfileCacheEntry {
        data object Loading : ProfileCacheEntry
        data class Loaded(val profile: Profile?) : ProfileCacheEntry
    }

    private sealed interface DarkModeCacheEntry {
        data object Loading : DarkModeCacheEntry
        data class Loaded(val isDark: Boolean?) : DarkModeCacheEntry
    }

    private val repoScope = CoroutineScope(SupervisorJob() + ioDispatcher)

    private val profileCacheState: StateFlow<ProfileCacheEntry> = profileDao.observeProfile()
        .map { entity -> ProfileCacheEntry.Loaded(entity?.toDomain()) as ProfileCacheEntry }
        .stateIn(
            scope = repoScope,
            started = SharingStarted.Eagerly,
            initialValue = ProfileCacheEntry.Loading,
        )

    private val darkModeCacheState: StateFlow<DarkModeCacheEntry> = preferences.isDarkModeFlow
        .map { isDark -> DarkModeCacheEntry.Loaded(isDark) as DarkModeCacheEntry }
        .stateIn(
            scope = repoScope,
            started = SharingStarted.Eagerly,
            initialValue = DarkModeCacheEntry.Loading,
        )

    val isProfileCacheReady: Flow<Boolean> = profileCacheState
        .map { it is ProfileCacheEntry.Loaded }
        .distinctUntilChanged()

    val isDarkModeCacheReady: Flow<Boolean> = darkModeCacheState
        .map { it is DarkModeCacheEntry.Loaded }
        .distinctUntilChanged()

    fun isProfileCacheReadyNow(): Boolean = profileCacheState.value is ProfileCacheEntry.Loaded

    fun isDarkModeCacheReadyNow(): Boolean = darkModeCacheState.value is DarkModeCacheEntry.Loaded

    fun currentProfileSnapshot(): Profile? =
        (profileCacheState.value as? ProfileCacheEntry.Loaded)?.profile

    fun currentDarkModePreferenceSnapshot(): Boolean? =
        (darkModeCacheState.value as? DarkModeCacheEntry.Loaded)?.isDark

    fun observeProfile(): Flow<Profile?> = profileCacheState
        .filterIsInstance<ProfileCacheEntry.Loaded>()
        .map { it.profile }

    fun observeDarkModePreference(): Flow<Boolean?> = darkModeCacheState
        .filterIsInstance<DarkModeCacheEntry.Loaded>()
        .map { it.isDark }

    suspend fun setDarkMode(enabled: Boolean) = withContext(ioDispatcher) {
        preferences.setDarkMode(enabled)
    }

    suspend fun updateProfile(
        displayName: String? = null,
        department: String? = null,
        university: String? = null,
        year: String? = null,
        avatarUrl: String? = null,
    ): AppResult<Profile> = withContext(ioDispatcher) {
        val current = profileDao.getProfile() ?: ProfileEntity(
            id = supabase.currentUserId() ?: "demo",
            displayName = supabase.currentUserDisplayName(),
            email = supabase.currentUserEmail().orEmpty(),
            department = "",
            university = "Galgotias University",
            year = "1st Year",
            avatarUrl = "",
            syncStatus = SyncStatus.PENDING_UPDATE,
        )

        val updated = current.copy(
            displayName = displayName ?: current.displayName,
            department = department ?: current.department,
            university = university ?: current.university,
            year = year ?: current.year,
            avatarUrl = avatarUrl ?: current.avatarUrl,
            syncStatus = SyncStatus.PENDING_UPDATE,
        )
        profileDao.upsert(updated)

        try {
            syncEngine.pushPendingMutations()
            val refreshed = profileDao.getProfile() ?: updated
            AppResult.Success(refreshed.toDomain())
        } catch (_: Throwable) {
            syncScheduler.enqueuePendingSync()
            AppResult.Success(updated.toDomain())
        }
    }

    suspend fun uploadAvatar(bytes: ByteArray, fileExtension: String): AppResult<String> =
        withContext(ioDispatcher) {
            val uid = supabase.currentUserId()
                ?: return@withContext AppResult.Error("Please sign in to upload an avatar.")
            try {
                val url = supabase.uploadAvatar(uid, bytes, fileExtension)
                updateProfile(avatarUrl = url)
                AppResult.Success(url)
            } catch (t: Throwable) {
                AppResult.Error(
                    message = "Avatar upload failed: ${t.message ?: "Unknown error"}",
                    cause = t,
                )
            }
        }
}
