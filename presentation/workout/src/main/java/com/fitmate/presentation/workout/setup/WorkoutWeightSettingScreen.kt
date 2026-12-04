
package com.fitmate.presentation.workout.setup

import androidx.compose.foundation.background
import com.fitmate.presentation.designsystem.component.FitHeightColumn
import com.fitmate.presentation.designsystem.component.WorkoutTopBar
import com.fitmate.presentation.designsystem.component.WorkoutTitleDescriptionSpacing
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitmate.presentation.designsystem.theme.*
import com.fitmate.presentation.workout.components.WorkoutGuideContent

data class WorkoutWeightExercise(
    val id: Int,
    val name: String,
    val description: String,
    val guide: String,
    val bodyParts: List<String>,
    val videoUrl: String = ""
)

@Composable
fun WorkoutWeightSettingScreen(
    modifier: Modifier = Modifier,
    initialExerciseId: Int,
    exercises: List<WorkoutWeightExercise>,
    isGuideLoading: Boolean = false,
    isSubmitting: Boolean = false,
    onBack: () -> Unit = {},
    onComplete: (Map<Int, Int>) -> Unit = {}
) {
    // API 응답으로 exercises가 바뀌어도 현재 운동 위치 유지
    var currentExerciseId by remember(initialExerciseId) {
        mutableIntStateOf(initialExerciseId)
    }

    // 가이드가 갱신되어도 입력한 중량 유지
    val weights = remember {
        mutableStateMapOf<Int, Int>()
    }

    if (exercises.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(White),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                color = Blue600
            )
        }
        return
    }

    val currentIndex = exercises
        .indexOfFirst { it.id == currentExerciseId }
        .coerceAtLeast(0)

    val exercise = exercises[currentIndex]
    val currentWeight = weights[exercise.id] ?: 0
    val isLastExercise = currentIndex == exercises.lastIndex

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(White)
    ) {
        WorkoutTopBar(
            title = "운동 중량 설정",
            onBack = {
                if (currentIndex > 0) {
                    currentExerciseId = exercises[currentIndex - 1].id
                } else {
                    onBack()
                }
            },
            backEnabled = !isSubmitting
        )

        // 본문
        FitHeightColumn(Modifier.weight(1f).imePadding()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()

                    .padding(horizontal = 24.dp)
                    .padding(top = 24.dp, bottom = 20.dp)
            ) {
                // 운동 이름
                Text(
                    text = exercise.name,
                    fontFamily = FitMateNumberFontFamily,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(WorkoutTitleDescriptionSpacing))

                Text(
                    text = exercise.description,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(36.dp))

                key(exercise.id, exercise.videoUrl) {
                    WorkoutGuideContent(
                        guide = exercise.guide,
                        bodyParts = exercise.bodyParts,
                        videoUrl = exercise.videoUrl,
                        isLoading = isGuideLoading
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                // 사용할 중량
                Text(
                    text = "사용할 중량 (kg)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // - 버튼
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .border(
                                width = 1.dp,
                                color = BorderDefault,
                                shape = RoundedCornerShape(15.dp)
                            )
                            .clickable {
                                weights[exercise.id] =
                                    (currentWeight - 1).coerceAtLeast(0)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "−",
                            fontSize = 24.sp,
                            color = TextPrimary
                        )
                    }

                    // 중량 표시
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .border(
                                width = 1.dp,
                                color = BorderDefault,
                                shape = RoundedCornerShape(15.dp)
                            )
                            .background(
                                color = Color(0xFFF8F9FA),
                                shape = RoundedCornerShape(15.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (currentWeight == 0) {
                                "-"
                            } else {
                                currentWeight.toString()
                            },
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                    }

                    // + 버튼
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .border(
                                width = 1.dp,
                                color = BorderDefault,
                                shape = RoundedCornerShape(15.dp)
                            )
                            .clickable {
                                weights[exercise.id] = currentWeight + 1
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "+",
                            fontSize = 24.sp,
                            color = TextPrimary
                        )
                    }
                }
            }

            // 하단 버튼
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 24.dp,
                        vertical = 16.dp
                    )
                    .height(50.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (currentWeight > 0 && !isSubmitting) {
                            Blue600
                        } else {
                            Blue600.copy(alpha = 0.5f)
                        }
                    )
                    .clickable(
                        enabled = currentWeight > 0 && !isSubmitting
                    ) {
                        if (isLastExercise) {
                            onComplete(weights.toMap())
                        } else {
                            currentExerciseId =
                                exercises[currentIndex + 1].id
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when {
                        isSubmitting -> "운동 준비 중..."
                        isLastExercise -> "시작하기"
                        else -> "다음"
                    },
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = White
                )
            }
        }
    }
}
