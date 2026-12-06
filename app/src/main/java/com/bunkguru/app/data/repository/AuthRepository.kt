package com.bunkguru.app.data.repository

import android.content.Intent
import androidx.room.withTransaction
import com.bunkguru.app.core.common.AppResult
import com.bunkguru.app.core.common.IoDispatcher
import com.bunkguru.app.core.datastore.UserPreferencesDataStore
import com.bunkguru.app.core.local.BunkGuruDatabase
import com.bunkguru.app.core.local.SyncStatus
import com.bunkguru.app.core.local.entity.ProfileEntity
import com.bunkguru.app.core.network.SupabaseDataSource
import com.bunkguru.app.core.sync.CloudSyncEngine
import io.github.jan.supabase.auth.status.SessionStatus
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext

@Singleton
class AuthRepository @Inject constructor(
    private val supabase: SupabaseDataSource,
    private val database: BunkGuruDatabase,
    private val preferences: UserPreferencesDataStore,
    private val syncEngine: CloudSyncEngine,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {
    val sessionStatus: StateFlow<SessionStatus>
        get() = supabase.sessionStatus

    fun currentUserId(): String? = supabase.currentUserId()

    fun isAuthenticated(): Boolean = supabase.isAuthenticated()

    fun handleDeepLink(intent: Intent) {
        supabase.handleDeepLink(intent)
    }

    suspend fun signIn(email: String, password: String): AppResult<Unit> =
        withContext(ioDispatcher) {
            try {
                supabase.signInWithEmail(email.trim(), password.trim())
                val uid = supabase.currentUserId()
                if (uid != null) {
                    database.profileDao().upsert(
                        ProfileEntity(
                            id = uid,
                            displayName = supabase.currentUserDisplayName(),
                            email = supabase.currentUserEmail().orEmpty(),
                            department = "",
                            university = "Galgotias University",
                            year = "1st Year",
                            avatarUrl = "",
                            syncStatus = SyncStatus.SYNCED,
                        ),
                    )
                    syncEngine.syncFromCloud(force = true)
                }
                AppResult.Success(Unit)
            } catch (t: Throwable) {
                AppResult.Error(
                    message = t.message?.removePrefix("Exception:")?.trim()
                        ?: "Sign in failed. Please check your credentials.",
                    cause = t,
                )
            }
        }

    /**
     * Registers a new user. Returns `true` in [AppResult.Success] if email verification is needed.
     */
    suspend fun signUp(email: String, password: String, name: String): AppResult<Boolean> =
        withContext(ioDispatcher) {
            try {
                val needsVerification = supabase.signUp(
                    email = email.trim(),
                    password = password.trim(),
                    name = name.trim(),
                )
                AppResult.Success(needsVerification)
            } catch (t: Throwable) {
                AppResult.Error(
                    message = t.message ?: "Sign up failed. Please try again.",
                    cause = t,
                )
            }
        }

    suspend fun signInWithGoogle(): AppResult<Unit> = withContext(ioDispatcher) {
        try {
            supabase.signInWithGoogle()
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error(
                message = "Google authentication failed. Please try again.",
                cause = t,
            )
        }
    }

    suspend fun resetPassword(email: String): AppResult<Unit> = withContext(ioDispatcher) {
        try {
            supabase.resetPassword(email.trim())
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error(
                message = t.message ?: "Failed to send password reset email.",
                cause = t,
            )
        }
    }

    suspend fun signOut(): AppResult<Unit> = withContext(ioDispatcher) {
        try {
            runCatching { supabase.signOut() }
            database.withTransaction {
                database.attendanceResponseDao().clearAll()
                database.scheduleSlotDao().clearAll()
                database.subjectDao().clearAll()
                database.profileDao().clearAll()
            }
            preferences.clearSessionPrefs()
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error(
                message = t.message ?: "Failed to sign out cleanly.",
                cause = t,
            )
        }
    }
}
