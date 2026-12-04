package com.fitmate.presentation.workout

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.fitmate.presentation.designsystem.component.FitMateDialog
import com.fitmate.presentation.designsystem.theme.FitMateTheme

@Composable
private fun WorkoutDialogPreview(
    title: String,
    message: String = "요청을 완료하지 못했어요. 잠시 후 다시 시도해 주세요."
) {
    FitMateTheme {
        FitMateDialog(title, message, onConfirm = {}, onDismiss = {}, showDismissButton = false)
    }
}

@Preview(name = "중량 저장 실패", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun WeightSaveFailurePreview() = WorkoutDialogPreview("중량 저장 실패")

@Preview(name = "운동 시작 실패", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun WorkoutStartFailurePreview() = WorkoutDialogPreview("운동 시작 실패")

@Preview(name = "운동 장소 변경 실패", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun LocationChangeFailurePreview() = WorkoutDialogPreview("운동 장소 변경 실패")

@Preview(name = "운동 장소가 변경되었어요!", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun LocationChangeSuccessPreview() = WorkoutDialogPreview("운동 장소가 변경되었어요!", "변경한 장소에서 운동을 시작할 수 있어요.")

@Preview(name = "운동 루틴 재추천 실패", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun RecommendationFailurePreview() = WorkoutDialogPreview("운동 루틴 재추천 실패")

@Preview(name = "추천 루틴 저장 실패", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun RecommendationSaveFailurePreview() = WorkoutDialogPreview("추천 루틴 저장 실패")

@Preview(name = "운동 설정 저장 실패", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun ExerciseSettingSaveFailurePreview() = WorkoutDialogPreview("운동 설정 저장 실패")

@Preview(name = "루틴 저장 실패", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun RoutineSaveFailurePreview() = WorkoutDialogPreview("루틴 저장 실패")

@Preview(name = "운동 가이드 조회 실패", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun WorkoutGuideFailurePreview() = WorkoutDialogPreview("운동 가이드 조회 실패")

@Preview(name = "운동 강도 저장 실패", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun AdjustmentSaveFailurePreview() = WorkoutDialogPreview("운동 강도 저장 실패")
