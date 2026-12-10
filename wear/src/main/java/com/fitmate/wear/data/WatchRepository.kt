package com.fitmate.wear.data

import com.fitmate.wear.WatchExercise
import com.fitmate.wear.WatchSet
import com.fitmate.wear.WatchWorkout
import com.fitmate.wear.health.HeartRateReading
import com.fitmate.wear.sync.PhoneLink
import com.fitmate.wearprotocol.HeartRateSamplePayload
import com.fitmate.wearprotocol.TodayWorkoutMessage
import com.fitmate.wearprotocol.TodayWorkoutStatus
import com.fitmate.wearprotocol.WatchExerciseResultPayload
import com.fitmate.wearprotocol.WatchExerciseWeightPayload
import com.fitmate.wearprotocol.WatchSessionPayload
import com.fitmate.wearprotocol.WatchSessionStatus
import com.fitmate.wearprotocol.WearJson
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.withTimeoutOrNull
import java.time.LocalDate
import kotlin.math.roundToInt

// 심박 원본을 휴대폰에 보낼 때 이 간격으로 평균을 낸다
private const val HeartRateBucketMillis = 10_000L

// 휴대폰은 서버에서 오늘 운동을 받아 답한다
private const val PhoneResponseTimeoutMillis = 20_000L

sealed interface TodayWorkoutState {
    data object Loading : TodayWorkoutState
    data class Ready(val workout: WatchWorkout) : TodayWorkoutState
    data class Empty(val message: String) : TodayWorkoutState
}

// 진행 중이던 운동을 다시 열 때 필요한 정보
data class InProgressSession(
    val sessionId: String,
    val completedSets: List<SetLogEntity>
)

