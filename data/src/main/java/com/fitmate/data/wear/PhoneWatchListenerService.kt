package com.fitmate.data.wear

import android.util.Log
import com.fitmate.data.local.watch.WatchLocalDao
import com.fitmate.data.local.watch.WatchWorkoutPushEntity
import com.fitmate.data.repository.WatchRepositoryImpl
import com.fitmate.domain.model.FitMateException
import com.fitmate.domain.model.TodayWorkout
import com.fitmate.domain.repository.WorkoutRepository
import com.fitmate.wearprotocol.TodayWorkoutMessage
import com.fitmate.wearprotocol.TodayWorkoutStatus
import com.fitmate.wearprotocol.WatchExercisePayload
import com.fitmate.wearprotocol.WatchSessionPayload
import com.fitmate.wearprotocol.WatchSessionStatus
import com.fitmate.wearprotocol.WatchWorkoutPayload
import com.fitmate.wearprotocol.WearJson
import com.fitmate.wearprotocol.WearPaths
import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable
import com.google.android.gms.wearable.WearableListenerService
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

private const val TAG = "FitMateWatchSync"
private const val TODAY_ROUTINE_NOT_FOUND = "TODAY_ROUTINE_NOT_FOUND"
private const val DEFAULT_REST_SECONDS = 90

// 갤럭시 워치와 주고받는다 (앱이 꺼져 있어도 동작)
// - 워치가 오늘 운동을 요청하면 서버에서 받아 데이터 아이템으로 올린다
// - 워치가 올린 운동 기록을 로컬 DB에 저장하고, 끝난 운동이면 받았다고 알려준다
// 콜백은 백그라운드 스레드에서 불리고, 끝나면 서비스가 정리될 수 있어 작업을 마칠 때까지 기다린다
@AndroidEntryPoint
class PhoneWatchListenerService : WearableListenerService() {

    @Inject lateinit var workoutRepository: WorkoutRepository
    @Inject lateinit var watchRepository: WatchRepositoryImpl
    @Inject lateinit var watchLocalDao: WatchLocalDao
    @Inject lateinit var watchServerUploader: WatchServerUploader
    @Inject lateinit var watchIntegrationManager: WatchIntegrationManager

    override fun onMessageReceived(messageEvent: MessageEvent) {
        if (messageEvent.path != WearPaths.REQUEST_TODAY_WORKOUT) return

        runBlocking {
            sendTodayWorkout(messageEvent.sourceNodeId)
        }
    }

    override fun onDataChanged(dataEvents: DataEventBuffer) {
        val sessions = dataEvents
            .filter {
                it.type == DataEvent.TYPE_CHANGED &&
                        it.dataItem.uri.path.orEmpty()
                            .startsWith(WearPaths.SESSION_PREFIX)
            }
            .mapNotNull { event ->

                val json = DataMapItem
                    .fromDataItem(event.dataItem)
                    .dataMap
                    .getString(WearPaths.KEY_PAYLOAD)
                    ?: return@mapNotNull null

                val payload = runCatching {
                    WearJson.decodeFromString(
                        WatchSessionPayload.serializer(),
                        json
                    )
                }
                    .onFailure {
                        Log.w(TAG, "워치 운동 기록 형식 오류", it)
                    }
                    .getOrNull()
                    ?: return@mapNotNull null

                payload to event.dataItem.uri.host.orEmpty()
            }

        if (sessions.isEmpty()) return

        runBlocking {
            sessions.forEach { (payload, nodeId) ->

                watchRepository.saveFromWatch(payload, nodeId)

                if (payload.status == WatchSessionStatus.FINISHED) {
                    acknowledge(payload.sessionId, nodeId)
                }

                // 서버 운동 기록: 시작 기록이면 운동 시작,
                // 끝난 기록이면 운동 종료까지 보낸다
                watchServerUploader.sync(payload.sessionId)
            }
        }
    }

