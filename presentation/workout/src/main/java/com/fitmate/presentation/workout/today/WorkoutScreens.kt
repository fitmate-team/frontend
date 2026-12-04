package com.fitmate.presentation.workout.today

import androidx.compose.foundation.background
import com.fitmate.presentation.designsystem.component.FitMateMainTopBar
import com.fitmate.presentation.designsystem.component.WorkoutTopBar
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fitmate.domain.model.TodayWorkout
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.fitmate.presentation.designsystem.component.FitMateCompactButton
import com.fitmate.presentation.designsystem.component.FitMateSkeleton

import com.fitmate.presentation.designsystem.R
import com.fitmate.presentation.designsystem.component.ExerciseListItem
import com.fitmate.presentation.designsystem.component.WorkoutStat as WorkoutSummaryStat
import com.fitmate.presentation.designsystem.component.WorkoutStatsRow
import com.fitmate.presentation.designsystem.theme.*

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale



data class TodayExercise(
    val name: String,
    val detail: String,
    val rest: String,
    val needsWeight: Boolean = false
)

data class WorkoutTodayUiState(
    val category: String = "",
    val date: String = "",
    val durationMinutes: Int = 0,
    val averageRestSeconds: Int = 0,
    val gymName: String = "",
    val exercises: List<TodayExercise> = emptyList()
)



fun String.toKoreanMuscleName(): String {
    return when (trim().uppercase(Locale.ROOT)) {
        "ARMS" -> "팔"
        "UPPER_BODY" -> "상체"
        "CHEST" -> "가슴"
        "BACK" -> "등"
        "SHOULDER", "SHOULDERS" -> "어깨"
        "BICEPS" -> "이두"
        "TRICEPS" -> "삼두"
        "LEGS", "LEG", "LEGS_GLUTES", "LOWER_BODY" -> "하체"
        "GLUTES" -> "둔근"
        "CORE", "ABS" -> "코어"
        "FULL_BODY" -> "전신"
        "CARDIO" -> "유산소"
        else -> this
    }
}

private fun String.toWorkoutCategoryLabel(): String {
    val parts = split(',', '·', '/', '+').map(String::trim)
    val labels = parts.map(String::toKoreanMuscleName)
    return if (parts == labels) this else labels.joinToString(" · ")
}

fun TodayWorkout.toUiState(): WorkoutTodayUiState {
    return WorkoutTodayUiState(
        category = title,
        date = runCatching {
            LocalDate.parse(workoutDate).format(
                DateTimeFormatter.ofPattern(
                    "M월 d일 (E)",
                    Locale.KOREAN
                )
            )
        }.getOrDefault(workoutDate),
        durationMinutes = estimatedDurationMinutes,
        averageRestSeconds = averageRestSeconds,
        gymName = locationName,
        exercises = exercises.map { exercise ->

            val detail = when {
                exercise.durationSeconds != null ->
                    "${exercise.durationSeconds}초"

                exercise.weightKg != null &&
                        exercise.reps != null &&
                        exercise.sets != null ->
                    "${exercise.weightKg}kg / ${exercise.reps}회 × ${exercise.sets}세트"

                exercise.reps != null &&
                        exercise.sets != null ->
                    "${exercise.reps}회 × ${exercise.sets}세트"

                else -> "운동 정보 없음"
            }

            TodayExercise(
                name = exercise.exerciseName ?: "운동 이름 없음",
                detail = detail,
                rest = exercise.restSeconds?.let {
                    "휴식 ${it}초"
                } ?: "",
                needsWeight = exercise.weightRequired && exercise.weightKg == null
            )
        }
    )
}


