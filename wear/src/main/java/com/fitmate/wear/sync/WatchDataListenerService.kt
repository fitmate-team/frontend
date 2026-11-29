package com.fitmate.wear.sync

import android.content.Intent
import com.fitmate.wear.MainActivity
import com.fitmate.wear.WatchApplication
import com.fitmate.wearprotocol.WearPaths
import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.WearableListenerService
import kotlinx.coroutines.runBlocking

// 휴대폰에서 오는 오늘 운동 / 운동 기록 수신 확인을 DB에 저장한다.
// 콜백은 백그라운드 스레드에서 불리고, 끝나면 서비스가 정리될 수 있어 저장을 마칠 때까지 기다린다
class WatchDataListenerService : WearableListenerService() {

    private val repository by lazy { (application as WatchApplication).repository }

    override fun onDataChanged(dataEvents: DataEventBuffer) {
        val messages = dataEvents
            .filter { it.type == DataEvent.TYPE_CHANGED }
            .mapNotNull { PhoneLink.parseTodayWorkout(it.dataItem) }
        val latest = messages.maxByOrNull { it.sentAt } ?: return
        runBlocking { repository.saveTodayWorkout(latest) }
    }

    override fun onMessageReceived(messageEvent: MessageEvent) {
        if (messageEvent.path == WearPaths.OPEN_WORKOUT) {
            // 이미 열려 있으면 singleTask라 onNewIntent로 오늘 운동을 새로 받는다
            startActivity(
                Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
            return
        }
        if (!messageEvent.path.startsWith(WearPaths.SESSION_ACK_PREFIX)) return
        val sessionId = messageEvent.path.removePrefix(WearPaths.SESSION_ACK_PREFIX)
        runBlocking { repository.markSessionAcked(sessionId) }
    }
}
