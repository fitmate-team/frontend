package com.fitmate.presentation.mypage

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitmate.presentation.designsystem.R
import com.fitmate.presentation.designsystem.theme.*

@Composable
fun AppSettingsScreen(
    onBack: () -> Unit = {},
    onSave: () -> Unit = {},
    onLogout: () -> Unit = {},
    onDeleteAccount: () -> Unit = {},
    watchConnected: Boolean = false,
    healthConnected: Boolean = false,
    isSaving: Boolean = false,
    errorMessage: String? = null,
    onWatchConnectedChange: ((Boolean) -> Unit)? = null,
    onHealthConnectedChange: ((Boolean) -> Unit)? = null,
    onClearError: () -> Unit = {},

    // 연동 사용 설정
    watchEnabled: Boolean = watchConnected,


    // 실제 연결 확인 상태
    isWatchConnectionChecking: Boolean = false,
    isIntegrationSettingsLoading: Boolean = false,
    integrationSettingsErrorMessage: String? = null
) {
    var showLogoutDialog by rememberSaveable {
        mutableStateOf(false)
    }

    var showDeleteAccountDialog by rememberSaveable {
        mutableStateOf(false)
    }

    BackHandler(enabled = isSaving) {
        // API 요청 중 화면 이탈 방지
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
    ) {
        SettingsHeader(
            title = "앱 설정",
            onBack = {
                if (!isSaving) {
                    onBack()
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(
                    top = 20.dp,
                    bottom = 24.dp
                )
        ) {
            // 워치 연동
            IntegrationSettingCard(
                iconRes = R.drawable.ic_settings_watch,
                title = "Galaxy Watch / Wear OS",
                description = "Galaxy Watch 또는 Wear OS 기기와 연동하여 운동 중 심박수와 운동 기록을 자동으로 동기화할 수 있어요.",
                checked = watchEnabled,
                statusText = when {
                    isIntegrationSettingsLoading ->
                        "설정 불러오는 중"

                    !watchEnabled ->
                        "연결 안 됨"

                    isWatchConnectionChecking ->
                        "연결 확인 중"

                    watchConnected ->
                        "연결됨"

                    else ->
                        "워치 연결 대기 중"
                },
                onCheckedChange = { checked ->
                    if (!isSaving && !isIntegrationSettingsLoading) {
                        onWatchConnectedChange?.invoke(checked)
                    }
                }
            )


            Spacer(Modifier.height(18.dp))

            // 로그아웃
            SettingsActionButton(
                text = "로그아웃",
                onClick = {
                    onClearError()
                    showLogoutDialog = true
                },
                textColor = Gray700,
                enabled = !isSaving
            )

            Spacer(Modifier.height(8.dp))

            // 회원 탈퇴
            SettingsActionButton(
                text = "회원 탈퇴",
                onClick = {
                    onClearError()
                    showDeleteAccountDialog = true
                },
                textColor = Red500,
                enabled = !isSaving
            )

            // API 요청 중
            if (isSaving) {
                Spacer(Modifier.height(16.dp))

                Text(
                    text = "처리 중이에요. 잠시만 기다려주세요.",
                    modifier = Modifier.fillMaxWidth(),
                    fontFamily = FitMateFontFamily,
                    fontSize = 12.sp,
                    color = Gray500
                )
            }

            // 연동 설정 오류
            if (integrationSettingsErrorMessage != null && !isSaving) {

                Spacer(Modifier.height(12.dp))

                Text(
                    text = integrationSettingsErrorMessage,
                    modifier = Modifier.fillMaxWidth(),
                    fontFamily = FitMateFontFamily,
                    fontSize = 12.sp,
                    color = Red500
                )
            }

            // API 요청 실패
            if (errorMessage != null && !isSaving) {
                Spacer(Modifier.height(12.dp))

                Text(
                    text = errorMessage,
                    modifier = Modifier.fillMaxWidth(),
                    fontFamily = FitMateFontFamily,
                    fontSize = 12.sp,
                    color = Red500
                )
            }
        }
    }

    // 로그아웃 확인
    if (showLogoutDialog) {
        SettingsConfirmDialog(
            title = "로그아웃",
            message = "로그아웃 하시겠어요?",
            confirmText = "로그아웃",
            confirmColor = Blue600,
            onDismiss = {
                showLogoutDialog = false
            },
            onConfirm = {
                showLogoutDialog = false
                onLogout()
            }
        )
    }

    // 회원 탈퇴 확인
    if (showDeleteAccountDialog) {
        SettingsConfirmDialog(
            title = "회원 탈퇴",
            message = "정말 탈퇴하시겠어요?\n탈퇴한 계정은 복구할 수 없어요.",
            confirmText = "탈퇴하기",
            confirmColor = Red500,
            onDismiss = {
                showDeleteAccountDialog = false
            },
            onConfirm = {
                showDeleteAccountDialog = false
                onDeleteAccount()
            }
        )
    }
}

@Composable
private fun IntegrationSettingCard(
    iconRes: Int,
    title: String,
    description: String,
    checked: Boolean,
    statusText: String = if (checked) {
        "연결됨"
    } else {
        "연결 안 됨"
    },
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = White,
        border = BorderStroke(1.dp, BorderDefault)
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = 16.dp,
                vertical = 16.dp
            )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(
                            color = Gray50,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = BorderDefault,
                            shape = RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = iconRes),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment =
                            Alignment.CenterVertically,
                        horizontalArrangement =
                            Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = statusText,
                            fontFamily = FitMateFontFamily,
                            fontSize = 12.sp,
                            color = Gray500
                        )

                        FitMateSmallSwitch(
                            checked = checked,
                            onCheckedChange = onCheckedChange
                        )
                    }

                    Text(
                        text = title,
                        fontFamily = FitMateFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Gray900
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            HorizontalDivider(
                thickness = 1.dp,
                color = BorderDefault
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = description,
                modifier = Modifier.padding(horizontal = 8.dp),
                fontFamily = FitMateFontFamily,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = Gray500
            )
        }
    }
}