@Composable
fun TodayWorkoutScreen(
    modifier: Modifier = Modifier,
    state: WorkoutTodayUiState = WorkoutTodayUiState(),
    isPreview: Boolean = false,
    onBack: () -> Unit = {},
    onWeightSettingClick: (Int) -> Unit = {},
    onChangeLocation: () -> Unit = {},
    onStartWorkout: () -> Unit = {},
    isRestDay: Boolean = false,
    onViewWeeklyRoutine: () -> Unit = {},
    hasNoWeeklyRoutine: Boolean = false,
    onCreateRoutine: () -> Unit = {},
    errorMessage: String? = null,
    onRetry: () -> Unit = {},
    isLoading: Boolean = false
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(White)
    ) {
        if (isPreview) {
            WorkoutTopBar(title = "미리보기", onBack = onBack)
        } else {
            val showLocationAction = !isRestDay && !hasNoWeeklyRoutine && errorMessage == null && !isLoading
            FitMateMainTopBar(
                title = "오늘의 운동",
                action = if (showLocationAction) {
                    {
                        Row(
                            modifier = Modifier
                                .border(
                                    width = 1.dp,
                                    color = BorderDefault,
                                    shape = ShapeFull
                                )
                                .clickable(onClick = onChangeLocation)
                                .padding(
                                    horizontal = Spacing3,
                                    vertical = Spacing2
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Spacing1)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Place,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = TextSecondary
                            )

                            Text(
                                text = "운동 환경 변경하기",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                } else null
            )
        }

        // 운동 정보 조회 중
        if (isLoading && !isPreview) {
            TodayWorkoutSkeleton(
                modifier = Modifier.weight(1f)
            )
            return@Column
        }

        // 운동 정보 조회 실패
        if (errorMessage != null && !isPreview) {
            WorkoutErrorContent(
                message = errorMessage,
                onRetry = onRetry,
                modifier = Modifier.weight(1f)
            )
            return@Column
        }

        // 주간 루틴이 없는 경우
        if (hasNoWeeklyRoutine && !isPreview) {
            EmptyRoutineContent(
                modifier = Modifier.weight(1f),
                onCreateRoutine = onCreateRoutine
            )
            return@Column
        }

        // 오늘이 휴식일인 경우
        if (isRestDay && !isPreview) {
            RestDayContent(
                modifier = Modifier.weight(1f),
                onViewWeeklyRoutine = onViewWeeklyRoutine
            )
            return@Column
        }

        // 운동 정보 및 리스트
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = Spacing6,
                end = Spacing6,
                top = Spacing4,
                bottom = Spacing3
            ),
            verticalArrangement = Arrangement.spacedBy(Spacing2)
        ) {
            item {
                // 운동 카테고리 및 날짜
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = Spacing4),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(
                                color = Blue100,
                                shape = ShapeMedium
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(
                                R.drawable.ic_workout_fitness_center
                            ),
                            contentDescription = "운동 카테고리",
                            tint = Color.Unspecified
                        )
                    }

                    Spacer(Modifier.width(Spacing4))

                    Text(
                        text = state.category.toWorkoutCategoryLabel(),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        text = state.date,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                if (isPreview) {
                    WorkoutStatsRow(
                        stats = listOf(
                            WorkoutSummaryStat("${state.durationMinutes}분", "예상 시간"),
                            WorkoutSummaryStat("${state.exercises.size}종목", "운동 종목"),
                            WorkoutSummaryStat("${state.averageRestSeconds}초", "평균 휴식")
                        ),
                        valueLabelSpacing = 8.dp
                    )
                } else {
                    HorizontalDivider(color = BorderDefault)

                    // 운동 통계
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = Spacing2),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        WorkoutStat(
                            value = "${state.durationMinutes}분",
                            label = "예상 시간",
                            modifier = Modifier.weight(1f)
                        )

                        VerticalDivider(
                            modifier = Modifier.height(46.dp),
                            color = BorderDefault
                        )

                        WorkoutStat(
                            value = "${state.exercises.size}종목",
                            label = "운동 종목",
                            modifier = Modifier.weight(1f)
                        )

                        VerticalDivider(
                            modifier = Modifier.height(46.dp),
                            color = BorderDefault
                        )

                        WorkoutStat(
                            value = state.gymName,
                            label = "운동 장소",
                            modifier = Modifier.weight(1f)
                        )
                    }

                }
                Spacer(Modifier.height(Spacing4))
            }

            // 운동 아이템은 클릭해도 이동하지 않음
            itemsIndexed(state.exercises) { index, exercise ->
                ExerciseListItem(
                    order = (index + 1)
                        .toString()
                        .padStart(2, '0'),
                    name = exercise.name,
                    detail = exercise.detail,
                    restTime = exercise.rest,
                    needWeight = exercise.needsWeight
                )
            }

            if (!isPreview) {
                item {
                    Spacer(Modifier.height(Spacing1))

                    PrimaryWorkoutButton(
                        label = "시작하기",
                        onClick = {
                            val firstWeightRequiredIndex =
                                state.exercises.indexOfFirst { it.needsWeight }

                            if (firstWeightRequiredIndex >= 0) {
                                // 중량 설정이 필요한 운동이 하나라도 있는 경우
                                onWeightSettingClick(firstWeightRequiredIndex)
                            } else {
                                // 모든 운동의 중량이 설정된 경우
                                onStartWorkout()
                            }
                        }
                    )
                }
            }

        }
    }
}

