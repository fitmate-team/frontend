package com.fitmate.presentation.mypage

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitmate.domain.model.AiTrainerSettings
import com.fitmate.presentation.designsystem.theme.*

private data class AiToggleSetting(
    val title: String,
    val description: String? = null,
    val checked: Boolean,
    val onCheckedChange: (Boolean) -> Unit
)

@Composable
fun AiTrainerSettingsScreen(
    onBack: () -> Unit = {},
    settings: AiTrainerSettings = AiTrainerSettings(),
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRetry: () -> Unit = {},
    onRoutineAdjustmentChange: (Boolean) -> Unit = {},
    onDifficultyQuestionChange: (Boolean) -> Unit = {},
    onRecommendationReasonChange: (Boolean) -> Unit = {},
    onAutoApplyChange: (Boolean) -> Unit = {}
) {

    val aiSettings = listOf(
        AiToggleSetting(
            title = "AI 루틴 조정 제안",
            description = "운동 결과를 분석해 다음 루틴 변경을 제안해요.",
            checked = settings.routineAdjustmentEnabled,
            onCheckedChange = onRoutineAdjustmentChange
        ),

        AiToggleSetting(
            title = "운동 후 난이도 질문",
            checked = settings.difficultyQuestionEnabled,
            onCheckedChange = onDifficultyQuestionChange
        ),

        AiToggleSetting(
            title = "AI 추천 이유 표시",
            checked = settings.recommendationReasonEnabled,
            onCheckedChange = onRecommendationReasonChange
        ),

        AiToggleSetting(
            title = "루틴 변경 자동 적용",
            description = "FitMate는 기본적으로 변경사항을 사용자 확인 후 적용해요.",
            checked = settings.autoApplyEnabled,
            onCheckedChange = onAutoApplyChange
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
    ) {

        SettingsHeader(
            title = "AI Trainer 설정",
            onBack = onBack
        )

        // =========================
        // 로딩 상태
        // =========================

        if (isLoading) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.material3.CircularProgressIndicator(
                    color = Blue600
                )
            }

            return@Column
        }

        // =========================
        // 설정 조회 및 저장 오류
        // =========================

        if (errorMessage != null) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 24.dp,
                        vertical = 12.dp
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = errorMessage,
                    fontFamily = FitMateFontFamily,
                    fontSize = 13.sp,
                    color = Red500
                )

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                Text(
                    text = "다시 시도",
                    modifier = Modifier
                        .clickable(onClick = onRetry)
                        .padding(8.dp),
                    fontFamily = FitMateFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = Blue600
                )
            }
        }

        // =========================
        // AI Trainer 설정 목록
        // =========================

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(
                    top = 20.dp,
                    bottom = 24.dp
                )
        ) {

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = White,
                border = BorderStroke(
                    width = 1.dp,
                    color = BorderDefault
                )
            ) {

                Column {

                    aiSettings.forEachIndexed { index, setting ->

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(
                                    enabled = errorMessage == null
                                ) {
                                    setting.onCheckedChange(
                                        !setting.checked
                                    )
                                }
                                .padding(
                                    horizontal = 16.dp,
                                    vertical = 16.dp
                                )
                        ) {

                            // 제목과 토글

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment =
                                    Alignment.CenterVertically,
                                horizontalArrangement =
                                    Arrangement.spacedBy(12.dp)
                            ) {

                                Text(
                                    text = setting.title,
                                    modifier = Modifier.weight(1f),
                                    fontFamily = FitMateFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = Gray900
                                )

                                FitMateSmallSwitch(
                                    checked = setting.checked,
                                    onCheckedChange = { isChecked ->

                                        if (errorMessage == null) {
                                            setting.onCheckedChange(
                                                isChecked
                                            )
                                        }
                                    }
                                )
                            }

                            // 설명이 있는 항목만 표시

                            setting.description?.let { description ->

                                Spacer(
                                    modifier = Modifier.height(4.dp)
                                )

                                Text(
                                    text = description,
                                    fontFamily = FitMateFontFamily,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp,
                                    color = Gray500
                                )
                            }
                        }

                        // 마지막 항목 제외 구분선 표시

                        if (index < aiSettings.lastIndex) {

                            HorizontalDivider(
                                thickness = 1.dp,
                                color = BorderDefault
                            )
                        }
                    }
                }
            }
        }
    }
}

// =========================
// Preview
// =========================

@Preview(
    widthDp = 360,
    heightDp = 640,
    showBackground = true,
    showSystemUi = false,
    name = "AI Trainer 설정"
)
@Composable
private fun AiTrainerSettingsScreenPreview() {

    var settings by remember {
        mutableStateOf(AiTrainerSettings())
    }

    FitMateTheme {

        AiTrainerSettingsScreen(
            settings = settings,

            onRoutineAdjustmentChange = { enabled ->
                settings = settings.copy(
                    routineAdjustmentEnabled = enabled
                )
            },

            onDifficultyQuestionChange = { enabled ->
                settings = settings.copy(
                    difficultyQuestionEnabled = enabled
                )
            },

            onRecommendationReasonChange = { enabled ->
                settings = settings.copy(
                    recommendationReasonEnabled = enabled
                )
            },

            onAutoApplyChange = { enabled ->
                settings = settings.copy(
                    autoApplyEnabled = enabled
                )
            }
        )
    }
}