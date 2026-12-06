package com.bunkguru.app.core.network

import android.content.Intent
import com.bunkguru.app.data.model.AttendanceResponseDto
import com.bunkguru.app.data.model.AttendanceResponseUpsertDto
import com.bunkguru.app.data.model.ProfileDto
import com.bunkguru.app.data.model.ScheduleSlotDto
import com.bunkguru.app.data.model.ScheduleSlotInsertDto
import com.bunkguru.app.data.model.ScheduleSlotUpdateDto
import com.bunkguru.app.data.model.SharedBatchPayloadDto
import com.bunkguru.app.data.model.SharedBatchRowDto
import com.bunkguru.app.data.model.SubjectDto
import com.bunkguru.app.data.model.SubjectInsertDto
import com.bunkguru.app.data.model.SubjectUpdateDto
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.handleDeeplinks
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.storage.storage
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive

@Singleton
class SupabaseDataSource @Inject constructor(
    private val client: SupabaseClient,
) {
    companion object {
        const val REDIRECT_URL = "com.mdalfaaz.bunkguru://login"
        private const val TABLE_PROFILES = "profiles"
        private const val TABLE_SUBJECTS = "subjects"
        private const val TABLE_SCHEDULE_SLOTS = "schedule_slots"
        private const val TABLE_ATTENDANCE_RESPONSES = "attendance_responses"
        private const val TABLE_SHARED_BATCHES = "shared_batches"
        private const val BUCKET_AVATARS = "avatars"
    }

    val sessionStatus: StateFlow<SessionStatus>
        get() = client.auth.sessionStatus

    fun currentUserId(): String? = client.auth.currentUserOrNull()?.id

    fun currentUserEmail(): String? = client.auth.currentUserOrNull()?.email

    fun currentUserDisplayName(): String {
        val user = client.auth.currentUserOrNull()
        val metadataName = user?.userMetadata?.get("full_name")?.jsonPrimitive?.contentOrNull
        if (!metadataName.isNullOrBlank()) return metadataName
        val emailPrefix = user?.email?.substringBefore('@')
        if (!emailPrefix.isNullOrBlank()) return emailPrefix
        return "Student"
    }

    fun isAuthenticated(): Boolean = currentUserId() != null

    fun handleDeepLink(intent: Intent) {
        client.handleDeeplinks(intent)
    }

    suspend fun signInWithEmail(email: String, password: String) {
        client.auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
        val user = client.auth.currentUserOrNull()
        if (user != null && user.emailConfirmedAt == null) {
            client.auth.signOut()
            throw IllegalStateException(
                "Please verify your email before logging in. Check your inbox for a confirmation link.",
            )
        }
    }

    /**
     * Signs up a new user. Returns `true` when email verification is pending (no active session yet).
     */
    suspend fun signUp(email: String, password: String, name: String): Boolean {
        client.auth.signUpWith(Email, redirectUrl = REDIRECT_URL) {
            this.email = email
            this.password = password
            this.data = buildJsonObject {
                put("full_name", JsonPrimitive(name))
            }
        }
        return client.auth.currentSessionOrNull() == null
    }

    suspend fun signInWithGoogle() {
        client.auth.signInWith(Google, redirectUrl = REDIRECT_URL)
    }

    suspend fun resetPassword(email: String) {
        client.auth.resetPasswordForEmail(
            email = email,
            redirectUrl = REDIRECT_URL,
        )
    }

    suspend fun signOut() {
        client.auth.signOut()
    }

    // ===== PROFILES =====

    suspend fun fetchProfile(userId: String): ProfileDto? {
        return client.postgrest.from(TABLE_PROFILES)
            .select {
                filter { eq("id", userId) }
            }
            .decodeSingleOrNull<ProfileDto>()
    }

    suspend fun upsertProfile(profile: ProfileDto) {
        client.postgrest.from(TABLE_PROFILES).upsert(profile)
    }

    suspend fun updateProfile(profile: ProfileDto) {
        client.postgrest.from(TABLE_PROFILES).update(
            {
                set("display_name", profile.displayName)
                set("department", profile.department)
                set("university", profile.university)
                set("year", profile.year)
                set("avatar_url", profile.avatarUrl)
            },
        ) {
            filter { eq("id", profile.id) }
        }
    }

    suspend fun uploadAvatar(
        userId: String,
        bytes: ByteArray,
        fileExtension: String,
    ): String {
        val cleanExt = fileExtension.lowercase().ifBlank { "jpg" }
        val filePath = "$userId/avatar.$cleanExt"
        val bucket = client.storage.from(BUCKET_AVATARS)
        bucket.upload(filePath, bytes) {
            upsert = true
        }
        val publicUrl = bucket.publicUrl(filePath)
        return "$publicUrl?t=${System.currentTimeMillis()}"
    }

    // ===== SUBJECTS =====

    suspend fun fetchSubjects(userId: String): List<SubjectDto> {
        return client.postgrest.from(TABLE_SUBJECTS)
            .select {
                filter { eq("user_id", userId) }
                order(column = "created_at", order = Order.ASCENDING)
            }
            .decodeList()
    }

    suspend fun insertSubject(dto: SubjectInsertDto): SubjectDto {
        return client.postgrest.from(TABLE_SUBJECTS)
            .insert(dto) { select() }
            .decodeSingle()
    }

    suspend fun insertSubjects(dtos: List<SubjectInsertDto>): List<SubjectDto> {
        if (dtos.isEmpty()) return emptyList()
        return client.postgrest.from(TABLE_SUBJECTS)
            .insert(dtos) { select() }
            .decodeList()
    }

    suspend fun updateSubject(id: String, dto: SubjectUpdateDto) {
        client.postgrest.from(TABLE_SUBJECTS)
            .update(dto) {
                filter { eq("id", id) }
            }
    }

    suspend fun deleteSubjectAndSlots(subjectId: String) {
        deleteScheduleSlotsBySubject(subjectId)
        client.postgrest.from(TABLE_SUBJECTS)
            .delete {
                filter { eq("id", subjectId) }
            }
    }

    // ===== SCHEDULE SLOTS =====

    suspend fun fetchScheduleSlots(userId: String): List<ScheduleSlotDto> {
        return client.postgrest.from(TABLE_SCHEDULE_SLOTS)
            .select {
                filter { eq("user_id", userId) }
                order(column = "time", order = Order.ASCENDING)
            }
            .decodeList()
    }

    suspend fun insertScheduleSlot(dto: ScheduleSlotInsertDto): ScheduleSlotDto {
        return client.postgrest.from(TABLE_SCHEDULE_SLOTS)
            .insert(dto) { select() }
            .decodeSingle()
    }

    suspend fun insertScheduleSlots(dtos: List<ScheduleSlotInsertDto>): List<ScheduleSlotDto> {
        if (dtos.isEmpty()) return emptyList()
        return client.postgrest.from(TABLE_SCHEDULE_SLOTS)
            .insert(dtos) { select() }
            .decodeList()
    }

    suspend fun updateScheduleSlot(id: String, dto: ScheduleSlotUpdateDto) {
        client.postgrest.from(TABLE_SCHEDULE_SLOTS)
            .update(dto) {
                filter { eq("id", id) }
            }
    }

    suspend fun deleteScheduleSlot(id: String) {
        client.postgrest.from(TABLE_SCHEDULE_SLOTS)
            .delete {
                filter { eq("id", id) }
            }
    }

    suspend fun deleteScheduleSlotsBySubject(subjectId: String) {
        client.postgrest.from(TABLE_SCHEDULE_SLOTS)
            .delete {
                filter { eq("subject_id", subjectId) }
            }
    }

    // ===== ATTENDANCE RESPONSES =====

    suspend fun fetchAttendanceResponses(userId: String): List<AttendanceResponseDto> {
        return client.postgrest.from(TABLE_ATTENDANCE_RESPONSES)
            .select {
                filter { eq("user_id", userId) }
            }
            .decodeList()
    }

    suspend fun upsertAttendanceResponse(dto: AttendanceResponseUpsertDto): AttendanceResponseDto {
        return client.postgrest.from(TABLE_ATTENDANCE_RESPONSES)
            .upsert(dto) { select() }
            .decodeSingle()
    }

    suspend fun upsertAttendanceResponses(
        dtos: List<AttendanceResponseUpsertDto>,
    ): List<AttendanceResponseDto> {
        if (dtos.isEmpty()) return emptyList()
        return client.postgrest.from(TABLE_ATTENDANCE_RESPONSES)
            .upsert(dtos) { select() }
            .decodeList()
    }

    suspend fun updateAttendanceResponse(
        id: String,
        dto: AttendanceResponseUpsertDto,
    ): AttendanceResponseDto {
        return client.postgrest.from(TABLE_ATTENDANCE_RESPONSES)
            .update(dto) {
                filter { eq("id", id) }
                select()
            }
            .decodeSingle()
    }

    suspend fun deleteAttendanceResponse(id: String) {
        client.postgrest.from(TABLE_ATTENDANCE_RESPONSES)
            .delete {
                filter { eq("id", id) }
            }
    }

    // ===== SHARED BATCHES =====

    suspend fun insertSharedBatch(row: SharedBatchRowDto) {
        client.postgrest.from(TABLE_SHARED_BATCHES).insert(row)
    }

    suspend fun fetchSharedBatch(code: String): SharedBatchPayloadDto {
        val row = client.postgrest.from(TABLE_SHARED_BATCHES)
            .select {
                filter { eq("share_code", code.trim().uppercase()) }
            }
            .decodeSingle<SharedBatchRowDto>()
        return row.data
    }
}
