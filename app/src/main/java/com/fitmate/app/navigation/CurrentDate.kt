package com.fitmate.app.navigation

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.time.LocalDate

// 오늘 날짜. 자정이 지나거나(앱을 켜 둔 채) 다음날 앱으로 돌아오면 새 날짜로 바뀐다.
// 화면에서 LaunchedEffect의 key로 쓰면 날짜가 바뀔 때 다시 불러온다
@Composable
fun rememberToday(): LocalDate {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var today by remember { mutableStateOf(LocalDate.now()) }

    DisposableEffect(context, lifecycleOwner) {
        fun check() {
            val now = LocalDate.now()
            if (now != today) today = now
        }

        // 앱을 켜 둔 채 날짜 / 시간 / 시간대가 바뀐 경우
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) = check()
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_DATE_CHANGED)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)

        // 백그라운드에 있다가 다음날 다시 돌아온 경우
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) check()
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            context.unregisterReceiver(receiver)
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    return today
}
