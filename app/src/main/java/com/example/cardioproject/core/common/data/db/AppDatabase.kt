package com.example.cardioproject.core.common.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.cardioproject.anthrodiary.data.local.dao.AnthroMeasurementDao
import com.example.cardioproject.anthrodiary.data.local.entity.AnthroMeasurementEntity
import com.example.cardioproject.core.common.data.dao.TabataProfileDao
import com.example.cardioproject.core.common.data.dao.TagDao
import com.example.cardioproject.core.common.data.entity.TabataProfileEntity
import com.example.cardioproject.core.common.data.entity.TagEntity
import com.example.cardioproject.settings.data.local.dao.SavedDevicesDao
import com.example.cardioproject.settings.data.local.entity.SavedDeviceEntity
import com.example.cardioproject.workout.data.dao.WorkoutSessionDao
import com.example.cardioproject.workout.data.entity.WorkoutSessionDbEntity

@Database(
    entities = [TagEntity::class,
        WorkoutSessionDbEntity::class,
        TabataProfileEntity::class,
        AnthroMeasurementEntity::class,
        SavedDeviceEntity::class],
    version = 6,
    exportSchema = false
)
abstract class AppDatabase: RoomDatabase() {
    companion object {
        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE workout_session_history ADD COLUMN tabataPhaseStarts TEXT NOT NULL DEFAULT '[]'")
            }
        }
    }

    abstract fun tagDao(): TagDao
    abstract fun workoutSessionDao(): WorkoutSessionDao
    abstract fun tabataProfileDao(): TabataProfileDao
    abstract fun anthroMeasurementDao(): AnthroMeasurementDao
    abstract fun savedDevicesDao(): SavedDevicesDao
}