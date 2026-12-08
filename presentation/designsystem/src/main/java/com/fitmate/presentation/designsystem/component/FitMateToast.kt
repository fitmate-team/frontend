package com.fitmate.presentation.designsystem.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitmate.presentation.designsystem.theme.FitMateTheme
import com.fitmate.presentation.designsystem.theme.Gray600
import com.fitmate.presentation.designsystem.theme.White
import com.fitmate.presentation.designsystem.theme.fitMateTextStyle
import kotlinx.coroutines.delay

// 안드로이드 기본 Toast 대신 쓰는 FitMate 토스트. 앱 최상단에 FitMateToastHost를 한 번 두고
// 화면에서는 LocalFitMateToast.current.show("문구")로 띄운다
private const val TOAST_DURATION_MILLIS = 2_000L // Toast.LENGTH_SHORT와 같은 길이

private val ToastShape = RoundedCornerShape(15.dp)

@Stable
class FitMateToastState {

    // 같은 문구를 연달아 띄워도 다시 보이도록 매번 새 객체로 만든다
    internal class Message(val text: String)

    internal var current by mutableStateOf<Message?>(null)
        private set

    fun show(text: String) {
        current = Message(text)
    }

    internal fun dismiss(message: Message) {
        if (current === message) current = null
    }
}

@Composable
fun rememberFitMateToastState(): FitMateToastState = remember { FitMateToastState() }

val LocalFitMateToast = staticCompositionLocalOf<FitMateToastState> {
    error("FitMateToastHost가 제공하는 FitMateToastState가 없습니다.")
}

// 회색 둥근 박스 + 흰 문구. 위치는 호출하는 쪽에서 정한다
@Composable
fun FitMateToast(
    text: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(Gray600, ToastShape)
            .padding(horizontal = 66.dp, vertical = 8.dp)
    ) {
        Text(
            text = text,
            style = fitMateTextStyle(fontSize = 12.sp, lineHeight = 24.sp, letterSpacing = 0.16.sp),
            color = White,
            textAlign = TextAlign.Center
        )
    }
}

// 현재 토스트를 보여주고 2초 뒤 사라지게 한다. modifier로 화면 안의 위치를 정한다
@Composable
fun FitMateToastHost(
    state: FitMateToastState,
    modifier: Modifier = Modifier
) {
    val message = state.current
    // 사라지는 동안에도 마지막 문구를 그대로 보여준다
    var lastMessage by remember { mutableStateOf<FitMateToastState.Message?>(null) }
    LaunchedEffect(message) {
        if (message != null) {
            lastMessage = message
            delay(TOAST_DURATION_MILLIS)
            state.dismiss(message)
        }
    }

    AnimatedVisibility(
        visible = message != null,
        modifier = modifier,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        FitMateToast(text = (message ?: lastMessage)?.text.orEmpty())
    }
}

@Preview
@Composable
private fun FitMateToastPreview() {
    FitMateTheme {
        FitMateToast(text = "다음 루틴에 반영되었습니다.")
    }
}
