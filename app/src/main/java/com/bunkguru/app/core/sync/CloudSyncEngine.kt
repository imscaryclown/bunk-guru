package com.bunkguru.app.core.sync

import androidx.room.withTransaction
import com.bunkguru.app.core.common.AppResult
import com.bunkguru.app.core.common.IoDispatcher
import com.bunkguru.app.core.datastore.UserPreferencesDataStore
import com.bunkguru.app.core.local.BunkGuruDatabase
import com.bunkguru.app.core.local.SyncStatus
import com.bunkguru.app.core.local.entity.ProfileEntity
import com.bunkguru.app.core.network.SupabaseDataSource
import com.bunkguru.app.data.model.ProfileDto
import com.bunkguru.app.data.model.toDto
import com.bunkguru.app.data.model.toEntity
import com.bunkguru.app.data.model.toInsertDto
import com.bunkguru.app.data.model.toUpdateDto
import com.bunkguru.app.data.model.toUpsertDto
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

@Singleton
class CloudSyncEngine @Inject constructor(
    private val database: BunkGuruDatabase,
    private val supabase: SupabaseDataSource,
    private val preferences: UserPreferencesDataStore,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {
    private val syncMutex = Mutex()
    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    companion object {
        const val LOCAL_ID_PREFIX = "local_"
        private const val SYNC_THROTTLE_MILLIS = 5L * 60L * 1000L
    }

    /**
     * Pushes all local `PENDING_*` mutations to Supabase in dependency order so offline edits
     * survive app restarts and are never overwritten by cloud pulls.
     */
    suspend fun pushPendingMutations(): Unit = withContext(ioDispatcher) {
        if (!supabase.isAuthenticated()) return@withContext
        syncMutex.withLock {
            pushPendingLocked()
        }
    }

    /**
     * Pushes pending local edits first, then pulls remote state into Room (respecting a 5-minute
     * throttle unless [force] is `true`).
     */
    suspend fun syncFromCloud(force: Boolean = false): AppResult<Unit> = withContext(ioDispatcher) {
        val uid = supabase.currentUserId() ?: return@withContext AppResult.Success(Unit)

        syncMutex.withLock {
            val now = System.currentTimeMillis()
            val lastSync = preferences.getLastSyncEpochMillis()
            if (!force && (now - lastSync < SYNC_THROTTLE_MILLIS)) {
                return@withContext AppResult.Success(Unit)
            }

            _isSyncing.value = true
            try {
                pushPendingLocked()

                // 1. Profile (create remotely if absent)
                val remoteProfile = supabase.fetchProfile(uid)
                val profileEntity = if (remoteProfile != null) {
                    remoteProfile.toEntity(SyncStatus.SYNCED)
                } else {
                    val createdDto = ProfileDto(
                        id = uid,
                        displayName = supabase.currentUserDisplayName(),
                        email = supabase.currentUserEmail().orEmpty(),
                    )
                    supabase.upsertProfile(createdDto)
                    createdDto.toEntity(SyncStatus.SYNCED)
                }

                // 2. Subjects, schedule slots, attendance responses
                val remoteSubjects = supabase.fetchSubjects(uid)
                val remoteSlots = supabase.fetchScheduleSlots(uid)
                val remoteResponses = supabase.fetchAttendanceResponses(uid)

                reconcileCloudSnapshot(
                    profile = profileEntity,
                    cloudSubjects = remoteSubjects.map { it.toEntity(SyncStatus.SYNCED) },
                    cloudSlots = remoteSlots.map { it.toEntity(SyncStatus.SYNCED) },
                    cloudResponses = remoteResponses.map { it.toEntity(SyncStatus.SYNCED) },
                )

                preferences.setLastSyncEpochMillis(now)
                AppResult.Success(Unit)
            } catch (t: Throwable) {
                AppResult.Error(
                    message = t.message ?: "Failed to sync with cloud.",
                    cause = t,
                )
            } finally {
                _isSyncing.value = false
            }
        }
    }

    private suspend fun pushPendingLocked() {
        val profileDao = database.profileDao()
        val subjectDao = database.subjectDao()
        val slotDao = database.scheduleSlotDao()
        val responseDao = database.attendanceResponseDao()

        // 1. Profile
        profileDao.getPendingProfile()?.let { pendingProfile ->
            supabase.upsertProfile(pendingProfile.toDto())
            profileDao.markSynced(pendingProfile.id)
        }

        // 2. Subject creates / updates (must precede slots so child subjectId cascades cleanly)
        for (subject in subjectDao.getPendingSubjects()) {
            when (subject.syncStatus) {
                SyncStatus.PENDING_CREATE -> {
                    val created = supabase.insertSubject(subject.toInsertDto())
                    database.withTransaction {
                        subjectDao.promoteLocalId(
                            oldId = subject.id,
                            newId = created.id,
                            createdAt = created.createdAt,
                        )
                    }
                }

                SyncStatus.PENDING_UPDATE -> {
                    if (subject.id.startsWith(LOCAL_ID_PREFIX)) {
                        val created = supabase.insertSubject(subject.toInsertDto())
                        database.withTransaction {
                            subjectDao.promoteLocalId(
                                oldId = subject.id,
                                newId = created.id,
                                createdAt = created.createdAt,
                            )
                        }
                    } else {
                        supabase.updateSubject(subject.id, subject.toUpdateDto())
                        subjectDao.markSynced(subject.id)
                    }
                }

                SyncStatus.PENDING_DELETE,
                SyncStatus.SYNCED,
                -> Unit
            }
        }

        // 3. Schedule slot creates / updates (re-read after subject ID promotions)
        for (slot in slotDao.getPendingSlots()) {
            when (slot.syncStatus) {
                SyncStatus.PENDING_CREATE -> {
                    if (!slot.subjectId.startsWith(LOCAL_ID_PREFIX)) {
                        val created = supabase.insertScheduleSlot(slot.toInsertDto())
                        database.withTransaction {
                            slotDao.promoteLocalId(
                                oldId = slot.id,
                                newId = created.id,
                                createdAt = created.createdAt,
                            )
                        }
                    }
                }

                SyncStatus.PENDING_UPDATE -> {
                    if (slot.id.startsWith(LOCAL_ID_PREFIX)) {
                        if (!slot.subjectId.startsWith(LOCAL_ID_PREFIX)) {
                            val created = supabase.insertScheduleSlot(slot.toInsertDto())
                            database.withTransaction {
                                slotDao.promoteLocalId(
                                    oldId = slot.id,
                                    newId = created.id,
                                    createdAt = created.createdAt,
                                )
                            }
                        }
                    } else {
                        supabase.updateScheduleSlot(slot.id, slot.toUpdateDto())
                        slotDao.markSynced(slot.id)
                    }
                }

                SyncStatus.PENDING_DELETE,
                SyncStatus.SYNCED,
                -> Unit
            }
        }

        // 4. Attendance response creates / updates
        for (response in responseDao.getPendingResponses()) {
            when (response.syncStatus) {
                SyncStatus.PENDING_CREATE,
                SyncStatus.PENDING_UPDATE,
                -> {
                    if (!response.slotId.startsWith(LOCAL_ID_PREFIX)) {
                        val synced = if (response.id.startsWith(LOCAL_ID_PREFIX)) {
                            supabase.upsertAttendanceResponse(response.toUpsertDto())
                        } else {
                            supabase.updateAttendanceResponse(response.id, response.toUpsertDto())
                        }
                        database.withTransaction {
                            responseDao.promoteLocalId(
                                oldId = response.id,
                                newId = synced.id,
                                createdAt = synced.createdAt,
                            )
                        }
                    }
                }

                SyncStatus.PENDING_DELETE,
                SyncStatus.SYNCED,
                -> Unit
            }
        }

        // 5. Pending deletes in leaf-first order
        for (response in responseDao.getPendingResponses()) {
            if (response.syncStatus == SyncStatus.PENDING_DELETE) {
                if (!response.id.startsWith(LOCAL_ID_PREFIX)) {
                    supabase.deleteAttendanceResponse(response.id)
                }
                responseDao.deleteById(response.id)
            }
        }

        for (slot in slotDao.getPendingSlots()) {
            if (slot.syncStatus == SyncStatus.PENDING_DELETE) {
                if (!slot.id.startsWith(LOCAL_ID_PREFIX)) {
                    supabase.deleteScheduleSlot(slot.id)
                }
                slotDao.deleteById(slot.id)
            }
        }

        for (subject in subjectDao.getPendingSubjects()) {
            if (subject.syncStatus == SyncStatus.PENDING_DELETE) {
                if (!subject.id.startsWith(LOCAL_ID_PREFIX)) {
                    supabase.deleteSubjectAndSlots(subject.id)
                }
                subjectDao.deleteById(subject.id)
            }
        }
    }

    private suspend fun reconcileCloudSnapshot(
        profile: ProfileEntity,
        cloudSubjects: List<com.bunkguru.app.core.local.entity.SubjectEntity>,
        cloudSlots: List<com.bunkguru.app.core.local.entity.ScheduleSlotEntity>,
        cloudResponses: List<com.bunkguru.app.core.local.entity.AttendanceResponseEntity>,
    ) {
        val profileDao = database.profileDao()
        val subjectDao = database.subjectDao()
        val slotDao = database.scheduleSlotDao()
        val responseDao = database.attendanceResponseDao()

        database.withTransaction {
            val pendingProfile = profileDao.getPendingProfile()
            if (pendingProfile == null) {
                profileDao.upsert(profile)
            }

            // Preserve any rows still pending sync
            val pendingSubjectIds = subjectDao.getPendingSubjects().mapTo(HashSet()) { it.id }
            val pendingSlotIds = slotDao.getPendingSlots().mapTo(HashSet()) { it.id }
            val pendingResponseIds = responseDao.getPendingResponses().mapTo(HashSet()) { it.id }

            // Delete stale synced rows leaf-first
            val cloudResponseIds = cloudResponses.map { it.id }
            if (cloudResponseIds.isEmpty()) {
                responseDao.deleteAllSynced()
            } else {
                responseDao.deleteSyncedNotIn(cloudResponseIds)
            }

            val cloudSlotIds = cloudSlots.map { it.id }
            if (cloudSlotIds.isEmpty()) {
                slotDao.deleteAllSynced()
            } else {
                slotDao.deleteSyncedNotIn(cloudSlotIds)
            }

            val cloudSubjectIds = cloudSubjects.map { it.id }
            if (cloudSubjectIds.isEmpty()) {
                subjectDao.deleteAllSynced()
            } else {
                subjectDao.deleteSyncedNotIn(cloudSubjectIds)
            }

            // Insert/update parents first, filtering out orphaned children
            val subjectsToUpsert = cloudSubjects.filter { it.id !in pendingSubjectIds }
            if (subjectsToUpsert.isNotEmpty()) {
                subjectDao.upsertAll(subjectsToUpsert)
            }

            val validSubjectIds = subjectDao.getAllSubjects().mapTo(HashSet()) { it.id }
            val slotsToUpsert = cloudSlots.filter {
                it.id !in pendingSlotIds && it.subjectId in validSubjectIds
            }
            if (slotsToUpsert.isNotEmpty()) {
                slotDao.upsertAll(slotsToUpsert)
            }

            val validSlotIds = slotDao.getAllSlots().mapTo(HashSet()) { it.id }
            val responsesToUpsert = cloudResponses.filter {
                it.id !in pendingResponseIds && it.slotId in validSlotIds
            }
            if (responsesToUpsert.isNotEmpty()) {
                responseDao.upsertAll(responsesToUpsert)
            }
        }
    }
}
