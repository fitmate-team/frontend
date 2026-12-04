package com.fitmate.presentation.record

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.fitmate.domain.model.*
import com.fitmate.presentation.designsystem.theme.FitMateTheme
import java.time.LocalDate
import java.time.YearMonth

private val previewDate = LocalDate.of(2026, 12, 5)

@Preview(name = "월별 운동 기록", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun MonthlyRecordPreview() {
    FitMateTheme {
        RecordContent(
            today = previewDate,
            uiState = RecordUiState(
                selectedMonth = YearMonth.from(previewDate),
                monthlyRecord = MonthlyWorkoutRecord(
                    year = 2026,
                    month = 12,
                    workoutCount = 7,
                    totalExerciseSeconds = 10800,
                    workoutDates = listOf(previewDate, previewDate.minusDays(3)),
                    records = listOf(
                        MonthlyWorkoutRecordItem(
                            1L, previewDate, "가슴 · 어깨", 2580, 92.0, 156,
                            listOf("인클라인 덤벨프레스", "케이블 크로스오버", "벤치프레스")
                        )
                    )
                )
            )
        )
    }
}

internal fun growthPreviewState(): RecordUiState {
    val month = YearMonth.now()
    val growth = ExerciseGrowth(
        1L, "벤치프레스",
        (5 downTo 0).map { offset ->
            val point = month.minusMonths(offset.toLong())
            MonthlyExerciseWeight(point.year, point.monthValue, 55.0 - offset, 35.0 - offset)
        }
    )
    return RecordUiState(
        growthAnalysis = GrowthAnalysis(
            BodyCompositionGrowth(
                latest = LatestBodyComposition(
                    BodyCompositionMeasurement(72.5, "2026-12-05"),
                    BodyCompositionMeasurement(33.2, "2026-12-05"),
                    BodyCompositionMeasurement(18.0, "2026-12-05"),
                    BodyCompositionMeasurement(13.05, "2026-12-05")
                ),
                monthlyRecords = (5 downTo 0).map { offset ->
                    val point = month.minusMonths(offset.toLong())
                    MonthlyBodyComposition(
                        point.year, point.monthValue,
                        BodyCompositionRange(74.0 + offset, 72.0 + offset),
                        BodyCompositionRange(33.5 - offset / 4.0, 32.0 - offset / 4.0),
                        BodyCompositionRange(19.5 + offset / 2.0, 17.0 + offset / 2.0),
                        BodyCompositionRange(14.5 + offset / 2.0, 12.0 + offset / 2.0)
                    )
                }
            ),
            WorkoutGrowth(
                exercises = listOf(
                    GrowthExercise(1L, "벤치프레스"),
                    GrowthExercise(2L, "인클라인 덤벨프레스"),
                    GrowthExercise(3L, "체스트프레스")
                ),
                selectedExercise = growth
            ),
            AttendanceGrowth(
                (5 downTo 0).map { offset ->
                    val point = month.minusMonths(offset.toLong())
                    MonthlyAttendance(point.year, point.monthValue, 90.0 - 5 * offset)
                }
            )
        ),
        exerciseGrowth = growth
    )
}

@Preview(name = "성장 분석", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun GrowthAnalysisPreview() {
    FitMateTheme {
        RecordContent(uiState = growthPreviewState(), initialTab = 1)
    }
}
