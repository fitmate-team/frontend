package com.fitmate.wear.health

import android.content.Context
import android.os.SystemClock
import android.util.Log
import androidx.concurrent.futures.await
import androidx.health.services.client.ExerciseUpdateCallback
import androidx.health.services.client.HealthServices
import androidx.health.services.client.data.Availability
import androidx.health.services.client.data.DataType
import androidx.health.services.client.data.ExerciseConfig
import androidx.health.services.client.data.ExerciseLapSummary
import androidx.health.services.client.data.ExerciseTrackedStatus
import androidx.health.services.client.data.ExerciseType
import androidx.health.services.client.data.ExerciseUpdate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import java.time.Instant
import kotlin.math.roundToInt

private const val TAG = "FitMateHeartRate"

data class HeartRateReading(val time: Long, val bpm: Int)

private val PreferredExerciseTypes = listOf(
    ExerciseType.STRENGTH_TRAINING,
    ExerciseType.WEIGHTLIFTING,
    ExerciseType.WORKOUT
)

// Health Services 운동(근력 운동)으로 심박수를 받는다.
// 화면이 꺼져도 측정은 이어지고, 그동안의 값은 모아서 한 번에 전달된다
class HeartRateMonitor(context: Context) {

    private val client = HealthServices.getClient(context).exerciseClient

    private val _readings = MutableSharedFlow<List<HeartRateReading>>(extraBufferCapacity = 64)
    val readings: SharedFlow<List<HeartRateReading>> = _readings.asSharedFlow()

    private val callback = object : ExerciseUpdateCallback {
        override fun onExerciseUpdateReceived(update: ExerciseUpdate) {
            // 측정 시각은 부팅 후 경과 시간으로 오므로 실제 시각으로 바꾼다
            val bootInstant = Instant.ofEpochMilli(System.currentTimeMillis() - SystemClock.elapsedRealtime())
            val readings = update.latestMetrics.getData(DataType.HEART_RATE_BPM).mapNotNull { point ->
                point.value.takeIf { it > 0 }?.let { bpm ->
                    HeartRateReading(point.getTimeInstant(bootInstant).toEpochMilli(), bpm.roundToInt())
                }
            }
            if (readings.isNotEmpty()) _readings.tryEmit(readings)
        }

        override fun onLapSummaryReceived(lapSummary: ExerciseLapSummary) = Unit

        override fun onRegistered() = Unit

        override fun onRegistrationFailed(throwable: Throwable) {
            Log.w(TAG, "심박 콜백 등록 실패", throwable)
        }

        override fun onAvailabilityChanged(dataType: DataType<*, *>, availability: Availability) = Unit
    }

    // 측정을 시작한다. 기기가 심박 측정을 지원하지 않거나 실패하면 false (운동은 심박 없이 진행)
    suspend fun start(): Boolean =
        try {
            val capabilities = client.getCapabilitiesAsync().await()
            // 근력 운동을 우선 쓰고, 기기가 지원하지 않으면 심박을 재는 다른 운동 타입으로 대신한다
            val exerciseType = PreferredExerciseTypes.firstOrNull { type ->
                type in capabilities.supportedExerciseTypes &&
                    DataType.HEART_RATE_BPM in capabilities.getExerciseTypeCapabilities(type).supportedDataTypes
            }
            if (exerciseType != null) {
                client.setUpdateCallback(callback)
                // 앱이 다시 켜졌을 때 이미 진행 중인 우리 운동이 있으면 이어서 받는다
                val info = client.getCurrentExerciseInfoAsync().await()
                if (info.exerciseTrackedStatus != ExerciseTrackedStatus.OWNED_EXERCISE_IN_PROGRESS) {
                    val config = ExerciseConfig.builder(exerciseType)
                        .setDataTypes(setOf(DataType.HEART_RATE_BPM))
                        .setIsAutoPauseAndResumeEnabled(false)
                        .setIsGpsEnabled(false)
                        .build()
                    client.startExerciseAsync(config).await()
                }
            } else {
                Log.w(TAG, "이 기기는 운동 중 심박 측정을 지원하지 않음")
            }
            exerciseType != null
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "심박 측정 시작 실패", e)
            false
        }

    suspend fun stop() {
        try {
            val info = client.getCurrentExerciseInfoAsync().await()
            if (info.exerciseTrackedStatus == ExerciseTrackedStatus.OWNED_EXERCISE_IN_PROGRESS) {
                client.endExerciseAsync().await()
            }
            client.clearUpdateCallbackAsync(callback).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "심박 측정 종료 실패", e)
        }
    }
}
