package com.bunkguru.app.data.repository

import androidx.room.withTransaction
import com.bunkguru.app.core.common.AppResult
import com.bunkguru.app.core.common.IoDispatcher
import com.bunkguru.app.core.datastore.UserPreferencesDataStore
import com.bunkguru.app.core.domain.util.TimeFormatter
import com.bunkguru.app.core.local.BunkGuruDatabase
import com.bunkguru.app.core.local.SyncStatus
import com.bunkguru.app.core.local.entity.AttendanceResponseEntity
import com.bunkguru.app.core.local.entity.ScheduleSlotEntity
import com.bunkguru.app.core.local.entity.SubjectEntity
import com.bunkguru.app.core.network.SupabaseDataSource
import com.bunkguru.app.core.sync.CloudSyncEngine
import com.bunkguru.app.core.sync.SyncScheduler
import com.bunkguru.app.data.model.AttendanceResponse
import com.bunkguru.app.data.model.ScheduleSlot
import com.bunkguru.app.data.model.SharedBatchData
import com.bunkguru.app.data.model.SharedBatchPayloadDto
import com.bunkguru.app.data.model.SharedBatchRowDto
import com.bunkguru.app.data.model.Subject
import com.bunkguru.app.data.model.toDomain
import com.bunkguru.app.data.model.toDto
import java.time.Instant
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max
import kotlin.random.Random
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withContext

