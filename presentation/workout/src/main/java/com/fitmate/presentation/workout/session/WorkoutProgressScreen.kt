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

private val ProgressBlue = Blue600
private val ProgressDark = Gray700
private val ProgressMuted = Gray300
private val ProgressBorder = Gray200
private val ProgressSurface = Gray50

/** 운동 진행 화면에서 사용하는 운동 기준 유형. */
enum class ExerciseBaselineType {
    WEIGHT_REPS_SETS,
    REPS_SETS,
    DURATION
}

data class WorkoutProgressExercise(
    val id: Int,
    val name: String,
    val weightKg: Int = 0,
    val reps: Int = 8,
    val sets: Int = 4,
    val restSeconds: Int = 30,
    val durationSeconds: Int? = null,
    val guide: String = "",
    val bodyParts: List<String> = emptyList(),
    val videoUrl: String = "",
    val baselineType: ExerciseBaselineType =
        ExerciseBaselineType.WEIGHT_REPS_SETS,
    val exerciseCode: String = "",
    val exerciseId: Long? = null
)


data class WorkoutSessionResult(
    val totalSeconds: Long,
    val exerciseSeconds: Long,
    val restSeconds: Long,
    val completedSets: Map<Int, Int>,
    val exerciseElapsed: Map<Int, Long>,
    val difficulty: WorkoutDifficulty
)


private enum class WorkoutPhase { ACTIVE, REST, FINISHED }
private enum class WorkoutDialog { NEXT, QUIT, FINISH }

private data class WorkoutPreviewTimes(
    val totalSeconds: Long,
    val exerciseSeconds: Long,
    val phase: WorkoutPhase = WorkoutPhase.ACTIVE,
    val dialog: WorkoutDialog? = null,
    val showAdjustment: Boolean = false
)

private val LocalWorkoutPreviewTimes = staticCompositionLocalOf<WorkoutPreviewTimes?> { null }

