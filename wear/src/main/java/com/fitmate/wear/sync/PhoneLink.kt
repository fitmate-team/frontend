package com.fitmate.wear.sync

import android.content.Context
import android.net.Uri
import android.util.Log
import com.fitmate.wearprotocol.TodayWorkoutMessage
import com.fitmate.wearprotocol.WatchSessionPayload
import com.fitmate.wearprotocol.WearJson
import com.fitmate.wearprotocol.WearPaths
import com.google.android.gms.wearable.DataItem
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.PutDataRequest
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

private const val TAG = "FitMatePhoneLink"

// 휴대폰 FitMate 앱과 Wearable Data Layer로 주고받는다
class PhoneLink(context: Context) {

    private val dataClient = Wearable.getDataClient(context)
    private val messageClient = Wearable.getMessageClient(context)
    private val nodeClient = Wearable.getNodeClient(context)

    // 연결된 휴대폰에 오늘 운동을 보내달라고 요청한다. 한 대에도 보내지 못하면 false
    suspend fun requestTodayWorkout(): Boolean = safely(false) {
        // 블루투스로 바로 붙은 휴대폰을 먼저 쓴다 (클라우드 경유 노드는 응답이 늦거나 실패할 수 있다)
        val nodes = nodeClient.connectedNodes.await()
        val targets = nodes.filter { it.isNearby }.ifEmpty { nodes }
        targets.count { node ->
            safely(false) {
                messageClient.sendMessage(node.id, WearPaths.REQUEST_TODAY_WORKOUT, ByteArray(0)).await()
                true
            }
        } > 0
    }

    // 휴대폰이 이미 올려둔 오늘 운동 (워치가 꺼져 있던 동안 받은 것 포함)
    suspend fun readTodayWorkout(): TodayWorkoutMessage? = safely(null) {
        val uri = Uri.Builder().scheme(PutDataRequest.WEAR_URI_SCHEME).path(WearPaths.TODAY_WORKOUT).build()
        val buffer = dataClient.getDataItems(uri).await()
        try {
            buffer.mapNotNull { parseTodayWorkout(it) }.maxByOrNull { it.sentAt }
        } finally {
            buffer.release()
        }
    }

    // 운동 기록을 데이터 아이템으로 올린다. 휴대폰과 끊겨 있으면 다시 연결될 때 전달된다
    suspend fun putSession(payload: WatchSessionPayload): Boolean = safely(false) {
        val request = PutDataMapRequest.create(WearPaths.SESSION_PREFIX + payload.sessionId).apply {
            dataMap.putString(WearPaths.KEY_PAYLOAD, WearJson.encodeToString(WatchSessionPayload.serializer(), payload))
            dataMap.putLong("updatedAt", payload.updatedAt)
        }.asPutDataRequest().setUrgent()
        dataClient.putDataItem(request).await()
        true
    }

    private inline fun <T> safely(fallback: T, block: () -> T): T =
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "휴대폰 통신 실패", e)
            fallback
        }

    companion object {
        fun parseTodayWorkout(item: DataItem): TodayWorkoutMessage? {
            if (item.uri.path != WearPaths.TODAY_WORKOUT) return null
            val json = DataMapItem.fromDataItem(item).dataMap.getString(WearPaths.KEY_PAYLOAD) ?: return null
            return runCatching { WearJson.decodeFromString(TodayWorkoutMessage.serializer(), json) }
                .onFailure { Log.w(TAG, "오늘 운동 형식 오류", it) }
                .getOrNull()
        }
    }
}
