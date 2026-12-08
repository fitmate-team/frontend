package com.fitmate.presentation.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitmate.presentation.designsystem.R
import com.fitmate.presentation.designsystem.component.FitHeightColumn
import com.fitmate.presentation.designsystem.component.FitMatePrimaryButton
import com.fitmate.presentation.designsystem.component.FlexibleSpacer
import com.fitmate.presentation.designsystem.component.FitMateTextField
import com.fitmate.presentation.designsystem.theme.Blue600
import com.fitmate.presentation.designsystem.theme.BorderDefault
import com.fitmate.presentation.designsystem.theme.FitMateTheme
import com.fitmate.presentation.designsystem.theme.Gray600
import com.fitmate.presentation.designsystem.theme.MinTouchTarget
import com.fitmate.presentation.designsystem.theme.Spacing3
import com.fitmate.presentation.designsystem.theme.Spacing4
import com.fitmate.presentation.designsystem.theme.Spacing5
import com.fitmate.presentation.designsystem.theme.Spacing6
import com.fitmate.presentation.designsystem.theme.TextPrimary
import com.fitmate.presentation.designsystem.theme.TextSecondary
import com.fitmate.presentation.designsystem.theme.White
import com.fitmate.presentation.designsystem.theme.fitMateDisplayTextStyle
import com.fitmate.presentation.designsystem.theme.fitMateTextStyle
import com.fitmate.presentation.designsystem.theme.withFullLineHeight

@Composable
fun LoginScreen(
    onNavigateToSignup: () -> Unit,
    onLogin: (id: String, password: String) -> Unit,
    onFindAccount: () -> Unit = {},
    isLoading: Boolean = false
) {
    var id by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    // 화면이 짧은 폰에서는 큰 여백(로고 위 / 로고 아래 / 구분선 위 / 맨 아래)이 줄어 스크롤 없이 들어간다
    FitHeightColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(White),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 로고 영역 (Figma 366: 위 여백 120 + 로고 / 문구 198 + 아래 여백 48)
        FlexibleSpacer(120.dp, min = Spacing6)
        Column(
            // 글자 실제 높이와 상관없이 Figma처럼 198로 고정해 아래 입력 영역 위치를 맞춘다
            modifier = Modifier
                .fillMaxWidth()
                .height(198.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(R.drawable.img_logo),
                contentDescription = "FitMate 로고",
                modifier = Modifier.size(108.dp)
            )
            Spacer(modifier = Modifier.height(Spacing5))
            Text(
                text = "FitMate",
                style = fitMateDisplayTextStyle(32.sp, 40.sp, letterSpacing = (-0.5).sp).withFullLineHeight(),
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "나에게 맞는 운동을 시작해보세요.",
                style = fitMateTextStyle(16.sp, 24.sp, FontWeight.Thin).withFullLineHeight(),
                color = Gray600
            )
        }
        FlexibleSpacer(48.dp)

        // 입력 영역
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = Spacing5, start = Spacing6, end = Spacing6),
            verticalArrangement = Arrangement.spacedBy(Spacing3)
        ) {
            FitMateTextField(
                value = id,
                onValueChange = { id = it },
                placeholder = "아이디",
                leadingIcon = Icons.Outlined.Person
            )
            FitMateTextField(
                value = password,
                onValueChange = { password = it },
                placeholder = "비밀번호",
                leadingIcon = Icons.Outlined.Lock,
                isPassword = true,
                height = 51.dp
            )
        }

        Spacer(modifier = Modifier.height(25.dp))
        FitMatePrimaryButton(
            text = if (isLoading) "로그인 중..." else "로그인",
            onClick = { onLogin(id, password) },
            height = 51.dp,
            modifier = Modifier.padding(horizontal = Spacing5)
        )

        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .height(MinTouchTarget)
                .clickable(onClick = onFindAccount)
                .padding(horizontal = Spacing4),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "아이디/비밀번호 찾기",
                style = fitMateTextStyle(14.sp, 21.sp).withFullLineHeight(),
                color = TextSecondary
            )
        }

        FlexibleSpacer(34.dp, min = Spacing3)
        HorizontalDivider(
            color = BorderDefault,
            thickness = 1.dp,
            modifier = Modifier.padding(horizontal = Spacing5)
        )

        Spacer(modifier = Modifier.height(Spacing4))
        Text(
            text = "아직 회원이 아니신가요?",
            style = fitMateTextStyle(14.sp, 21.sp).withFullLineHeight(),
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .heightIn(min = MinTouchTarget)
                .clickable(onClick = onNavigateToSignup)
                .padding(horizontal = Spacing4),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "회원가입",
                style = fitMateTextStyle(14.sp, 21.sp, FontWeight.Bold, letterSpacing = 0.14.sp).withFullLineHeight()
                    .copy(textDecoration = TextDecoration.Underline),
                color = Blue600
            )
        }
        FlexibleSpacer(40.dp, min = Spacing4)
    }
}

@Preview(widthDp = 394, heightDp = 892)
@Composable
private fun LoginScreenPreview() {
    FitMateTheme {
        LoginScreen(onNavigateToSignup = {}, onLogin = { _, _ -> })
    }
}

@Preview(name = "짧은 화면 (16:9)", widthDp = 360, heightDp = 640)
@Composable
private fun LoginScreenShortPreview() {
    FitMateTheme {
        LoginScreen(onNavigateToSignup = {}, onLogin = { _, _ -> })
    }
}