    // 오늘 운동 데이터 워치로 전송
    private suspend fun sendTodayWorkout(nodeId: String) {

        val now = System.currentTimeMillis()

        // 사용자 워치 연동 설정 확인
        val message = if (!watchIntegrationManager.isEnabled()) {

            Log.d(TAG, "워치 연동 비활성화 상태")

            TodayWorkoutMessage(
                status = TodayWorkoutStatus.ERROR,
                message = "휴대폰 FitMate 앱에서\n워치 연동 설정을 확인해주세요.",
                sentAt = now
            )

        } else {

            workoutRepository.getTodayWorkout().fold(
                onSuccess = { workout ->

                    TodayWorkoutMessage(
                        status = TodayWorkoutStatus.READY,
                        workout = workout.toWatchPayload(),
                        sentAt = now
                    )
                },

                onFailure = { error ->

                    if (error is CancellationException) {
                        throw error
                    }

                    if (
                        error is FitMateException &&
                        error.code == TODAY_ROUTINE_NOT_FOUND
                    ) {

                        TodayWorkoutMessage(
                            status = TodayWorkoutStatus.NO_WORKOUT,
                            sentAt = now
                        )

                    } else {

                        Log.w(
                            TAG,
                            "오늘 운동 조회 실패",
                            error
                        )

                        TodayWorkoutMessage(
                            status = TodayWorkoutStatus.ERROR,
                            message = "휴대폰 FitMate 앱을\n확인해주세요",
                            sentAt = now
                        )
                    }
                }
            )
        }

        val json = WearJson.encodeToString(
            TodayWorkoutMessage.serializer(),
            message
        )

        try {

            val request = PutDataMapRequest
                .create(WearPaths.TODAY_WORKOUT)
                .apply {
                    dataMap.putString(
                        WearPaths.KEY_PAYLOAD,
                        json
                    )

                    dataMap.putLong("sentAt", now)
                }
                .asPutDataRequest()
                .setUrgent()

            Wearable.getDataClient(this)
                .putDataItem(request)
                .await()

            watchLocalDao.upsertWorkoutPush(
                WatchWorkoutPushEntity(
                    status = message.status.name,
                    dailyRoutineId = message.workout?.dailyRoutineId,
                    payloadJson = json,
                    sentAt = now,
                    requestedByNodeId = nodeId
                )
            )

        } catch (e: CancellationException) {
            throw e

        } catch (e: Exception) {
            Log.w(
                TAG,
                "워치로 오늘 운동 전송 실패",
                e
            )
        }
    }

    // 워치에 운동 기록 수신 확인 전송
    private suspend fun acknowledge(
        sessionId: String,
        nodeId: String
    ) {
        try {

            Wearable.getMessageClient(this)
                .sendMessage(
                    nodeId,
                    WearPaths.SESSION_ACK_PREFIX + sessionId,
                    ByteArray(0)
                )
                .await()

        } catch (e: CancellationException) {
            throw e

        } catch (e: Exception) {

            // 못 보내면 워치가 다음에 다시 보낸다
            Log.w(
                TAG,
                "워치에 수신 확인 전송 실패",
                e
            )
        }
    }
}

private fun TodayWorkout.toWatchPayload() = WatchWorkoutPayload(
    dailyRoutineId = dailyRoutineId,
    workoutDate = workoutDate,
    title = title,
    restSeconds = averageRestSeconds.takeIf {
        it > 0
    } ?: DEFAULT_REST_SECONDS,

    exercises = exercises.mapNotNull { exercise ->

        val routineExerciseId = exercise.routineExerciseId
            ?: return@mapNotNull null

        WatchExercisePayload(
            routineExerciseId = routineExerciseId,
            name = exercise.exerciseName ?: exercise.exerciseCode,
            setCount = exercise.sets ?: 1,
            weightKg = exercise.weightKg,
            reps = exercise.reps,
            durationSeconds = exercise.durationSeconds,
            restSeconds = exercise.restSeconds,
            weightRequired = exercise.weightRequired
        )
    }
)