@Composable
fun WorkoutProgressScreen(
    exercises: List<WorkoutProgressExercise> = listOf(
        // 기존 운동 목록 그대로 유지
    ),
    onBack: () -> Unit = {},
    onFinish: (WorkoutSessionResult) -> Unit = {},
    isWorkoutSaved: Boolean = false,
    onApplyAdjustments: (List<NextWorkoutAdjustmentItem>) -> Unit = {},

    // 새로 추가
    recommendation: WorkoutAdjustmentRecommendation? = null,
    isRecommendationLoading: Boolean = false,
    recommendationErrorMessage: String? = null,
    onLoadRecommendation: () -> Unit = {},
    isFinishing: Boolean = false,
    finishErrorMessage: String? = null,

    modifier: Modifier = Modifier,
    analysis: WorkoutRecordDetail? = null,
    isAnalysisLoading: Boolean = false,
    analysisErrorMessage: String? = null,
    onLoadAnalysis: () -> Unit = {},
    onResultDone: () -> Unit = onBack,
    aiTrainerSettings: AiTrainerSettings = AiTrainerSettings(),

    // AI 추천 변경사항 적용 상태
    isApplyingAdjustments: Boolean = false,
    isAdjustmentsApplied: Boolean = false,
    applyErrorMessage: String? = null,

    // AI Trainer 설정 조회 상태
    isAiTrainerSettingsLoading: Boolean = false,
    aiTrainerSettingsErrorMessage: String? = null,
    onRetryAiTrainerSettings: () -> Unit = {}
) {

    if (exercises.isEmpty()) return

    var currentIndex by remember { mutableIntStateOf(0) }
    val completedSets = remember { mutableStateMapOf<Int, Int>() }
    val previewTimes = LocalWorkoutPreviewTimes.current
    var phase by remember { mutableStateOf(previewTimes?.phase ?: WorkoutPhase.ACTIVE) }
    var paused by remember { mutableStateOf(false) }
    var totalSeconds by remember { mutableLongStateOf(previewTimes?.totalSeconds ?: 0L) }
    var exerciseSeconds by remember { mutableLongStateOf(previewTimes?.exerciseSeconds ?: 0L) }
    var restRemaining by remember { mutableIntStateOf(if (previewTimes?.phase == WorkoutPhase.REST) 45 else 0) }
    var pendingIndex by remember { mutableIntStateOf(0) }
    var dialog by remember { mutableStateOf(previewTimes?.dialog) }
    var showBodyRecord by remember { mutableStateOf(false) }
    // AI Trainer 설정 조회 완료 대기
    var isWaitingForAiTrainerSettings by remember {
        mutableStateOf(false)
    }
    var showDifficulty by remember { mutableStateOf(false) }
    var showAnalysis by remember { mutableStateOf(false) }
    var showAdjustment by remember { mutableStateOf(previewTimes?.showAdjustment == true) }
    // AI 추천 자동 적용 중복 요청 방지
    var hasAutoApplyRequested by remember {
        mutableStateOf(false)
    }
    var pendingFinishResult by remember {
        mutableStateOf<WorkoutSessionResult?>(null)
    }
    var selectedDifficulty by remember { mutableStateOf<WorkoutDifficulty?>(null) }
    val exerciseElapsed = remember { mutableStateMapOf<Int, Long>() }
    var accumulatedRestSeconds by remember { mutableLongStateOf(0L) }
    var showGuide by remember { mutableStateOf(false) }

    val exercise = exercises[currentIndex]
    val completed = completedSets[exercise.id] ?: 0
    // 기존 durationSeconds 기반 유산소 데이터도 계속 지원.
    val isCardio = exercise.durationSeconds != null ||
            exercise.baselineType == ExerciseBaselineType.DURATION
    val isRepsSets = exercise.baselineType == ExerciseBaselineType.REPS_SETS
    val isLast = currentIndex == exercises.lastIndex
    val allSetsDone = !isCardio && completed >= exercise.sets

    fun switchExercise(index: Int) {
        currentIndex = index
        phase = WorkoutPhase.ACTIVE
        paused = false
        exerciseSeconds = 0L
        restRemaining = 0
    }

    // 운동 기록 저장 및 분석 화면 이동
    fun finishWithDifficulty(
        difficulty: WorkoutDifficulty
    ) {
        if (isFinishing || isWorkoutSaved) return

        val result = WorkoutSessionResult(
            totalSeconds = totalSeconds,
            exerciseSeconds =
                (totalSeconds - accumulatedRestSeconds)
                    .coerceAtLeast(0L),
            restSeconds = accumulatedRestSeconds,
            completedSets = completedSets.toMap(),
            exerciseElapsed = exerciseElapsed.toMap(),
            difficulty = difficulty
        )

        pendingFinishResult = result

        showBodyRecord = false
        showDifficulty = false
        showAnalysis = true

        onFinish(result)
    }

    fun startCompletion() {
        phase = WorkoutPhase.FINISHED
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

    // 운동 화면 진입 즉시 시작. 휴식 시간도 전체 운동 시간에 포함.
    LaunchedEffect(phase, paused, currentIndex, showGuide) {
        if (previewTimes != null) return@LaunchedEffect
        var last = SystemClock.elapsedRealtime()
        var carryMs = 0L
        while (phase != WorkoutPhase.FINISHED) {
            delay(100L)
            if (phase == WorkoutPhase.FINISHED) break
            val now = SystemClock.elapsedRealtime()
            val elapsed = now - last
            last = now
            if (!paused && !showGuide) {
                carryMs += elapsed
                val whole = carryMs / 1000L
                if (whole > 0) {
                    carryMs %= 1000L
                    totalSeconds += whole
                    if (phase == WorkoutPhase.ACTIVE) {
                        exerciseSeconds += whole
                        exerciseElapsed[exercise.id] = (exerciseElapsed[exercise.id] ?: 0L) + whole
                    } else {
                        accumulatedRestSeconds += whole
                        restRemaining = (restRemaining - whole.toInt()).coerceAtLeast(0)
                        // 휴식 타이머가 0이 되어도 다음 세트는 자동 시작하지 않음.
                        // 사용자가 '세트 시작'을 눌렀을 때만 ACTIVE로 전환.

                    }
                }
            }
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

    if (showGuide) {
        WorkoutProgressGuideScreen(exercise = exercise, onBack = { showGuide = false })
        return
    }

    Column(modifier = modifier.fillMaxSize().background(Color.White)) {
        WorkoutTopBar(
            title = "운동 진행",
            onBack = { dialog = WorkoutDialog.QUIT },
            showDivider = false
        )

        // 운동 종목 탭: 선택한 탭의 하단 파란색 선은 구분선과 밀착
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .height(56.dp)
                .padding(start = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            exercises.forEachIndexed { index, item ->
                val isSelected = index == currentIndex
                Box(
                    modifier = Modifier
                        .width(if (item.name.length >= 8) 150.dp else 110.dp)
                        .height(56.dp)
                        .drawBehind {
                            if (isSelected) {
                                val lineWidth = 3.dp.toPx()
                                val inset = 8.dp.toPx()
                                drawLine(
                                    color = ProgressBlue,
                                    start = Offset(inset, size.height - lineWidth / 2),
                                    end = Offset(size.width - inset, size.height - lineWidth / 2),
                                    strokeWidth = lineWidth
                                )
                            }
                        }
                        .clickable {
                            if (!isSelected) {
                                pendingIndex = index
                                dialog = WorkoutDialog.NEXT
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.name,
                        color = if (isSelected) ProgressBlue else ProgressDark,
                        fontFamily = FitMateFontFamily,
                        fontSize = 14.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (index < exercises.lastIndex) {
                    Box(
                        Modifier.width(1.dp).height(18.dp).background(ProgressBorder)
                    )
                }
            }
        }
        HorizontalDivider(color = ProgressBorder, thickness = 1.dp)

        FitHeightColumn(Modifier.weight(1f)) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 22.dp)
            ) {
                Text(exercise.name, fontFamily = FitMateNumberFontFamily, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = ProgressDark)
                Spacer(Modifier.height(WorkoutTitleDescriptionSpacing))
                Text(
                    when {
                        isCardio -> "유산소 운동 진행 중"
                        allSetsDone -> "${exercise.sets}세트 완료"
                        phase == WorkoutPhase.REST -> "${completed}세트 완료 · 휴식 중"
                        else -> "${(completed + 1).coerceAtMost(exercise.sets)}세트 진행 중"
                    },
                    fontFamily = FitMateFontFamily, color = ProgressMuted, fontSize = 14.sp
                )
                Spacer(Modifier.height(24.dp))

                if (isCardio) {
                    Column(
                        modifier = Modifier.fillMaxWidth()
                            .border(1.dp, ProgressBorder, RoundedCornerShape(14.dp))
                            .padding(vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("유산소 운동 시간", fontFamily = FitMateFontFamily, color = ProgressMuted, fontSize = 14.sp)
                        Spacer(Modifier.height(20.dp))
                        val timerDiameter = 230.dp
                        val buttonGap = 10.dp
                        var timeHeight by remember { mutableIntStateOf(0) }
                        // 원형 타이머
                        Box(
                            modifier = Modifier
                                .size(220.dp)
                                .border(
                                    width = 4.dp,
                                    color = ProgressBlue,
                                    shape = CircleShape
                                )
                        ) {
                            Column(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 74.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // 운동 시간
                                Box(
                                    modifier = Modifier.height(50.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = formatTime(exerciseSeconds),
                                        fontFamily = FitMateNumberFontFamily,
                                        fontSize = 44.sp,
                                        lineHeight = 48.sp,
                                        color = ProgressBlue,
                                        maxLines = 1,
                                        style = LocalTextStyle.current.copy(
                                            platformStyle = PlatformTextStyle(
                                                includeFontPadding = false
                                            )
                                        )
                                    )
                                }

                                Spacer(Modifier.height(8.dp))

                                // 일시정지 및 재생 버튼
                                ProgressPauseButton(
                                    paused = paused,
                                    onClick = { paused = !paused }
                                )
                            }
                        }
                        Spacer(Modifier.height(20.dp))
                        Text("전체 운동 시간  |  ${formatTime(totalSeconds)}", fontFamily = FitMateFontFamily, color = ProgressMuted, fontSize = 14.sp)
                    }
                } else {
                    BoxWithConstraints(Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.fillMaxWidth()
                                .border(1.dp, ProgressBorder, RoundedCornerShape(14.dp))
                                .padding(
                                horizontal = if (maxWidth < 340.dp) 24.dp else 49.dp,
                                vertical = 42.dp
                            ),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // REPS_SETS 유형은 횟수만, 기존 중량 운동은 중량 × 횟수를 표시.
                            if (isRepsSets) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = "${exercise.reps}",
                                        color = ProgressBlue,
                                        fontFamily = FitMateNumberFontFamily,
                                        fontSize = 66.sp,
                                        lineHeight = 72.sp
                                    )
                                    Text(
                                        text = "회",
                                        color = ProgressDark,
                                        fontFamily = FitMateFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp,
                                        modifier = Modifier.padding(start = 4.dp, bottom = 10.dp)
                                    )
                                }
                            } else {
                                // 운동 중량 × 반복 횟수
                                BoxWithConstraints(Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth()
                                            .horizontalScroll(rememberScrollState())
                                            .widthIn(min = maxWidth),
                                        verticalAlignment = Alignment.Bottom,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        // 40kg
                                        Row(
                                            verticalAlignment = Alignment.Bottom
                                        ) {
                                            Text(
                                                text = "${exercise.weightKg}",
                                                color = ProgressBlue,
                                                fontFamily = FitMateNumberFontFamily,
                                                fontWeight = FontWeight.Normal,
                                                fontSize = 66.sp,
                                                lineHeight = 72.sp
                                            )

                                            Text(
                                                text = "kg",
                                                color = ProgressDark,
                                                fontFamily = FitMateFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 20.sp,
                                                modifier = Modifier.padding(
                                                    start = 2.dp,
                                                    bottom = 10.dp
                                                )
                                            )
                                        }

                                        // ×
                                        Text(
                                            text = "×",
                                            color = ProgressMuted,
                                            fontFamily = FitMateFontFamily,
                                            fontWeight = FontWeight.Normal,
                                            fontSize = 51.sp,
                                            lineHeight = 58.sp,
                                            modifier = Modifier.padding(bottom = 3.dp)
                                        )

                                        // 8회
                                        Row(
                                            verticalAlignment = Alignment.Bottom
                                        ) {
                                            Text(
                                                text = "${exercise.reps}",
                                                color = ProgressBlue,
                                                fontFamily = FitMateNumberFontFamily,
                                                fontWeight = FontWeight.Normal,
                                                fontSize = 66.sp,
                                                lineHeight = 72.sp
                                            )

                                            Text(
                                                text = "회",
                                                color = ProgressDark,
                                                fontFamily = FitMateFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 20.sp,
                                                modifier = Modifier.padding(
                                                    start = 2.dp,
                                                    bottom = 10.dp
                                                )
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(49.dp))

                            // 세트 진행도: 첫 원은 왼쪽 끝, 마지막 원은 오른쪽 끝
                            BoxWithConstraints(Modifier.fillMaxWidth()) {
                                val setStripWidth = 28.dp * exercise.sets.coerceAtLeast(1)
                                Box(
                                    modifier = Modifier.fillMaxWidth().then(
                                        if (setStripWidth > maxWidth) {
                                            Modifier.horizontalScroll(rememberScrollState()).width(setStripWidth)
                                        } else Modifier
                                    )
                                ) {
                                    if (exercise.sets > 1) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = 14.dp, end = 14.dp)
                                                .offset(y = 13.5.dp)
                                                .height(1.dp)
                                                .background(ProgressMuted)
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        repeat(exercise.sets.coerceAtLeast(1)) { index ->
                                            val done = index < completed
                                            val current = index == completed &&
                                                    !allSetsDone && phase == WorkoutPhase.ACTIVE

                                            Column(
                                                modifier = Modifier.width(28.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(28.dp)
                                                        .background(
                                                            when {
                                                                current -> ProgressBlue
                                                                done -> ProgressMuted
                                                                else -> Color.White
                                                            },
                                                            CircleShape
                                                        )
                                                        .border(
                                                            1.5.dp,
                                                            if (current) ProgressBlue else ProgressMuted,
                                                            CircleShape
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    if (done) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Check,
                                                            contentDescription = "완료된 세트",
                                                            tint = Color.White,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    } else if (current) {
                                                        Text(
                                                            text = "${index + 1}",
                                                            color = Color.White,
                                                            fontFamily = FitMateNumberFontFamily,
                                                            fontSize = 14.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }

                                                Spacer(Modifier.height(7.dp))

                                                Text(
                                                    text = when {
                                                        current -> "진행"
                                                        else -> "${index + 1}"
                                                    },
                                                    modifier = Modifier.requiredWidth(48.dp),
                                                    fontFamily = FitMateFontFamily,
                                                    fontSize = 12.sp,
                                                    color = if (current) ProgressBlue else ProgressMuted,
                                                    textAlign = TextAlign.Center,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .border(1.dp, Color(0xFFD7E9FF), RoundedCornerShape(12.dp))
                            .padding(horizontal = 18.dp, vertical = 17.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(if (phase == WorkoutPhase.REST) "휴게 시간" else "운동 시간", fontFamily = FitMateFontFamily,
                                color = ProgressMuted, fontSize = 14.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                if (phase == WorkoutPhase.REST) formatTime(restRemaining.toLong()) else formatTime(totalSeconds),
                                fontFamily = FitMateNumberFontFamily, color = ProgressBlue, fontSize = 32.sp, lineHeight = 38.sp
                            )
                        }
                        ProgressPauseButton(paused = paused, onClick = { paused = !paused })
                    }
                }

                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .border(1.dp, ProgressBorder, RoundedCornerShape(12.dp))
                        .clickable { showGuide = true }
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 기존 drawable 재사용: ic_workout_guide 신규 리소스 불필요
                    Icon(painterResource(R.drawable.ic_workout_preview), contentDescription = null,
                        tint = Color.Unspecified, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("가이드 영상 확인하기", fontFamily = FitMateFontFamily, fontSize = 14.sp,
                        fontWeight = FontWeight.Bold, color = ProgressDark)
                    Spacer(Modifier.width(10.dp))
                    Icon(painterResource(R.drawable.ic_workout_chevron_right), contentDescription = null,
                        tint = Color.Unspecified, modifier = Modifier.size(16.dp))
                }
            }

            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)) {
                Button(
                    onClick = {
                        when {
                            isCardio || allSetsDone -> {
                                if (isLast) dialog = WorkoutDialog.FINISH else switchExercise(currentIndex + 1)
                            }
                            phase == WorkoutPhase.REST -> {
                                phase = WorkoutPhase.ACTIVE
                                exerciseSeconds = 0L
                                paused = false
                            }
                            else -> {
                                completedSets[exercise.id] = (completed + 1).coerceAtMost(exercise.sets)
                                if (completed + 1 < exercise.sets) {
                                    phase = WorkoutPhase.REST
                                    restRemaining = exercise.restSeconds
                                    paused = false
                                } else {
                                    phase = WorkoutPhase.ACTIVE
                                    exerciseSeconds = 0L
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ProgressBlue)
                ) {
                    Text(
                        when {
                            isCardio || allSetsDone -> if (isLast) "운동 완료" else "다음 운동"
                            phase == WorkoutPhase.REST -> "세트 시작"
                            else -> "세트 완료"
                        },
                        fontFamily = FitMateNumberFontFamily, fontWeight = FontWeight.Normal, fontSize = 16.sp
                    )
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { dialog = WorkoutDialog.QUIT },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ProgressBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ProgressMuted)
                ) {
                    Text("운동 그만하기", fontFamily = FitMateNumberFontFamily, fontSize = 15.sp, fontWeight = FontWeight.Normal)
                }
            }
        }
    }

    dialog?.let { kind ->
        val title = when (kind) {
            WorkoutDialog.NEXT -> "다음 운동으로 넘어갈까요?"
            WorkoutDialog.QUIT -> "운동을 종료할까요?"
            WorkoutDialog.FINISH -> "운동을 완료할까요?"
        }
        val message = when (kind) {
            WorkoutDialog.NEXT -> "아직 완료하지 않은 세트가 남아있어요.\n지금 넘어가면 남은 세트는 미완료로 기록돼요."
            WorkoutDialog.QUIT -> "아직 완료하지 않은 운동이 남아있어요.\n지금 종료하면 남은 운동은 미완료로 기록돼요."
            WorkoutDialog.FINISH -> "운동 기록을 저장하고 종료할까요?"
        }
        Dialog(onDismissRequest = { dialog = null }) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                shadowElevation = 8.dp
            ) {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(20.dp)) {
                    Text(
                        text = title,
                        fontFamily = FitMateFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = ProgressDark
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = message,
                        fontFamily = FitMateFontFamily,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = ProgressMuted
                    )
                    Spacer(Modifier.height(22.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { dialog = null },
                            modifier = Modifier.weight(1f).height(40.dp),
                            shape = RoundedCornerShape(9.dp),
                            border = BorderStroke(1.dp, ProgressBlue),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ProgressBlue)
                        ) {
                            Text("취소", fontFamily = FitMateFontFamily, fontSize = 13.sp,
                                fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                dialog = null
                                when (kind) {
                                    WorkoutDialog.NEXT -> switchExercise(pendingIndex)
                                    WorkoutDialog.QUIT, WorkoutDialog.FINISH -> {
                                        startCompletion()
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f).height(40.dp),
                            shape = RoundedCornerShape(9.dp),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ProgressBlue)
                        ) {
                            Text("확인", fontFamily = FitMateFontFamily, fontSize = 13.sp,
                                fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressPauseButton(paused: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier.size(46.dp)
            .border(1.5.dp, ProgressBlue, CircleShape)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (paused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
            contentDescription = if (paused) "타이머 재생" else "타이머 일시정지",
            tint = ProgressBlue,
            modifier = Modifier.size(23.dp)
        )
    }
}

/** 중량 설정 화면과 동일한 가이드 콘텐츠를 재사용. */
@Composable
private fun WorkoutProgressGuideScreen(
    exercise: WorkoutProgressExercise,
    onBack: () -> Unit
) {
    Column(Modifier.fillMaxSize().background(Color.White)) {
        WorkoutTopBar(title = "운동 가이드", onBack = onBack)

        FitHeightColumn(Modifier.weight(1f)) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 24.dp, vertical = 24.dp)
            ) {
                Text(exercise.name, fontFamily = FitMateNumberFontFamily, fontSize = 24.sp,
                    fontWeight = FontWeight.Bold, color = ProgressDark)
                Spacer(Modifier.height(WorkoutTitleDescriptionSpacing))
                Text("올바른 자세를 확인하고 운동을 진행해주세요.",
                    fontFamily = FitMateFontFamily, fontSize = 14.sp, color = ProgressMuted)
                Spacer(Modifier.height(36.dp))
                WorkoutGuideContent(
                    guide = exercise.guide,
                    bodyParts = exercise.bodyParts,
                    videoUrl = exercise.videoUrl
                )
            }
            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp).height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ProgressBlue),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("다시 운동하기", fontFamily = FitMateFontFamily, fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun formatTime(seconds: Long): String {
    val safe = seconds.coerceAtLeast(0L)
    return "%02d:%02d:%02d".format(safe / 3600, (safe / 60) % 60, safe % 60)
}

@Preview(name = "유산소 운동 진행", showBackground = true, showSystemUi = false, widthDp = 360, heightDp = 640)
@Composable
private fun CardioWorkoutProgressPreview() {
    FitMateTheme {
        CompositionLocalProvider(
            LocalWorkoutPreviewTimes provides WorkoutPreviewTimes(
                totalSeconds = 51 * 60L,
                exerciseSeconds = 19 * 60L + 42
            )
        ) {
            WorkoutProgressScreen(
                exercises = listOf(
                    WorkoutProgressExercise(
                        id = 1,
                        name = "러닝머신",
                        sets = 1,
                        durationSeconds = 20 * 60,
                        baselineType = ExerciseBaselineType.DURATION
                    )
                )
            )
        }
    }
}

private fun previewWeightExercise() =
    WorkoutProgressExercise(1, "인클라인 덤벨프레스", weightKg = 120, reps = 12, sets = 4, guide = "등받이에 몸을 기대고 천천히 반복해요.", bodyParts = listOf("가슴", "어깨"))

@Composable
private fun ProgressStatePreview(phase: WorkoutPhase = WorkoutPhase.ACTIVE, dialog: WorkoutDialog? = null) {
    FitMateTheme {
        CompositionLocalProvider(LocalWorkoutPreviewTimes provides WorkoutPreviewTimes(1560, 77, phase, dialog)) {
            WorkoutProgressScreen(exercises = listOf(previewWeightExercise()))
        }
    }
}

@Preview(name = "운동 진행 — 중량 운동", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun StrengthWorkoutProgressPreview() = ProgressStatePreview()

@Preview(name = "운동 진행 — 휴식", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun RestWorkoutProgressPreview() = ProgressStatePreview(phase = WorkoutPhase.REST)

@Preview(name = "운동 가이드", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun WorkoutGuidePreview() {
    FitMateTheme { WorkoutProgressGuideScreen(previewWeightExercise(), onBack = {}) }
}

@Preview(name = "다음 운동 확인", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun NextExerciseDialogPreview() = ProgressStatePreview(dialog = WorkoutDialog.NEXT)

@Preview(name = "운동 종료 확인", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun QuitWorkoutDialogPreview() = ProgressStatePreview(dialog = WorkoutDialog.QUIT)

@Preview(name = "운동 완료 확인", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun FinishWorkoutDialogPreview() = ProgressStatePreview(dialog = WorkoutDialog.FINISH)

@Preview(name = "AI 추천 자동 적용 완료", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun AutoAdjustmentCompletePreview() {
    FitMateTheme {
        val values = com.fitmate.domain.model.WorkoutAdjustmentValues(15, 10, 3, null)
        val item = com.fitmate.domain.model.WorkoutAdjustmentExercise(
            1L, "덤벨프레스", "WEIGHT_REPS_SETS", values, values.copy(weightKg = 17), emptyList(), ""
        )
        CompositionLocalProvider(LocalWorkoutPreviewTimes provides WorkoutPreviewTimes(1560, 77, showAdjustment = true)) {
            WorkoutProgressScreen(
                exercises = listOf(previewWeightExercise()),
                isWorkoutSaved = true,
                recommendation = WorkoutAdjustmentRecommendation(1L, listOf(item)),
                aiTrainerSettings = AiTrainerSettings(autoApplyEnabled = true),
                isAdjustmentsApplied = true
            )
        }
    }
}