@Singleton
class AttendanceRepository @Inject constructor(
    private val database: BunkGuruDatabase,
    private val supabase: SupabaseDataSource,
    private val preferences: UserPreferencesDataStore,
    private val syncEngine: CloudSyncEngine,
    private val syncScheduler: SyncScheduler,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {
    private val subjectDao = database.subjectDao()
    private val slotDao = database.scheduleSlotDao()
    private val responseDao = database.attendanceResponseDao()

    private val repoScope = CoroutineScope(SupervisorJob() + ioDispatcher)

    private val subjectsCacheState: StateFlow<List<Subject>?> = subjectDao.observeActiveSubjects()
        .map { list -> list.map { it.toDomain() } }
        .stateIn(
            scope = repoScope,
            started = SharingStarted.Eagerly,
            initialValue = null,
        )

    private val scheduleSlotsCacheState: StateFlow<List<ScheduleSlot>?> = slotDao.observeActiveSlots()
        .map { list -> list.map { it.toDomain() } }
        .stateIn(
            scope = repoScope,
            started = SharingStarted.Eagerly,
            initialValue = null,
        )

    private val responsesCacheState: StateFlow<Map<String, Map<String, AttendanceResponse>>?> =
        responseDao.observeActiveResponses()
            .map { list ->
                val grouped = linkedMapOf<String, MutableMap<String, AttendanceResponse>>()
                for (entity in list) {
                    val dayMap = grouped.getOrPut(entity.date) { linkedMapOf() }
                    dayMap[entity.slotId] = entity.toDomain()
                }
                grouped as Map<String, Map<String, AttendanceResponse>>
            }
            .stateIn(
                scope = repoScope,
                started = SharingStarted.Eagerly,
                initialValue = null,
            )

    val isSyncing: StateFlow<Boolean>
        get() = syncEngine.isSyncing

    val isLocalCacheReady: Flow<Boolean> = combine(
        subjectsCacheState,
        scheduleSlotsCacheState,
        responsesCacheState,
    ) { subjects, slots, responses ->
        subjects != null && slots != null && responses != null
    }.distinctUntilChanged()

    fun isLocalCacheReadyNow(): Boolean =
        subjectsCacheState.value != null &&
            scheduleSlotsCacheState.value != null &&
            responsesCacheState.value != null

    fun currentSubjectsSnapshot(): List<Subject>? = subjectsCacheState.value

    fun currentScheduleSlotsSnapshot(): List<ScheduleSlot>? = scheduleSlotsCacheState.value

    fun currentResponsesByDateSnapshot(): Map<String, Map<String, AttendanceResponse>>? =
        responsesCacheState.value

    fun observeSubjects(): Flow<List<Subject>> = subjectsCacheState.filterNotNull()

    fun observeScheduleSlots(): Flow<List<ScheduleSlot>> = scheduleSlotsCacheState.filterNotNull()

    fun observeResponsesByDate(): Flow<Map<String, Map<String, AttendanceResponse>>> =
        responsesCacheState.filterNotNull()

    fun observeLastSyncEpochMillis(): Flow<Long> = preferences.lastSyncEpochMillisFlow

    suspend fun syncFromCloud(force: Boolean = false): AppResult<Unit> =
        syncEngine.syncFromCloud(force = force)

    // ===== SUBJECT CRUD =====

    suspend fun addSubject(
        name: String,
        professor: String = "",
        totalClasses: Int = 0,
        attendedClasses: Int = 0,
        hasPractical: Boolean = false,
        isPracticalOnly: Boolean = false,
        practicalTotal: Int = 0,
        practicalAttended: Int = 0,
        icon: String = "school",
        color: String = "primary",
    ): AppResult<Subject> = withContext(ioDispatcher) {
        val uid = supabase.currentUserId() ?: "demo"
        val localId = newLocalId()
        val entity = SubjectEntity(
            id = localId,
            userId = uid,
            name = name,
            professor = professor,
            totalClasses = totalClasses,
            attendedClasses = attendedClasses,
            hasPractical = hasPractical,
            isPracticalOnly = isPracticalOnly,
            practicalTotal = practicalTotal,
            practicalAttended = practicalAttended,
            icon = icon,
            color = color,
            createdAt = Instant.now().toString(),
            syncStatus = SyncStatus.PENDING_CREATE,
        )
        subjectDao.upsert(entity)

        pushOrEnqueueSync()
        val resolved = subjectDao.getById(localId) ?: entity
        AppResult.Success(resolved.toDomain())
    }

    suspend fun updateSubject(
        id: String,
        name: String? = null,
        professor: String? = null,
        totalClasses: Int? = null,
        attendedClasses: Int? = null,
        hasPractical: Boolean? = null,
        isPracticalOnly: Boolean? = null,
        practicalTotal: Int? = null,
        practicalAttended: Int? = null,
        icon: String? = null,
        color: String? = null,
    ): AppResult<Subject> = withContext(ioDispatcher) {
        val existing = subjectDao.getById(id)
            ?: return@withContext AppResult.Error("Subject not found.")

        val nextStatus = if (existing.syncStatus == SyncStatus.PENDING_CREATE ||
            existing.id.startsWith(CloudSyncEngine.LOCAL_ID_PREFIX)
        ) {
            SyncStatus.PENDING_CREATE
        } else {
            SyncStatus.PENDING_UPDATE
        }

        val updated = existing.copy(
            name = name ?: existing.name,
            professor = professor ?: existing.professor,
            totalClasses = totalClasses ?: existing.totalClasses,
            attendedClasses = attendedClasses ?: existing.attendedClasses,
            hasPractical = hasPractical ?: existing.hasPractical,
            isPracticalOnly = isPracticalOnly ?: existing.isPracticalOnly,
            practicalTotal = practicalTotal ?: existing.practicalTotal,
            practicalAttended = practicalAttended ?: existing.practicalAttended,
            icon = icon ?: existing.icon,
            color = color ?: existing.color,
            syncStatus = nextStatus,
        )
        subjectDao.upsert(updated)
        pushOrEnqueueSync()
        AppResult.Success((subjectDao.getById(id) ?: updated).toDomain())
    }

    suspend fun deleteSubject(id: String): AppResult<Unit> = withContext(ioDispatcher) {
        val existing = subjectDao.getById(id) ?: return@withContext AppResult.Success(Unit)

        database.withTransaction {
            if (existing.syncStatus == SyncStatus.PENDING_CREATE ||
                existing.id.startsWith(CloudSyncEngine.LOCAL_ID_PREFIX)
            ) {
                subjectDao.deleteById(id)
            } else {
                slotDao.deleteLocalCreatedBySubjectId(id)
                slotDao.markPendingDeleteBySubjectId(id)
                subjectDao.upsert(existing.copy(syncStatus = SyncStatus.PENDING_DELETE))
            }
        }
        pushOrEnqueueSync()
        AppResult.Success(Unit)
    }

    // ===== SCHEDULE SLOT CRUD =====

    suspend fun addScheduleSlot(
        subjectId: String,
        dayOfWeek: Int,
        time: String = "09:00",
        endTime: String = "10:00",
        slotType: String = "theory",
        room: String = "",
    ): AppResult<ScheduleSlot> = withContext(ioDispatcher) {
        val uid = supabase.currentUserId() ?: "demo"
        val localId = newLocalId()
        val entity = ScheduleSlotEntity(
            id = localId,
            userId = uid,
            subjectId = subjectId,
            dayOfWeek = dayOfWeek,
            time = time,
            endTime = endTime,
            slotType = slotType,
            room = room,
            createdAt = Instant.now().toString(),
            syncStatus = SyncStatus.PENDING_CREATE,
        )
        slotDao.upsert(entity)
        pushOrEnqueueSync()
        AppResult.Success((slotDao.getById(localId) ?: entity).toDomain())
    }

    suspend fun updateScheduleSlot(
        id: String,
        subjectId: String? = null,
        dayOfWeek: Int? = null,
        time: String? = null,
        endTime: String? = null,
        slotType: String? = null,
        room: String? = null,
    ): AppResult<ScheduleSlot> = withContext(ioDispatcher) {
        val existing = slotDao.getById(id)
            ?: return@withContext AppResult.Error("Schedule slot not found.")

        val nextStatus = if (existing.syncStatus == SyncStatus.PENDING_CREATE ||
            existing.id.startsWith(CloudSyncEngine.LOCAL_ID_PREFIX)
        ) {
            SyncStatus.PENDING_CREATE
        } else {
            SyncStatus.PENDING_UPDATE
        }

        val updated = existing.copy(
            subjectId = subjectId ?: existing.subjectId,
            dayOfWeek = dayOfWeek ?: existing.dayOfWeek,
            time = time ?: existing.time,
            endTime = endTime ?: existing.endTime,
            slotType = slotType ?: existing.slotType,
            room = room ?: existing.room,
            syncStatus = nextStatus,
        )
        slotDao.upsert(updated)
        pushOrEnqueueSync()
        AppResult.Success((slotDao.getById(id) ?: updated).toDomain())
    }

    suspend fun deleteScheduleSlot(id: String): AppResult<Unit> = withContext(ioDispatcher) {
        val existing = slotDao.getById(id) ?: return@withContext AppResult.Success(Unit)
        if (existing.syncStatus == SyncStatus.PENDING_CREATE ||
            existing.id.startsWith(CloudSyncEngine.LOCAL_ID_PREFIX)
        ) {
            slotDao.deleteById(id)
        } else {
            slotDao.upsert(existing.copy(syncStatus = SyncStatus.PENDING_DELETE))
        }
        pushOrEnqueueSync()
        AppResult.Success(Unit)
    }

    // ===== ATTENDANCE CHECK-IN RESPONSES =====

    suspend fun respondToSlot(
        slotId: String,
        lectureHappened: Boolean,
        attended: Boolean,
        dateKey: String = TimeFormatter.todayDateKey(),
    ): AppResult<Unit> = respondMultipleSlots(
        slotIds = listOf(slotId),
        lectureHappened = lectureHappened,
        attended = attended,
        dateKey = dateKey,
    )

    suspend fun respondMultipleSlots(
        slotIds: List<String>,
        lectureHappened: Boolean,
        attended: Boolean,
        dateKey: String = TimeFormatter.todayDateKey(),
    ): AppResult<Unit> = withContext(ioDispatcher) {
        if (slotIds.isEmpty()) return@withContext AppResult.Success(Unit)

        val uid = supabase.currentUserId() ?: "demo"
        val nowIso = Instant.now().toString()

        database.withTransaction {
            val subjectCache = mutableMapOf<String, SubjectEntity>()

            for (slotId in slotIds) {
                val slot = slotDao.getById(slotId) ?: continue
                val existingResponse = responseDao.getBySlotAndDate(slotId, dateKey)
                val nextRespStatus = when {
                    existingResponse == null -> SyncStatus.PENDING_CREATE
                    existingResponse.syncStatus == SyncStatus.PENDING_CREATE ||
                        existingResponse.id.startsWith(CloudSyncEngine.LOCAL_ID_PREFIX) -> {
                        SyncStatus.PENDING_CREATE
                    }
                    else -> SyncStatus.PENDING_UPDATE
                }

                val responseEntity = AttendanceResponseEntity(
                    id = existingResponse?.id ?: newLocalId(),
                    userId = uid,
                    slotId = slotId,
                    date = dateKey,
                    lectureHappened = lectureHappened,
                    attended = attended,
                    createdAt = existingResponse?.createdAt ?: nowIso,
                    syncStatus = nextRespStatus,
                )
                responseDao.upsert(responseEntity)

                // Adjust counters incrementally if no prior response existed, or revert-then-apply if overwriting
                val subject = subjectCache[slot.subjectId]
                    ?: subjectDao.getById(slot.subjectId)
                    ?: continue

                var updatedSub = subject
                if (existingResponse != null) {
                    updatedSub = applyCounterDelta(
                        subject = updatedSub,
                        slotType = slot.slotType,
                        lectureHappened = existingResponse.lectureHappened,
                        attended = existingResponse.attended,
                        delta = -1,
                    )
                }
                updatedSub = applyCounterDelta(
                    subject = updatedSub,
                    slotType = slot.slotType,
                    lectureHappened = lectureHappened,
                    attended = attended,
                    delta = +1,
                )
                subjectCache[slot.subjectId] = updatedSub
            }

            for (updatedSub in subjectCache.values) {
                subjectDao.upsert(updatedSub)
            }
        }

        pushOrEnqueueSync()
        AppResult.Success(Unit)
    }

    suspend fun updateResponse(
        date: String,
        slotId: String,
        oldResponse: AttendanceResponse?,
        newLectureHappened: Boolean,
        newAttended: Boolean,
    ): AppResult<Unit> = withContext(ioDispatcher) {
        val uid = supabase.currentUserId() ?: "demo"
        val nowIso = Instant.now().toString()

        database.withTransaction {
            val slot = slotDao.getById(slotId) ?: return@withTransaction
            val subject = subjectDao.getById(slot.subjectId) ?: return@withTransaction
            val existingDbResponse = responseDao.getBySlotAndDate(slotId, date)
            val baselineOld = oldResponse ?: existingDbResponse?.toDomain()

            var updatedSub = subject
            if (baselineOld != null) {
                updatedSub = applyCounterDelta(
                    subject = updatedSub,
                    slotType = slot.slotType,
                    lectureHappened = baselineOld.lectureHappened,
                    attended = baselineOld.attended,
                    delta = -1,
                )
            }
            updatedSub = applyCounterDelta(
                subject = updatedSub,
                slotType = slot.slotType,
                lectureHappened = newLectureHappened,
                attended = newAttended,
                delta = +1,
            )
            subjectDao.upsert(updatedSub)

            val nextRespStatus = when {
                existingDbResponse == null -> SyncStatus.PENDING_CREATE
                existingDbResponse.syncStatus == SyncStatus.PENDING_CREATE ||
                    existingDbResponse.id.startsWith(CloudSyncEngine.LOCAL_ID_PREFIX) -> {
                    SyncStatus.PENDING_CREATE
                }
                else -> SyncStatus.PENDING_UPDATE
            }

            responseDao.upsert(
                AttendanceResponseEntity(
                    id = existingDbResponse?.id ?: newLocalId(),
                    userId = uid,
                    slotId = slotId,
                    date = date,
                    lectureHappened = newLectureHappened,
                    attended = newAttended,
                    createdAt = existingDbResponse?.createdAt ?: nowIso,
                    syncStatus = nextRespStatus,
                ),
            )
        }

        pushOrEnqueueSync()
        AppResult.Success(Unit)
    }

    // ===== BATCH SHARING & IMPORT =====

    suspend fun generateShareCode(): AppResult<String> = withContext(ioDispatcher) {
        val uid = supabase.currentUserId()
            ?: return@withContext AppResult.Error("Must be connected to internet to share.")
        try {
            val subjects = subjectDao.getActiveSubjects()
            if (subjects.isEmpty()) {
                return@withContext AppResult.Error(
                    "No subjects to share. Add some subjects first.",
                )
            }
            val slots = slotDao.getActiveSlots()
            val code = buildString(6) {
                repeat(6) {
                    append(SHARE_CODE_ALPHABET[Random.nextInt(SHARE_CODE_ALPHABET.length)])
                }
            }

            val cleanSubjects = subjects.map { sub ->
                sub.copy(attendedClasses = 0, practicalAttended = 0).toDto()
            }
            val cleanSlots = slots.map { it.toDto() }

            supabase.insertSharedBatch(
                SharedBatchRowDto(
                    shareCode = code,
                    creatorId = uid,
                    data = SharedBatchPayloadDto(
                        subjects = cleanSubjects,
                        schedule = cleanSlots,
                    ),
                ),
            )
            AppResult.Success(code)
        } catch (t: Throwable) {
            AppResult.Error(
                message = t.message ?: "Failed to generate share code.",
                cause = t,
            )
        }
    }

    suspend fun fetchSharedBatch(code: String): AppResult<SharedBatchData> =
        withContext(ioDispatcher) {
            if (!supabase.isAuthenticated()) {
                return@withContext AppResult.Error("Must be connected to internet to fetch.")
            }
            try {
                val payload = supabase.fetchSharedBatch(code)
                AppResult.Success(
                    SharedBatchData(
                        subjects = payload.subjects.map { it.toDomain() },
                        schedule = payload.schedule.map { it.toDomain() },
                    ),
                )
            } catch (t: Throwable) {
                AppResult.Error(
                    message = t.message ?: "Batch code not found or invalid.",
                    cause = t,
                )
            }
        }

    /**
     * Commits imported subjects and timetable slots transactionally into Room, then syncs.
     * Set [includeAttendanceStats] to `true` for full batch/ERP imports and `false` for
     * schedule-only timetable imports.
     */
    suspend fun commitSharedData(
        importedSubjects: List<Subject>,
        importedSlots: List<ScheduleSlot>,
        includeAttendanceStats: Boolean,
    ): AppResult<Unit> = withContext(ioDispatcher) {
        if (supabase.isAuthenticated()) {
            syncEngine.syncFromCloud(force = true)
        }

        val uid = supabase.currentUserId() ?: "demo"
        val nowIso = Instant.now().toString()

        // Deduplicate incoming subjects by normalized name
        val uniqueSubjects = mutableListOf<Subject>()
        val seenNames = hashSetOf<String>()
        for (sub in importedSubjects) {
            val key = sub.name.trim().lowercase()
            if (seenNames.add(key)) {
                uniqueSubjects += sub
            }
        }

        database.withTransaction {
            val existingByName = subjectDao.getActiveSubjects()
                .associateBy { it.name.trim().lowercase() }
            val idMap = mutableMapOf<String, String>()

            for (incoming in uniqueSubjects) {
                val key = incoming.name.trim().lowercase()
                val existing = existingByName[key]

                if (existing != null) {
                    idMap[incoming.id] = existing.id

                    // Clear old schedule slots for matched subject
                    slotDao.deleteLocalCreatedBySubjectId(existing.id)
                    slotDao.markPendingDeleteBySubjectId(existing.id)

                    if (includeAttendanceStats) {
                        val nextStatus = if (existing.syncStatus == SyncStatus.PENDING_CREATE ||
                            existing.id.startsWith(CloudSyncEngine.LOCAL_ID_PREFIX)
                        ) {
                            SyncStatus.PENDING_CREATE
                        } else {
                            SyncStatus.PENDING_UPDATE
                        }
                        subjectDao.upsert(
                            existing.copy(
                                professor = incoming.professor,
                                totalClasses = incoming.totalClasses,
                                attendedClasses = incoming.attendedClasses,
                                hasPractical = incoming.hasPractical,
                                isPracticalOnly = incoming.isPracticalOnly,
                                practicalTotal = incoming.practicalTotal,
                                practicalAttended = incoming.practicalAttended,
                                icon = incoming.icon,
                                color = incoming.color,
                                syncStatus = nextStatus,
                            ),
                        )
                    }
                } else {
                    val localSubId = newLocalId()
                    idMap[incoming.id] = localSubId
                    subjectDao.upsert(
                        SubjectEntity(
                            id = localSubId,
                            userId = uid,
                            name = incoming.name,
                            professor = incoming.professor,
                            totalClasses = if (includeAttendanceStats) incoming.totalClasses else 0,
                            attendedClasses = if (includeAttendanceStats) incoming.attendedClasses else 0,
                            hasPractical = incoming.hasPractical,
                            isPracticalOnly = incoming.isPracticalOnly,
                            practicalTotal = if (includeAttendanceStats) incoming.practicalTotal else 0,
                            practicalAttended = if (includeAttendanceStats) incoming.practicalAttended else 0,
                            icon = incoming.icon,
                            color = incoming.color,
                            createdAt = nowIso,
                            syncStatus = SyncStatus.PENDING_CREATE,
                        ),
                    )
                }
            }

            val slotsToInsert = importedSlots.mapNotNull { slot ->
                val targetSubjectId = idMap[slot.subjectId] ?: return@mapNotNull null
                ScheduleSlotEntity(
                    id = newLocalId(),
                    userId = uid,
                    subjectId = targetSubjectId,
                    dayOfWeek = slot.dayOfWeek,
                    time = slot.time,
                    endTime = slot.endTime,
                    slotType = slot.slotType,
                    room = slot.room,
                    createdAt = nowIso,
                    syncStatus = SyncStatus.PENDING_CREATE,
                )
            }
            if (slotsToInsert.isNotEmpty()) {
                slotDao.upsertAll(slotsToInsert)
            }
        }

        if (supabase.isAuthenticated()) {
            try {
                syncEngine.pushPendingMutations()
                syncEngine.syncFromCloud(force = true)
            } catch (_: Throwable) {
                syncScheduler.enqueuePendingSync()
            }
        }
        AppResult.Success(Unit)
    }

    private suspend fun pushOrEnqueueSync() {
        if (!supabase.isAuthenticated()) return
        try {
            syncEngine.pushPendingMutations()
        } catch (_: Throwable) {
            syncScheduler.enqueuePendingSync()
        }
    }

    private fun applyCounterDelta(
        subject: SubjectEntity,
        slotType: String,
        lectureHappened: Boolean,
        attended: Boolean,
        delta: Int,
    ): SubjectEntity {
        if (!lectureHappened) return subject

        val nextStatus = if (subject.syncStatus == SyncStatus.PENDING_CREATE ||
            subject.id.startsWith(CloudSyncEngine.LOCAL_ID_PREFIX)
        ) {
            SyncStatus.PENDING_CREATE
        } else {
            SyncStatus.PENDING_UPDATE
        }

        val isPractical = slotType == "practical" || subject.isPracticalOnly
        val attendedDelta = if (attended) delta else 0

        return if (isPractical) {
            subject.copy(
                hasPractical = if (delta > 0) true else subject.hasPractical,
                practicalTotal = max(0, subject.practicalTotal + delta),
                practicalAttended = max(0, subject.practicalAttended + attendedDelta),
                syncStatus = nextStatus,
            )
        } else {
            subject.copy(
                totalClasses = max(0, subject.totalClasses + delta),
                attendedClasses = max(0, subject.attendedClasses + attendedDelta),
                syncStatus = nextStatus,
            )
        }
    }

    private fun newLocalId(): String = "${CloudSyncEngine.LOCAL_ID_PREFIX}${UUID.randomUUID()}"

    companion object {
        private const val SHARE_CODE_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
    }
}
