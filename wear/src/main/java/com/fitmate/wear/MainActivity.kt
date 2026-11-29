package com.fitmate.wear

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {

    private val viewModel: WatchWorkoutViewModel by viewModels()

    private val heartRatePermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        // 거절해도 운동은 심박 없이 진행한다
        viewModel.onHeartRatePermission(granted)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 휴대폰에서 열었을 때 워치 화면이 꺼져 있어도 켜서 보여준다
        setTurnScreenOn(true)

        if (ContextCompat.checkSelfPermission(this, HeartRatePermission) == PackageManager.PERMISSION_GRANTED) {
            viewModel.onHeartRatePermission(true)
        } else if (savedInstanceState == null) {
            heartRatePermission.launch(HeartRatePermission)
        }

        setContent {
            WatchWorkoutApp(viewModel = viewModel, onFinish = { finish() })
        }
    }

    // 이미 열려 있는데 휴대폰에서 다시 열었으면 오늘 운동을 새로 받는다
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        viewModel.onOpenedFromPhone()
    }

    private companion object {
        // Wear OS 6(API 36)부터 심박은 Health 권한으로 바뀌었다
        val HeartRatePermission: String =
            if (Build.VERSION.SDK_INT >= 36) "android.permission.health.READ_HEART_RATE" else Manifest.permission.BODY_SENSORS
    }
}
