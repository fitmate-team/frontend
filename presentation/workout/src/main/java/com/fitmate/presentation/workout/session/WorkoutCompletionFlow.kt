package com.fitmate.presentation.workout.session

import android.os.SystemClock
import com.fitmate.presentation.designsystem.component.FitHeightColumn
import com.fitmate.presentation.designsystem.component.WorkoutTopBar
import com.fitmate.presentation.designsystem.component.WorkoutTitleDescriptionSpacing
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.*
import androidx.compose.ui.window.Dialog
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.Image
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitmate.presentation.designsystem.R
import com.fitmate.presentation.designsystem.theme.FitMateFontFamily
import com.fitmate.presentation.designsystem.theme.FitMateTheme
import com.fitmate.presentation.designsystem.theme.FitMateNumberFontFamily
import com.fitmate.presentation.designsystem.theme.Blue600
import com.fitmate.presentation.designsystem.theme.Gray700
import com.fitmate.presentation.designsystem.theme.Gray300
import com.fitmate.presentation.designsystem.theme.Gray200
import com.fitmate.presentation.designsystem.theme.Gray50
import com.fitmate.presentation.workout.result.NextWorkoutAdjustmentItem
import com.fitmate.presentation.workout.result.NextWorkoutAdjustmentScreen
import com.fitmate.domain.model.AiTrainerSettings
import com.fitmate.presentation.workout.result.toAnalysisItems
import com.fitmate.domain.model.WorkoutRecordDetail
import com.fitmate.presentation.designsystem.component.FitMateSkeleton
import com.fitmate.presentation.workout.result.WorkoutAnalysisScreen
import com.fitmate.presentation.workout.record.WorkoutBodyRecordScreen
import com.fitmate.presentation.workout.components.WorkoutGuideContent
import com.fitmate.domain.model.WorkoutAdjustmentRecommendation
import com.fitmate.presentation.designsystem.component.AiAnalyzingScreen
import kotlinx.coroutines.delay

