package com.fitmate.wear.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface WatchDao {

    // ---------- 오늘 운동 ----------

    @Query("SELECT * FROM workout ORDER BY receivedAt DESC LIMIT 1")
    fun observeLatestWorkout(): Flow<WorkoutEntity?>

    @Query("SELECT * FROM workout_exercise WHERE dailyRoutineId = :dailyRoutineId ORDER BY orderIndex")
    suspend fun getExercises(dailyRoutineId: Long): List<WorkoutExerciseEntity>

    @Query("DELETE FROM workout")
    suspend fun clearWorkouts()

    @Insert
    suspend fun insertWorkout(workout: WorkoutEntity)

    @Insert
    suspend fun insertExercises(exercises: List<WorkoutExerciseEntity>)

    @Transaction
    suspend fun replaceWorkout(workout: WorkoutEntity?, exercises: List<WorkoutExerciseEntity>) {
        clearWorkouts()
        if (workout != null) {
            insertWorkout(workout)
            insertExercises(exercises)
        }
    }

    @Query("SELECT * FROM phone_sync_state WHERE id = 0")
    fun observeSyncState(): Flow<PhoneSyncStateEntity?>

    @Query("SELECT * FROM phone_sync_state WHERE id = 0")
    suspend fun getSyncState(): PhoneSyncStateEntity?

    @Upsert
    suspend fun upsertSyncState(state: PhoneSyncStateEntity)

    // ---------- 운동 세션 ----------

    @Insert
    suspend fun insertSession(session: SessionEntity)

    @Query("SELECT * FROM session WHERE sessionId = :sessionId")
    suspend fun getSession(sessionId: String): SessionEntity?

    @Query("SELECT * FROM session WHERE sessionId = :sessionId")
    fun observeSession(sessionId: String): Flow<SessionEntity?>

    @Query("SELECT * FROM session WHERE dailyRoutineId = :dailyRoutineId AND status = 'IN_PROGRESS' ORDER BY startedAt DESC LIMIT 1")
    suspend fun findInProgressSession(dailyRoutineId: Long): SessionEntity?

    // 휴대폰이 아직 받았다고 알려오지 않은 끝난 세션. 다시 보낸다
    @Query("SELECT * FROM session WHERE status = 'FINISHED' AND phoneAckedAt IS NULL")
    suspend fun getUnackedFinishedSessions(): List<SessionEntity>

    @Query("UPDATE session SET status = :status, endedAt = :endedAt WHERE sessionId = :sessionId")
    suspend fun updateSessionStatus(sessionId: String, status: String, endedAt: Long?)

    @Query("UPDATE session SET sentAt = :sentAt WHERE sessionId = :sessionId")
    suspend fun markSessionSent(sessionId: String, sentAt: Long)

    @Query("UPDATE session SET phoneAckedAt = :ackedAt WHERE sessionId = :sessionId")
    suspend fun markSessionAcked(sessionId: String, ackedAt: Long)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSetLog(log: SetLogEntity)

    @Query("SELECT * FROM set_log WHERE sessionId = :sessionId ORDER BY exerciseIndex, setIndex")
    suspend fun getSetLogs(sessionId: String): List<SetLogEntity>

    @Insert
    suspend fun insertRestLog(log: RestLogEntity): Long

    @Query("UPDATE rest_log SET endedAt = :endedAt WHERE id = :id")
    suspend fun endRestLog(id: Long, endedAt: Long)

    @Query("UPDATE rest_log SET plannedSeconds = plannedSeconds + :seconds WHERE id = :id")
    suspend fun extendRestLog(id: Long, seconds: Int)

    // 끝나지 않은 휴식은 종료 시각으로 닫는다
    @Query("UPDATE rest_log SET endedAt = :endedAt WHERE sessionId = :sessionId AND endedAt IS NULL")
    suspend fun closeOpenRestLogs(sessionId: String, endedAt: Long)

    @Query("SELECT * FROM rest_log WHERE sessionId = :sessionId ORDER BY startedAt")
    suspend fun getRestLogs(sessionId: String): List<RestLogEntity>

    @Insert
    suspend fun insertHeartRateSamples(samples: List<HeartRateSampleEntity>)

    @Query("SELECT * FROM heart_rate_sample WHERE sessionId = :sessionId ORDER BY time")
    suspend fun getHeartRateSamples(sessionId: String): List<HeartRateSampleEntity>

    @Insert
    suspend fun insertHeartRateWarning(warning: HeartRateWarningEntity)

    @Query("SELECT * FROM heart_rate_warning WHERE sessionId = :sessionId ORDER BY time")
    suspend fun getHeartRateWarnings(sessionId: String): List<HeartRateWarningEntity>
}
