package com.bunkguru.app.data.model

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive

/**
 * Decodes integer fields that may arrive as JSON numbers or strings (e.g. legacy shared_batches).
 */
object FlexibleIntSerializer : KSerializer<Int> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("FlexibleInt", PrimitiveKind.INT)

    override fun deserialize(decoder: Decoder): Int {
        if (decoder is JsonDecoder) {
            val primitive = decoder.decodeJsonElement().jsonPrimitive
            return primitive.intOrNull ?: primitive.content.toIntOrNull() ?: 0
        }
        return decoder.decodeInt()
    }

    override fun serialize(encoder: Encoder, value: Int) {
        encoder.encodeInt(value)
    }
}

@Serializable
data class ProfileDto(
    val id: String = "",
    @SerialName("display_name") val displayName: String = "Student",
    val email: String = "",
    val department: String = "",
    val university: String = "Galgotias University",
    val year: String = "1st Year",
    @SerialName("avatar_url") val avatarUrl: String = "",
)

@Serializable
data class SubjectDto(
    val id: String = "",
    @SerialName("user_id") val userId: String = "",
    val name: String = "Untitled Subject",
    val professor: String = "",
    @SerialName("total_classes") val totalClasses: Int = 0,
    @SerialName("attended_classes") val attendedClasses: Int = 0,
    @SerialName("has_practical") val hasPractical: Boolean = false,
    @SerialName("is_practical_only") val isPracticalOnly: Boolean = false,
    @SerialName("practical_total") val practicalTotal: Int = 0,
    @SerialName("practical_attended") val practicalAttended: Int = 0,
    val icon: String = "school",
    val color: String = "primary",
    @SerialName("created_at") val createdAt: String = "",
)

@Serializable
data class SubjectInsertDto(
    @SerialName("user_id") val userId: String,
    val name: String,
    val professor: String = "",
    @SerialName("total_classes") val totalClasses: Int = 0,
    @SerialName("attended_classes") val attendedClasses: Int = 0,
    @SerialName("has_practical") val hasPractical: Boolean = false,
    @SerialName("is_practical_only") val isPracticalOnly: Boolean = false,
    @SerialName("practical_total") val practicalTotal: Int = 0,
    @SerialName("practical_attended") val practicalAttended: Int = 0,
    val icon: String = "school",
    val color: String = "primary",
)

@Serializable
data class SubjectUpdateDto(
    val name: String,
    val professor: String,
    @SerialName("total_classes") val totalClasses: Int,
    @SerialName("attended_classes") val attendedClasses: Int,
    @SerialName("has_practical") val hasPractical: Boolean,
    @SerialName("is_practical_only") val isPracticalOnly: Boolean,
    @SerialName("practical_total") val practicalTotal: Int,
    @SerialName("practical_attended") val practicalAttended: Int,
    val icon: String,
    val color: String,
)

@Serializable
data class ScheduleSlotDto(
    val id: String = "",
    @SerialName("user_id") val userId: String = "",
    @SerialName("subject_id") val subjectId: String = "",
    @Serializable(with = FlexibleIntSerializer::class)
    @SerialName("day_of_week") val dayOfWeek: Int = 0,
    val time: String = "09:00",
    @SerialName("end_time") val endTime: String = "10:00",
    @SerialName("slot_type") val slotType: String = "theory",
    val room: String = "",
    @SerialName("created_at") val createdAt: String = "",
)

@Serializable
data class ScheduleSlotInsertDto(
    @SerialName("user_id") val userId: String,
    @SerialName("subject_id") val subjectId: String,
    @SerialName("day_of_week") val dayOfWeek: Int,
    val time: String,
    @SerialName("end_time") val endTime: String,
    @SerialName("slot_type") val slotType: String,
    val room: String,
)

@Serializable
data class ScheduleSlotUpdateDto(
    @SerialName("subject_id") val subjectId: String,
    @SerialName("day_of_week") val dayOfWeek: Int,
    val time: String,
    @SerialName("end_time") val endTime: String,
    @SerialName("slot_type") val slotType: String,
    val room: String,
)

@Serializable
data class AttendanceResponseDto(
    val id: String = "",
    @SerialName("user_id") val userId: String = "",
    @SerialName("slot_id") val slotId: String = "",
    val date: String = "",
    @SerialName("lecture_happened") val lectureHappened: Boolean = true,
    val attended: Boolean = false,
    @SerialName("created_at") val createdAt: String = "",
)

@Serializable
data class AttendanceResponseUpsertDto(
    @SerialName("user_id") val userId: String,
    @SerialName("slot_id") val slotId: String,
    val date: String,
    @SerialName("lecture_happened") val lectureHappened: Boolean,
    val attended: Boolean,
)

@Serializable
data class SharedBatchPayloadDto(
    val subjects: List<SubjectDto> = emptyList(),
    val schedule: List<ScheduleSlotDto> = emptyList(),
)

@Serializable
data class SharedBatchRowDto(
    @SerialName("share_code") val shareCode: String = "",
    @SerialName("creator_id") val creatorId: String = "",
    val data: SharedBatchPayloadDto = SharedBatchPayloadDto(),
)
