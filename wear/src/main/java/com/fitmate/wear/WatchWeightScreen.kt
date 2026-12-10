package com.fitmate.wear

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.rotary.onRotaryScrollEvent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitmate.presentation.designsystem.theme.White
import com.fitmate.wear.component.WatchOutlinedChip
import com.fitmate.wear.component.WatchPillButton
import com.fitmate.wear.component.WatchScreen
import com.fitmate.wear.component.watchTextStyle

// 워치 - 운동 시작 전 중량 설정 (휴대폰의 "운동 중량 설정"과 같이 처음 쓸 중량을 1kg 단위로 정한다)
// 크라운(회전 입력)으로도 1kg씩 바꿀 수 있다
@Composable
fun WatchWeightScreen(
    exerciseName: String,
    weightKg: Int,
    step: Int,
    stepCount: Int,
    onChange: (Int) -> Unit = {},
    onConfirm: () -> Unit = {}
) {
    val focusRequester = remember { FocusRequester() }
    val currentOnChange by rememberUpdatedState(onChange)
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    WatchScreen(
        modifier = Modifier
            .onRotaryScrollEvent { event ->
                when {
                    event.verticalScrollPixels > 0 -> currentOnChange(1)
                    event.verticalScrollPixels < 0 -> currentOnChange(-1)
                }
                true
            }
            .focusRequester(focusRequester)
            .focusable()
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "중량 설정",
                style = watchTextStyle(12.sp, 15.sp, letterSpacing = 1.sp),
                color = White
            )
            Text(
                text = exerciseName,
                style = watchTextStyle(14.sp, 19.5.sp, FontWeight.Medium),
                color = White,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .width(200.dp)
                    .padding(top = 4.dp, bottom = 6.dp)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                WatchPillButton(
                    text = "−",
                    onClick = { onChange(-1) },
                    outlined = true,
                    textStyle = watchTextStyle(20.sp, 24.sp),
                    modifier = Modifier.size(40.dp)
                )
                Row(
                    modifier = Modifier.width(112.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = "$weightKg",
                        style = watchTextStyle(48.sp, 52.sp, FontWeight.Bold),
                        color = White,
                        modifier = Modifier.alignByBaseline()
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "kg",
                        style = watchTextStyle(18.sp, 27.sp),
                        color = White,
                        modifier = Modifier.alignByBaseline()
                    )
                }
                WatchPillButton(
                    text = "+",
                    onClick = { onChange(1) },
                    outlined = true,
                    textStyle = watchTextStyle(20.sp, 24.sp),
                    modifier = Modifier.size(40.dp)
                )
            }
            Text(
                text = "가볍게 해보고 정해주세요",
                style = watchTextStyle(12.sp, 15.sp),
                color = White,
                modifier = Modifier.padding(top = 6.dp, bottom = 10.dp)
            )
            if (stepCount > 1) {
                WatchOutlinedChip(
                    text = "$step / $stepCount",
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            WatchPillButton(
                text = if (step < stepCount) "다음" else "시작",
                onClick = onConfirm,
                textStyle = watchTextStyle(14.sp, 21.sp),
                modifier = Modifier.size(width = 96.dp, height = 36.dp)
            )
        }
    }
}

@Preview(widthDp = 304, heightDp = 304)
@Composable
private fun WatchWeightScreenPreview() {
    WatchWeightScreen(exerciseName = "덤벨 벤트오버 로우", weightKg = 5, step = 1, stepCount = 2)
}
