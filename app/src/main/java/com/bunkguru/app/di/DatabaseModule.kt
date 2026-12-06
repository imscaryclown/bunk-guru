package com.bunkguru.app.di

import android.content.Context
import androidx.room.Room
import androidx.work.WorkManager
import com.bunkguru.app.core.local.BunkGuruDatabase
import com.bunkguru.app.core.local.dao.AttendanceResponseDao
import com.bunkguru.app.core.local.dao.ProfileDao
import com.bunkguru.app.core.local.dao.ScheduleSlotDao
import com.bunkguru.app.core.local.dao.SubjectDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): BunkGuruDatabase {
        return Room.databaseBuilder(
            context,
            BunkGuruDatabase::class.java,
            "bunk_guru.db",
        ).build()
    }

    @Provides
    fun provideProfileDao(database: BunkGuruDatabase): ProfileDao = database.profileDao()

    @Provides
    fun provideSubjectDao(database: BunkGuruDatabase): SubjectDao = database.subjectDao()

    @Provides
    fun provideScheduleSlotDao(database: BunkGuruDatabase): ScheduleSlotDao =
        database.scheduleSlotDao()

    @Provides
    fun provideAttendanceResponseDao(database: BunkGuruDatabase): AttendanceResponseDao =
        database.attendanceResponseDao()

    @Provides
    @Singleton
    fun provideWorkManager(@ApplicationContext context: Context): WorkManager =
        WorkManager.getInstance(context)
}