@Composable
private fun SettingsActionButton(
    text: String,
    onClick: () -> Unit,
    textColor: Color,
    enabled: Boolean = true
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = White,
        border = BorderStroke(1.dp, BorderDefault)
    ) {
        Box(
            modifier = Modifier.padding(vertical = 13.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                fontFamily = FitMateFontFamily,
                fontSize = 16.sp,
                color = if (enabled) {
                    textColor
                } else {
                    Gray300
                }
            )
        }
    }
}

@Composable
private fun SettingsConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    confirmColor: Color,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = White,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = title,
                fontFamily = FitMateFontFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Gray900
            )
        },
        text = {
            Text(
                text = message,
                fontFamily = FitMateFontFamily,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = Gray500
            )
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text(
                    text = "취소",
                    fontFamily = FitMateFontFamily,
                    fontSize = 14.sp,
                    color = Gray500
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm
            ) {
                Text(
                    text = confirmText,
                    fontFamily = FitMateFontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = confirmColor
                )
            }
        }
    )
}

@Preview(
    widthDp = 360,
    heightDp = 640,
    showBackground = true,
    showSystemUi = false,
    name = "앱 설정"
)
@Composable
private fun AppSettingsScreenPreview() {
    FitMateTheme {
        AppSettingsScreen(
            watchConnected = true,
            healthConnected = true
        )
    }
}

@Preview(
    widthDp = 360,
    heightDp = 640,
    showBackground = true,
    showSystemUi = false,
    name = "앱 설정 - 연결 안 됨"
)
@Composable
private fun AppSettingsDisconnectedPreview() {
    FitMateTheme {
        AppSettingsScreen(
            watchConnected = false,
            healthConnected = false
        )
    }
}

@Preview(name = "로그아웃 확인", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun LogoutDialogPreview() {
    FitMateTheme {
        SettingsConfirmDialog("로그아웃", "로그아웃 하시겠어요?", "로그아웃", Blue600, {}, {})
    }
}

@Preview(name = "회원 탈퇴 확인", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun DeleteAccountDialogPreview() {
    FitMateTheme {
        SettingsConfirmDialog("회원 탈퇴", "정말 탈퇴하시겠어요?\n탈퇴한 계정은 복구할 수 없어요.", "탈퇴하기", Red500, {}, {})
    }
}
