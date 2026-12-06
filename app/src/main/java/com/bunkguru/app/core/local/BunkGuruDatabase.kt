package com.bunkguru.app.core.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.bunkguru.app.core.local.dao.AttendanceResponseDao
import com.bunkguru.app.core.local.dao.ProfileDao
import com.bunkguru.app.core.local.dao.ScheduleSlotDao
import com.bunkguru.app.core.local.dao.SubjectDao
import com.bunkguru.app.core.local.entity.AttendanceResponseEntity
import com.bunkguru.app.core.local.entity.ProfileEntity
import com.bunkguru.app.core.local.entity.ScheduleSlotEntity
import com.bunkguru.app.core.local.entity.SubjectEntity

@Database(
    entities = [
        ProfileEntity::class,
        SubjectEntity::class,
        ScheduleSlotEntity::class,
        AttendanceResponseEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class BunkGuruDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun subjectDao(): SubjectDao
    abstract fun scheduleSlotDao(): ScheduleSlotDao
    abstract fun attendanceResponseDao(): AttendanceResponseDao
}
