package com.fitmate.wear

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fitmate.presentation.designsystem.theme.White
import com.fitmate.wear.component.WatchPillButton
import com.fitmate.wear.component.WatchScreen
import com.fitmate.wear.component.watchTextStyle
import com.fitmate.wear.data.TodayWorkoutState
import kotlinx.coroutines.delay

// 워치 운동 흐름: 시작 → 세트 완료 → 휴식 → ... → 운동 끝
// 운동 중 심박수가 기준을 넘으면 HeartRateWarning으로 넘어간다
@Composable
fun WatchWorkoutApp(
    viewModel: WatchWorkoutViewModel,
    onFinish: () -> Unit = {}
) {
    val today by viewModel.todayWorkout.collectAsStateWithLifecycle()
    val step by viewModel.step.collectAsStateWithLifecycle()
    val activeWorkout by viewModel.activeWorkout.collectAsStateWithLifecycle()
    val synced by viewModel.synced.collectAsStateWithLifecycle()

    // 운동 중에는 화면을 켜 둔다 (심박 경고 / 휴식 타이머)
    val active = step is WatchStep.Exercising || step is WatchStep.Resting || step is WatchStep.HeartRateWarning
    val view = LocalView.current
    DisposableEffect(active) {
        view.keepScreenOn = active
        onDispose { view.keepScreenOn = false }
    }

    // 중량 설정에서 뒤로가면 시작 전 화면으로 돌아간다
    BackHandler(enabled = step is WatchStep.WeightSetting, onBack = viewModel::cancelWeightSetting)

    BackHandler(enabled = step is WatchStep.Resting || step is WatchStep.HeartRateWarning) {
        // 휴식 / 경고 화면에서 뒤로가면 휴식을 건너뛴다
        when (step) {
            is WatchStep.Resting -> viewModel.endRest()
            is WatchStep.HeartRateWarning -> viewModel.restFromWarning()
            else -> Unit
        }
    }

    val workout = activeWorkout ?: (today as? TodayWorkoutState.Ready)?.workout
    when (val current = step) {
        WatchStep.Ready -> when (val state = today) {
            TodayWorkoutState.Loading -> WatchMessageScreen(message = "휴대폰에서 오늘 운동을\n불러오고 있어요")
            is TodayWorkoutState.Empty -> WatchMessageScreen(
                message = state.message,
                actionText = "다시 시도",
                onAction = viewModel::retry
            )
            is TodayWorkoutState.Ready -> WatchStartScreen(
                workout = state.workout,
                onStart = viewModel::start
            )
        }

        is WatchStep.WeightSetting -> workout?.let {
            WatchWeightScreen(
                exerciseName = it.exercises[current.exerciseIndex].name,
                weightKg = current.weightKg,
                step = current.weights.size + 1,
                stepCount = current.weights.size + current.pending.size,
                onChange = viewModel::changeWeight,
                onConfirm = viewModel::confirmWeight
            )
        }

        is WatchStep.Exercising -> workout?.let {
            WatchExerciseScreen(
                exercise = it.exercises[current.progress.exerciseIndex],
                setIndex = current.progress.setIndex,
                onComplete = viewModel::completeSet
            )
        }

        is WatchStep.HeartRateWarning -> WatchHeartRateWarningScreen(onRest = viewModel::restFromWarning)

        is WatchStep.Resting -> workout?.let {
            RestCountdown(
                workout = it,
                resting = current,
                onAddTime = viewModel::addRestTime,
                onDone = viewModel::endRest
            )
        }

        is WatchStep.Finished -> WatchFinishScreen(
            elapsedMinutes = current.elapsedMinutes,
            totalSets = workout?.totalSets ?: 0,
            synced = synced,
            onConfirm = onFinish
        )
    }
}

// 오늘 운동을 아직 못 받았거나 없을 때
@Composable
private fun WatchMessageScreen(
    message: String,
    actionText: String? = null,
    onAction: () -> Unit = {}
) {
    WatchScreen {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = message,
                style = watchTextStyle(16.sp, 24.sp),
                color = White,
                textAlign = TextAlign.Center
            )
            if (actionText != null) {
                WatchPillButton(
                    text = actionText,
                    onClick = onAction,
                    textStyle = watchTextStyle(14.sp, 21.sp),
                    modifier = Modifier
                        .padding(top = 16.dp)
                        .size(width = 96.dp, height = 36.dp)
                )
            }
        }
    }
}

// 1초마다 줄어드는 휴식 타이머. +30은 남은 시간과 전체 시간을 함께 늘린다
@Composable
private fun RestCountdown(
    workout: WatchWorkout,
    resting: WatchStep.Resting,
    onAddTime: () -> Unit,
    onDone: () -> Unit
) {
    var remaining by remember(resting.next) { mutableIntStateOf(resting.totalSeconds) }
    val currentOnDone by rememberUpdatedState(onDone)

    LaunchedEffect(resting.next) {
        while (remaining > 0) {
            delay(1_000)
            remaining--
        }
        currentOnDone()
    }

    val exercise = workout.exercises[resting.next.exerciseIndex]
    WatchRestScreen(
        remainingSeconds = remaining,
        totalSeconds = resting.totalSeconds,
        nextSet = exercise.sets[resting.next.setIndex],
        nextSetNumber = resting.next.setIndex + 1,
        setCount = exercise.sets.size,
        onAddTime = {
            remaining += AddRestSeconds
            onAddTime()
        },
        onSkip = onDone
    )
}

@Preview(widthDp = 304, heightDp = 304)
@Composable
private fun WatchMessageScreenPreview() {
    WatchMessageScreen(message = "오늘은 운동하는\n날이 아니에요", actionText = "다시 시도")
}
