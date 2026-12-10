package com.fitmate.wear.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// 워치 로컬 DB: 휴대폰에서 받은 오늘 운동, 운동 세션(세트 / 휴식), 심박 원본, 심박 경고
@Database(
    entities = [
        WorkoutEntity::class,
        WorkoutExerciseEntity::class,
        PhoneSyncStateEntity::class,
        SessionEntity::class,
        SetLogEntity::class,
        RestLogEntity::class,
        HeartRateSampleEntity::class,
        HeartRateWarningEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class WatchDatabase : RoomDatabase() {
    abstract fun dao(): WatchDao

    companion object {
        fun create(context: Context): WatchDatabase =
            Room.databaseBuilder(context, WatchDatabase::class.java, "fitmate_watch.db")
                .addMigrations(Migration1To2)
                .build()

        // 2: 중량 운동 여부 / 시작 전에 정한 중량
        private val Migration1To2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE workout_exercise ADD COLUMN weightRequired INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE session ADD COLUMN exerciseWeightsJson TEXT")
            }
        }
    }
}