// 운동 통계
@Composable
private fun WorkoutStat(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
    }
}


// 오늘 운동이 없는 날
@Composable
private fun RestDayContent(
    onViewWeeklyRoutine: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "오늘은 운동하는 날이 아니에요.",
                style = fitMateTextStyle(12.sp, 18.sp),
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(Spacing3))

            FitMateCompactButton(
                text = "이번 주 루틴 보기",
                onClick = onViewWeeklyRoutine
            )
        }
    }
}

@Composable
private fun EmptyRoutineContent(
    onCreateRoutine: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "생성된 루틴이 없어요.\n루틴을 생성하러 가볼까요?",
                style = fitMateTextStyle(12.sp, 18.sp),
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(Spacing3))

            FitMateCompactButton(
                text = "+ 루틴 생성하기",
                onClick = onCreateRoutine
            )
        }
    }
}

@Composable
private fun WorkoutErrorContent(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = message,
                style = fitMateTextStyle(12.sp, 18.sp),
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(Spacing3))

            FitMateCompactButton(
                text = "다시 시도",
                onClick = onRetry
            )
        }
    }
}

@Composable
private fun TodayWorkoutSkeleton(
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(
            start = Spacing6,
            end = Spacing6,
            top = Spacing4,
            bottom = Spacing3
        ),
        verticalArrangement = Arrangement.spacedBy(Spacing2)
    ) {
        // 운동 제목 및 날짜
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FitMateSkeleton(
                    modifier = Modifier
                        .width(110.dp)
                        .height(22.dp)
                )

                FitMateSkeleton(
                    modifier = Modifier
                        .width(80.dp)
                        .height(16.dp)
                )
            }
        }

        // 운동 시간, 운동 개수, 운동 장소
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing2)
            ) {
                repeat(3) {
                    FitMateSkeleton(
                        modifier = Modifier
                            .weight(1f)
                            .height(64.dp)
                    )
                }
            }
        }

        item {
            Spacer(
                modifier = Modifier.height(Spacing2)
            )
        }

        // 운동 목록
        items(4) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = Spacing2),
                horizontalArrangement = Arrangement.spacedBy(Spacing3),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 운동 순서
                FitMateSkeleton(
                    modifier = Modifier
                        .width(32.dp)
                        .height(32.dp)
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // 운동 이름
                    FitMateSkeleton(
                        modifier = Modifier
                            .fillMaxWidth(0.6f)
                            .height(18.dp)
                    )

                    // 중량, 횟수, 세트
                    FitMateSkeleton(
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .height(12.dp)
                    )

                    // 휴식 시간
                    FitMateSkeleton(
                        modifier = Modifier
                            .fillMaxWidth(0.35f)
                            .height(12.dp)
                    )
                }
            }
        }

        // 운동 시작 버튼
        item {
            Spacer(
                modifier = Modifier.height(Spacing2)
            )

            FitMateSkeleton(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp)
            )
        }
    }
}

// 공통 버튼
@Composable
fun PrimaryWorkoutButton(
    label: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .background(
                color = Blue600,
                shape = ShapeMedium
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = White
        )
    }
}
