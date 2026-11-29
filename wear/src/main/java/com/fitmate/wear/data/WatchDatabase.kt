package com.fitmate.wear.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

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
    version = 1,
    exportSchema = false
)
abstract class WatchDatabase : RoomDatabase() {
    abstract fun dao(): WatchDao

    companion object {
        fun create(context: Context): WatchDatabase =
            Room.databaseBuilder(context, WatchDatabase::class.java, "fitmate_watch.db").build()
    }
}
