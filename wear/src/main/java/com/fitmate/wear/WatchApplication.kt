package com.fitmate.wear

import android.app.Application
import com.fitmate.wear.data.WatchDatabase
import com.fitmate.wear.data.WatchRepository
import com.fitmate.wear.health.HeartRateMonitor
import com.fitmate.wear.sync.PhoneLink
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

// 워치 앱 전체에서 하나만 쓰는 객체들
class WatchApplication : Application() {

    val repository: WatchRepository by lazy {
        WatchRepository(WatchDatabase.create(this).dao(), PhoneLink(this))
    }

    val heartRateMonitor: HeartRateMonitor by lazy { HeartRateMonitor(this) }

    // 화면이 닫힌 뒤에도 마쳐야 하는 작업 (심박 측정 종료 등)
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
}
