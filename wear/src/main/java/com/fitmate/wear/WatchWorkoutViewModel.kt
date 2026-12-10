package com.fitmate.wear

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fitmate.wear.data.TodayWorkoutState
import com.fitmate.wear.data.WatchPhase
import com.fitmate.wear.health.HeartRateReading
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

internal const val AddRestSeconds = 30

// 기준 심박을 이만큼 연속으로 넘으면 경고 (측정은 약 1초 간격)
private const val HighHeartRateReadings = 3

// 경고 후 심박이 기준보다 이만큼 내려가야 다시 경고한다
private const val HeartRateRearmMarginBpm = 10

private const val TAG = "FitMateWatchWorkout"

// 워치 운동 흐름: 오늘 운동 받기 → 시작 → 세트 완료 → 휴식 → ... → 운동 끝
// 화면 상태는 바로 바꾸고, 진행 상황 / 심박 / 경고는 로컬 DB에 순서대로 저장한 뒤 휴대폰으로 보낸다
class WatchWorkoutViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as WatchApplication
    private val repository = app.repository
    private val heartRateMonitor = app.heartRateMonitor

    val todayWorkout: StateFlow<TodayWorkoutState> = repository.todayWorkout
        .stateIn(viewModelScope, SharingStarted.Eagerly, TodayWorkoutState.Loading)

    private val _step = MutableStateFlow<WatchStep>(WatchStep.Ready)
    val step: StateFlow<WatchStep> = _step.asStateFlow()

    // 시작한 뒤에는 휴대폰에서 새 운동을 받아도 진행 중인 운동을 그대로 쓴다
    private val _activeWorkout = MutableStateFlow<WatchWorkout?>(null)
    val activeWorkout: StateFlow<WatchWorkout?> = _activeWorkout.asStateFlow()

    private val sessionId = MutableStateFlow<String?>(null)

    // 휴대폰이 끝난 운동을 저장했다고 알려오면 true
    @OptIn(ExperimentalCoroutinesApi::class)
    val synced: StateFlow<Boolean> = sessionId
        .flatMapLatest { id -> id?.let { repository.observeSession(it) } ?: flowOf(null) }
        .map { it?.phoneAckedAt != null }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    // DB 저장 순서를 지키는 줄 (세션 → 세트 / 휴식 / 심박 → 종료).
    // 화면을 닫아도 남은 저장은 마치도록 앱 범위에서 처리한다
    private val writes = Channel<suspend () -> Unit>(Channel.UNLIMITED)

    private var startedAt = 0L
    private var restLogId: Long? = null
    private var heartRateJob: Job? = null
    private var highReadings = 0
    private var warningArmed = true

    // 권한 결과는 MainActivity가 알려준다. 다시 켰을 때 이어지는 운동에도 쓴다
    private var heartRatePermitted = false

    init {
        app.applicationScope.launch {
            for (write in writes) {
                try {
                    write()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e(TAG, "운동 기록 저장 실패", e)
                }
            }
        }
        viewModelScope.launch {
            repository.resendUnackedSessions()
            repository.refreshTodayWorkout()
        }
        viewModelScope.launch { resumeInProgressSession() }
    }

    private fun write(block: suspend () -> Unit) {
        writes.trySend(block)
    }

    fun retry() {
        viewModelScope.launch { repository.refreshTodayWorkout() }
    }

    // 운동을 시작하기 전일 때만 새로 받는다 (진행 중인 운동은 그대로)
    fun onOpenedFromPhone() {
        if (_step.value == WatchStep.Ready) retry()
    }

    fun onHeartRatePermission(granted: Boolean) {
        heartRatePermitted = granted
        val id = sessionId.value
        if (granted && id != null && _step.value !is WatchStep.Finished) startHeartRate(id)
    }

    // 앱이 꺼졌다 켜졌으면 진행 중이던 운동을 마지막으로 끝낸 세트 다음부터 이어간다
    private suspend fun resumeInProgressSession() {
        val workout = todayWorkout.filterIsInstance<TodayWorkoutState.Ready>().first().workout
        if (_step.value != WatchStep.Ready) return
        val session = repository.findInProgressSession(workout.dailyRoutineId) ?: return
        if (_step.value != WatchStep.Ready) return
        sessionId.value = session.sessionId
        startedAt = repository.getSessionStartedAt(session.sessionId) ?: System.currentTimeMillis()
        // 다시 받은 오늘 운동에는 시작 전에 정한 중량이 없을 수 있어 세션에 남긴 값을 넣는다
        _activeWorkout.value = workout.withWeights(repository.getSessionWeights(session.sessionId))
        val last = session.completedSets.maxWithOrNull(compareBy({ it.exerciseIndex }, { it.setIndex }))
        val next = if (last == null) {
            WatchProgress(0, 0)
        } else {
            workout.nextAfter(WatchProgress(last.exerciseIndex, last.setIndex))
        }
        if (next == null) {
            finish(session.sessionId)
        } else {
            _step.value = WatchStep.Exercising(next)
            startHeartRate(session.sessionId)
        }
    }

    // 중량을 정해야 하는 운동이 있으면 중량 설정부터, 없으면 바로 운동을 시작한다
    fun start() {
        val workout = (todayWorkout.value as? TodayWorkoutState.Ready)?.workout ?: return
        if (_step.value != WatchStep.Ready || workout.exercises.isEmpty()) return
        val pending = workout.exerciseIndexesNeedingWeight
        if (pending.isEmpty()) {
            begin(workout, emptyMap())
        } else {
            _step.value = WatchStep.WeightSetting(pending = pending, weightKg = DefaultStartWeightKg)
        }
    }

    fun changeWeight(deltaKg: Int) {
        val setting = _step.value as? WatchStep.WeightSetting ?: return
        _step.value = setting.copy(weightKg = (setting.weightKg + deltaKg).coerceIn(MinWeightKg, MaxWeightKg))
    }

    // 지금 운동의 중량을 정하고 다음 운동으로. 다 정했으면 운동을 시작한다
    fun confirmWeight() {
        val setting = _step.value as? WatchStep.WeightSetting ?: return
        val weights = setting.weights + (setting.exerciseIndex to setting.weightKg)
        val rest = setting.pending.drop(1)
        if (rest.isNotEmpty()) {
            // 다음 운동도 방금 정한 중량에서 시작한다
            _step.value = WatchStep.WeightSetting(pending = rest, weightKg = setting.weightKg, weights = weights)
            return
        }
        val workout = (todayWorkout.value as? TodayWorkoutState.Ready)?.workout ?: run {
            _step.value = WatchStep.Ready
            return
        }
        begin(workout, weights)
    }

    // 중량 설정에서 뒤로가기: 시작 전 화면으로 돌아간다
    fun cancelWeightSetting() {
        if (_step.value is WatchStep.WeightSetting) _step.value = WatchStep.Ready
    }

    private fun begin(workout: WatchWorkout, weights: Map<Int, Int>) {
        val active = workout.withWeights(weights)
        val id = UUID.randomUUID().toString()
        sessionId.value = id
        _activeWorkout.value = active
        startedAt = System.currentTimeMillis()
        _step.value = WatchStep.Exercising(WatchProgress(0, 0))
        write { repository.startSession(active, id, startedAt, weights) }
        startHeartRate(id)
    }

    fun completeSet() {
        val workout = _activeWorkout.value ?: return
        val id = sessionId.value ?: return
        val current = _step.value as? WatchStep.Exercising ?: return
        val progress = current.progress
        val exercise = workout.exercises[progress.exerciseIndex]
        write { repository.completeSet(id, exercise.routineExerciseId, progress.exerciseIndex, progress.setIndex) }

        val next = workout.nextAfter(progress)
        if (next == null) finish(id) else startRest(next)
    }

    // 경고 화면에서 "휴식하러 가기"
    fun restFromWarning() {
        val warning = _step.value as? WatchStep.HeartRateWarning ?: return
        startRest(warning.next)
    }

    fun addRestTime() {
        val resting = _step.value as? WatchStep.Resting ?: return
        _step.value = resting.copy(totalSeconds = resting.totalSeconds + AddRestSeconds)
        write { restLogId?.let { repository.extendRest(it, AddRestSeconds) } }
    }

    fun endRest() {
        val resting = _step.value as? WatchStep.Resting ?: return
        _step.value = WatchStep.Exercising(resting.next)
        write {
            restLogId?.let { repository.endRest(it) }
            restLogId = null
        }
    }

    private fun startRest(next: WatchProgress) {
        val workout = _activeWorkout.value ?: return
        val id = sessionId.value ?: return
        // 방금 끝낸 운동의 휴식 시간. 경고에서 온 경우는 다음 세트 운동 기준
        val finishedExercise = (_step.value as? WatchStep.Exercising)?.progress?.exerciseIndex ?: next.exerciseIndex
        val seconds = workout.exercises[finishedExercise].restSeconds ?: workout.restSeconds
        _step.value = WatchStep.Resting(next = next, totalSeconds = seconds)
        write { restLogId = repository.startRest(id, seconds) }
    }

    private fun elapsedMinutes(): Int = ((System.currentTimeMillis() - startedAt) / 60_000).toInt()

    // 화면은 바로 운동 끝으로 바꾸고, 측정 종료 / 기록 마무리 / 휴대폰 전송은 줄 서서 한다
    private fun finish(id: String) {
        _step.value = WatchStep.Finished(elapsedMinutes())
        heartRateJob?.cancel()
        heartRateJob = null
        write {
            heartRateMonitor.stop()
            repository.finishSession(id)
        }
    }

    // ---------- 심박 ----------

    private fun startHeartRate(sessionId: String) {
        if (!heartRatePermitted || heartRateJob != null) return
        heartRateJob = viewModelScope.launch {
            // 측정 시작 전에 구독해야 첫 값을 놓치지 않는다
            val collector = launch { heartRateMonitor.readings.collect { onHeartRates(sessionId, it) } }
            if (!heartRateMonitor.start()) collector.cancel()
        }
    }

    private fun onHeartRates(sessionId: String, readings: List<HeartRateReading>) {
        val workout = _activeWorkout.value ?: return
        val (phase, exerciseIndex) = when (val current = _step.value) {
            is WatchStep.Exercising -> WatchPhase.EXERCISE to current.progress.exerciseIndex
            is WatchStep.Resting -> WatchPhase.REST to current.next.exerciseIndex
            is WatchStep.HeartRateWarning -> WatchPhase.WARNING to current.next.exerciseIndex
            else -> return
        }
        val exerciseId = workout.exercises[exerciseIndex].routineExerciseId
        write { repository.addHeartRates(sessionId, readings, exerciseId, phase) }
        readings.forEach { checkHeartRate(sessionId, it.bpm, workout.heartRateLimitBpm, exerciseId) }
    }

    // 운동 중 기준 심박을 연달아 넘으면 경고 화면으로 보낸다. 경고 후에는 심박이 내려가야 다시 경고한다
    private fun checkHeartRate(sessionId: String, bpm: Int, limit: Int, exerciseId: Long) {
        if (bpm < limit - HeartRateRearmMarginBpm) warningArmed = true
        highReadings = if (bpm >= limit) highReadings + 1 else 0

        val exercising = _step.value as? WatchStep.Exercising ?: return
        if (warningArmed && highReadings >= HighHeartRateReadings) {
            warningArmed = false
            highReadings = 0
            // 하던 세트는 끝내지 않았으므로 쉬고 나서 같은 세트부터 한다
            _step.value = WatchStep.HeartRateWarning(next = exercising.progress)
            write { repository.addHeartRateWarning(sessionId, bpm, exerciseId) }
        }
    }

    override fun onCleared() {
        // 운동 중에 앱을 닫으면 측정을 멈춘다 (배터리). 세션은 DB에 남아 다시 열면 이어서 측정한다
        if (heartRateJob != null) {
            heartRateJob?.cancel()
            write { heartRateMonitor.stop() }
        }
        // 남은 저장을 마치면 줄을 닫는다
        writes.close()
    }
}
