package com.fitmate.data.wear

import android.util.Log
import com.fitmate.data.local.watch.WatchLocalDao
import com.fitmate.domain.model.FinishWorkout
import com.fitmate.domain.model.FinishWorkoutExercise
import com.fitmate.domain.repository.WorkoutRepository
import com.fitmate.wearprotocol.DEFAULT_HEART_RATE_LIMIT_BPM
import com.fitmate.wearprotocol.TodayWorkoutMessage
import com.fitmate.wearprotocol.WatchWorkoutPayload
import com.fitmate.wearprotocol.WatchSessionStatus
import com.fitmate.wearprotocol.WearJson
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject

private const val TAG = "FitMateWatchUpload"

// 워치에는 체감 난이도 화면이 없어 심박으로 정한다.
// 심박 경고가 떴거나 기준 심박을 넘었으면 "거의 한계였어요", 아니면 "적당히 힘들었어요"
private const val DIFFICULTY_APPROPRIATE = "APPROPRIATE"
private const val DIFFICULTY_NEAR_LIMIT = "NEAR_LIMIT"

private val ServerZone: ZoneId = ZoneId.of("Asia/Seoul")
private val EndedAtFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")

// 워치 운동을 서버 운동 기록으로 올린다 (휴대폰에서 운동할 때와 같은 시작 → 종료 API)
// - 워치에서 운동을 시작한 기록이 오면 운동 시작 API로 서버 기록 ID를 받아 둔다
// - 끝난 기록이 오면 운동 종료 API로 시간 / 세트 / 심박을 보낸다
// 실패하면 로컬 DB에 남겨 두고, 다음에 워치 기록을 받거나 앱을 열 때 다시 보낸다
class WatchServerUploader @Inject constructor(
    private val dao: WatchLocalDao,
    private val workoutRepository: WorkoutRepository
) {

    suspend fun sync(sessionId: String) = lock.withLock { syncLocked(sessionId) }

    suspend fun syncPending() = lock.withLock {
        dao.getPendingUploadSessionIds().forEach { syncLocked(it) }
    }

    private suspend fun syncLocked(sessionId: String) {
        val session = dao.getSession(sessionId) ?: return
        if (session.uploadedAt != null) return

        var serverStartedAt = session.serverStartedAt
        val recordId = session.serverRecordId ?: workoutRepository.startWorkout(session.dailyRoutineId)
            .onSuccess {
                serverStartedAt = System.currentTimeMillis()
                dao.setServerRecord(sessionId, it, serverStartedAt!!)
            }
            .getOrElse { error ->
                Log.w(TAG, "서버 운동 시작 실패", error)
                dao.setUploadError(sessionId, error.message ?: "운동 시작 실패")
                return
            }

        if (session.status != WatchSessionStatus.FINISHED.name) return

        val results = dao.getExerciseResults(sessionId)
        // 수행 시간은 서버 필수값. 워치가 잰 시간이 없으면(예전 기록) 시간 운동은 계획 시간으로 채운다
        val plannedWorkout = plannedWorkout(session.dailyRoutineId)
        val plannedDurations = plannedWorkout?.exercises.orEmpty().mapNotNull { exercise ->
            exercise.durationSeconds?.let { exercise.routineExerciseId to it }
        }.toMap()
        val heartRateLimit = plannedWorkout?.heartRateLimitBpm ?: DEFAULT_HEART_RATE_LIMIT_BPM
        val overHeartRateLimit = dao.getHeartRates(sessionId).any { it.warning } ||
            (session.maxHeartRate ?: 0) >= heartRateLimit
        val request = FinishWorkout(
            dailyRoutineId = session.dailyRoutineId,
            workoutRecordId = recordId,
            // 휴대폰과 끊겨 있다가 늦게 시작 API를 부른 경우, 종료 시각을 서버 시작 시각 뒤로 맞춘다
            endedAt = Instant.ofEpochMilli(
                // 시작 시각을 모르면(기록해 두기 전 버전) 지금 시각으로 보정한다
                maxOf(session.endedAt ?: session.watchUpdatedAt, (serverStartedAt ?: System.currentTimeMillis()) + 1_000)
            )
                .atZone(ServerZone)
                .format(EndedAtFormat),
            actualExerciseSeconds = session.exerciseSeconds,
            actualRestSeconds = session.restSeconds,
            minHeartRate = session.minHeartRate,
            maxHeartRate = session.maxHeartRate,
            exercises = results.map { result ->
                val planned = plannedDurations[result.routineExerciseId]?.let { it * result.completedSets } ?: 0
                FinishWorkoutExercise(
                    routineExerciseId = result.routineExerciseId,
                    completedSetCount = result.completedSets,
                    completedDurationSeconds = result.exerciseSeconds.toInt().takeIf { it > 0 } ?: planned,
                    minHeartRate = result.minHeartRate,
                    maxHeartRate = result.maxHeartRate
                )
            },
            perceivedDifficulty = if (overHeartRateLimit) DIFFICULTY_NEAR_LIMIT else DIFFICULTY_APPROPRIATE
        )
        workoutRepository.finishWorkout(request)
            .onSuccess {
                dao.markUploaded(sessionId, System.currentTimeMillis())
                Log.d(TAG, "워치 운동 서버 저장 완료 (기록 $recordId)")
            }
            .onFailure { error ->
                Log.w(TAG, "서버 운동 종료 실패", error)
                dao.setUploadError(sessionId, error.message ?: "운동 종료 실패")
            }
    }

    // 워치에 보낸 오늘 운동 (시간 운동의 계획 시간 / 심박 기준)
    private suspend fun plannedWorkout(dailyRoutineId: Long): WatchWorkoutPayload? {
        val json = dao.getWorkoutPush()?.payloadJson ?: return null
        val workout = runCatching { WearJson.decodeFromString(TodayWorkoutMessage.serializer(), json) }
            .getOrNull()?.workout ?: return null
        return workout.takeIf { it.dailyRoutineId == dailyRoutineId }
    }

    private companion object {
        // 같은 운동을 동시에 두 번 시작 / 종료하지 않도록 (서비스와 화면이 함께 부를 수 있다)
        val lock = Mutex()
    }
}
