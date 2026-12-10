package com.fitmate.wear.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// 휴대폰에서 받은 오늘 운동. 새로 받으면 통째로 바꾼다
@Entity(tableName = "workout")
data class WorkoutEntity(
    @PrimaryKey val dailyRoutineId: Long,
    // yyyy-MM-dd
    val workoutDate: String,
    val title: String,
    val restSeconds: Int,
    val heartRateLimitBpm: Int,
    val receivedAt: Long
)

@Entity(
    tableName = "workout_exercise",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutEntity::class,
            parentColumns = ["dailyRoutineId"],
            childColumns = ["dailyRoutineId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("dailyRoutineId")]
)
data class WorkoutExerciseEntity(
    @PrimaryKey val routineExerciseId: Long,
    val dailyRoutineId: Long,
    val orderIndex: Int,
    val name: String,
    val setCount: Int,
    val weightKg: Int?,
    val reps: Int?,
    val durationSeconds: Int?,
    val restSeconds: Int?,
    // 중량 운동. weightKg가 없으면 시작 전에 처음 쓸 중량을 정한다
    @ColumnInfo(defaultValue = "0") val weightRequired: Boolean = false
)

// 휴대폰과 마지막으로 주고받은 상태 (한 줄만 쓴다)
@Entity(tableName = "phone_sync_state")
data class PhoneSyncStateEntity(
    @PrimaryKey val id: Int = 0,
    // TodayWorkoutStatus 이름. 아직 못 받았으면 null
    val status: String?,
    val message: String?,
    val requestedAt: Long?,
    val receivedAt: Long?
)

// 운동 한 번 (시작 ~ 끝)
@Entity(tableName = "session", indices = [Index("dailyRoutineId")])
data class SessionEntity(
    @PrimaryKey val sessionId: String,
    val dailyRoutineId: Long,
    val workoutDate: String,
    // WatchSessionStatus 이름
    val status: String,
    val startedAt: Long,
    val endedAt: Long?,
    // 휴대폰에 데이터 아이템을 마지막으로 올린 시각
    val sentAt: Long?,
    // 휴대폰이 끝난 세션을 저장했다고 알려온 시각
    val phoneAckedAt: Long?,
    // 시작 전에 정한 중량 (WatchExerciseWeightPayload 목록 JSON). 휴대폰에서 오늘 운동을 다시 받아도 유지된다
    val exerciseWeightsJson: String? = null
)

@Entity(
    tableName = "set_log",
    foreignKeys = [
        ForeignKey(
            entity = SessionEntity::class,
            parentColumns = ["sessionId"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["sessionId", "exerciseIndex", "setIndex"], unique = true)]
)
data class SetLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: String,
    val routineExerciseId: Long,
    val exerciseIndex: Int,
    val setIndex: Int,
    val completedAt: Long
)

@Entity(
    tableName = "rest_log",
    foreignKeys = [
        ForeignKey(
            entity = SessionEntity::class,
            parentColumns = ["sessionId"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId")]
)
data class RestLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: String,
    val startedAt: Long,
    val endedAt: Long?,
    // 처음 잡힌 휴식 시간 + 늘린 시간
    val plannedSeconds: Int
)

// 측정한 심박 원본
@Entity(
    tableName = "heart_rate_sample",
    foreignKeys = [
        ForeignKey(
            entity = SessionEntity::class,
            parentColumns = ["sessionId"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["sessionId", "time"])]
)
data class HeartRateSampleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: String,
    val time: Long,
    val bpm: Int,
    // 측정 당시 하던 운동 (휴식 중이면 다음 세트의 운동)
    val routineExerciseId: Long?,
    // WatchPhase 이름
    val phase: String
)

@Entity(
    tableName = "heart_rate_warning",
    foreignKeys = [
        ForeignKey(
            entity = SessionEntity::class,
            parentColumns = ["sessionId"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId")]
)
data class HeartRateWarningEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: String,
    val time: Long,
    val bpm: Int,
    val routineExerciseId: Long?
)

// 심박을 잰 시점의 운동 단계
enum class WatchPhase { EXERCISE, REST, WARNING }
