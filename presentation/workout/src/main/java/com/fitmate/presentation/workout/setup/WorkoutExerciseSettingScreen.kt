package com.fitmate.presentation.workout.setup

import androidx.compose.foundation.background
import com.fitmate.presentation.designsystem.component.FitHeightColumn
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

import com.fitmate.domain.model.ExercisePrescription
import com.fitmate.presentation.designsystem.theme.*
import com.fitmate.presentation.designsystem.component.ExerciseChip
import com.fitmate.presentation.designsystem.component.IntensityField
import com.fitmate.presentation.designsystem.component.WorkoutAiRecommendationCard
import com.fitmate.presentation.designsystem.component.WorkoutIntensityInput
import com.fitmate.presentation.designsystem.component.WorkoutTopBar
import com.fitmate.presentation.workout.today.PrimaryWorkoutButton

data class ExerciseSetting(
    val exercise: SelectableExercise,
    val sets: String = "",
    val reps: String = "",
    val weight: String = "",
    val restSeconds: Int? = null,
    val isSaved: Boolean = false,
    val durationSeconds: String = ""
)

private val LocalPreviewRecommendationWeight = staticCompositionLocalOf<Double?> { null }

@Composable
fun WorkoutExerciseSettingScreen(
    modifier: Modifier = Modifier,
    selectedExercises: List<SelectableExercise> = emptyList(),
    isSaving: Boolean = false,
    recommendedPrescriptions: List<ExercisePrescription> = emptyList(),
    onBack: () -> Unit = {},
    onComplete: (List<ExerciseSetting>) -> Unit = {}
) {
    val settings = remember(selectedExercises) {
        mutableStateListOf<ExerciseSetting>().apply {
            addAll(
                selectedExercises.map { exercise ->
                    val isDuration =
                        exercise.baselineRecordType == "DURATION"

                    ExerciseSetting(
                        exercise = exercise,
                        sets = if (isDuration) "1" else "",
                        restSeconds = if (isDuration) 0 else null
                    )
                }
            )
        }
    }

    var selectedIndex by remember(selectedExercises) {
        mutableIntStateOf(0)
    }

    if (settings.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("선택한 운동이 없습니다.")
        }
        return
    }

    val current = settings[selectedIndex]
    val baselineType = current.exercise.baselineRecordType

    val aiRecommendation = recommendedPrescriptions.firstOrNull {
        it.exerciseCode == current.exercise.exerciseCode
    }

    fun updateCurrent(
        transform: (ExerciseSetting) -> ExerciseSetting
    ) {
        settings[selectedIndex] = transform(settings[selectedIndex])
    }

    // 운동 유형별 입력 항목
    val requiresReps =
        baselineType == "REPS_SETS" ||
                baselineType == "WEIGHT_REPS_SETS"

    val requiresWeight = baselineType == "WEIGHT_REPS_SETS"
    val requiresDuration = baselineType == "DURATION"

    // 초 단위 저장값을 분 단위로 표시
    val durationMinutes = current.durationSeconds
        .toIntOrNull()
        ?.div(60)
        ?.toString()
        .orEmpty()

    // 운동 유형별 입력값 검증
    val validInput = when (baselineType) {
        "DURATION" -> {
            (current.durationSeconds.toIntOrNull() ?: 0) > 0
        }

        "WEIGHT_REPS_SETS" -> {
            current.restSeconds != null &&
                    (current.sets.toIntOrNull() ?: 0) > 0 &&
                    (current.reps.toIntOrNull() ?: 0) > 0 &&
                    (current.weight.toIntOrNull() ?: -1) >= 0
        }

        "REPS_SETS" -> {
            current.restSeconds != null &&
                    (current.sets.toIntOrNull() ?: 0) > 0 &&
                    (current.reps.toIntOrNull() ?: 0) > 0
        }

        else -> false
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(White)
    ) {
        WorkoutTopBar(title = "운동 설정", onBack = onBack, showDivider = false)

        // 선택한 운동 목록
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            itemsIndexed(settings) { index, setting ->
                val selected = selectedIndex == index

                ExerciseChip(
                    text = setting.exercise.name,
                    selected = selected,
                    onClick = { selectedIndex = index }
                )
            }
        }

        HorizontalDivider(color = BorderDefault)

        FitHeightColumn(Modifier.weight(1f).imePadding()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()

                    .padding(
                        horizontal = 24.dp,
                        vertical = 24.dp
                    )
            ) {
                Text(
                    text = "운동 세부 강도 설정",
                    fontFamily = FitMateNumberFontFamily,
                    color = TextPrimary,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(Modifier.height(16.dp))

                val intensityFields = buildList {
                    add(IntensityField(
                        label = "세트",
                        value = if (requiresDuration) "1" else current.sets,
                        onValueChange = { value ->
                            updateCurrent { it.copy(sets = value.filter(Char::isDigit), isSaved = false) }
                        },
                        enabled = !requiresDuration
                    ))
                    if (requiresReps) {
                        add(IntensityField("횟수", current.reps, { value ->
                            updateCurrent { it.copy(reps = value.filter(Char::isDigit), isSaved = false) }
                        }))
                    }
                    if (requiresWeight) {
                        add(IntensityField("중량(kg)", current.weight, { value ->
                            updateCurrent { it.copy(weight = value.filter(Char::isDigit), isSaved = false) }
                        }))
                    }
                    if (requiresDuration) {
                        add(IntensityField("시간(분)", durationMinutes, { value ->
                            val digits = value.filter(Char::isDigit)
                            val minutes = digits.toIntOrNull()
                            if (digits.isEmpty()) {
                                updateCurrent { it.copy(durationSeconds = "", isSaved = false) }
                            } else if (minutes != null && minutes <= Int.MAX_VALUE / 60) {
                                updateCurrent {
                                    it.copy(durationSeconds = (minutes * 60).toString(), isSaved = false)
                                }
                            }
                        }))
                    }
                }
                WorkoutIntensityInput(fields = intensityFields)

                // 유산소 운동은 휴식 시간 선택 영역 숨김
                if (!requiresDuration) {
                    Spacer(Modifier.height(32.dp))

                    Text(
                        text = "휴식 시간",
                        color = TextPrimary,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(Modifier.height(16.dp))

                    val restOptions = listOf(
                        30 to "30초",
                        60 to "60초",
                        90 to "90초",
                        120 to "2분",
                        180 to "3분"
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        restOptions.forEach { (seconds, label) ->
                            val selected = current.restSeconds == seconds

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp)
                                    .border(
                                        width = 1.dp,
                                        color = if (selected) {
                                            Blue500
                                        } else {
                                            BorderDefault
                                        },
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .background(
                                        color = if (selected) {
                                            Blue100
                                        } else {
                                            White
                                        },
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable {
                                        updateCurrent {
                                            it.copy(
                                                restSeconds = seconds,
                                                isSaved = false
                                            )
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (selected) {
                                        Blue600
                                    } else {
                                        TextSecondary
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(28.dp))

                val previewRecommendationWeight = LocalPreviewRecommendationWeight.current
                val recommendationValues = aiRecommendation?.let { recommendation ->
                    buildList {
                        add("${recommendation.sets}세트")
                        if (requiresReps) recommendation.reps?.let { add("${it}회") }
                        if (requiresWeight) {
                            val weight = previewRecommendationWeight ?: recommendation.weightKg
                            weight?.let { add("${it}kg") }
                        }
                        if (requiresDuration) {
                            recommendation.durationSeconds?.let { seconds ->
                                val minutes = seconds / 60
                                val remainder = seconds % 60
                                add(when {
                                    minutes == 0 -> "${seconds}초"
                                    remainder == 0 -> "${minutes}분"
                                    else -> "${minutes}분 ${remainder}초"
                                })
                            }
                        } else {
                            add("휴식 ${recommendation.restSeconds}초")
                        }
                    }.joinToString(" · ")
                }
                WorkoutAiRecommendationCard(current.exercise.name, recommendationValues)

            }

            // 하단 버튼
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 24.dp,
                        end = 24.dp,
                        top = 14.dp,
                        bottom = 24.dp
                    )
            ) {
                PrimaryWorkoutButton(
                    label = when {
                        isSaving -> "저장 중..."
                        !current.isSaved -> "저장하기"
                        settings.all { it.isSaved } -> "완료"
                        else -> "다음"
                    },
                    onClick = {
                        if (isSaving) return@PrimaryWorkoutButton

                        if (!current.isSaved) {
                            if (!validInput) return@PrimaryWorkoutButton

                            updateCurrent {
                                if (requiresDuration) {
                                    it.copy(
                                        sets = "1",
                                        reps = "",
                                        weight = "",
                                        restSeconds = 0,
                                        isSaved = true
                                    )
                                } else {
                                    it.copy(isSaved = true)
                                }
                            }

                        } else if (settings.all { it.isSaved }) {
                            onComplete(settings.toList())

                        } else {
                            val nextUnsavedIndex =
                                settings.indexOfFirst { !it.isSaved }

                            if (nextUnsavedIndex != -1) {
                                selectedIndex = nextUnsavedIndex
                            }
                        }
                    }
                )
            }
        }
    }
}

@Preview(name = "운동 설정 — 입력 전", showBackground = true, showSystemUi = false, widthDp = 360, heightDp = 640)
@Composable
private fun WorkoutExerciseSettingPreview() {
    FitMateTheme {
        val benchPress = SelectableExercise(1, "벤치프레스", "가슴", "바벨", exerciseCode = "preview-bench-press")
        CompositionLocalProvider(LocalPreviewRecommendationWeight provides 42.5) {
            WorkoutExerciseSettingScreen(
                selectedExercises = listOf(
                    benchPress,
                    SelectableExercise(2, "인클라인 덤벨프레스", "가슴", "덤벨", exerciseCode = "preview-incline-press"),
                    SelectableExercise(3, "체스트프레스", "가슴", "머신", exerciseCode = "preview-chest-press")
                ),
                recommendedPrescriptions = listOf(
                    ExercisePrescription(
                        exerciseCode = benchPress.exerciseCode,
                        name = benchPress.name,
                        sets = 4,
                        reps = 8,
                        weightKg = 42,
                        durationSeconds = null,
                        restSeconds = 90
                    )
                )
            )
        }
    }
}
