package com.bunkguru.app.data.model

import com.bunkguru.app.core.local.SyncStatus
import com.bunkguru.app.core.local.entity.AttendanceResponseEntity
import com.bunkguru.app.core.local.entity.ProfileEntity
import com.bunkguru.app.core.local.entity.ScheduleSlotEntity
import com.bunkguru.app.core.local.entity.SubjectEntity

fun ProfileEntity.toDomain(): Profile = Profile(
    id = id,
    displayName = displayName,
    email = email,
    department = department,
    university = university,
    year = year,
    avatarUrl = avatarUrl,
    syncStatus = syncStatus,
)

fun Profile.toEntity(syncStatus: SyncStatus = this.syncStatus): ProfileEntity = ProfileEntity(
    id = id,
    displayName = displayName,
    email = email,
    department = department,
    university = university,
    year = year,
    avatarUrl = avatarUrl,
    syncStatus = syncStatus,
)

fun ProfileDto.toEntity(syncStatus: SyncStatus = SyncStatus.SYNCED): ProfileEntity = ProfileEntity(
    id = id,
    displayName = displayName,
    email = email,
    department = department,
    university = university,
    year = year,
    avatarUrl = avatarUrl,
    syncStatus = syncStatus,
)

fun ProfileEntity.toDto(): ProfileDto = ProfileDto(
    id = id,
    displayName = displayName,
    email = email,
    department = department,
    university = university,
    year = year,
    avatarUrl = avatarUrl,
)

fun SubjectEntity.toDomain(): Subject = Subject(
    id = id,
    userId = userId,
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
    createdAt = createdAt,
    syncStatus = syncStatus,
)

fun Subject.toEntity(syncStatus: SyncStatus = this.syncStatus): SubjectEntity = SubjectEntity(
    id = id,
    userId = userId,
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
    createdAt = createdAt,
    syncStatus = syncStatus,
)

fun SubjectDto.toEntity(syncStatus: SyncStatus = SyncStatus.SYNCED): SubjectEntity = SubjectEntity(
    id = id,
    userId = userId,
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
    createdAt = createdAt,
    syncStatus = syncStatus,
)

fun SubjectDto.toDomain(): Subject = toEntity().toDomain()

fun SubjectEntity.toDto(): SubjectDto = SubjectDto(
    id = id,
    userId = userId,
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
    createdAt = createdAt,
)

fun SubjectEntity.toInsertDto(): SubjectInsertDto = SubjectInsertDto(
    userId = userId,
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
)

fun SubjectEntity.toUpdateDto(): SubjectUpdateDto = SubjectUpdateDto(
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
)

fun ScheduleSlotEntity.toDomain(): ScheduleSlot = ScheduleSlot(
    id = id,
    userId = userId,
    subjectId = subjectId,
    dayOfWeek = dayOfWeek,
    time = time,
    endTime = endTime,
    slotType = slotType,
    room = room,
    createdAt = createdAt,
    syncStatus = syncStatus,
)

fun ScheduleSlot.toEntity(syncStatus: SyncStatus = this.syncStatus): ScheduleSlotEntity =
    ScheduleSlotEntity(
        id = id,
        userId = userId,
        subjectId = subjectId,
        dayOfWeek = dayOfWeek,
        time = time,
        endTime = endTime,
        slotType = slotType,
        room = room,
        createdAt = createdAt,
        syncStatus = syncStatus,
    )

fun ScheduleSlotDto.toEntity(syncStatus: SyncStatus = SyncStatus.SYNCED): ScheduleSlotEntity =
    ScheduleSlotEntity(
        id = id,
        userId = userId,
        subjectId = subjectId,
        dayOfWeek = dayOfWeek,
        time = time,
        endTime = endTime,
        slotType = slotType,
        room = room,
        createdAt = createdAt,
        syncStatus = syncStatus,
    )

fun ScheduleSlotDto.toDomain(): ScheduleSlot = toEntity().toDomain()

fun ScheduleSlotEntity.toDto(): ScheduleSlotDto = ScheduleSlotDto(
    id = id,
    userId = userId,
    subjectId = subjectId,
    dayOfWeek = dayOfWeek,
    time = time,
    endTime = endTime,
    slotType = slotType,
    room = room,
    createdAt = createdAt,
)

fun ScheduleSlotEntity.toInsertDto(): ScheduleSlotInsertDto = ScheduleSlotInsertDto(
    userId = userId,
    subjectId = subjectId,
    dayOfWeek = dayOfWeek,
    time = time,
    endTime = endTime,
    slotType = slotType,
    room = room,
)

fun ScheduleSlotEntity.toUpdateDto(): ScheduleSlotUpdateDto = ScheduleSlotUpdateDto(
    subjectId = subjectId,
    dayOfWeek = dayOfWeek,
    time = time,
    endTime = endTime,
    slotType = slotType,
    room = room,
)

fun AttendanceResponseEntity.toDomain(): AttendanceResponse = AttendanceResponse(
    id = id,
    userId = userId,
    slotId = slotId,
    date = date,
    lectureHappened = lectureHappened,
    attended = attended,
    createdAt = createdAt,
    syncStatus = syncStatus,
)

fun AttendanceResponseDto.toEntity(syncStatus: SyncStatus = SyncStatus.SYNCED): AttendanceResponseEntity =
    AttendanceResponseEntity(
        id = id,
        userId = userId,
        slotId = slotId,
        date = date,
        lectureHappened = lectureHappened,
        attended = attended,
        createdAt = createdAt,
        syncStatus = syncStatus,
    )

fun AttendanceResponseEntity.toUpsertDto(): AttendanceResponseUpsertDto =
    AttendanceResponseUpsertDto(
        userId = userId,
        slotId = slotId,
        date = date,
        lectureHappened = lectureHappened,
        attended = attended,
    )
