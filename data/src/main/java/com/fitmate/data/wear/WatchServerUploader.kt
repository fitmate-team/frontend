package com.fitmate.data.wear

import android.util.Log
import com.fitmate.data.local.watch.WatchLocalDao
import com.fitmate.data.local.watch.WatchSessionEntity
import com.fitmate.domain.model.FinishWorkout
import com.fitmate.domain.model.FinishWorkoutExercise
import com.fitmate.domain.model.FitMateException
import com.fitmate.domain.repository.WorkoutRepository
import com.fitmate.wearprotocol.TodayWorkoutMessage
import com.fitmate.wearprotocol.WatchExerciseWeightPayload
import com.fitmate.wearprotocol.WatchWorkoutPayload
import com.fitmate.wearprotocol.WatchSessionStatus
import com.fitmate.wearprotocol.WearJson
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject

private const val TAG = "FitMateWatchUpload"

private val ServerZone: ZoneId = ZoneId.of("Asia/Seoul")
private val EndedAtFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")

// 이미 시작한 운동은 오늘 루틴(중량)을 바꿀 수 없다
private const val WORKOUT_ALREADY_STARTED = "WORKOUT_ALREADY_STARTED"

// 워치 운동을 서버 운동 기록으로 올린다 (휴대폰에서 운동할 때와 같은 시작 → 종료 API)
// - 워치에서 운동을 시작한 기록이 오면 운동 시작 API로 서버 기록 ID를 받아 둔다.
//   워치에서 처음 쓸 중량을 정했으면 휴대폰 운동처럼 시작 API 전에 오늘 루틴에 저장한다
// - 중량을 저장하면 서버가 운동 ID를 새로 만들어, 종료 API에는 오늘 운동을 다시 받아 순서로 맞춘 ID를 보낸다
// - 끝난 기록은 사용자가 휴대폰 난이도 화면에서 체감 난이도를 고른 뒤에 운동 종료 API로 시간 / 세트 / 심박과 함께 보낸다
// 실패하면 로컬 DB에 남겨 두고, 다음에 워치 기록을 받거나 앱을 열 때 다시 보낸다
class WatchServerUploader @Inject constructor(
    private val dao: WatchLocalDao,
    private val workoutRepository: WorkoutRepository
) {

    suspend fun sync(sessionId: String) = lock.withLock { syncLocked(sessionId) }

    suspend fun syncPending() = lock.withLock {
        dao.getPendingUploadSessionIds().forEach { syncLocked(it) }
    }

    // 난이도 화면에서 고른 체감 난이도로 운동 종료 API를 보낸다. 성공하면 서버 운동 기록 ID
    suspend fun submitDifficulty(sessionId: String, perceivedDifficulty: String): Result<Long> = lock.withLock {
        dao.setPerceivedDifficulty(sessionId, perceivedDifficulty)
        syncLocked(sessionId)
        val session = dao.getSession(sessionId)
        val recordId = session?.serverRecordId
        if (session?.uploadedAt != null && recordId != null) {
            Result.success(recordId)
        } else {
            Result.failure(IllegalStateException(session?.uploadError ?: "운동 기록 저장 실패"))
        }
    }

    private suspend fun syncLocked(sessionId: String) {
        val session = dao.getSession(sessionId) ?: return
        if (session.uploadedAt != null) return

        var serverStartedAt = session.serverStartedAt
        if (session.serverRecordId == null && !saveWatchWeights(session)) return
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
        // 체감 난이도를 아직 안 골랐으면 종료는 미룬다 (워치 결과 화면 → 난이도 화면에서 보낸다)
        val perceivedDifficulty = session.perceivedDifficulty ?: return

        val results = dao.getExerciseResults(sessionId)
        // 수행 시간은 서버 필수값. 워치가 잰 시간이 없으면(예전 기록) 시간 운동은 계획 시간으로 채운다
        val plannedWorkout = plannedWorkout(session.dailyRoutineId)
        val plannedDurations = plannedWorkout?.exercises.orEmpty().mapNotNull { exercise ->
            exercise.durationSeconds?.let { exercise.routineExerciseId to it }
        }.toMap()
        // 중량을 저장해 서버 운동 ID가 바뀌었으면 운동 순서로 지금 ID를 찾는다
        val currentIds = currentExerciseIds(session)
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
                    routineExerciseId = currentIds?.let { ids ->
                        result.routineExerciseId.takeIf { it in ids } ?: ids.getOrNull(result.exerciseIndex)
                    } ?: result.routineExerciseId,
                    completedSetCount = result.completedSets,
                    completedDurationSeconds = result.exerciseSeconds.toInt().takeIf { it > 0 } ?: planned,
                    minHeartRate = result.minHeartRate,
                    maxHeartRate = result.maxHeartRate
                )
            },
            perceivedDifficulty = perceivedDifficulty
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

    // 워치에서 정한 중량을 오늘 루틴에 저장한다. 다시 시도해야 하면 false
    private suspend fun saveWatchWeights(session: WatchSessionEntity): Boolean {
        val weights = session.exerciseWeights()
        if (weights.isEmpty()) return true
        val today = workoutRepository.getTodayWorkout().getOrElse { error ->
            Log.w(TAG, "중량 저장 전 오늘 운동 조회 실패", error)
            dao.setUploadError(session.sessionId, error.message ?: "오늘 운동 조회 실패")
            return false
        }
        // 날짜가 바뀌어 오늘 루틴이 아니면 저장할 수 없다 (운동 기록은 그대로 보낸다)
        if (today.dailyRoutineId != session.dailyRoutineId) return true

        var changed = false
        val updated = today.exercises.mapIndexed { index, exercise ->
            val weight = weights.firstOrNull { it.routineExerciseId == exercise.routineExerciseId }
                ?: weights.firstOrNull { it.exerciseIndex == index }
            if (weight != null && exercise.weightKg != weight.weightKg) {
                changed = true
                exercise.copy(weightKg = weight.weightKg)
            } else {
                exercise
            }
        }
        // 이미 저장했으면 (시작 API만 실패해 다시 부르는 경우) 그대로 시작한다
        if (!changed) return true

        return workoutRepository.updateDailyRoutineExercises(session.dailyRoutineId, updated).fold(
            onSuccess = {
                Log.d(TAG, "워치에서 정한 중량 저장 완료")
                true
            },
            onFailure = { error ->
                if (error is FitMateException && error.code == WORKOUT_ALREADY_STARTED) {
                    // 휴대폰에서 먼저 시작한 경우. 중량은 못 바꾸지만 운동 기록은 이어서 보낸다
                    Log.w(TAG, "이미 시작한 운동이라 워치 중량을 저장하지 않음")
                    true
                } else {
                    Log.w(TAG, "워치 중량 저장 실패", error)
                    dao.setUploadError(session.sessionId, error.message ?: "중량 저장 실패")
                    false
                }
            }
        )
    }

    // 워치에서 중량을 정한 운동이면 서버의 지금 운동 ID (순서대로). 정하지 않았거나 조회에 실패하면 null
    private suspend fun currentExerciseIds(session: WatchSessionEntity): List<Long>? {
        if (session.exerciseWeights().isEmpty()) return null
        val today = workoutRepository.getTodayWorkout().getOrNull() ?: return null
        if (today.dailyRoutineId != session.dailyRoutineId) return null
        return today.exercises.map { it.routineExerciseId ?: return null }
    }

    private fun WatchSessionEntity.exerciseWeights(): List<WatchExerciseWeightPayload> =
        exerciseWeightsJson?.let { json ->
            runCatching { WearJson.decodeFromString(ListSerializer(WatchExerciseWeightPayload.serializer()), json) }.getOrNull()
        }.orEmpty()

    // 워치에 보낸 오늘 운동 (시간 운동의 계획 시간)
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