// 운동을 끝낸 뒤 흐름: (AI Trainer 설정 확인) → 체감 난이도 → 신체 기록 → 운동 저장 / 분석 → 다음 운동 조정.
// 휴대폰 운동(WorkoutProgressScreen)과 워치 운동이 같이 쓴다. onFinish는 고른 난이도로 운동 기록을 저장한다
@Composable
fun WorkoutCompletionFlow(
    onBack: () -> Unit,
    onFinish: (WorkoutDifficulty) -> Unit,
    isWorkoutSaved: Boolean,
    onApplyAdjustments: (List<NextWorkoutAdjustmentItem>) -> Unit,
    recommendation: WorkoutAdjustmentRecommendation?,
    isRecommendationLoading: Boolean,
    recommendationErrorMessage: String?,
    onLoadRecommendation: () -> Unit,
    isFinishing: Boolean,
    finishErrorMessage: String?,
    analysis: WorkoutRecordDetail?,
    isAnalysisLoading: Boolean,
    analysisErrorMessage: String?,
    onLoadAnalysis: () -> Unit,
    onResultDone: () -> Unit,
    aiTrainerSettings: AiTrainerSettings,
    isApplyingAdjustments: Boolean,
    isAdjustmentsApplied: Boolean,
    applyErrorMessage: String?,
    isAiTrainerSettingsLoading: Boolean,
    aiTrainerSettingsErrorMessage: String?,
    onRetryAiTrainerSettings: () -> Unit,
    // 미리보기용: 다음 운동 조정 화면부터 보여준다
    initiallyShowAdjustment: Boolean = false
) {
    // 설정을 이미 불러왔으면 바로 난이도(난이도 질문을 껐으면 신체 기록) 화면부터 연다
    val startsNow = !initiallyShowAdjustment
    val settingsReady = !isAiTrainerSettingsLoading && aiTrainerSettingsErrorMessage == null
    val asksDifficulty = aiTrainerSettings.difficultyQuestionEnabled
    var showBodyRecord by remember { mutableStateOf(startsNow && settingsReady && !asksDifficulty) }
    // AI Trainer 설정 조회 완료 대기
    var isWaitingForAiTrainerSettings by remember {
        mutableStateOf(startsNow && !settingsReady)
    }
    var showDifficulty by remember { mutableStateOf(startsNow && settingsReady && asksDifficulty) }
    var showAnalysis by remember { mutableStateOf(false) }
    var showAdjustment by remember { mutableStateOf(initiallyShowAdjustment) }
    // AI 추천 자동 적용 중복 요청 방지
    var hasAutoApplyRequested by remember {
        mutableStateOf(false)
    }
    // 저장을 다시 시도할 때 보낼 난이도
    var pendingFinishResult by remember {
        mutableStateOf<WorkoutDifficulty?>(null)
    }
    var selectedDifficulty by remember {
        mutableStateOf(if (startsNow && settingsReady && !asksDifficulty) WorkoutDifficulty.MODERATE else null)
    }

    // 운동 기록 저장 및 분석 화면 이동
    fun finishWithDifficulty(
        difficulty: WorkoutDifficulty
    ) {
        if (isFinishing || isWorkoutSaved) return

        pendingFinishResult = difficulty

        showBodyRecord = false
        showDifficulty = false
        showAnalysis = true

        onFinish(difficulty)
    }

    fun startCompletion() {
        if (isAiTrainerSettingsLoading || aiTrainerSettingsErrorMessage != null) {
            isWaitingForAiTrainerSettings = true
            return
        }

        isWaitingForAiTrainerSettings = false
        if (aiTrainerSettings.difficultyQuestionEnabled) {
            showDifficulty = true
        } else {
            selectedDifficulty = WorkoutDifficulty.MODERATE
            showBodyRecord = true
        }
    }

    fun proceedAfterBodyRecord() {
        if (showBodyRecord) {
            selectedDifficulty?.let(::finishWithDifficulty)
        }
    }

    // 설정 조회가 완료되면 운동 종료 과정 재개
    LaunchedEffect(
        isWaitingForAiTrainerSettings,
        isAiTrainerSettingsLoading,
        aiTrainerSettingsErrorMessage
    ) {
        if (
            isWaitingForAiTrainerSettings &&
            !isAiTrainerSettingsLoading &&
            aiTrainerSettingsErrorMessage == null
        ) {
            startCompletion()
        }
    }

    // AI Trainer 설정 조회 대기 화면
    if (isWaitingForAiTrainerSettings) {
        if (aiTrainerSettingsErrorMessage == null) {
            AiAnalyzingScreen(
                message = "AI Trainer 설정을 확인하고 있어요!\n" +
                    "회원님의 설정에 맞춰 운동 결과를 준비해요."
            )
            return
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Image(
                painter = painterResource(
                    R.drawable.img_fitmate_robot
                ),
                contentDescription = null,
                modifier = Modifier.size(100.dp)
            )

            Spacer(Modifier.height(24.dp))


            Text(
                text = "AI Trainer 설정을 불러오지 못했어요.",
                fontFamily = FitMateNumberFontFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Gray700,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(WorkoutTitleDescriptionSpacing))

            Text(
                text = aiTrainerSettingsErrorMessage,
                fontFamily = FitMateFontFamily,
                fontSize = 13.sp,
                color = Gray700,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = onRetryAiTrainerSettings,
                enabled = !isAiTrainerSettingsLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Blue600
                )
            ) {
                Text(
                    text = "다시 시도",
                    fontFamily = FitMateFontFamily
                )
            }
        }

        return
    }

    if (showAdjustment) {

        // AI 추천 화면 진입 시 실제 서버 데이터 조회
        LaunchedEffect(
            isWorkoutSaved,
            recommendation,
            isRecommendationLoading,
            recommendationErrorMessage,
            aiTrainerSettings.routineAdjustmentEnabled
        ) {
            if (
                aiTrainerSettings.routineAdjustmentEnabled &&
                isWorkoutSaved &&
                recommendation == null &&
                !isRecommendationLoading &&
                recommendationErrorMessage == null
            ) {
                onLoadRecommendation()
            }
        }


        val adjustmentItems = remember(recommendation) {
            recommendation?.exercises?.mapIndexed { index, item ->

                fun formatValues(
                    weightKg: Int?,
                    reps: Int?,
                    sets: Int?,
                    durationSeconds: Int?
                ): String {
                    return if (durationSeconds != null) {
                        "${durationSeconds / 60}분 ${durationSeconds % 60}초"
                    } else {
                        listOfNotNull(
                            weightKg?.let { "${it}kg" },
                            reps?.let { "${it}회" },
                            sets?.let { "${it}세트" }
                        ).joinToString(" × ")
                    }
                }

                NextWorkoutAdjustmentItem(
                    id = index + 1,
                    name = item.exerciseName,
                    current = formatValues(
                        item.current.weightKg,
                        item.current.reps,
                        item.current.setCount,
                        item.current.durationSeconds
                    ),
                    suggested = formatValues(
                        item.recommended.weightKg,
                        item.recommended.reps,
                        item.recommended.setCount,
                        item.recommended.durationSeconds
                    ),
                    category = when {
                        item.changes.any {
                            it.direction.equals("INCREASE", ignoreCase = true)
                        } -> "증가"

                        item.changes.any {
                            it.direction.equals("DECREASE", ignoreCase = true)
                        } -> "감소"

                        else -> "유지"
                    },
                    reason = item.reason
                )
            }.orEmpty()
        }

        // AI 추천 변경사항 자동 적용
        LaunchedEffect(
            recommendation,
            isWorkoutSaved,
            aiTrainerSettings.routineAdjustmentEnabled,
            aiTrainerSettings.autoApplyEnabled,
            isApplyingAdjustments,
            isAdjustmentsApplied,
            applyErrorMessage,
            hasAutoApplyRequested
        ) {
            if (
                aiTrainerSettings.routineAdjustmentEnabled &&
                aiTrainerSettings.autoApplyEnabled &&
                isWorkoutSaved &&
                recommendation != null &&
                adjustmentItems.isNotEmpty() &&
                !isApplyingAdjustments &&
                !isAdjustmentsApplied &&
                applyErrorMessage == null &&
                !hasAutoApplyRequested
            ) {
                hasAutoApplyRequested = true

                onApplyAdjustments(adjustmentItems)
            }
        }

        when {
            !isWorkoutSaved && finishErrorMessage != null -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = finishErrorMessage,
                        fontFamily = FitMateFontFamily
                    )

                    Spacer(Modifier.height(16.dp))

                    Button(
                        onClick = {
                            pendingFinishResult?.let(onFinish)
                        },
                        enabled = !isFinishing && pendingFinishResult != null
                    ) {
                        Text("운동 기록 저장 다시 시도")
                    }
                }
            }

            !isWorkoutSaved -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    FitMateSkeleton(modifier = Modifier.fillMaxWidth().padding(24.dp).height(120.dp))
                }
            }
            isRecommendationLoading || (
                    recommendation == null &&
                            recommendationErrorMessage == null
                    ) -> {
                AiAnalyzingScreen()
            }

            recommendationErrorMessage != null -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = recommendationErrorMessage,
                        fontFamily = FitMateFontFamily
                    )

                    Spacer(Modifier.height(16.dp))

                    Button(onClick = onLoadRecommendation) {
                        Text("다시 시도")
                    }
                }
            }

            recommendation != null && adjustmentItems.isEmpty() -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White)
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(
                            R.drawable.img_fitmate_robot
                        ),
                        contentDescription = null,
                        modifier = Modifier.size(120.dp)
                    )

                    Spacer(Modifier.height(24.dp))

                    Text(
                        text = "추천된 운동 변경사항이 없어요.",
                        fontFamily = FitMateNumberFontFamily,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Gray700,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(WorkoutTitleDescriptionSpacing))

                    Text(
                        text = "오늘의 운동 기록은 정상적으로 저장되었어요.",
                        fontFamily = FitMateFontFamily,
                        fontSize = 14.sp,
                        color = Gray700,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(32.dp))

                    Button(
                        onClick = onResultDone,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Blue600
                        )
                    ) {
                        Text(
                            text = "홈으로 돌아가기",
                            fontFamily = FitMateFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // AI 추천 자동 적용 모드
            aiTrainerSettings.routineAdjustmentEnabled &&
                    aiTrainerSettings.autoApplyEnabled -> {
                if (!isAdjustmentsApplied && applyErrorMessage == null) {
                    AiAnalyzingScreen()
                    return
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White)
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    if (isAdjustmentsApplied) {

                        // 자동 적용 완료 화면
                        Image(
                            painter = painterResource(
                                R.drawable.img_fitmate_robot
                            ),
                            contentDescription = null,
                            modifier = Modifier.size(120.dp)
                        )

                        Spacer(Modifier.height(24.dp))

                        Text(
                            text = "다음 운동 조정 완료!",
                            fontFamily = FitMateNumberFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = Gray700,
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(WorkoutTitleDescriptionSpacing))

                        Text(
                            text = "오늘의 운동 기록을 바탕으로\n" +
                                    "다음 운동 루틴에 AI 추천을 적용했어요.",
                            fontFamily = FitMateFontFamily,
                            fontSize = 14.sp,
                            lineHeight = 22.sp,
                            color = Gray700,
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(32.dp))

                        Button(
                            onClick = onResultDone,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Blue600
                            )
                        ) {
                            Text(
                                text = "확인",
                                fontFamily = FitMateFontFamily,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                    } else if (applyErrorMessage != null) {

                        // 자동 적용 실패 화면
                        Image(
                            painter = painterResource(
                                R.drawable.img_fitmate_robot
                            ),
                            contentDescription = null,
                            modifier = Modifier.size(100.dp)
                        )

                        Spacer(Modifier.height(20.dp))

                        Text(
                            text = "운동 변경사항을 적용하지 못했어요.",
                            fontFamily = FitMateNumberFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Gray700,
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(WorkoutTitleDescriptionSpacing))

                        Text(
                            text = applyErrorMessage,
                            fontFamily = FitMateFontFamily,
                            fontSize = 13.sp,
                            color = Gray700,
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(24.dp))

                        Button(
                            onClick = {
                                onApplyAdjustments(adjustmentItems)
                            },
                            enabled = !isApplyingAdjustments,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Blue600
                            )
                        ) {
                            Text(
                                text = "다시 시도",
                                fontFamily = FitMateFontFamily
                            )
                        }

                        Spacer(Modifier.height(12.dp))

                        OutlinedButton(
                            onClick = onResultDone,
                            enabled = !isApplyingAdjustments,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "변경하지 않고 종료",
                                fontFamily = FitMateFontFamily
                            )
                        }

                    }
                }
            }

            // 기존 사용자 직접 선택 모드
            else -> {
                NextWorkoutAdjustmentScreen(
                    items = adjustmentItems,
                    showRecommendationReason =
                        aiTrainerSettings.recommendationReasonEnabled,
                    onBack = {
                        showAdjustment = false
                        showAnalysis = true
                    },
                    onApplySelected = onApplyAdjustments,
                    isApplying = isApplyingAdjustments || isAdjustmentsApplied
                )
            }
        }

        return
    }


    if (showAnalysis) {
        LaunchedEffect(isWorkoutSaved) {
            if (isWorkoutSaved) onLoadAnalysis()
        }

        val error = if (!isWorkoutSaved) finishErrorMessage else analysisErrorMessage
        WorkoutAnalysisScreen(
            items = analysis?.toAnalysisItems().orEmpty(),
            totalSeconds = analysis?.actualExerciseSeconds ?: 0L,
            restSeconds = analysis?.actualRestSeconds,
            minHeartRate = analysis?.minHeartRate,
            maxHeartRate = analysis?.maxHeartRate,
            completionRate = analysis?.completionRate,
            hasNextRoutine =
                aiTrainerSettings.routineAdjustmentEnabled,
            isLoading = error == null && (!isWorkoutSaved || isAnalysisLoading || analysis == null),
            errorMessage = error,
            onRetry = {
                if (isWorkoutSaved) onLoadAnalysis()
                else if (!isFinishing) pendingFinishResult?.let(onFinish)
            },
            onBack = {
                if (!isFinishing && isWorkoutSaved) {
                    onResultDone()
                } else if (
                    !isFinishing &&
                    finishErrorMessage != null
                ) {
                    showAnalysis = false

                    showBodyRecord = true
                }
            },
            onNext = {
                if (isWorkoutSaved && analysis != null) {
                    if (aiTrainerSettings.routineAdjustmentEnabled) {
                        showAnalysis = false
                        showAdjustment = true
                    } else {
                        onResultDone()
                    }
                }
            }
        )
        return
    }

    if (showDifficulty) {
        BackHandler(onBack = onBack)
        WorkoutDifficultyScreen(
            onBack = onBack,
            initiallySelected = selectedDifficulty,
            onAnalyze = { difficulty ->
                selectedDifficulty = difficulty
                showDifficulty = false
                showBodyRecord = true
            }
        )

        return
    }

    if (showBodyRecord) {

        val goBack = {
            if (aiTrainerSettings.difficultyQuestionEnabled) {
                showBodyRecord = false
                showDifficulty = true
            } else {
                onBack()
            }
        }
        BackHandler(onBack = goBack)
        WorkoutBodyRecordScreen(
            onBack = goBack,
            onNext = { _ ->
                proceedAfterBodyRecord()
            },
            onSkip = {
                proceedAfterBodyRecord()
            }
        )

        return
    }
}
