package com.bunkguru.app.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.bunkPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "bunk_guru_prefs",
)

/**
 * Lightweight Preferences DataStore replacing Flutter's `SharedPreferences` config flags.
 */
@Singleton
class UserPreferencesDataStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val LAST_SYNC_EPOCH_MS = longPreferencesKey("last_sync_epoch_ms")
        val IS_SEEDED = booleanPreferencesKey("is_seeded")
    }

    private val safeData: Flow<Preferences> = context.bunkPreferencesDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }

    val isDarkModeFlow: Flow<Boolean?> = safeData.map { prefs -> prefs[Keys.DARK_MODE] }

    val lastSyncEpochMillisFlow: Flow<Long> = safeData.map { prefs ->
        prefs[Keys.LAST_SYNC_EPOCH_MS] ?: 0L
    }

    val isSeededFlow: Flow<Boolean> = safeData.map { prefs -> prefs[Keys.IS_SEEDED] ?: false }

    suspend fun setDarkMode(enabled: Boolean) {
        context.bunkPreferencesDataStore.edit { prefs ->
            prefs[Keys.DARK_MODE] = enabled
        }
    }

    suspend fun getLastSyncEpochMillis(): Long = lastSyncEpochMillisFlow.first()

    suspend fun setLastSyncEpochMillis(epochMillis: Long) {
        context.bunkPreferencesDataStore.edit { prefs ->
            prefs[Keys.LAST_SYNC_EPOCH_MS] = epochMillis
        }
    }

    suspend fun setSeeded(seeded: Boolean) {
        context.bunkPreferencesDataStore.edit { prefs ->
            prefs[Keys.IS_SEEDED] = seeded
        }
    }

    suspend fun clearSessionPrefs() {
        context.bunkPreferencesDataStore.edit { prefs ->
            prefs.remove(Keys.LAST_SYNC_EPOCH_MS)
            prefs.remove(Keys.IS_SEEDED)
        }
    }
}