// 워치 데이터는 모두 로컬 DB에 먼저 저장하고, 휴대폰에는 DB 내용을 모아 보낸다
class WatchRepository(
    private val dao: WatchDao,
    private val phone: PhoneLink
) {

    // ---------- 오늘 운동 ----------

    @OptIn(ExperimentalCoroutinesApi::class)
    val todayWorkout: Flow<TodayWorkoutState> =
        combine(dao.observeLatestWorkout(), dao.observeSyncState()) { workout, sync -> workout to sync }
            .mapLatest { (workout, sync) ->
                val today = LocalDate.now()
                when {
                    // 받아둔 오늘 운동이 있으면 휴대폰과 끊겨 있어도 진행할 수 있다.
                    // 서버 날짜(한국 시간)와 워치 시간대가 다를 수 있어, 오늘 받은 운동도 오늘 운동으로 본다
                    workout != null && (workout.workoutDate == today.toString() || workout.receivedAt.toLocalDate() == today) ->
                        TodayWorkoutState.Ready(workout.toModel())
                    sync?.status == null -> TodayWorkoutState.Loading
                    sync.status == TodayWorkoutStatus.NO_WORKOUT.name -> TodayWorkoutState.Empty("오늘은 운동하는\n날이 아니에요")
                    sync.status == TodayWorkoutStatus.ERROR.name ->
                        TodayWorkoutState.Empty(sync.message ?: "휴대폰 FitMate 앱을\n확인해주세요")
                    else -> TodayWorkoutState.Empty("오늘 운동을\n받지 못했어요")
                }
            }

    // 휴대폰에 오늘 운동을 요청하고 답을 기다린다. 받은 운동은 리스너 서비스가 DB에 넣는다
    suspend fun refreshTodayWorkout() {
        val previous = dao.getSyncState()
        dao.upsertSyncState(
            PhoneSyncStateEntity(status = null, message = null, requestedAt = System.currentTimeMillis(), receivedAt = previous?.receivedAt)
        )

        if (!phone.requestTodayWorkout()) {
            // 휴대폰과 끊겨 있으면 전에 올라와 있던 운동이라도 쓴다
            phone.readTodayWorkout()?.let { saveTodayWorkout(it) }
            if (dao.getSyncState()?.status == null) markSyncError("휴대폰과 연결되지\n않았어요")
            return
        }
        withTimeoutOrNull(PhoneResponseTimeoutMillis) {
            dao.observeSyncState().first { it?.status != null }
        } ?: markSyncError("휴대폰이 응답하지\n않아요")
    }

    private suspend fun markSyncError(message: String) {
        val state = dao.getSyncState() ?: PhoneSyncStateEntity(status = null, message = null, requestedAt = null, receivedAt = null)
        dao.upsertSyncState(state.copy(status = TodayWorkoutStatus.ERROR.name, message = message))
    }

    suspend fun saveTodayWorkout(message: TodayWorkoutMessage) {
        val workout = message.workout?.takeIf { message.status == TodayWorkoutStatus.READY }
        // 받을 때마다 통째로 바꾼다. 진행 중이던 세션은 dailyRoutineId로 다시 찾는다
        dao.replaceWorkout(
            workout?.let {
                WorkoutEntity(
                    dailyRoutineId = it.dailyRoutineId,
                    workoutDate = it.workoutDate,
                    title = it.title,
                    restSeconds = it.restSeconds,
                    heartRateLimitBpm = it.heartRateLimitBpm,
                    receivedAt = System.currentTimeMillis()
                )
            },
            workout?.exercises.orEmpty().mapIndexed { index, exercise ->
                WorkoutExerciseEntity(
                    routineExerciseId = exercise.routineExerciseId,
                    dailyRoutineId = workout!!.dailyRoutineId,
                    orderIndex = index,
                    name = exercise.name,
                    setCount = exercise.setCount,
                    weightKg = exercise.weightKg,
                    reps = exercise.reps,
                    durationSeconds = exercise.durationSeconds,
                    restSeconds = exercise.restSeconds,
                    weightRequired = exercise.weightRequired
                )
            }
        )
        val previous = dao.getSyncState()
        dao.upsertSyncState(
            PhoneSyncStateEntity(
                status = message.status.name,
                message = message.message,
                requestedAt = previous?.requestedAt,
                receivedAt = System.currentTimeMillis()
            )
        )
    }

    // ---------- 운동 세션 ----------

    // weights: 시작 전에 정한 중량 (운동 순서 → kg)
    suspend fun startSession(workout: WatchWorkout, sessionId: String, startedAt: Long, weights: Map<Int, Int> = emptyMap()) {
        val weightPayloads = weights.toSortedMap().mapNotNull { (index, kg) ->
            workout.exercises.getOrNull(index)?.let { WatchExerciseWeightPayload(it.routineExerciseId, index, kg) }
        }
        dao.insertSession(
            SessionEntity(
                sessionId = sessionId,
                dailyRoutineId = workout.dailyRoutineId,
                workoutDate = workout.workoutDate,
                status = WatchSessionStatus.IN_PROGRESS.name,
                startedAt = startedAt,
                endedAt = null,
                sentAt = null,
                phoneAckedAt = null,
                exerciseWeightsJson = weightPayloads.takeIf { it.isNotEmpty() }?.let { WearJson.encodeToString(WeightsSerializer, it) }
            )
        )
        sendSession(sessionId)
    }

    // 진행 중이던 운동을 다시 열 때 시작 전에 정한 중량 (운동 순서 → kg)
    suspend fun getSessionWeights(sessionId: String): Map<Int, Int> =
        dao.getSession(sessionId)?.weights().orEmpty().associate { it.exerciseIndex to it.weightKg }

    private fun SessionEntity.weights(): List<WatchExerciseWeightPayload> =
        exerciseWeightsJson?.let { json -> runCatching { WearJson.decodeFromString(WeightsSerializer, json) }.getOrNull() }.orEmpty()

    suspend fun findInProgressSession(dailyRoutineId: Long): InProgressSession? {
        val session = dao.findInProgressSession(dailyRoutineId) ?: return null
        return InProgressSession(session.sessionId, dao.getSetLogs(session.sessionId))
    }

    fun observeSession(sessionId: String): Flow<SessionEntity?> = dao.observeSession(sessionId)

    suspend fun getSessionStartedAt(sessionId: String): Long? = dao.getSession(sessionId)?.startedAt

    suspend fun completeSet(sessionId: String, routineExerciseId: Long, exerciseIndex: Int, setIndex: Int) {
        dao.insertSetLog(
            SetLogEntity(
                sessionId = sessionId,
                routineExerciseId = routineExerciseId,
                exerciseIndex = exerciseIndex,
                setIndex = setIndex,
                completedAt = System.currentTimeMillis()
            )
        )
        sendSession(sessionId)
    }

    suspend fun startRest(sessionId: String, plannedSeconds: Int): Long =
        dao.insertRestLog(
            RestLogEntity(sessionId = sessionId, startedAt = System.currentTimeMillis(), endedAt = null, plannedSeconds = plannedSeconds)
        )

    suspend fun extendRest(restLogId: Long, seconds: Int) = dao.extendRestLog(restLogId, seconds)

    suspend fun endRest(restLogId: Long) = dao.endRestLog(restLogId, System.currentTimeMillis())

    suspend fun addHeartRates(
        sessionId: String,
        readings: List<HeartRateReading>,
        routineExerciseId: Long?,
        phase: WatchPhase
    ) {
        dao.insertHeartRateSamples(
            readings.map {
                HeartRateSampleEntity(
                    sessionId = sessionId,
                    time = it.time,
                    bpm = it.bpm,
                    routineExerciseId = routineExerciseId,
                    phase = phase.name
                )
            }
        )
    }

    suspend fun addHeartRateWarning(sessionId: String, bpm: Int, routineExerciseId: Long?) {
        dao.insertHeartRateWarning(
            HeartRateWarningEntity(
                sessionId = sessionId,
                time = System.currentTimeMillis(),
                bpm = bpm,
                routineExerciseId = routineExerciseId
            )
        )
        sendSession(sessionId)
    }

    suspend fun finishSession(sessionId: String) {
        val now = System.currentTimeMillis()
        dao.closeOpenRestLogs(sessionId, now)
        dao.updateSessionStatus(sessionId, WatchSessionStatus.FINISHED.name, now)
        sendSession(sessionId)
    }

    suspend fun markSessionAcked(sessionId: String) {
        dao.markSessionAcked(sessionId, System.currentTimeMillis())
    }

    // 휴대폰이 받았다고 알려오지 않은 끝난 운동을 다시 보낸다
    suspend fun resendUnackedSessions() {
        dao.getUnackedFinishedSessions().forEach { sendSession(it.sessionId) }
    }

    private suspend fun sendSession(sessionId: String) {
        val payload = buildSessionPayload(sessionId) ?: return
        if (phone.putSession(payload)) dao.markSessionSent(sessionId, payload.updatedAt)
    }

    private suspend fun buildSessionPayload(sessionId: String): WatchSessionPayload? {
        val session = dao.getSession(sessionId) ?: return null
        val now = System.currentTimeMillis()
        val end = session.endedAt ?: now
        val setLogs = dao.getSetLogs(sessionId)
        val samples = dao.getHeartRateSamples(sessionId)
        val warnings = dao.getHeartRateWarnings(sessionId)

        val restLogs = dao.getRestLogs(sessionId)
        val restMillis = restLogs.sumOf { ((it.endedAt ?: end) - it.startedAt).coerceAtLeast(0) }
        val activeMillis = activeMillisByExercise(session.startedAt, setLogs, restLogs)
        val totalMillis = (end - session.startedAt).coerceAtLeast(0)

        // 루틴의 모든 운동을 보낸다 (한 세트도 못 한 운동은 0세트).
        // 세트는 운동 순서로 센다: 휴대폰이 중량을 저장하면 서버 운동 ID가 바뀌어, 다시 받은 운동과 세트 기록의 ID가 다를 수 있다
        val exerciseIds = dao.getExercises(session.dailyRoutineId).map { it.routineExerciseId }
            .ifEmpty {
                setLogs.groupBy { it.exerciseIndex }.toSortedMap().values.map { it.first().routineExerciseId }
            }
        val exerciseSamples = samples.filter { it.phase == WatchPhase.EXERCISE.name }.groupBy { it.routineExerciseId }

        return WatchSessionPayload(
            sessionId = sessionId,
            dailyRoutineId = session.dailyRoutineId,
            workoutDate = session.workoutDate,
            status = WatchSessionStatus.valueOf(session.status),
            startedAt = session.startedAt,
            endedAt = session.endedAt,
            exerciseSeconds = (totalMillis - restMillis).coerceAtLeast(0) / 1000,
            restSeconds = restMillis / 1000,
            minHeartRate = samples.minOfOrNull { it.bpm },
            maxHeartRate = samples.maxOfOrNull { it.bpm },
            avgHeartRate = samples.takeIf { it.isNotEmpty() }?.map { it.bpm }?.average()?.roundToInt(),
            exercises = exerciseIds.mapIndexed { index, id ->
                val loggedIds = setLogs.filter { it.exerciseIndex == index }.map { it.routineExerciseId }.toSet() + id
                val heartRates = loggedIds.flatMap { exerciseSamples[it].orEmpty() }
                WatchExerciseResultPayload(
                    routineExerciseId = id,
                    exerciseIndex = index,
                    completedSets = setLogs.count { it.exerciseIndex == index },
                    exerciseSeconds = (activeMillis[index] ?: 0) / 1000,
                    minHeartRate = heartRates.minOfOrNull { it.bpm },
                    maxHeartRate = heartRates.maxOfOrNull { it.bpm }
                )
            },
            heartRateSamples = samples.groupBy { it.time / HeartRateBucketMillis }.map { (bucket, values) ->
                HeartRateSamplePayload(bucket * HeartRateBucketMillis, values.map { it.bpm }.average().roundToInt())
            },
            heartRateWarnings = warnings.map { HeartRateSamplePayload(it.time, it.bpm) },
            updatedAt = now,
            exerciseWeights = session.weights()
        )
    }

    // 세트마다 직전 세트 완료(또는 그 뒤 휴식 끝)부터 이 세트 완료까지를 운동한 시간으로 본다. 운동 순서 → millis
    private fun activeMillisByExercise(
        startedAt: Long,
        setLogs: List<SetLogEntity>,
        restLogs: List<RestLogEntity>
    ): Map<Int, Long> {
        val restEnds = restLogs.mapNotNull { it.endedAt }
        val result = mutableMapOf<Int, Long>()
        var boundary = startedAt
        setLogs.sortedBy { it.completedAt }.forEach { log ->
            val start = restEnds.filter { it in boundary..log.completedAt }.maxOrNull() ?: boundary
            result[log.exerciseIndex] = (result[log.exerciseIndex] ?: 0) + (log.completedAt - start).coerceAtLeast(0)
            boundary = log.completedAt
        }
        return result
    }

    private suspend fun WorkoutEntity.toModel(): WatchWorkout {
        val exercises = dao.getExercises(dailyRoutineId)
        return WatchWorkout(
            title = title,
            exercises = exercises.map { exercise ->
                WatchExercise(
                    name = exercise.name,
                    sets = List(exercise.setCount.coerceAtLeast(1)) {
                        WatchSet(exercise.weightKg, exercise.reps, exercise.durationSeconds)
                    },
                    // 서버에 이전 기록 API가 없어 아직 보여주지 않는다
                    previous = null,
                    routineExerciseId = exercise.routineExerciseId,
                    restSeconds = exercise.restSeconds,
                    weightRequired = exercise.weightRequired
                )
            },
            restSeconds = restSeconds,
            dailyRoutineId = dailyRoutineId,
            workoutDate = workoutDate,
            heartRateLimitBpm = heartRateLimitBpm
        )
    }
}

private val WeightsSerializer = ListSerializer(WatchExerciseWeightPayload.serializer())

private fun Long.toLocalDate(): LocalDate =
    java.time.Instant.ofEpochMilli(this).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
