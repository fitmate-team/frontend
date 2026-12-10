package com.fitmate.data.repository

import com.fitmate.data.local.watch.WatchExerciseResultEntity
import com.fitmate.data.local.watch.WatchHeartRateEntity
import com.fitmate.data.local.watch.WatchLocalDao
import com.fitmate.data.local.watch.WatchSessionEntity
import com.fitmate.data.wear.WatchServerUploader
import android.content.Context
import android.util.Log
import com.fitmate.domain.model.WatchExerciseResult
import com.fitmate.domain.model.WatchHeartRate
import com.fitmate.domain.model.WatchOpenResult
import com.fitmate.domain.model.WatchSession
import com.fitmate.domain.repository.WatchRepository
import com.fitmate.data.wear.WatchIntegrationManager
import com.fitmate.wearprotocol.WatchExerciseWeightPayload
import com.fitmate.wearprotocol.WatchSessionPayload
import com.fitmate.wearprotocol.WatchSessionStatus
import com.fitmate.wearprotocol.WearJson
import com.fitmate.wearprotocol.WearPaths
import kotlinx.serialization.builtins.ListSerializer
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.wearable.Wearable
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import com.google.android.gms.wearable.CapabilityClient
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

private const val TAG = "FitMateWatchSync"
private const val WATCH_CAPABILITY = "fitmate_watch"

class WatchRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dao: WatchLocalDao,
    private val uploader: WatchServerUploader,
    private val watchIntegrationManager: WatchIntegrationManager
) : WatchRepository {

    // 현재 FitMate 워치 앱 연결 상태 확인
    override suspend fun isWatchConnected(): Boolean =
        try {
            val capability = Wearable
                .getCapabilityClient(context)
                .getCapability(
                    WATCH_CAPABILITY,
                    CapabilityClient.FILTER_REACHABLE
                )
                .await()

            capability.nodes.any { it.isNearby }

        } catch (e: CancellationException) {
            throw e

        } catch (e: Exception) {
            Log.w(TAG, "워치 연결 상태 확인 실패", e)
            false
        }

    // FitMate 워치 앱 연결 상태 변경 감지
    override fun observeWatchConnection(): Flow<Boolean> =
        callbackFlow {

            val capabilityClient =
                Wearable.getCapabilityClient(context)

            val listener =
                CapabilityClient.OnCapabilityChangedListener { info ->

                    val connected =
                        info.nodes.any { it.isNearby }

                    trySend(connected)
                }

            val registration = launch {
                try {
                    capabilityClient.addListener(
                        listener,
                        WATCH_CAPABILITY
                    ).await()

                    trySend(isWatchConnected())

                } catch (e: CancellationException) {
                    throw e

                } catch (e: Exception) {
                    Log.w(
                        TAG,
                        "워치 연결 상태 감지 실패",
                        e
                    )

                    trySend(false)
                }
            }

            awaitClose {
                registration.cancel()

                capabilityClient.removeListener(
                    listener,
                    WATCH_CAPABILITY
                )
            }

        }.distinctUntilChanged()

    override suspend fun uploadPendingSessions() = uploader.syncPending()

    override suspend fun submitDifficulty(sessionId: String, perceivedDifficulty: String): Result<Long> =
        uploader.submitDifficulty(sessionId, perceivedDifficulty)

    // 워치에 운동 화면을 열라고 메시지를 보낸다. 워치 FitMate의 리스너 서비스가 받아서 앱을 연다.
    // (RemoteActivityHelper는 휴대폰에 예전 Wear OS 앱이 있어야 동작해서, 새 컴패니언 / Galaxy Wearable에서는 전달되지 않는다)
    override suspend fun openWorkoutOnWatch(): WatchOpenResult =
        try {
            if (!watchIntegrationManager.isEnabled()) {
                WatchOpenResult.DISABLED
            } else {

                val capability = Wearable
                    .getCapabilityClient(context)
                    .getCapability(
                        WATCH_CAPABILITY,
                        CapabilityClient.FILTER_REACHABLE
                    )
                    .await()

                val nodes = capability.nodes.filter {
                    it.isNearby
                }

                Log.d(
                    TAG,
                    "연결된 워치: ${nodes.map { it.displayName }}"
                )

                if (nodes.isEmpty()) {
                    // 워치 자체가 연결돼 있으면 "워치는 있는데 FitMate 워치 앱이 없음"
                    val connected = Wearable
                        .getNodeClient(context)
                        .connectedNodes
                        .await()
                        .any { it.isNearby }

                    if (connected) {
                        WatchOpenResult.NO_WATCH_APP
                    } else {
                        WatchOpenResult.NO_WATCH
                    }
                } else {
                    val messageClient = Wearable.getMessageClient(context)

                    val opened = nodes.count { node ->
                        try {
                            messageClient.sendMessage(
                                node.id,
                                WearPaths.OPEN_WORKOUT,
                                ByteArray(0)
                            ).await()

                            Log.d(
                                TAG,
                                "워치(${node.displayName})에 운동 화면 열기 요청"
                            )

                            true

                        } catch (e: CancellationException) {
                            throw e

                        } catch (e: Exception) {
                            Log.w(
                                TAG,
                                "워치(${node.displayName}) 앱 열기 실패",
                                e
                            )
                            false
                        }
                    }

                    if (opened > 0) {
                        WatchOpenResult.OPENED
                    } else {
                        WatchOpenResult.FAILED
                    }
                }
            }

        } catch (e: CancellationException) {
            throw e

        } catch (e: ApiException) {
            // 워치를 안 쓰는 폰은 Wearable API 자체가 없어 여기로 온다
            Log.w(TAG, "Wearable API 사용 불가 (${e.statusCode})", e)
            WatchOpenResult.NO_WATCH

        } catch (e: Exception) {
            Log.w(TAG, "워치 앱 열기 실패", e)
            WatchOpenResult.FAILED
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeLatestFinishedSession(): Flow<WatchSession?> =
        dao.observeLatestFinishedSession().mapLatest { it?.toDomain() }

    override suspend fun getLatestSession(dailyRoutineId: Long): WatchSession? =
        dao.getLatestSession(dailyRoutineId)?.toDomain()

    private suspend fun WatchSessionEntity.toDomain(): WatchSession {
        val session = this
        val heartRates = dao.getHeartRates(session.sessionId)
        return WatchSession(
            sessionId = session.sessionId,
            dailyRoutineId = session.dailyRoutineId,
            workoutDate = session.workoutDate,
            finished = session.status == WatchSessionStatus.FINISHED.name,
            startedAt = session.startedAt,
            endedAt = session.endedAt,
            exerciseSeconds = session.exerciseSeconds,
            restSeconds = session.restSeconds,
            minHeartRate = session.minHeartRate,
            maxHeartRate = session.maxHeartRate,
            avgHeartRate = session.avgHeartRate,
            exercises = dao.getExerciseResults(session.sessionId).map {
                WatchExerciseResult(it.routineExerciseId, it.completedSets, it.minHeartRate, it.maxHeartRate, it.exerciseSeconds)
            },
            heartRates = heartRates.filterNot { it.warning }.map { WatchHeartRate(it.time, it.bpm) },
            heartRateWarnings = heartRates.filter { it.warning }.map { WatchHeartRate(it.time, it.bpm) },
            uploaded = session.uploadedAt != null,
            perceivedDifficulty = session.perceivedDifficulty
        )
    }

    // 워치가 보낸 기록을 저장한다. 늦게 도착한 옛 기록이면 무시하고 false
    suspend fun saveFromWatch(payload: WatchSessionPayload, sourceNodeId: String): Boolean {
        val saved = dao.getSession(payload.sessionId)
        if (saved != null && saved.watchUpdatedAt > payload.updatedAt) return false
        dao.replaceSession(
            session = WatchSessionEntity(
                sessionId = payload.sessionId,
                dailyRoutineId = payload.dailyRoutineId,
                workoutDate = payload.workoutDate,
                status = payload.status.name,
                startedAt = payload.startedAt,
                endedAt = payload.endedAt,
                exerciseSeconds = payload.exerciseSeconds,
                restSeconds = payload.restSeconds,
                minHeartRate = payload.minHeartRate,
                maxHeartRate = payload.maxHeartRate,
                avgHeartRate = payload.avgHeartRate,
                watchUpdatedAt = payload.updatedAt,
                receivedAt = System.currentTimeMillis(),
                sourceNodeId = sourceNodeId,
                // 워치가 같은 운동을 다시 보내도 서버 업로드 상태는 이어간다
                serverRecordId = saved?.serverRecordId,
                serverStartedAt = saved?.serverStartedAt,
                uploadedAt = saved?.uploadedAt,
                uploadError = saved?.uploadError,
                perceivedDifficulty = saved?.perceivedDifficulty,
                exerciseWeightsJson = payload.exerciseWeights.takeIf { it.isNotEmpty() }
                    ?.let { WearJson.encodeToString(ListSerializer(WatchExerciseWeightPayload.serializer()), it) }
                    ?: saved?.exerciseWeightsJson
            ),
            exercises = payload.exercises.map {
                WatchExerciseResultEntity(
                    sessionId = payload.sessionId,
                    routineExerciseId = it.routineExerciseId,
                    completedSets = it.completedSets,
                    minHeartRate = it.minHeartRate,
                    maxHeartRate = it.maxHeartRate,
                    exerciseSeconds = it.exerciseSeconds,
                    exerciseIndex = it.exerciseIndex
                )
            },
            heartRates = payload.heartRateSamples.map { WatchHeartRateEntity(payload.sessionId, it.time, it.bpm, warning = false) } +
                payload.heartRateWarnings.map { WatchHeartRateEntity(payload.sessionId, it.time, it.bpm, warning = true) }
        )
        return true
    }
}
