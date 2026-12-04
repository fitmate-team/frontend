package com.fitmate.presentation.workout

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.fitmate.presentation.designsystem.theme.FitMateTheme
import com.fitmate.presentation.workout.recommendatio.WorkoutRecommendationLoadingScreen
import com.fitmate.presentation.workout.record.WorkoutBodyRecordScreen
import com.fitmate.presentation.workout.result.NextWorkoutAdjustmentItem
import com.fitmate.presentation.workout.result.NextWorkoutAdjustmentScreen
import com.fitmate.presentation.workout.result.WorkoutAnalysisItem
import com.fitmate.presentation.workout.result.WorkoutAnalysisScreen
import com.fitmate.presentation.workout.session.WorkoutDifficulty
import com.fitmate.presentation.workout.session.WorkoutDifficultyScreen
import com.fitmate.presentation.workout.setup.*
import com.fitmate.presentation.workout.today.TodayExercise
import com.fitmate.presentation.workout.today.TodayWorkoutScreen
import com.fitmate.presentation.workout.today.WorkoutTodayUiState

private val workoutDay = WorkoutTodayUiState(
    category = "가슴 · 어깨",
    date = "12월 5일 (토)",
    gymName = "핏메이트 피트니스 센터",
    exercises = listOf(
        TodayExercise(name = "인클라인 덤벨프레스", detail = "20kg / 10회 × 4세트", rest = "휴식 90초", needsWeight = false)
    )
)

@Preview(name = "오늘의 운동", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun TodayWorkoutPreview() {
    FitMateTheme {
        TodayWorkoutScreen(state = workoutDay)
    }
}

@Preview(name = "운동 가능 시간 설정", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun WorkoutTimePreview() {
    FitMateTheme {
        WorkoutTimeChangeScreen()
    }
}

@Preview(name = "운동 장소 변경", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun WorkoutLocationPreview() {
    FitMateTheme {
        WorkoutLocationScreen(gymOptions = listOf("핏메이트 피트니스 센터", "동네 헬스장"))
    }
}

@Preview(name = "전체 루틴 미리보기", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun WorkoutDayPreview() {
    FitMateTheme {
        TodayWorkoutScreen(state = workoutDay, isPreview = true)
    }
}

@Preview(name = "운동 선택", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun WorkoutSelectionPreview() {
    FitMateTheme {
        WorkoutExerciseSelectScreen()
    }
}

@Preview(name = "운동 중량 설정", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun WorkoutWeightPreview() {
    FitMateTheme {
        WorkoutWeightSettingScreen(initialExerciseId = 1, exercises = listOf(WorkoutWeightExercise(1, "인클라인 덤벨프레스", "등받이에 몸을 기대고 수행해요.", "동작을 천천히 반복해요.", listOf("가슴", "어깨"))))
    }
}

@Preview(name = "운동 난이도 선택", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun WorkoutDifficultyPreview() {
    FitMateTheme {
        WorkoutDifficultyScreen(onBack = {}, onAnalyze = {}, initiallySelected = WorkoutDifficulty.MODERATE)
    }
}

@Preview(name = "신체정보 입력", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun WorkoutBodyPreview() {
    FitMateTheme {
        WorkoutBodyRecordScreen(onBack = {}, onNext = {}, onSkip = {})
    }
}

@Preview(name = "운동 분석 — 워치 미연결", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun WorkoutAnalysisWithoutWatchPreview() {
    FitMateTheme {
        WorkoutAnalysisScreen(items = listOf(WorkoutAnalysisItem("인클라인 덤벨프레스", totalSets = 4, completedSets = 3)), totalSeconds = 1800, restSeconds = 360, onBack = {}, onNext = {})
    }
}

@Preview(name = "기록 상세 — 날짜 제목", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun WorkoutRecordDetailPreview() {
    FitMateTheme {
        WorkoutAnalysisScreen(items = listOf(WorkoutAnalysisItem("벤치프레스", totalSets = 4, completedSets = 4)), totalSeconds = 1800, completionRate = 100.0, hasNextRoutine = false, title = "12월 5일", reportedDifficulty = WorkoutDifficulty.EASY, onBack = {}, onNext = {})
    }
}

@Preview(name = "다음 운동 제안", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun NextWorkoutPreview() {
    FitMateTheme {
        NextWorkoutAdjustmentScreen(items = listOf(NextWorkoutAdjustmentItem(1, "인클라인 덤벨프레스", "10kg × 10회 × 3세트", "12kg × 10회 × 3세트", "증가", "최근 운동 기록을 바탕으로 조금 더 높은 중량을 추천해요.")), onBack = {}, onApplySelected = {})
    }
}

@Preview(name = "AI 루틴 재추천 로딩", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun WorkoutAiLoadingPreview() {
    FitMateTheme {
        WorkoutRecommendationLoadingScreen()
    }
}
