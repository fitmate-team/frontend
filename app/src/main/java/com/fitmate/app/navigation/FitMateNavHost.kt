package com.fitmate.app.navigation

import android.util.Log
import java.util.Locale
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.DisposableEffect

import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import com.fitmate.presentation.workout.session.WorkoutCompletionFlow
import com.fitmate.presentation.workout.result.NextWorkoutAdjustmentItem
import com.fitmate.domain.model.WorkoutAdjustmentRecommendation
import kotlinx.coroutines.flow.first
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.fitmate.domain.model.ExerciseLocation
import com.fitmate.presentation.designsystem.theme.White
import com.fitmate.presentation.designsystem.component.FitMateBottomBar
import com.fitmate.presentation.auth.AITrainerIntroScreen
import com.fitmate.presentation.auth.BasicBodyInfoScreen
import com.fitmate.presentation.auth.ENV_GYM
import com.fitmate.presentation.auth.ENV_HOME
import com.fitmate.presentation.auth.ENV_OUTDOOR
import com.fitmate.presentation.auth.ExerciseAbilityScreen
import com.fitmate.presentation.auth.ExerciseExperienceScreen
import com.fitmate.presentation.auth.ExerciseRestrictionsScreen
import com.fitmate.presentation.auth.ExerciseSearchScreen
import com.fitmate.presentation.auth.GymEquipmentScreen
import com.fitmate.presentation.auth.HomeEquipmentScreen
import com.fitmate.presentation.auth.LoginEventEffect
import com.fitmate.presentation.auth.LoginScreen
import com.fitmate.presentation.auth.LoginViewModel
import com.fitmate.presentation.auth.OptionalBodyInfoScreen
import com.fitmate.presentation.auth.OutdoorEquipmentScreen
import com.fitmate.presentation.auth.SignupEventEffect
import com.fitmate.presentation.auth.SignupIntroScreen
import com.fitmate.presentation.auth.SignupStep
import com.fitmate.presentation.auth.SignupUiState
import com.fitmate.presentation.auth.SignupViewModel
import com.fitmate.presentation.auth.WorkoutEnvironmentScreen
import com.fitmate.presentation.auth.WorkoutGoalScreen
import com.fitmate.presentation.auth.WorkoutMethodScreen
import com.fitmate.presentation.auth.WorkoutScheduleScreen
import com.fitmate.presentation.home.HomeMessageEffect
import com.fitmate.presentation.home.HomeScreen
import com.fitmate.presentation.home.HomeViewModel
import com.fitmate.presentation.home.WatchSyncResultScreen
import com.fitmate.presentation.home.WatchSyncViewModel
import com.fitmate.presentation.home.completedSetCount
import com.fitmate.presentation.mypage.AiTrainerSettingsScreen
import com.fitmate.presentation.mypage.AppSettingsScreen
import com.fitmate.presentation.mypage.BodyProfileScreen
import com.fitmate.presentation.mypage.HomeEquipmentEditScreen
import com.fitmate.presentation.mypage.MyPageScreen
import com.fitmate.presentation.record.RecordScreen

import com.fitmate.presentation.routine.AiHandsOffSetupScreen
import com.fitmate.presentation.routine.ExerciseConfigurationScreen
import com.fitmate.presentation.routine.ManualDaySelectionScreen
import com.fitmate.presentation.routine.ManualExerciseSelectionScreen
import com.fitmate.presentation.routine.RoutineAiLoadingScreen
import com.fitmate.presentation.routine.RoutineAiReasonScreen
import com.fitmate.presentation.routine.RoutineAiResultScreen
import com.fitmate.presentation.routine.RoutineCreationMethodScreen
import com.fitmate.presentation.routine.RoutineDayPreviewScreen
import com.fitmate.presentation.routine.ManualDayDetailScreen
import com.fitmate.presentation.routine.RoutinePlaceChangeScreen
import com.fitmate.presentation.routine.RoutineScheduleChangeScreen
import com.fitmate.presentation.routine.uncreatableDayLabels
import com.fitmate.presentation.routine.RoutineCreateEventEffect
import com.fitmate.presentation.routine.RoutineCreateUiState
import com.fitmate.presentation.routine.RoutineCreateViewModel
import com.fitmate.presentation.routine.RoutineEventEffect
import com.fitmate.presentation.routine.RoutineScreen
import com.fitmate.presentation.routine.RoutineViewModel
import com.fitmate.presentation.routine.WorkoutDetailScreen
import com.fitmate.presentation.workout.setup.SelectableExercise
import com.fitmate.presentation.workout.setup.WorkoutLocationScreen
import com.fitmate.presentation.workout.setup.WorkoutPlace
import com.fitmate.presentation.workout.recommendatio.WorkoutRecommendationLoadingScreen
import com.fitmate.presentation.workout.recommendatio.WorkoutRecommendationScreen
import com.fitmate.presentation.workout.today.TodayWorkoutScreen
import com.fitmate.presentation.workout.setup.WorkoutWeightExercise
import com.fitmate.presentation.workout.setup.WorkoutExerciseSelectScreen
import com.fitmate.presentation.workout.setup.WorkoutExerciseSettingScreen
import com.fitmate.presentation.workout.session.WorkoutProgressScreen
import com.fitmate.presentation.workout.setup.WorkoutWeightSettingScreen
import com.fitmate.presentation.workout.result.WorkoutAnalysisScreen
import com.fitmate.presentation.workout.setup.WorkoutTimeChangeScreen
import com.fitmate.presentation.workout.session.ExerciseBaselineType

import com.fitmate.presentation.mypage.BodyProfileEditScreen
import com.fitmate.presentation.mypage.WorkoutEnvironmentSelectionScreen
import com.fitmate.presentation.mypage.GymListScreen
import com.fitmate.presentation.mypage.GymEditScreen
import com.fitmate.presentation.mypage.GymInfo
import com.fitmate.presentation.mypage.OutdoorEquipmentEditScreen
import com.fitmate.presentation.mypage.MyPageViewModel
import com.fitmate.presentation.mypage.MyPageUiState
import com.fitmate.presentation.mypage.toEquipmentGroupsUi


//workout
import com.fitmate.presentation.workout.today.WorkoutViewModel
import com.fitmate.presentation.workout.today.toKoreanMuscleName
import com.fitmate.presentation.workout.today.toUiState
import com.fitmate.presentation.workout.session.WorkoutSessionViewModel
import com.fitmate.presentation.workout.result.WorkoutAnalysisViewModel
import com.fitmate.presentation.workout.session.WorkoutDifficulty
import com.fitmate.presentation.workout.session.WorkoutSessionResult
import com.fitmate.domain.model.FinishWorkout
import com.fitmate.domain.model.FinishWorkoutExercise
import com.fitmate.presentation.workout.session.WorkoutProgressExercise
import com.fitmate.presentation.workout.setup.ExerciseSetting
import com.fitmate.domain.model.WorkoutExercise
import com.fitmate.domain.model.ApplyWorkoutAdjustments
import com.fitmate.domain.model.ApplyWorkoutAdjustmentExercise
import com.fitmate.presentation.workout.today.WorkoutTodayUiState
import com.fitmate.presentation.workout.today.TodayExercise
import com.fitmate.presentation.designsystem.component.FitMateDialog
import com.fitmate.presentation.designsystem.component.FitMateToastHost
import com.fitmate.presentation.designsystem.component.FitMateToastState
import com.fitmate.presentation.designsystem.component.LocalFitMateToast
import com.fitmate.presentation.designsystem.component.rememberFitMateToastState
import androidx.compose.ui.unit.dp
import com.fitmate.presentation.workout.recommendatio.WorkoutChange
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

//recod
import com.fitmate.presentation.record.RecordViewModel
import com.fitmate.presentation.workout.result.toAnalysisItems

import java.time.Instant


private const val NEXT_ROUTINE_APPLIED = "next_routine_applied"

private const val WORKOUT_PROGRESS_WITH_ID =
    "workout_progress/{workoutRecordId}/{dailyRoutineId}"

// 앱 전체에서 같은 FitMate 토스트를 쓰도록 토스트 상태를 내려준다
@Composable
fun FitMateNavHost() {
    val toastState = rememberFitMateToastState()
    CompositionLocalProvider(LocalFitMateToast provides toastState) {
        FitMateNavHostContent(toastState)
    }
}

@Composable
private fun FitMateNavHostContent(toastState: FitMateToastState) {

    // 자동 로그인: 저장된 로그인 정보를 확인한 뒤 시작 화면을 정한다 (확인하는 동안은 흰 화면)
    val sessionViewModel: SessionViewModel = hiltViewModel()
    val isLoggedIn by sessionViewModel.isLoggedIn.collectAsStateWithLifecycle()
    val loggedInAtStart = isLoggedIn ?: run {
        Box(modifier = Modifier.fillMaxSize().background(White))
        return
    }
    val startDestination = remember { if (loggedInAtStart) Route.HOME else Route.LOGIN }

    val navController = rememberNavController()

    // 쓰는 도중 로그인이 풀리면(로그아웃 / 토큰 재발급 실패) 로그인 화면으로 보낸다
    LaunchedEffect(isLoggedIn) {
        val route = navController.currentDestination?.route ?: return@LaunchedEffect
        val onAuthScreen = route == Route.LOGIN || route.startsWith(Route.SIGNUP_GRAPH)
        if (isLoggedIn == false && !onAuthScreen) {
            navController.navigate(Route.LOGIN) {
                popUpTo(navController.graph.id) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    // 현재 선택된 화면 확인
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // 탭 화면과 탭 안의 일부 상세 화면에서 하단 탭바를 보여준다. 루틴 탭의 오늘의 운동(요일 상세)에서는 숨긴다
    val bottomBarTabKey = when {
        bottomNavItems.any { it.key == currentRoute } -> currentRoute
        currentRoute == Route.ROUTINE_MANUAL_DAY_DETAIL -> Route.ROUTINE
        else -> null
    }
    val showBottomBar = bottomBarTabKey != null

    // 루틴 탭에서 연 요일 상세 (요일 문구)
    var routineDetailDayLabel by remember { mutableStateOf("월") }

    // 워치에서 운동이 끝나면(앱이 꺼져 있었으면 앱을 열 때) 워치 기록 동기화 결과를 연다
    val watchSyncViewModel: WatchSyncViewModel = hiltViewModel()
    val latestWatchSession by watchSyncViewModel.latestSession.collectAsStateWithLifecycle()
    val watchDifficultyState by watchSyncViewModel.difficultyState.collectAsStateWithLifecycle()
    LaunchedEffect(watchSyncViewModel) {
        watchSyncViewModel.finishedEvents.collect {
            // 로그인 전이거나 결과 / 마무리 화면에 이미 있으면 열지 않는다
            snapshotFlow { isLoggedIn }.first { it == true }
            val route = navController.currentDestination?.route
            if (route != Route.WATCH_SYNC_RESULT && route != Route.WATCH_COMPLETION) {
                navController.navigate(Route.WATCH_SYNC_RESULT) { launchSingleTop = true }
            }
        }
    }


    var selectedWorkoutMinutes by remember {
        mutableIntStateOf(20)
    }

    var configuredWorkoutExercises by remember {
        mutableStateOf<List<ExerciseSetting>>(emptyList())
    }




    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                FitMateBottomBar(
                    items = bottomNavItems,
                    selectedKey = bottomBarTabKey,
                    onSelect = { item -> navController.navigateToTab(item.key) }
                )
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding),

            // 화면 전환 애니메이션 제거
            enterTransition = {
                EnterTransition.None
            },
            exitTransition = {
                ExitTransition.None
            },
            popEnterTransition = {
                EnterTransition.None
            },
            popExitTransition = {
                ExitTransition.None
            }
        ) {

            // 홈 / 루틴 탭은 들어올 때마다 서버에서 다시 불러온다
            composable(Route.HOME) { homeEntry ->
                val routineApplied by homeEntry.savedStateHandle
                    .getStateFlow(NEXT_ROUTINE_APPLIED, false).collectAsStateWithLifecycle()
                LaunchedEffect(homeEntry, routineApplied) {
                    if (routineApplied) {
                        homeEntry.savedStateHandle[NEXT_ROUTINE_APPLIED] = false
                        toastState.show("다음 루틴에 반영되었습니다.")
                    }
                }
                val viewModel: HomeViewModel = hiltViewModel()
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                // 들어올 때마다, 그리고 날짜가 바뀌면 다시 불러온다 (오늘의 운동이 다음날로 넘어간다)
                val today = rememberToday()
                LaunchedEffect(viewModel, today) { viewModel.refresh() }
                HomeMessageEffect(viewModel)
                HomeScreen(
                    state = state,
                    onStartWorkout = { navController.navigate(Route.WORKOUT) },
                    onAddWorkout = { navController.navigateToTab(Route.ROUTINE) },
                    onStartOnWatch = viewModel::startWorkoutOnWatch
                )
            }

            composable(Route.WATCH_SYNC_RESULT) {
                WatchSyncResultScreen(
                    syncedSetCount = latestWatchSession?.completedSetCount ?: 0,
                    onBack = { navController.popBackStack() },
                    onViewResult = {
                        watchSyncViewModel.startCompletion()
                        navController.navigate(Route.WATCH_COMPLETION) { launchSingleTop = true }
                    }
                )
            }

            // 워치 운동 마무리. 휴대폰 운동이 끝났을 때와 같은 흐름(WorkoutCompletionFlow)을 쓰고,
            // 저장만 워치 기록(시간 / 세트 / 심박)에 고른 난이도를 담아 보낸다
            composable(Route.WATCH_COMPLETION) { entry ->
                val settingsViewModel: WorkoutSessionViewModel = hiltViewModel(entry)
                val settingsState by settingsViewModel.uiState.collectAsStateWithLifecycle()
                LaunchedEffect(settingsViewModel) { settingsViewModel.loadAiTrainerSettings() }

                val analysisViewModel: WorkoutAnalysisViewModel = hiltViewModel(entry)
                val analysisState by analysisViewModel.uiState.collectAsStateWithLifecycle()
                val workoutRecordId = watchDifficultyState.savedRecordId
                val settings = settingsState.aiTrainerSettings

                val goHome = {
                    navController.navigate(Route.HOME) {
                        popUpTo(Route.HOME) { inclusive = false }
                        launchSingleTop = true
                    }
                }

                // 휴대폰 운동과 같이, 직접 선택 모드에서 적용에 성공하면 바로 홈으로 간다
                LaunchedEffect(analysisState.isAdjustmentsApplied) {
                    val isAutoApplyMode = settings.routineAdjustmentEnabled && settings.autoApplyEnabled
                    if (analysisState.isAdjustmentsApplied && !isAutoApplyMode) {
                        navController.getBackStackEntry(Route.HOME)
                            .savedStateHandle[NEXT_ROUTINE_APPLIED] = true
                        goHome()
                    }
                }

                WorkoutCompletionFlow(
                    onBack = { navController.popBackStack() },
                    onFinish = { difficulty -> watchSyncViewModel.submitDifficulty(difficulty.apiValue) },
                    isWorkoutSaved = workoutRecordId != null,
                    onApplyAdjustments = { selectedItems ->
                        val recommendation = analysisState.recommendation
                        if (recommendation != null && workoutRecordId != null) {
                            val request = adjustmentRequest(
                                recommendation = recommendation,
                                selectedItems = selectedItems,
                                isAutoApply = settings.autoApplyEnabled
                            )
                            if (request == null) {
                                goHome()
                            } else {
                                analysisViewModel.applyWorkoutRecommendations(
                                    workoutRecordId = workoutRecordId,
                                    request = request
                                )
                            }
                        }
                    },
                    recommendation = analysisState.recommendation,
                    isRecommendationLoading = analysisState.isRecommendationLoading,
                    recommendationErrorMessage = analysisState.recommendationErrorMessage,
                    onLoadRecommendation = {
                        workoutRecordId?.let(analysisViewModel::loadWorkoutRecommendations)
                    },
                    isFinishing = watchDifficultyState.isSubmitting,
                    finishErrorMessage = watchDifficultyState.errorMessage,
                    analysis = analysisState.analysis,
                    isAnalysisLoading = analysisState.isAnalysisLoading,
                    analysisErrorMessage = analysisState.analysisErrorMessage,
                    onLoadAnalysis = {
                        workoutRecordId?.let(analysisViewModel::loadWorkoutAnalysis)
                    },
                    onResultDone = goHome,
                    aiTrainerSettings = settings,
                    isApplyingAdjustments = analysisState.isApplyingAdjustments,
                    isAdjustmentsApplied = analysisState.isAdjustmentsApplied,
                    applyErrorMessage = analysisState.applyErrorMessage,
                    isAiTrainerSettingsLoading = settingsState.isAiTrainerSettingsLoading,
                    aiTrainerSettingsErrorMessage = settingsState.aiTrainerSettingsErrorMessage,
                    onRetryAiTrainerSettings = settingsViewModel::loadAiTrainerSettings
                )

                // 수동 적용 모드에서만 저장 실패 다이얼로그 표시 (휴대폰 운동과 같다)
                if (!settings.autoApplyEnabled) {
                    analysisState.applyErrorMessage?.let { message ->
                        FitMateDialog(
                            title = "운동 강도 저장 실패",
                            message = message,
                            showDismissButton = false,
                            onConfirm = analysisViewModel::clearApplyError,
                            onDismiss = analysisViewModel::clearApplyError
                        )
                    }
                }
            }

            composable(Route.ROUTINE) {
                val viewModel: RoutineViewModel = hiltViewModel()
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                // 들어올 때마다, 그리고 날짜가 바뀌면 다시 불러온다 (새 주가 되면 이번 주 루틴도 바뀐다)
                val today = rememberToday()
                LaunchedEffect(viewModel, today) { viewModel.refresh() }
                RoutineEventEffect(viewModel)
                RoutineScreen(
                    routine = state.routine,
                    isLoading = state.isLoading,
                    onCreateRoutine = { navController.navigate(Route.ROUTINE_CREATE_GRAPH) },
                    onOpenDay = { day ->
                        // 쉬는 날은 상세가 없다
                        if (day in state.dayDetails) {
                            routineDetailDayLabel = day
                            navController.navigate(Route.ROUTINE_WORKOUT_DETAIL)
                        }
                    }
                )
            }

            routineCreateGraph(navController)

            // 루틴 탭 위에 열리는 요일 상세. 루틴 탭의 RoutineViewModel을 같이 쓴다
            composable(Route.ROUTINE_WORKOUT_DETAIL) { entry ->
                val routineEntry =
                    remember(entry) { navController.getBackStackEntry(Route.ROUTINE) }
                val viewModel: RoutineViewModel = hiltViewModel(routineEntry)
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                state.dayDetails[routineDetailDayLabel]?.let { detail ->
                    WorkoutDetailScreen(
                        detail = detail,
                        isToday = routineDetailDayLabel == state.todayLabel,
                        placeLabel = state.placeLabel,
                        onBack = { navController.popBackStack() },
                        onStartWorkout = { navController.navigate(Route.WORKOUT) }
                    )
                }
            }

            composable("workout_time_change") {
                WorkoutTimeChangeScreen(
                    initialMinutes = selectedWorkoutMinutes,
                    onBack = {
                        navController.popBackStack()
                    },
                    onNext = { minutes ->
                        selectedWorkoutMinutes = minutes
                        navController.navigate(Route.WORKOUT_LOCATION)
                    }
                )
            }

            // 중량 설정 화면
            composable(Route.WORKOUT_WEIGHT_SETTING) { backStackEntry ->

                // 오늘의 운동 ViewModel 공유
                val workoutEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(Route.WORKOUT)
                }

                val workoutViewModel: WorkoutViewModel = hiltViewModel(workoutEntry)
                val workoutState by workoutViewModel.uiState.collectAsStateWithLifecycle()

                // 운동 가이드 ViewModel
                val guideViewModel: WorkoutSessionViewModel = hiltViewModel()
                val guideState by guideViewModel.uiState.collectAsStateWithLifecycle()

                val workout = workoutState.workout

                // 중량 설정이 필요한 운동만 추출
                val requiredExercises = remember(backStackEntry) {
                    workout?.exercises
                        ?.withIndex()
                        ?.filter { (_, exercise) ->
                            exercise.weightRequired && exercise.weightKg == null
                        }
                        .orEmpty()
                }

                // exerciseCode가 아닌 exerciseId로 조회
                val exerciseIds = requiredExercises
                    .mapNotNull { (_, exercise) -> exercise.exerciseId }
                    .distinct()

                // 운동 가이드 API 조회
                LaunchedEffect(exerciseIds) {
                    if (exerciseIds.isNotEmpty()) {
                        guideViewModel.loadExerciseGuidesByIds(exerciseIds)
                    }
                }

                // 운동 가이드 API가 아직 완료되지 않은 상태도 로딩으로 처리
                val isGuideLoading = exerciseIds.isNotEmpty() &&
                        (
                                guideState.isGuideLoading ||
                                        exerciseIds.any { id ->
                                            id !in guideState.exerciseGuidesById
                                        } && guideState.guideErrorMessage == null
                                )

                // 실제 API 데이터로 화면 모델 구성
                val weightExercises = requiredExercises.map { (index, exercise) ->

                    val guide = guideState.exerciseGuidesById[exercise.exerciseId]

                    WorkoutWeightExercise(
                        id = index + 1,

                        name = guide?.exerciseName
                            ?: exercise.exerciseName
                            ?: exercise.exerciseCode,

                        description =
                            "처음 사용하는 중량을 설정해볼게요.\n" +
                                    "가벼운 무게부터 직접 수행해보고 적절한 중량을 입력해주세요.",

                        guide = guide?.guide.orEmpty()
                            .replace("\\n", "\n"),

                        bodyParts = listOfNotNull(
                            guide?.primaryMuscle?.toKoreanMuscleName()
                        ),

                        videoUrl = guide?.videoUrl.orEmpty()
                    )
                }

                LaunchedEffect(workoutState.isExerciseSaved) {
                    if (workoutState.isExerciseSaved) {
                        workoutViewModel.clearExerciseSaved()

                        // 중량 저장 완료 후 운동 시작 요청
                        workoutViewModel.startWorkout()
                    }
                }

                LaunchedEffect(
                    workoutState.workoutRecordId,
                    workoutState.workout?.dailyRoutineId
                ) {
                    val recordId = workoutState.workoutRecordId
                    val dailyRoutineId = workoutState.workout?.dailyRoutineId

                    if (recordId != null && dailyRoutineId != null) {
                        navController.navigate(
                            "workout_progress/$recordId/$dailyRoutineId"
                        ) {
                            popUpTo(Route.WORKOUT) {
                                inclusive = false
                            }
                            launchSingleTop = true
                        }
                    }
                }

                WorkoutWeightSettingScreen(
                    initialExerciseId = weightExercises.firstOrNull()?.id ?: 1,
                    exercises = weightExercises,
                    isGuideLoading = isGuideLoading,

                    isSubmitting = workoutState.isExerciseSaving ||
                            workoutState.isStarting ||
                            workoutState.isExerciseSaved ||
                            workoutState.workoutRecordId != null,

                    onBack = {
                        navController.popBackStack()
                    },

                    onComplete = { weights ->
                        workoutViewModel.saveWorkoutWeights(weights)
                    }
                )

                // 중량 저장 실패
                workoutState.exerciseSaveErrorMessage?.let { message ->
                    FitMateDialog(
                        title = "중량 저장 실패",
                        message = message,
                        showDismissButton = false,
                        onConfirm = workoutViewModel::clearExerciseSaveError,
                        onDismiss = workoutViewModel::clearExerciseSaveError
                    )
                }

                // 운동 시작 실패
                workoutState.startErrorMessage?.let { message ->
                    FitMateDialog(
                        title = "운동 시작 실패",
                        message = "$message\n다시 시도하시겠어요?",
                        confirmText = "다시 시도",
                        showDismissButton = true,
                        onConfirm = {
                            workoutViewModel.clearStartError()
                            workoutViewModel.startWorkout()
                        },
                        onDismiss = {
                            workoutViewModel.clearStartError()
                            navController.popBackStack()
                        }
                    )
                }
            }


            // 오늘의 운동
            composable(Route.WORKOUT) {

                val viewModel: WorkoutViewModel = hiltViewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()


                // 운동 탭에 진입할 때마다 최신 운동 루틴 조회
                LaunchedEffect(viewModel) {
                    viewModel.loadTodayWorkout()
                }



                LaunchedEffect(uiState.workoutRecordId) {
                    val recordId = uiState.workoutRecordId
                    val dailyRoutineId = uiState.workout?.dailyRoutineId

                    if (recordId != null && dailyRoutineId != null) {
                        navController.navigate(
                            "workout_progress/$recordId/$dailyRoutineId"
                        ) {
                            launchSingleTop = true
                        }
                    }
                }



                when {
                    uiState.isLoading -> {
                        TodayWorkoutScreen(
                            isLoading = true
                        )
                    }

                    // 이번 주 루틴이 없는 경우
                    uiState.hasNoWeeklyRoutine -> {
                        TodayWorkoutScreen(
                            hasNoWeeklyRoutine = true,
                            onCreateRoutine = {
                                navController.navigateToTab(Route.ROUTINE)
                            }
                        )
                    }

                    // 오늘이 휴식일인 경우
                    uiState.isRestDay -> {
                        TodayWorkoutScreen(
                            isRestDay = true,
                            onViewWeeklyRoutine = {
                                navController.navigateToTab(Route.ROUTINE)
                            }
                        )
                    }

                    // 운동 정보 조회 실패
                    uiState.errorMessage != null -> {
                        TodayWorkoutScreen(
                            errorMessage = uiState.errorMessage,
                            onRetry = viewModel::loadTodayWorkout
                        )
                    }

                    uiState.workout != null -> {
                        Box(
                            modifier = Modifier.fillMaxSize()
                        ) {
                            TodayWorkoutScreen(
                                state = uiState.workout!!.toUiState(),

                                onViewWeeklyRoutine = {
                                    navController.navigateToTab(Route.ROUTINE)
                                },

                                onChangeLocation = {
                                    navController.navigate("workout_time_change")
                                },

                                onWeightSettingClick = { index ->
                                    navController.navigate(
                                        Route.WORKOUT_WEIGHT_SETTING
                                    )
                                },

                                onStartWorkout = {
                                    viewModel.startWorkout()
                                }
                            )


                            // 운동 시작 실패 시 오류 표시
                            uiState.startErrorMessage?.let { message ->
                                FitMateDialog(
                                    title = "운동 시작 실패",
                                    message = message,
                                    showDismissButton = false,
                                    onConfirm = viewModel::clearStartError,
                                    onDismiss = viewModel::clearStartError
                                )
                            }
                        }
                    }


                    else -> {
                        TodayWorkoutScreen(
                            isLoading = true
                        )
                    }
                }
            }




            composable(Route.WORKOUT_LOCATION) { backStackEntry ->

                val workoutEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(Route.WORKOUT)
                }

                val viewModel: WorkoutViewModel =
                    hiltViewModel(workoutEntry)

                val uiState by viewModel.uiState
                    .collectAsStateWithLifecycle()

                LaunchedEffect(viewModel) {
                    viewModel.loadWorkoutEnvironments()
                }

                // 운동 환경 설정 화면에서 복귀했을 때 다시 조회
                val equipmentUpdated by backStackEntry
                    .savedStateHandle
                    .getStateFlow("equipment_updated", false)
                    .collectAsStateWithLifecycle()

                LaunchedEffect(equipmentUpdated) {
                    if (equipmentUpdated) {
                        backStackEntry.savedStateHandle[
                            "equipment_updated"
                        ] = false

                        viewModel.loadWorkoutEnvironments()
                    }
                }

                LaunchedEffect(uiState.isLocationUpdated) {
                    if (uiState.isLocationUpdated) {
                        viewModel.clearLocationUpdated()

                        navController.popBackStack(
                            Route.WORKOUT,
                            inclusive = false
                        )
                    }
                }

                val environments =
                    uiState.environments?.environments.orEmpty()

                val currentEnvironmentId =
                    uiState.workout?.workoutEnvironmentId
                        ?: uiState.environments?.scheduledEnvironmentId

                val currentEnvironment = environments.firstOrNull {
                    it.id == currentEnvironmentId
                }

                val currentPlace = when (
                    currentEnvironment?.locationType
                        ?: uiState.workout?.locationType
                ) {
                    "HOME" -> WorkoutPlace.HOME
                    "OUTDOOR" -> WorkoutPlace.OUTDOOR
                    else -> WorkoutPlace.GYM
                }

                val currentGym = currentEnvironment?.gymName
                    ?: uiState.workout?.locationName
                    ?: ""

                val gymNames = environments
                    .filter {
                        it.locationType == "GYM"
                    }
                    .mapNotNull {
                        it.gymName
                    }

                // 선택한 장소에 해당하는 운동 환경 찾기
                fun findEnvironment(
                    place: WorkoutPlace,
                    gymName: String?
                ) = environments.firstOrNull {
                    when (place) {
                        WorkoutPlace.GYM ->
                            it.locationType == "GYM" &&
                                    it.gymName == gymName

                        WorkoutPlace.HOME ->
                            it.locationType == "HOME"

                        WorkoutPlace.OUTDOOR ->
                            it.locationType == "OUTDOOR"
                    }
                }

                WorkoutLocationScreen(
                    currentGym = currentGym,

                    gymOptions = gymNames,

                    initialPlace = currentPlace,

                    isLoading =
                        uiState.isLocationLoading ||
                                uiState.isLocationSaving ||
                                uiState.locationErrorMessage != null,

                    onBack = {
                        navController.popBackStack()
                    },

                    // 운동기구 등록 여부 확인
                    requiresEquipmentSetup = { place, gymName ->

                        val environment = findEnvironment(
                            place,
                            gymName
                        )

                        environment == null ||
                                !viewModel.hasRegisteredEquipment(
                                    environment.id
                                )
                    },

                    // 운동 환경 설정 화면으로 이동
                    onOpenEquipmentSettings = { place, gymName ->

                        when (place) {

                            WorkoutPlace.HOME -> {
                                navController.navigate(
                                    "mypage_home_equipment_edit"
                                )
                            }

                            WorkoutPlace.OUTDOOR -> {
                                navController.navigate(
                                    "mypage_outdoor_equipment_edit"
                                )
                            }

                            WorkoutPlace.GYM -> {

                                val environment = findEnvironment(
                                    place,
                                    gymName
                                )

                                if (environment == null) {
                                    navController.navigate(
                                        "mypage_gym_add"
                                    )
                                } else {
                                    navController.navigate(
                                        "mypage_gym_edit/${environment.id}"
                                    )
                                }
                            }
                        }
                    },

                    // 기존 운동 장소 변경 및 AI 재추천
                    onConfirm = { place, gymName ->

                        val selectedEnvironment = findEnvironment(
                            place,
                            gymName
                        )

                        if (selectedEnvironment == null) {

                            when (place) {
                                WorkoutPlace.HOME ->
                                    navController.navigate(
                                        "mypage_home_equipment_edit"
                                    )

                                WorkoutPlace.OUTDOOR ->
                                    navController.navigate(
                                        "mypage_outdoor_equipment_edit"
                                    )

                                WorkoutPlace.GYM ->
                                    navController.navigate(
                                        "mypage_gym_add"
                                    )
                            }

                        } else if (
                            selectedEnvironment.id == currentEnvironmentId
                        ) {

                            navController.popBackStack(
                                Route.WORKOUT,
                                inclusive = false
                            )

                        } else {

                            viewModel.updateWorkoutLocation(
                                selectedEnvironment.id
                            )

                            navController.navigate(
                                Route.WORKOUT_RECOMMENDATION_LOADING
                            )
                        }
                    }
                )

                uiState.locationErrorMessage?.let { message ->

                    FitMateDialog(
                        title = "운동 장소 변경 실패",
                        message = message,
                        showDismissButton = false,
                        onConfirm = viewModel::clearLocationError,
                        onDismiss = viewModel::clearLocationError
                    )
                }
            }

            composable(Route.WORKOUT_RECOMMENDATION_LOADING) { backStackEntry ->

                val workoutEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(Route.WORKOUT)
                }

                val viewModel: WorkoutViewModel = hiltViewModel(workoutEntry)
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()


                if (uiState.showLocationChangedDialog) {
                    FitMateDialog(
                        title = "운동 장소가 변경되었어요!",
                        message = "현재 운동 루틴은 변경한 장소에서도 진행할 수 있어요.\n" +
                                "AI 재추천 없이 기존 루틴을 유지할게요.",
                        confirmText = "확인",
                        showDismissButton = false,
                        onConfirm = {
                            viewModel.confirmLocationChanged()
                        },
                        onDismiss = {}
                    )
                }

                LaunchedEffect(
                    uiState.isRerecommendationReady,
                    uiState.isLocationUpdated
                ) {
                    when {
                        uiState.isRerecommendationReady -> {
                            navController.navigate(Route.WORKOUT_RECOMMENDATION) {
                                popUpTo(Route.WORKOUT_RECOMMENDATION_LOADING) {
                                    inclusive = true
                                }
                            }
                        }

                        uiState.isLocationUpdated -> {
                            viewModel.clearLocationUpdated()
                            navController.popBackStack(
                                Route.WORKOUT,
                                inclusive = false
                            )
                        }
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    WorkoutRecommendationLoadingScreen(
                        onComplete = {}
                    )

                    uiState.locationErrorMessage?.let { message ->
                        val closeError = {
                            viewModel.clearLocationError()
                            navController.popBackStack()
                            Unit
                        }

                        FitMateDialog(
                            title = "운동 루틴 재추천 실패",
                            message = message,
                            showDismissButton = false,
                            onConfirm = closeError,
                            onDismiss = closeError
                        )
                    }
                }
            }

            composable(Route.WORKOUT_RECOMMENDATION) { backStackEntry ->

                val workoutEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(Route.WORKOUT)
                }

                val viewModel: WorkoutViewModel = hiltViewModel(workoutEntry)
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()


                // 추천 루틴 저장 성공 시 오늘의 운동으로 이동
                LaunchedEffect(uiState.isLocationUpdated) {
                    if (uiState.isLocationUpdated) {
                        viewModel.clearLocationUpdated()

                        navController.popBackStack(
                            Route.WORKOUT,
                            inclusive = false
                        )
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {

                    WorkoutRecommendationScreen(


                        workoutChanges = uiState.dailyRecommendation
                            ?.replacements
                            ?.map { replacement ->
                                val originalCode = replacement.originalExerciseCode
                                val newCode = replacement.replacementExercise.exerciseCode

                                val originalName = uiState.originalWorkoutExercises
                                    .firstOrNull { it.exerciseCode == originalCode }
                                    ?.exerciseName
                                    ?: uiState.exerciseCatalog
                                        .firstOrNull { it.exerciseCode == originalCode }
                                        ?.nameKo
                                    ?: originalCode

                                val newName = uiState.exerciseCatalog
                                    .firstOrNull { it.exerciseCode == newCode }
                                    ?.nameKo
                                    ?: newCode

                                WorkoutChange(
                                    previousExercise = originalName,
                                    newExercise = newName
                                )
                            }
                            .orEmpty(),


                        onBack = {
                            if (!uiState.isLocationSaving) {
                                navController.popBackStack()
                            }
                        },

                        onPreviewClick = {
                            navController.navigate(Route.WORKOUT_PREVIEW)
                        },

                        onStartWorkout = {
                            if (!uiState.isLocationSaving) {
                                viewModel.saveRecommendedRoutine()
                            }
                        },

                        onEditClick = {
                            if (!uiState.isLocationSaving) {
                                navController.navigate(
                                    Route.WORKOUT_EXERCISE_SELECT
                                )
                            }
                        }
                    )



                    // 추천 루틴 저장 실패
                    uiState.locationErrorMessage?.let { message ->
                        FitMateDialog(
                            title = "추천 루틴 저장 실패",
                            message = message,
                            showDismissButton = false,
                            onConfirm = viewModel::clearLocationError,
                            onDismiss = viewModel::clearLocationError
                        )
                    }
                }
            }


            composable(Route.WORKOUT_PREVIEW) { backStackEntry ->

                val workoutEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(Route.WORKOUT)
                }

                val viewModel: WorkoutViewModel = hiltViewModel(workoutEntry)
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                val today = java.time.LocalDate.now()
                val todayRecommendedRoutine = uiState.recommendedDays
                    .firstOrNull { it.day.name == today.dayOfWeek.name }

                val isRecommendationPreview =
                    uiState.isRerecommendationReady &&
                            todayRecommendedRoutine != null

                when {
                    // AI가 새로 추천한 운동 루틴 미리보기
                    isRecommendationPreview -> {
                        val routine = todayRecommendedRoutine!!

                        val previewState = WorkoutTodayUiState(
                            category = routine.mainTarget.name.toKoreanMuscleName(),
                            date = today.format(
                                DateTimeFormatter.ofPattern(
                                    "M월 d일 (E)",
                                    Locale.KOREAN
                                )
                            ),
                            durationMinutes = routine.estimatedMinutes,
                            averageRestSeconds = routine.exercises
                                .map { it.restSeconds }
                                .takeIf { it.isNotEmpty() }
                                ?.average()
                                ?.toInt() ?: 0,
                            gymName = uiState.environments
                                ?.let { environments ->
                                    // 운동 장소 이름은 환경 모델 구조 확인 후 연결
                                    ""
                                } ?: "",
                            exercises = routine.exercises.map { exercise ->
                                TodayExercise(
                                    name = exercise.name,
                                    detail = when {
                                        exercise.durationSeconds != null ->
                                            "${exercise.durationSeconds}초"

                                        exercise.weightKg != null &&
                                                exercise.reps != null ->
                                            "${exercise.weightKg}kg / ${exercise.reps}회 × ${exercise.sets}세트"

                                        exercise.reps != null ->
                                            "${exercise.reps}회 × ${exercise.sets}세트"

                                        else -> "운동 정보 없음"
                                    },
                                    rest = "휴식 ${exercise.restSeconds}초",
                                    needsWeight = false
                                )
                            }
                        )

                        TodayWorkoutScreen(
                            state = previewState,
                            isPreview = true,
                            onBack = {
                                navController.popBackStack()
                            }
                        )
                    }

                    // 기존에 저장된 오늘의 운동 미리보기
                    uiState.workout != null -> {
                        TodayWorkoutScreen(
                            state = uiState.workout!!.toUiState(),
                            isPreview = true,
                            onBack = {
                                navController.popBackStack()
                            }
                        )
                    }

                    else -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("미리보기할 운동 루틴이 없어요.")
                        }
                    }
                }
            }


            composable(Route.WORKOUT_EXERCISE_SELECT) { backStackEntry ->

                val workoutEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(Route.WORKOUT)
                }

                val viewModel: WorkoutViewModel = hiltViewModel(workoutEntry)
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(viewModel) {
                    viewModel.loadExerciseCatalog()
                }

                // 추천 운동을 먼저 배치해 선택/설정 순서가 기존 운동 순서와 일치하도록 한다.
                val todayRecommendedCodes = uiState.recommendedDays
                    .firstOrNull { it.day.name == java.time.LocalDate.now().dayOfWeek.name }
                    ?.exercises?.map { it.exerciseCode }.orEmpty()
                val orderedCatalog = uiState.exerciseCatalog.sortedWith(
                    compareBy { item ->
                        val position = todayRecommendedCodes.indexOf(item.exerciseCode)
                        if (position >= 0) position else Int.MAX_VALUE
                    }
                )
                val exercises = orderedCatalog.mapIndexed { index, item ->
                    SelectableExercise(
                        id = index + 1,
                        name = item.nameKo,
                        category = when (item.primaryMuscle.uppercase()) {
                            "CHEST" -> "가슴"
                            "BACK" -> "등"
                            "SHOULDER", "SHOULDERS" -> "어깨"
                            "BICEPS" -> "이두"
                            "LEGS", "LOWER_BODY" -> "하체"
                            "CARDIO" -> "유산소"
                            else -> item.primaryMuscle
                        },
                        equipment = item.exerciseType,
                        exerciseCode = item.exerciseCode,
                        baselineRecordType = item.baselineRecordType
                    )
                }

                when {


                    uiState.catalogErrorMessage != null -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                uiState.catalogErrorMessage
                                    ?: "운동 목록을 불러오지 못했어요."
                            )

                            Button(
                                onClick = viewModel::loadExerciseCatalog
                            ) {
                                Text("다시 시도")
                            }
                        }
                    }

                    else -> {
                        WorkoutExerciseSelectScreen(
                            exercises = exercises,
                            initialSelectedIds = exercises
                                .filter { exercise ->
                                    uiState.recommendedDays
                                        .firstOrNull {
                                            it.day.name == java.time.LocalDate.now().dayOfWeek.name
                                        }
                                        ?.exercises
                                        ?.any { it.exerciseCode == exercise.exerciseCode } == true
                                }
                                .map { it.id }
                                .toSet(),
                            onBack = {
                                navController.popBackStack()
                            },
                            onNext = { selectedExercises ->
                                val chosen = selectedExercises.map { it.exerciseCode }
                                val orderedCodes = if (uiState.isRerecommendationReady) {
                                    // 기존 슬롯은 유지하고, 제거한 운동의 자리에 새 운동을 넣는다.
                                    val added = chosen.filterNot { it in todayRecommendedCodes }.iterator()
                                    val slots = todayRecommendedCodes.mapNotNull { oldCode ->
                                        when {
                                            oldCode in chosen -> oldCode
                                            added.hasNext() -> added.next()
                                            else -> null
                                        }
                                    }
                                    slots + added.asSequence().toList()
                                } else {
                                    chosen
                                }
                                navController.currentBackStackEntry
                                    ?.savedStateHandle
                                    ?.set("selected_exercise_codes", ArrayList(orderedCodes))

                                navController.navigate(Route.WORKOUT_EXERCISE_SETTING)
                            }
                        )
                    }
                }
            }



            composable(Route.WORKOUT_EXERCISE_SETTING) { backStackEntry ->

                // 오늘의 운동 화면과 동일한 ViewModel 공유
                val workoutEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(Route.WORKOUT)
                }

                val viewModel: WorkoutViewModel = hiltViewModel(workoutEntry)
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                // 이전 운동 선택 화면에서 전달한 운동 코드
                val selectedCodes = navController.previousBackStackEntry
                    ?.savedStateHandle
                    ?.get<ArrayList<String>>("selected_exercise_codes")
                    .orEmpty()

                // 선택한 운동 정보를 화면 모델로 변환
                val selectedExercises = uiState.exerciseCatalog
                    .filter { it.exerciseCode in selectedCodes }
                    .sortedBy { selectedCodes.indexOf(it.exerciseCode) }
                    .mapIndexed { index, item ->
                        SelectableExercise(
                            id = index + 1,
                            name = item.nameKo,
                            category = when (item.primaryMuscle.uppercase()) {
                                "CHEST" -> "가슴"
                                "BACK" -> "등"
                                "SHOULDER", "SHOULDERS" -> "어깨"
                                "BICEPS" -> "이두"
                                "LEGS", "LOWER_BODY" -> "하체"
                                "CARDIO" -> "유산소"
                                else -> item.primaryMuscle
                            },
                            equipment = item.exerciseType,
                            exerciseCode = item.exerciseCode,
                            baselineRecordType = item.baselineRecordType
                        )
                    }

                val todayWorkoutDay = uiState.recommendedDays
                    .firstOrNull {
                        it.day.name == java.time.LocalDate.now().dayOfWeek.name
                    }
                    ?.day

                val recommendedPrescriptions = uiState.recommendedDays
                    .firstOrNull { it.day == todayWorkoutDay }
                    ?.exercises
                    .orEmpty()

                LaunchedEffect(uiState.isLocationUpdated) {
                    if (uiState.isLocationUpdated) {
                        viewModel.clearLocationUpdated()

                        navController.navigate(Route.WORKOUT) {
                            popUpTo(Route.WORKOUT) {
                                inclusive = false
                            }
                            launchSingleTop = true
                        }
                    }
                }

                // PUT 저장 성공 시 미리보기 화면으로 이동
                LaunchedEffect(uiState.isExerciseSaved) {
                    if (uiState.isExerciseSaved) {
                        viewModel.clearExerciseSaved()

                        navController.navigate(Route.WORKOUT_PREVIEW) {
                            launchSingleTop = true
                        }
                    }
                }

                WorkoutExerciseSettingScreen(
                    selectedExercises = selectedExercises,
                    isSaving = uiState.isExerciseSaving || uiState.isLocationSaving,
                    recommendedPrescriptions = recommendedPrescriptions,
                    onBack = {
                        if (!uiState.isExerciseSaving) {
                            navController.popBackStack()
                        }
                    },
                    onComplete = { settings ->

                        configuredWorkoutExercises = settings

                        // 화면에서 입력한 운동 설정을 Domain 모델로 변환
                        val exercises = settings.mapNotNull { setting ->
                            val exerciseCode = setting.exercise.exerciseCode

                            if (exerciseCode.isBlank()) {
                                null
                            } else {
                                WorkoutExercise(
                                    exerciseCode = exerciseCode,

                                    weightKg = when (setting.exercise.baselineRecordType) {
                                        "WEIGHT_REPS_SETS" -> setting.weight.toIntOrNull()
                                        else -> null
                                    },

                                    reps = when (setting.exercise.baselineRecordType) {
                                        "WEIGHT_REPS_SETS", "REPS_SETS" -> setting.reps.toIntOrNull()
                                        else -> null
                                    },

                                    sets = when (setting.exercise.baselineRecordType) {
                                        "WEIGHT_REPS_SETS", "REPS_SETS" -> setting.sets.toIntOrNull()
                                        else -> null
                                    },

                                    durationSeconds = when (setting.exercise.baselineRecordType) {
                                        "DURATION" -> setting.durationSeconds.toIntOrNull()
                                        else -> null
                                    },

                                    restSeconds = setting.restSeconds,
                                    appliedAdjustmentId = null
                                )
                            }
                        }

                        // 운동 코드가 누락되었다면 저장하지 않음
                        if (exercises.size != settings.size) {
                            return@WorkoutExerciseSettingScreen
                        }

                        if (uiState.isRerecommendationReady) {

                            val day = todayWorkoutDay
                                ?: return@WorkoutExerciseSettingScreen

                            val prescriptions = exercises.map { exercise ->

                                val existing = recommendedPrescriptions
                                    .firstOrNull {
                                        it.exerciseCode == exercise.exerciseCode
                                    }

                                val catalogItem = uiState.exerciseCatalog
                                    .firstOrNull {
                                        it.exerciseCode == exercise.exerciseCode
                                    }

                                com.fitmate.domain.model.ExercisePrescription(
                                    exerciseCode = exercise.exerciseCode,
                                    name = existing?.name
                                        ?: catalogItem?.nameKo
                                        ?: exercise.exerciseCode,
                                    sets = exercise.sets ?: existing?.sets ?: 1,
                                    reps = exercise.reps ?: existing?.reps,
                                    weightKg = exercise.weightKg,
                                    durationSeconds = exercise.durationSeconds,
                                    restSeconds = exercise.restSeconds
                                        ?: existing?.restSeconds
                                        ?: 60
                                )
                            }

                            val updated = viewModel.updateRecommendedExercises(
                                day = day,
                                exercises = prescriptions
                            )

                            if (updated) {
                                // 수정한 AI 추천 루틴을 서버에 저장
                                viewModel.saveRecommendedRoutine()
                            }

                        } else {
                            // 기존에 저장된 운동을 수정하는 경우
                            viewModel.saveWorkoutExercises(exercises)
                        }
                    }
                )

                // 기존 운동 설정 저장 실패 다이얼로그
                uiState.exerciseSaveErrorMessage?.let { message ->
                    FitMateDialog(
                        title = "운동 설정 저장 실패",
                        message = message,
                        showDismissButton = false,
                        onConfirm = viewModel::clearExerciseSaveError,
                        onDismiss = viewModel::clearExerciseSaveError
                    )
                }


                uiState.locationErrorMessage?.let { message ->
                    FitMateDialog(
                        title = "루틴 저장 실패",
                        message = message,
                        confirmText = "확인",
                        showDismissButton = false,
                        onConfirm = viewModel::clearLocationError,
                        onDismiss = viewModel::clearLocationError
                    )
                }



            }


            // 운동 수행 화면
            composable(Route.WORKOUT_PROGRESS) {
                WorkoutProgressScreen(
                    onBack = {
                        navController.popBackStack()
                    },
                    onFinish = { _ ->
                        navController.navigate(Route.HOME) {
                            popUpTo(Route.WORKOUT_PROGRESS) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }


            // 운동 시작 API 성공 후 이동하는 화면
            composable(
                route = WORKOUT_PROGRESS_WITH_ID,
                arguments = listOf(
                    navArgument("workoutRecordId") {
                        type = NavType.LongType
                    },
                    navArgument("dailyRoutineId") {
                        type = NavType.LongType
                    }
                )
            ) { backStackEntry ->

                // 1. Navigation에서 ID 가져오기
                val workoutRecordId =
                    backStackEntry.arguments?.getLong("workoutRecordId")

                val dailyRoutineId =
                    backStackEntry.arguments?.getLong("dailyRoutineId")

                // 2. ViewModel 연결
                val viewModel: WorkoutSessionViewModel = hiltViewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                // AI Trainer 설정 조회
                LaunchedEffect(viewModel) {
                    viewModel.loadAiTrainerSettings()
                }

                val analysisViewModel: WorkoutAnalysisViewModel =
                    hiltViewModel(backStackEntry)

                val analysisState by analysisViewModel.uiState
                    .collectAsStateWithLifecycle()


                val workoutBackStackEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(Route.WORKOUT)
                }

                val workoutViewModel: WorkoutViewModel =
                    hiltViewModel(workoutBackStackEntry)


                val workoutState by workoutViewModel.uiState
                    .collectAsStateWithLifecycle()


                // 현재 루틴의 운동 가이드 조회
                val exerciseCodes = workoutState.workout
                    ?.exercises
                    ?.map { it.exerciseCode }
                    .orEmpty()

                LaunchedEffect(dailyRoutineId, exerciseCodes) {
                    if (dailyRoutineId != null && exerciseCodes.isNotEmpty()) {
                        viewModel.loadExerciseGuides(
                            dailyRoutineId = dailyRoutineId,
                            exerciseCodes = exerciseCodes
                        )
                    }
                }


                val progressExercises = workoutState.workout
                    ?.exercises
                    ?.mapIndexed { index, exercise ->

                        // 운동 카탈로그에서 이름 조회
                        val catalog = workoutState.exerciseCatalog
                            .find { it.exerciseCode == exercise.exerciseCode }

                        // GET API에서 받아온 운동 가이드
                        val guide = uiState.exerciseGuides[exercise.exerciseCode]

                        WorkoutProgressExercise(
                            id = index + 1,
                            name = guide?.exerciseName
                                ?: catalog?.nameKo
                                ?: exercise.exerciseCode,

                            weightKg = exercise.weightKg ?: 0,
                            reps = exercise.reps ?: 0,
                            sets = exercise.sets ?: 0,
                            restSeconds = exercise.restSeconds ?: 0,
                            durationSeconds = exercise.durationSeconds,

                            baselineType = when (exercise.baselineRecordType) {
                                "REPS_SETS" -> ExerciseBaselineType.REPS_SETS
                                "DURATION" -> ExerciseBaselineType.DURATION
                                else -> ExerciseBaselineType.WEIGHT_REPS_SETS
                            },

                            exerciseCode = exercise.exerciseCode,
                            exerciseId = guide?.exerciseId,

                            guide = guide?.guide.orEmpty()
                                .replace("\\n", "\n"),

                            videoUrl = guide?.videoUrl.orEmpty(),

                            bodyParts = listOfNotNull(
                                guide?.primaryMuscle?.toKoreanMuscleName()
                            )
                        )
                    }.orEmpty()


                // 수동 적용 모드에서만 저장 성공 즉시 홈으로 이동
                LaunchedEffect(analysisState.isAdjustmentsApplied) {

                    val isAutoApplyMode =
                        uiState.aiTrainerSettings.routineAdjustmentEnabled &&
                                uiState.aiTrainerSettings.autoApplyEnabled

                    if (
                        analysisState.isAdjustmentsApplied &&
                        !isAutoApplyMode
                    ) {
                        navController.getBackStackEntry(Route.HOME)
                            .savedStateHandle[NEXT_ROUTINE_APPLIED] = true
                        navController.navigate(Route.HOME) {
                            popUpTo(Route.HOME) {
                                inclusive = false
                            }
                            launchSingleTop = true
                        }
                    }
                }


                Box(modifier = Modifier.fillMaxSize()) {

                    uiState.guideErrorMessage?.let { message ->
                        FitMateDialog(
                            title = "운동 가이드 조회 실패",
                            message = message,
                            showDismissButton = false,
                            onConfirm = viewModel::clearGuideError,
                            onDismiss = viewModel::clearGuideError
                        )
                    }

                    if (workoutRecordId != null && dailyRoutineId != null) {

                        WorkoutProgressScreen(
                            exercises = progressExercises,

                            // AI Trainer 설정
                            aiTrainerSettings = uiState.aiTrainerSettings,

                            isAiTrainerSettingsLoading =
                                uiState.isAiTrainerSettingsLoading,

                            aiTrainerSettingsErrorMessage =
                                uiState.aiTrainerSettingsErrorMessage,

                            onRetryAiTrainerSettings = {
                                viewModel.loadAiTrainerSettings()
                            },

                            // AI 추천 변경사항 적용 상태
                            isApplyingAdjustments =
                                analysisState.isApplyingAdjustments,
                            isAdjustmentsApplied =
                                analysisState.isAdjustmentsApplied,
                            applyErrorMessage =
                                analysisState.applyErrorMessage,

                            // 운동 기록 저장 상태
                            isWorkoutSaved = uiState.isFinished,
                            isFinishing = uiState.isFinishing,
                            finishErrorMessage = uiState.errorMessage,

                            // 운동 분석 결과
                            analysis = analysisState.analysis,
                            isAnalysisLoading = analysisState.isAnalysisLoading,
                            analysisErrorMessage = analysisState.analysisErrorMessage,

                            // 운동 분석 API 호출
                            onLoadAnalysis = {
                                if (uiState.isFinished) {
                                    analysisViewModel.loadWorkoutAnalysis(
                                        workoutRecordId
                                    )
                                }
                            },

                            // 다음 운동 루틴이 없는 경우 홈으로 이동
                            onResultDone = {
                                navController.navigate(Route.HOME) {
                                    popUpTo(Route.HOME) {
                                        inclusive = false
                                    }
                                    launchSingleTop = true
                                }
                            },

                            // AI 운동 강도 추천 상태
                            recommendation = analysisState.recommendation,
                            isRecommendationLoading = analysisState.isRecommendationLoading,
                            recommendationErrorMessage = analysisState.recommendationErrorMessage,

                            // AI 운동 강도 추천 API 호출
                            onLoadRecommendation = {
                                if (uiState.isFinished) {
                                    analysisViewModel.loadWorkoutRecommendations(
                                        workoutRecordId
                                    )
                                }
                            },

                            // AI 추천 적용
                            onApplyAdjustments = { selectedItems ->

                                val recommendation = analysisState.recommendation

                                if (recommendation != null && uiState.isFinished) {

                                    val request = adjustmentRequest(
                                        recommendation = recommendation,
                                        selectedItems = selectedItems,
                                        isAutoApply = uiState.aiTrainerSettings.autoApplyEnabled
                                    )

                                    if (request == null) {
                                        navController.navigate(Route.HOME) {
                                            popUpTo(Route.HOME) { inclusive = false }
                                            launchSingleTop = true
                                        }
                                        return@WorkoutProgressScreen
                                    }

                                    analysisViewModel.applyWorkoutRecommendations(
                                        workoutRecordId = workoutRecordId,
                                        request = request
                                    )
                                }
                            },

                            onBack = {
                                navController.popBackStack()
                            },

                            // 운동 기록 저장
                            // 운동 기록 저장
                            onFinish = { result: WorkoutSessionResult ->

                                val finishedExercises = workoutState.workout
                                    ?.exercises
                                    ?.mapIndexedNotNull { index, exercise ->

                                        val routineExerciseId = exercise.routineExerciseId
                                            ?: return@mapIndexedNotNull null

                                        val progressId = index + 1

                                        val completedSetCount =
                                            result.completedSets[progressId] ?: 0

                                        val completedDurationSeconds =
                                            (result.exerciseElapsed[progressId] ?: 0L)
                                                .toInt()

                                        FinishWorkoutExercise(
                                            routineExerciseId = routineExerciseId,

                                            completedSetCount = when (exercise.baselineRecordType) {
                                                "DURATION" -> if (completedDurationSeconds > 0) 1 else 0
                                                else -> completedSetCount
                                            },

                                            completedDurationSeconds =
                                                completedDurationSeconds,

                                            minHeartRate = null,
                                            maxHeartRate = null
                                        )
                                    }
                                    .orEmpty()

                                // 루틴별 운동 ID 누락 검사
                                if (
                                    finishedExercises.isEmpty() ||
                                    finishedExercises.size !=
                                    workoutState.workout?.exercises?.size
                                ) {
                                    Log.e(
                                        "FitMateFinish",
                                        "운동 기록 저장 실패: routineExerciseId 누락"
                                    )

                                    return@WorkoutProgressScreen
                                }

                                // 난이도 질문 OFF인 경우 기본 난이도 적용
                                val perceivedDifficulty =
                                    if (uiState.aiTrainerSettings.difficultyQuestionEnabled) {
                                        result.difficulty.apiValue
                                    } else {
                                        "APPROPRIATE"
                                    }

                                val request = FinishWorkout(
                                    dailyRoutineId = dailyRoutineId,
                                    workoutRecordId = workoutRecordId,
                                    endedAt = LocalDateTime.now(ZoneId.of("Asia/Seoul"))
                                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")),
                                    actualExerciseSeconds = result.exerciseSeconds,
                                    actualRestSeconds = result.restSeconds,
                                    minHeartRate = null,
                                    maxHeartRate = null,
                                    exercises = finishedExercises,
                                    perceivedDifficulty = perceivedDifficulty
                                )

                                Log.d(
                                    "FitMateFinish",
                                    "운동 종료 요청: $request"
                                )

                                viewModel.finishWorkout(request)
                            }
                        )


                        // 수동 적용 모드에서만 저장 실패 다이얼로그 표시
                        if (!uiState.aiTrainerSettings.autoApplyEnabled) {

                            analysisState.applyErrorMessage?.let { message ->
                                FitMateDialog(
                                    title = "운동 강도 저장 실패",
                                    message = message,
                                    showDismissButton = false,
                                    onConfirm = analysisViewModel::clearApplyError,
                                    onDismiss = analysisViewModel::clearApplyError
                                )
                            }
                        }


                    } else {
                        Text("운동 기록 정보를 찾을 수 없어요.")
                    }
                }
            }


            // ========================================
// 기록 및 성장 분석 화면
// ========================================
            composable(Route.RECORD) {

                val viewModel: RecordViewModel = hiltViewModel()

                RecordScreen(
                    viewModel = viewModel,

                    onOpenWorkoutDetail = { workoutRecordId ->

                        navController.navigate(
                            "${Route.RECORD_WORKOUT_ANALYSIS}/$workoutRecordId"
                        ) {
                            launchSingleTop = true
                        }
                    }
                )
            }

// ========================================
// 운동 기록 상세 분석 화면
// ========================================
            composable(
                route = "${Route.RECORD_WORKOUT_ANALYSIS}/{workoutRecordId}",

                arguments = listOf(
                    navArgument("workoutRecordId") {
                        type = NavType.LongType
                    }
                )

            ) { backStackEntry ->

                // 선택한 운동 기록 ID
                val workoutRecordId = requireNotNull(
                    backStackEntry.arguments
                ).getLong("workoutRecordId")

                // 기존 운동 분석 ViewModel 재사용
                val viewModel: WorkoutAnalysisViewModel =
                    hiltViewModel(backStackEntry)

                val uiState by viewModel.uiState
                    .collectAsStateWithLifecycle()

                // 운동 기록 상세 조회
                LaunchedEffect(workoutRecordId) {

                    viewModel.loadWorkoutAnalysis(
                        workoutRecordId
                    )
                }

                val analysis = uiState.analysis

                WorkoutAnalysisScreen(
                    title = analysis?.startedAt?.let { timestamp ->
                        runCatching { java.time.LocalDate.parse(timestamp.substringBefore('T').substringBefore(' ')) }
                            .getOrNull()?.format(DateTimeFormatter.ofPattern("M월 d일", Locale.KOREAN))
                    } ?: "운동 기록",
                    reportedDifficulty = analysis?.perceivedDifficulty?.let { value ->
                        // APPROPRIATE와 NEAR_LIMIT은 기본값이나 워치 자동 판정에도 사용된다.
                        WorkoutDifficulty.entries.firstOrNull {
                            it.apiValue == value &&
                                it != WorkoutDifficulty.MODERATE && it != WorkoutDifficulty.HARD
                        }
                    },

                    // 실제 수행한 운동 목록
                    items = analysis
                        ?.toAnalysisItems()
                        .orEmpty(),

                    // 실제 운동 시간
                    totalSeconds =
                        analysis?.actualExerciseSeconds ?: 0L,

                    // 실제 휴식 시간
                    restSeconds =
                        analysis?.actualRestSeconds,

                    // 최소 및 최대 심박수
                    minHeartRate =
                        analysis?.minHeartRate,

                    maxHeartRate =
                        analysis?.maxHeartRate,

                    // 실제 운동 달성률
                    completionRate =
                        analysis?.completionRate,

                    // 과거 기록 조회에서는 AI 강도 조정 미진행
                    hasNextRoutine = false,

                    // 조회 중 스켈레톤 표시
                    isLoading =
                        uiState.analysisErrorMessage == null &&
                                (
                                        uiState.isAnalysisLoading ||
                                                analysis == null
                                        ),

                    // API 조회 오류
                    errorMessage =
                        uiState.analysisErrorMessage,

                    // 조회 실패 시 재시도
                    onRetry = {
                        viewModel.loadWorkoutAnalysis(
                            workoutRecordId
                        )
                    },

                    // 이전 기록 화면으로 이동
                    onBack = {
                        navController.popBackStack()
                    },

                    // 확인 버튼 클릭 시 기록 화면으로 이동
                    onNext = {
                        navController.popBackStack()
                    }
                )
            }

            myPageComposable(
                navController,
                Route.MYPAGE
            ) { viewModel, state ->

                LaunchedEffect(viewModel) {
                    viewModel.loadMyPage()
                }

                MyPageScreen(
                    member = state.member,
                    workoutEnvironments = state.workoutEnvironments,
                    isLoading = state.isMemberLoading,
                    errorMessage = state.memberErrorMessage,
                    onRetry = viewModel::loadMember,

                    onOpenMenu = { menu ->
                        when (menu) {
                            "운동 프로필" -> {
                                navController.navigate(
                                    Route.MYPAGE_BODY_PROFILE
                                )
                            }

                            "내 운동 환경" -> {
                                navController.navigate(
                                    Route.MYPAGE_WORKOUT_ENVIRONMENT
                                )
                            }

                            "AI Trainer 설정" -> {
                                navController.navigate(
                                    Route.MYPAGE_AI_TRAINER_SETTINGS
                                )
                            }

                            "앱 설정" -> {
                                navController.navigate(
                                    Route.MYPAGE_APP_SETTINGS
                                )
                            }
                        }
                    }
                )
            }


            myPageComposable(
                navController,
                Route.MYPAGE_BODY_PROFILE
            ) { viewModel, state ->

                LaunchedEffect(viewModel) {
                    viewModel.loadMember()
                }

                BodyProfileScreen(
                    member = state.member,
                    isLoading = state.isMemberLoading,
                    errorMessage = state.memberErrorMessage,

                    onRetry = viewModel::loadMember,

                    onBack = {
                        navController.popBackStack()
                    },

                    onSave = {
                        viewModel.startProfileEdit()

                        navController.navigate(
                            "mypage_body_profile_edit"
                        )
                    }
                )
            }

            myPageComposable(
                navController,
                "mypage_body_profile_edit"
            ) { viewModel, state ->

                LaunchedEffect(viewModel) {
                    viewModel.clearActionError()
                    viewModel.loadExercises()
                }

                BodyProfileEditScreen(
                    member = state.member,

                    exercises = state.exercises,

                    avoidedExerciseCodes =
                        state.profileDraft?.excludedExerciseCodes
                            ?: state.member?.excludedExerciseCodes
                            ?: emptySet(),

                    isLoading = state.isMemberLoading,
                    isSaving = state.isSaving,

                    errorMessage =
                        state.actionErrorMessage
                            ?: state.memberErrorMessage
                            ?: state.exerciseErrorMessage,

                    onRetry = {
                        viewModel.clearActionError()
                        viewModel.loadMember()
                        viewModel.loadExercises(forceRefresh = true)
                    },

                    onBack = {
                        viewModel.discardProfileDraft()
                        viewModel.clearActionError()
                        navController.popBackStack()
                    },

                    onSave = { profile ->
                        viewModel.updateProfileDraft { profile }

                        viewModel.saveProfile(
                            onSuccess = {
                                navController.popBackStack()
                            }
                        )
                    },

                    onOpenExerciseSelect = {
                        navController.navigate(
                            "mypage_avoid_exercise_select"
                        )
                    },

                    onRemoveExercise = { exerciseCode ->
                        viewModel.removeExcludedExercise(exerciseCode)
                    }
                )
            }

            myPageComposable(
                navController,
                "mypage_avoid_exercise_select"
            ) { viewModel, state ->

                LaunchedEffect(viewModel) {
                    viewModel.loadExercises()
                }

                val excludedCodes =
                    state.profileDraft?.excludedExerciseCodes
                        ?: state.member?.excludedExerciseCodes
                        ?: emptySet()

                val exercises = state.exercises.mapIndexed { index, exercise ->
                    SelectableExercise(
                        id = index + 1,
                        name = exercise.name,
                        category = when (exercise.primaryMuscle.name) {
                            "CHEST" -> "가슴"
                            "TRICEPS" -> "삼두"
                            "BACK" -> "등"
                            "SHOULDERS" -> "어깨"
                            "LEGS_GLUTES" -> "하체"
                            "BICEPS" -> "이두"
                            "CORE" -> "코어"
                            "FULL_BODY" -> "전신"
                            "CARDIO" -> "유산소"
                            else -> exercise.primaryMuscle.name
                        },
                        equipment = exercise.type.name,
                        exerciseCode = exercise.code,
                        baselineRecordType = exercise.recordType.name
                    )
                }

                when {
                    state.isExerciseLoading -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    state.exerciseErrorMessage != null -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                state.exerciseErrorMessage
                                    ?: "운동 목록을 불러오지 못했어요."
                            )

                            Button(
                                onClick = {
                                    viewModel.loadExercises(
                                        forceRefresh = true
                                    )
                                }
                            ) {
                                Text("다시 시도")
                            }

                            Button(
                                onClick = {
                                    navController.popBackStack()
                                }
                            ) {
                                Text("뒤로 가기")
                            }
                        }
                    }

                    else -> {
                        WorkoutExerciseSelectScreen(
                            exercises = exercises,

                            initialSelectedIds = exercises
                                .filter {
                                    it.exerciseCode in excludedCodes
                                }
                                .map { it.id }
                                .toSet(),

                            buttonLabel = "다음",

                            onBack = {
                                navController.popBackStack()
                            },

                            onNext = { selectedExercises ->
                                viewModel.setExcludedExercises(
                                    selectedExercises
                                        .map { it.exerciseCode }
                                        .toSet()
                                )

                                navController.popBackStack()
                            }
                        )
                    }
                }
            }


            myPageComposable(
                navController,
                Route.MYPAGE_WORKOUT_ENVIRONMENT
            ) { viewModel, state ->

                LaunchedEffect(viewModel) {
                    viewModel.loadWorkoutEnvironments()
                }

                WorkoutEnvironmentSelectionScreen(
                    primaryLocation =
                        state.workoutEnvironments?.primaryLocation
                            ?: state.member?.exerciseLocation,

                    isLoading = state.isEnvironmentLoading,
                    isSaving = state.isSaving,

                    errorMessage =
                        state.actionErrorMessage
                            ?: state.environmentErrorMessage,

                    onRetry = viewModel::loadWorkoutEnvironments,

                    onBack = {
                        viewModel.clearActionError()
                        navController.popBackStack()
                    },

                    onOpenGym = {
                        navController.navigate("mypage_gym_list")
                    },

                    onOpenHome = {
                        navController.navigate(
                            "mypage_home_equipment_edit"
                        )
                    },

                    onOpenOutdoor = {
                        navController.navigate(
                            "mypage_outdoor_equipment_edit"
                        )
                    },

                    onSavePrimaryLocation = { location ->
                        viewModel.updatePrimaryLocation(location) {
                            navController.popBackStack()
                        }
                    }
                )
            }


            myPageComposable(
                navController,
                "mypage_gym_list"
            ) { viewModel, state ->

                LaunchedEffect(viewModel) {
                    viewModel.loadMember()
                    viewModel.loadWorkoutEnvironments()
                    viewModel.loadEquipments(ExerciseLocation.GYM)
                }

                val equipmentNames = state.equipmentsByLocation[
                    ExerciseLocation.GYM
                ].orEmpty().associate {
                    it.code to it.name
                }

                val gyms = state.workoutEnvironments
                    ?.environments
                    .orEmpty()
                    .filter {
                        it.location == ExerciseLocation.GYM
                    }
                    .map { environment ->
                        GymInfo(
                            id = environment.id,
                            name = environment.gymName.orEmpty(),
                            equipment = environment.equipmentCodes.map { code ->
                                equipmentNames[code] ?: code
                            }
                        )
                    }

                GymListScreen(
                    gyms = gyms,

                    isLoading =
                        state.isMemberLoading ||
                                state.isEnvironmentLoading ||
                                state.isEquipmentLoading,

                    isSaving = state.isSaving,

                    errorMessage =
                        state.actionErrorMessage
                            ?: state.environmentErrorMessage
                            ?: state.equipmentErrorMessage
                            ?: state.memberErrorMessage,

                    onRetry = {
                        viewModel.clearActionError()
                        viewModel.loadMember()
                        viewModel.loadWorkoutEnvironments()
                        viewModel.loadEquipments(
                            ExerciseLocation.GYM,
                            forceRefresh = true
                        )
                    },

                    onBack = {
                        navController.popBackStack()
                    },

                    onEditGym = { gymId ->
                        navController.navigate(
                            "mypage_gym_edit/$gymId"
                        )
                    },

                    onAddGym = {
                        navController.navigate("mypage_gym_add")
                    }
                )
            }


            myPageComposable(
                navController,
                "mypage_gym_edit/{gymId}"
            ) { viewModel, state ->

                val gymId = navController.currentBackStackEntry
                    ?.arguments
                    ?.getString("gymId")
                    ?.toLongOrNull()

                LaunchedEffect(gymId) {
                    viewModel.clearActionError()
                    viewModel.loadWorkoutEnvironments()
                    viewModel.loadEquipments(ExerciseLocation.GYM)
                }

                val gym = state.workoutEnvironments
                    ?.environments
                    ?.firstOrNull {
                        it.id == gymId &&
                                it.location == ExerciseLocation.GYM
                    }

                GymEditScreen(
                    isAddMode = false,

                    initialName = gym?.gymName.orEmpty(),

                    initialEquipment =
                        gym?.equipmentCodes.orEmpty(),

                    equipmentGroups = if (gym != null) {
                        state.equipmentsByLocation[
                            ExerciseLocation.GYM
                        ].orEmpty().toEquipmentGroupsUi()
                    } else {
                        emptyList()
                    },

                    isLoading = state.isEnvironmentLoading ||
                            state.isEquipmentLoading,

                    isSaving = state.isSaving,

                    errorMessage = state.actionErrorMessage
                        ?: state.environmentErrorMessage
                        ?: state.equipmentErrorMessage
                        ?: if (
                            !state.isEnvironmentLoading &&
                            gym == null
                        ) {
                            "헬스장 정보를 찾을 수 없어요."
                        } else {
                            null
                        },

                    onRetry = {
                        viewModel.clearActionError()
                        viewModel.loadWorkoutEnvironments()
                        viewModel.loadEquipments(
                            ExerciseLocation.GYM,
                            forceRefresh = true
                        )
                    },

                    onBack = {
                        viewModel.clearActionError()
                        navController.popBackStack()
                    },

                    onSave = { gymName, equipmentCodes ->
                        gym?.let { environment ->
                            viewModel.updateWorkoutEnvironment(
                                environmentId = environment.id,
                                gymName = gymName,
                                equipmentCodes = equipmentCodes,
                                onSuccess = {

                                    navController.previousBackStackEntry
                                        ?.savedStateHandle
                                        ?.set("equipment_updated", true)

                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                )
            }

            myPageComposable(
                navController,
                "mypage_gym_add"
            ) { viewModel, state ->

                LaunchedEffect(viewModel) {
                    viewModel.clearActionError()
                    viewModel.loadEquipments(ExerciseLocation.GYM)
                }

                GymEditScreen(
                    isAddMode = true,

                    equipmentGroups = state.equipmentsByLocation[
                        ExerciseLocation.GYM
                    ].orEmpty().toEquipmentGroupsUi(),

                    isLoading = state.isEquipmentLoading,
                    isSaving = state.isSaving,

                    errorMessage = state.actionErrorMessage
                        ?: state.equipmentErrorMessage,

                    onRetry = {
                        viewModel.clearActionError()
                        viewModel.loadEquipments(
                            ExerciseLocation.GYM,
                            forceRefresh = true
                        )
                    },

                    onBack = {
                        viewModel.clearActionError()
                        navController.popBackStack()
                    },

                    onSave = { gymName, equipmentCodes ->
                        viewModel.addGym(
                            gymName = gymName,
                            equipmentCodes = equipmentCodes,
                            onSuccess = {

                                navController.previousBackStackEntry
                                    ?.savedStateHandle
                                    ?.set("equipment_updated", true)

                                navController.popBackStack()
                            }
                        )
                    }
                )
            }

            myPageComposable(
                navController,
                Route.MYPAGE_AI_TRAINER_SETTINGS
            ) { viewModel, state ->

                LaunchedEffect(viewModel) {
                    viewModel.reloadAiTrainerSettings()
                }

                AiTrainerSettingsScreen(

                    onBack = {
                        viewModel.clearAiTrainerSettingsError()
                        navController.popBackStack()
                    },

                    settings = state.aiTrainerSettings,

                    isLoading =
                        state.isMemberLoading ||
                                (
                                        state.isAiTrainerSettingsLoading &&
                                                state.memberErrorMessage == null
                                        ),

                    errorMessage =
                        state.aiTrainerSettingsErrorMessage
                            ?: state.memberErrorMessage,

                    onRetry = {
                        viewModel.reloadAiTrainerSettings()
                    },

                    // AI 루틴 조정 제안
                    onRoutineAdjustmentChange = { enabled ->
                        viewModel.setRoutineAdjustmentEnabled(enabled)
                    },

                    // 운동 후 난이도 질문
                    onDifficultyQuestionChange = { enabled ->
                        viewModel.setDifficultyQuestionEnabled(enabled)
                    },

                    // AI 추천 이유 표시
                    onRecommendationReasonChange = { enabled ->
                        viewModel.setRecommendationReasonEnabled(enabled)
                    },

                    // 루틴 변경 자동 적용
                    onAutoApplyChange = { enabled ->
                        viewModel.setAutoApplyEnabled(enabled)
                    }
                )
            }

            myPageComposable(
                navController,
                Route.MYPAGE_APP_SETTINGS
            ) { viewModel, state ->

                LaunchedEffect(viewModel) {
                    viewModel.clearActionError()
                    viewModel.clearIntegrationSettingsError()
                    viewModel.loadIntegrationSettings()
                }

                DisposableEffect(viewModel) {
                    onDispose {
                        viewModel.stopWatchConnectionObservation()
                    }
                }

                AppSettingsScreen(
                    watchConnected = state.isWatchConnected,

                    watchEnabled = state.integrationSettings.watchEnabled,

                    isWatchConnectionChecking =
                        state.isWatchConnectionChecking,

                    isIntegrationSettingsLoading =
                        state.isIntegrationSettingsLoading ||
                                state.isMemberLoading,

                    integrationSettingsErrorMessage =
                        state.integrationSettingsErrorMessage
                            ?: state.memberErrorMessage,

                    isSaving = state.isSaving,

                    errorMessage = state.actionErrorMessage,

                    onWatchConnectedChange = { enabled ->
                        viewModel.setWatchEnabled(enabled)
                    },

                    onClearError = {
                        viewModel.clearActionError()
                        viewModel.clearIntegrationSettingsError()
                    },

                    onBack = {
                        viewModel.clearActionError()
                        viewModel.clearIntegrationSettingsError()
                        navController.popBackStack()
                    },

                    onSave = {
                        navController.popBackStack()
                    },

                    onLogout = {
                        viewModel.logout()
                    },

                    onDeleteAccount = {
                        viewModel.deleteAccount()
                    }
                )
            }

            myPageComposable(
                navController,
                "mypage_home_equipment_edit"
            ) { viewModel, state ->

                LaunchedEffect(viewModel) {
                    viewModel.clearActionError()
                    viewModel.loadWorkoutEnvironments()
                    viewModel.loadEquipments(ExerciseLocation.HOME)
                }

                val environment = state.workoutEnvironments
                    ?.environments
                    ?.firstOrNull {
                        it.location == ExerciseLocation.HOME
                    }

                HomeEquipmentEditScreen(
                    initialEquipment =
                        environment?.equipmentCodes.orEmpty(),

                    equipmentGroups = if (environment != null) {
                        state.equipmentsByLocation[
                            ExerciseLocation.HOME
                        ].orEmpty().toEquipmentGroupsUi()
                    } else {
                        emptyList()
                    },

                    isLoading = state.isEnvironmentLoading ||
                            state.isEquipmentLoading,

                    isSaving = state.isSaving,

                    errorMessage = state.actionErrorMessage
                        ?: state.environmentErrorMessage
                        ?: state.equipmentErrorMessage
                        ?: if (
                            !state.isEnvironmentLoading &&
                            environment == null
                        ) {
                            "등록된 집 운동 환경을 찾을 수 없어요."
                        } else {
                            null
                        },

                    onRetry = {
                        viewModel.clearActionError()
                        viewModel.loadWorkoutEnvironments()
                        viewModel.loadEquipments(
                            ExerciseLocation.HOME,
                            forceRefresh = true
                        )
                    },

                    onBack = {
                        viewModel.clearActionError()
                        navController.popBackStack()
                    },

                    onSave = { equipmentCodes ->
                        environment?.let {
                            viewModel.updateWorkoutEnvironment(
                                environmentId = it.id,
                                gymName = null,
                                equipmentCodes = equipmentCodes,
                                onSuccess = {

                                    navController.previousBackStackEntry
                                        ?.savedStateHandle
                                        ?.set("equipment_updated", true)

                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                )
            }

            myPageComposable(
                navController,
                "mypage_outdoor_equipment_edit"
            ) { viewModel, state ->

                LaunchedEffect(viewModel) {
                    viewModel.clearActionError()
                    viewModel.loadWorkoutEnvironments()
                    viewModel.loadEquipments(ExerciseLocation.OUTDOOR)
                }

                val environment = state.workoutEnvironments
                    ?.environments
                    ?.firstOrNull {
                        it.location == ExerciseLocation.OUTDOOR
                    }

                OutdoorEquipmentEditScreen(
                    initialEquipment =
                        environment?.equipmentCodes.orEmpty(),

                    equipmentGroups = if (environment != null) {
                        state.equipmentsByLocation[
                            ExerciseLocation.OUTDOOR
                        ].orEmpty().toEquipmentGroupsUi()
                    } else {
                        emptyList()
                    },

                    isLoading = state.isEnvironmentLoading ||
                            state.isEquipmentLoading,

                    isSaving = state.isSaving,

                    errorMessage = state.actionErrorMessage
                        ?: state.environmentErrorMessage
                        ?: state.equipmentErrorMessage
                        ?: if (
                            !state.isEnvironmentLoading &&
                            environment == null
                        ) {
                            "등록된 야외 운동 환경을 찾을 수 없어요."
                        } else {
                            null
                        },

                    onRetry = {
                        viewModel.clearActionError()
                        viewModel.loadWorkoutEnvironments()
                        viewModel.loadEquipments(
                            ExerciseLocation.OUTDOOR,
                            forceRefresh = true
                        )
                    },

                    onBack = {
                        viewModel.clearActionError()
                        navController.popBackStack()
                    },

                    onSave = { equipmentCodes ->
                        environment?.let {
                            viewModel.updateWorkoutEnvironment(
                                environmentId = it.id,
                                gymName = null,
                                equipmentCodes = equipmentCodes,
                                onSuccess = {
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                )
            }

            // 회원가입 / 로그인 플로우
            composable(Route.LOGIN) {
                val viewModel: LoginViewModel = hiltViewModel()
                val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
                LoginEventEffect(viewModel) {
                    navController.navigate(Route.HOME) {
                        popUpTo(Route.LOGIN) { inclusive = true }
                    }
                }
                LoginScreen(
                    onNavigateToSignup = { navController.navigate(Route.SIGNUP_GRAPH) },
                    onLogin = viewModel::login,
                    isLoading = isLoading
                )
            }

            signupGraph(navController)
        }

        // 토스트: 하단 탭바가 있으면 탭바 13dp 위, 없으면 탭바가 있을 때와 같은 높이에 띄운다
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    bottom = innerPadding.calculateBottomPadding() +
                        if (showBottomBar) ToastGapAboveBottomBar else ToastBottomOffsetWithoutBar
                ),
            contentAlignment = Alignment.BottomCenter
        ) {
            FitMateToastHost(state = toastState)
        }
    }
}

private val ToastGapAboveBottomBar = 13.dp
private val ToastBottomOffsetWithoutBar = 86.dp

// 루틴 만들기 화면 (방식 선택 ~ 저장). 그래프 범위의 RoutineCreateViewModel 하나에 조건 / 추천 결과 / 초안을 모은다
private fun NavGraphBuilder.routineCreateGraph(navController: NavHostController) {
    navigation(
        startDestination = Route.ROUTINE_CREATE_METHOD,
        route = Route.ROUTINE_CREATE_GRAPH
    ) {

        routineCreateComposable(navController, Route.ROUTINE_CREATE_METHOD) { _, _ ->
            RoutineCreationMethodScreen(
                onBack = { navController.popBackStack() },
                onAiHandsOff = { navController.navigate(Route.ROUTINE_AI_HANDSOFF_SETUP) },
                onAiTogether = { navController.navigate(Route.ROUTINE_MANUAL_DAY_SELECT) }
            )
        }

        routineCreateComposable(
            navController,
            Route.ROUTINE_AI_HANDSOFF_SETUP
        ) { viewModel, state ->
            LaunchedEffect(viewModel) { viewModel.ensureLoaded() }
            state.condition?.let { condition ->
                AiHandsOffSetupScreen(
                    condition = condition,
                    onBack = { navController.popBackStack() },
                    onEditSchedule = { navController.navigate(Route.ROUTINE_SCHEDULE_CHANGE) },
                    onEditPlace = { navController.navigate(Route.ROUTINE_PLACE_CHANGE) },
                    onGenerate = {
                        if (viewModel.canRecommendWeeklyRoutine()) navController.navigate(Route.ROUTINE_AI_LOADING)
                    }
                )
            }
        }

        routineCreateComposable(navController, Route.ROUTINE_PLACE_CHANGE) { viewModel, state ->
            state.condition?.let { condition ->
                RoutinePlaceChangeScreen(
                    condition = condition,
                    savedGyms = state.savedGyms,
                    onBack = { navController.popBackStack() },
                    onDone = { updated ->
                        viewModel.updateCondition(updated)
                        navController.popBackStack()
                    }
                )
            }
        }

        routineCreateComposable(
            navController,
            Route.ROUTINE_SCHEDULE_CHANGE
        ) { viewModel, state ->
            state.condition?.let { condition ->
                RoutineScheduleChangeScreen(
                    condition = condition,
                    onBack = { navController.popBackStack() },
                    onDone = { updated ->
                        viewModel.updateCondition(updated)
                        navController.popBackStack()
                    }
                )
            }
        }

        routineCreateComposable(
            navController,
            Route.ROUTINE_AI_LOADING,
            onRecommendationReady = {
                navController.navigate(Route.ROUTINE_AI_RESULT) {
                    popUpTo(Route.ROUTINE_AI_LOADING) { inclusive = true }
                }
            },
            onLoadingFailed = { navController.popBackStack() }
        ) { viewModel, _ ->
            LaunchedEffect(viewModel) { viewModel.recommendWeeklyRoutine() }
            RoutineAiLoadingScreen()
        }

        routineCreateComposable(navController, Route.ROUTINE_AI_RESULT) { viewModel, state ->
            state.aiResult?.let { result ->
                RoutineAiResultScreen(
                    tags = result.tags,
                    summary = result.summary,
                    days = result.days,
                    onOpenDay = { day ->
                        viewModel.openPreview(day)
                        navController.navigate(Route.ROUTINE_AI_DAY_PREVIEW)
                    },
                    onUseRoutine = viewModel::saveRecommendedRoutine,
                    onWhy = { navController.navigate(Route.ROUTINE_AI_REASON) },
                    onRegenerate = {
                        navController.navigate(Route.ROUTINE_AI_LOADING) {
                            popUpTo(Route.ROUTINE_AI_RESULT) { inclusive = true }
                        }
                    }
                )
            }
        }

        routineCreateComposable(navController, Route.ROUTINE_AI_DAY_PREVIEW) { _, state ->
            state.aiResult?.dayDetails?.get(state.previewDay)?.let { detail ->
                RoutineDayPreviewScreen(
                    detail = detail,
                    onBack = { navController.popBackStack() }
                )
            }
        }

        routineCreateComposable(navController, Route.ROUTINE_AI_REASON) { _, state ->
            state.aiResult?.let { result ->
                RoutineAiReasonScreen(
                    referenceInfo = result.referenceInfo,
                    compositionReasons = result.compositionReasons,
                    dayReasons = result.dayReasons,
                    onBack = { navController.popBackStack() },
                    onConfirm = { navController.popBackStack() }
                )
            }
        }

        routineCreateComposable(
            navController,
            Route.ROUTINE_MANUAL_DAY_SELECT
        ) { viewModel, state ->
            LaunchedEffect(viewModel) { viewModel.ensureLoaded() }
            // 날짜가 바뀌면 지난 요일도 다시 계산한다
            val today = rememberToday()
            ManualDaySelectionScreen(
                draft = state.draft,
                disabledDays = state.uncreatableDayLabels(today),
                isSaving = state.isSavingManualRoutine,
                onBack = { navController.popBackStack() },
                onDayClick = { day ->
                    viewModel.startEditingDay(day)
                    navController.navigate(Route.ROUTINE_MANUAL_EXERCISE_SELECT)
                },
                onOpenDay = { day ->
                    viewModel.openDay(day)
                    navController.navigate(Route.ROUTINE_MANUAL_DAY_DETAIL)
                },
                // AI에게 맡기기의 분석 화면을 거치지 않고 이 화면에서 저장한다. 저장되면 나의 루틴으로 돌아간다
                onSave = viewModel::saveManualRoutine
            )
        }

        routineCreateComposable(
            navController,
            Route.ROUTINE_MANUAL_EXERCISE_SELECT
        ) { viewModel, state ->
            // 운동 장소를 불러온 뒤에 그 장소에서 할 수 있는 운동을 불러온다
            LaunchedEffect(state.condition) { viewModel.loadAvailableExercises() }
            ManualExerciseSelectionScreen(
                exercises = state.searchableExercises,
                initialSelected = state.selectedExerciseNames,
                onBack = { navController.popBackStack() },
                onAiRecommend = { navController.navigate(Route.ROUTINE_MANUAL_AI_LOADING) },
                onNext = { exercises ->
                    viewModel.configureExercises(exercises)
                    navController.navigate(Route.ROUTINE_EXERCISE_CONFIG)
                }
            )
        }

        // AI 추천이 끝나면 추천 운동이 선택된 검색 화면으로 돌아간다
        routineCreateComposable(
            navController,
            Route.ROUTINE_MANUAL_AI_LOADING,
            onAiExercisesReady = {
                navController.navigate(Route.ROUTINE_MANUAL_EXERCISE_SELECT) {
                    popUpTo(Route.ROUTINE_MANUAL_EXERCISE_SELECT) { inclusive = true }
                }
            },
            onLoadingFailed = { navController.popBackStack() }
        ) { viewModel, _ ->
            LaunchedEffect(viewModel) { viewModel.recommendExercises() }
            RoutineAiLoadingScreen()
        }

        routineCreateComposable(
            navController,
            Route.ROUTINE_EXERCISE_CONFIG
        ) { viewModel, state ->
            ExerciseConfigurationScreen(
                settings = state.configSettings,
                recommendations = state.recommendations,
                onSettingChange = viewModel::onSettingChange,
                onBack = { navController.popBackStack() },
                onDone = {
                    if (viewModel.finishConfiguration()) {
                        navController.navigate(Route.ROUTINE_MANUAL_DAY_SELECT) {
                            popUpTo(Route.ROUTINE_MANUAL_DAY_SELECT) { inclusive = false }
                            launchSingleTop = true
                        }
                    }
                }
            )
        }

        routineCreateComposable(navController, Route.ROUTINE_MANUAL_DAY_DETAIL) { _, state ->
            ManualDayDetailScreen(
                dayLabel = state.editingDay,
                exercises = state.draft.days[state.editingDay].orEmpty(),
                onBack = { navController.popBackStack() }
            )
        }
    }
}

// routine/create 그래프 범위의 RoutineCreateViewModel과 화면 상태를 넘겨주는 목적지
// 루틴 저장이 끝나면 루틴 만들기 화면을 모두 닫고 나의 루틴으로 돌아간다
private fun NavGraphBuilder.routineCreateComposable(
    navController: NavHostController,
    route: String,
    onRecommendationReady: () -> Unit = {},
    onAiExercisesReady: () -> Unit = {},
    onLoadingFailed: () -> Unit = {},
    content: @Composable (RoutineCreateViewModel, RoutineCreateUiState) -> Unit
) {
    composable(route) { entry ->
        val graphEntry =
            remember(entry) { navController.getBackStackEntry(Route.ROUTINE_CREATE_GRAPH) }
        val viewModel: RoutineCreateViewModel = hiltViewModel(graphEntry)
        val state by viewModel.uiState.collectAsStateWithLifecycle()
        RoutineCreateEventEffect(
            viewModel,
            onRecommendationReady = onRecommendationReady,
            onAiExercisesReady = onAiExercisesReady,
            onSaved = {
                navController.navigate(Route.ROUTINE) {
                    popUpTo(Route.ROUTINE) { inclusive = false }
                }
            },
            onLoadingFailed = onLoadingFailed
        )
        content(viewModel, state)
    }
}

// 회원가입 단계 화면. 모든 단계가 그래프 범위의 SignupViewModel 하나에 입력값을 모은다
private fun NavGraphBuilder.signupGraph(navController: NavHostController) {
    navigation(startDestination = Route.SIGNUP_CREDENTIALS, route = Route.SIGNUP_GRAPH) {

        // 입력값 확인을 통과했을 때만 다음 화면으로 간다
        fun SignupViewModel.next(step: SignupStep, route: String) {
            if (validate(step)) navController.navigate(route)
        }

        signupComposable(navController, Route.SIGNUP_CREDENTIALS) { viewModel, state ->
            SignupIntroScreen(
                loginId = state.loginId,
                password = state.password,
                passwordConfirm = state.passwordConfirm,
                idCheck = state.idCheck,
                onLoginIdChange = viewModel::onLoginIdChange,
                onPasswordChange = viewModel::onPasswordChange,
                onPasswordConfirmChange = viewModel::onPasswordConfirmChange,
                onCheckDuplicateId = viewModel::checkLoginId,
                onBack = { navController.popBackStack() },
                onNext = { viewModel.next(SignupStep.Account, Route.AI_TRAINER_INTRO) }
            )
        }

        composable(Route.AI_TRAINER_INTRO) {
            AITrainerIntroScreen(
                onNext = { navController.navigate(Route.BASIC_BODY_INFO) }
            )
        }

        signupComposable(navController, Route.BASIC_BODY_INFO) { viewModel, state ->
            BasicBodyInfoScreen(
                gender = state.gender,
                age = state.age,
                height = state.height,
                weight = state.weight,
                onGenderSelect = viewModel::onGenderSelect,
                onAgeChange = viewModel::onAgeChange,
                onHeightChange = viewModel::onHeightChange,
                onWeightChange = viewModel::onWeightChange,
                onBack = { navController.popBackStack() },
                onNext = { viewModel.next(SignupStep.BasicInfo, Route.OPTIONAL_BODY_INFO) }
            )
        }

        signupComposable(navController, Route.OPTIONAL_BODY_INFO) { viewModel, state ->
            OptionalBodyInfoScreen(
                muscleMass = state.skeletalMuscleMass,
                bodyFatPercent = state.bodyFatPercentage,
                bodyFatMass = state.bodyFatMass,
                onMuscleMassChange = viewModel::onSkeletalMuscleMassChange,
                onBodyFatPercentChange = viewModel::onBodyFatPercentageChange,
                onBodyFatMassChange = viewModel::onBodyFatMassChange,
                onBack = { navController.popBackStack() },
                onNext = {
                    viewModel.next(
                        SignupStep.OptionalBodyInfo,
                        Route.EXERCISE_EXPERIENCE
                    )
                },
                onSkip = {
                    viewModel.skipOptionalBodyInfo()
                    navController.navigate(Route.EXERCISE_EXPERIENCE)
                }
            )
        }

        signupComposable(navController, Route.EXERCISE_EXPERIENCE) { viewModel, state ->
            ExerciseExperienceScreen(
                selectedExperience = state.exerciseLevel,
                selectedStatus = state.currentStatus,
                onExperienceSelect = viewModel::onExerciseLevelSelect,
                onStatusSelect = viewModel::onCurrentStatusSelect,
                onBack = { navController.popBackStack() },
                onNext = { viewModel.next(SignupStep.Experience, Route.WORKOUT_GOAL) }
            )
        }

        signupComposable(navController, Route.WORKOUT_GOAL) { viewModel, state ->
            WorkoutGoalScreen(
                selectedGoal = state.primaryGoal,
                onGoalSelect = viewModel::onPrimaryGoalSelect,
                onBack = { navController.popBackStack() },
                onNext = { viewModel.next(SignupStep.Goal, Route.WORKOUT_METHOD) }
            )
        }

        signupComposable(navController, Route.WORKOUT_METHOD) { viewModel, state ->
            WorkoutMethodScreen(
                goal = state.primaryGoal,
                selectedStrategy = state.goalStrategy,
                onStrategySelect = viewModel::onGoalStrategySelect,
                onBack = { navController.popBackStack() },
                onNext = { viewModel.next(SignupStep.Method, Route.WORKOUT_SCHEDULE) }
            )
        }

        signupComposable(navController, Route.WORKOUT_SCHEDULE) { viewModel, state ->
            WorkoutScheduleScreen(
                selectedDays = state.availableDays,
                selectedDuration = state.durationLabel,
                onDayToggle = viewModel::onDayToggle,
                onDurationSelect = viewModel::onDurationSelect,
                onBack = { navController.popBackStack() },
                onNext = { viewModel.next(SignupStep.Schedule, Route.WORKOUT_ENVIRONMENT) }
            )
        }

        signupComposable(navController, Route.WORKOUT_ENVIRONMENT) { viewModel, state ->
            WorkoutEnvironmentScreen(
                selectedEnv = when (state.location) {
                    ExerciseLocation.GYM -> ENV_GYM
                    ExerciseLocation.HOME -> ENV_HOME
                    ExerciseLocation.OUTDOOR -> ENV_OUTDOOR
                    null -> null
                },
                gymName = state.gymName,
                onEnvSelect = viewModel::onLocationSelect,
                onGymNameChange = viewModel::onGymNameChange,
                onBack = { navController.popBackStack() },
                onNext = {
                    val route = when (state.location) {
                        ExerciseLocation.GYM -> Route.GYM_EQUIPMENT
                        ExerciseLocation.HOME -> Route.HOME_EQUIPMENT
                        else -> Route.OUTDOOR_EQUIPMENT
                    }
                    viewModel.next(SignupStep.Place, route)
                }
            )
        }

        signupComposable(navController, Route.GYM_EQUIPMENT) { viewModel, state ->
            GymEquipmentScreen(
                equipments = state.equipments[ExerciseLocation.GYM].orEmpty(),
                selectedCodes = state.selectedEquipmentCodes,
                isLoading = state.isEquipmentLoading,
                onToggle = viewModel::onEquipmentToggle,
                onRetry = viewModel::retryEquipments,
                onBack = { navController.popBackStack() },
                onNext = { viewModel.next(SignupStep.Equipment, Route.EXERCISE_RESTRICTIONS) }
            )
        }

        signupComposable(navController, Route.HOME_EQUIPMENT) { viewModel, state ->
            HomeEquipmentScreen(
                equipments = state.equipments[ExerciseLocation.HOME].orEmpty(),
                selectedCodes = state.selectedEquipmentCodes,
                isLoading = state.isEquipmentLoading,
                onToggle = viewModel::onEquipmentToggle,
                onRetry = viewModel::retryEquipments,
                onBack = { navController.popBackStack() },
                onNext = { viewModel.next(SignupStep.Equipment, Route.EXERCISE_RESTRICTIONS) }
            )
        }

        signupComposable(navController, Route.OUTDOOR_EQUIPMENT) { viewModel, state ->
            OutdoorEquipmentScreen(
                equipments = state.equipments[ExerciseLocation.OUTDOOR].orEmpty(),
                selectedCodes = state.selectedEquipmentCodes,
                isLoading = state.isEquipmentLoading,
                onToggle = viewModel::onEquipmentToggle,
                onRetry = viewModel::retryEquipments,
                onBack = { navController.popBackStack() },
                onNext = { viewModel.next(SignupStep.Equipment, Route.EXERCISE_RESTRICTIONS) }
            )
        }

        signupComposable(navController, Route.EXERCISE_RESTRICTIONS) { viewModel, state ->
            ExerciseRestrictionsScreen(
                hasConcern = state.hasConcern,
                selectedParts = state.avoidBodyAreas,
                avoidExercises = state.avoidExercises,
                onConcernToggle = viewModel::onConcernToggle,
                onPartToggle = viewModel::onBodyAreaToggle,
                onBack = { navController.popBackStack() },
                onAddExercise = { navController.navigate(Route.EXERCISE_SEARCH) },
                onRemoveExercise = viewModel::onAvoidExerciseRemove,
                onNext = { navController.navigate(Route.EXERCISE_ABILITY) }
            )
        }

        signupComposable(navController, Route.EXERCISE_SEARCH) { viewModel, state ->
            ExerciseSearchScreen(
                exercises = state.searchableExercises,
                initialSelected = state.avoidExercises,
                onBack = { navController.popBackStack() },
                onConfirm = { selected ->
                    viewModel.onAvoidExercisesChange(selected)
                    navController.popBackStack()
                }
            )
        }

        // 회원가입 마지막 단계. 가입 + 자동 로그인이 끝나면 홈으로 가고 로그인 / 회원가입 화면은 스택에서 지운다
        signupComposable(
            navController,
            Route.EXERCISE_ABILITY,
            onCompleted = {
                navController.navigate(Route.HOME) {
                    popUpTo(Route.LOGIN) { inclusive = true }
                }
            },
            onNeedLogin = { navController.popBackStack(Route.LOGIN, inclusive = false) }
        ) { viewModel, state ->
            ExerciseAbilityScreen(
                records = state.recordItems,
                isSubmitting = state.isSubmitting,
                onRecordChange = viewModel::onRecordChange,
                onBack = { navController.popBackStack() },
                onAddRecord = { navController.navigate(Route.EXERCISE_RECORD_SEARCH) },
                onComplete = { viewModel.submit(skipRecords = false) },
                onSkip = { viewModel.submit(skipRecords = true) }
            )
        }

        signupComposable(navController, Route.EXERCISE_RECORD_SEARCH) { viewModel, state ->
            ExerciseSearchScreen(
                exercises = state.searchableExercises,
                initialSelected = state.recordExercises,
                onBack = { navController.popBackStack() },
                onConfirm = { selected ->
                    viewModel.onRecordExercisesChange(selected)
                    navController.popBackStack()
                }
            )
        }
    }
}

// signup 그래프 범위의 SignupViewModel과 화면 상태를 넘겨주는 목적지
private fun NavGraphBuilder.signupComposable(
    navController: NavHostController,
    route: String,
    onCompleted: () -> Unit = {},
    onNeedLogin: () -> Unit = {},
    content: @Composable (SignupViewModel, SignupUiState) -> Unit
) {
    composable(route) { entry ->
        val graphEntry = remember(entry) { navController.getBackStackEntry(Route.SIGNUP_GRAPH) }
        val viewModel: SignupViewModel = hiltViewModel(graphEntry)
        val state by viewModel.uiState.collectAsStateWithLifecycle()
        SignupEventEffect(viewModel, onCompleted = onCompleted, onNeedLogin = onNeedLogin)
        content(viewModel, state)
    }
}

// 하단 탭 이동. 같은 탭이 여러 번 쌓이지 않게 하고, 탭별 화면 상태를 유지 / 복원한다
// 홈은 백스택 루트라서, 저장/복원을 쓰면 직전 탭 스택이 그대로 복원돼 홈으로 돌아오지 않는다
private fun NavHostController.navigateToTab(route: String) {
    if (route == Route.HOME) {
        popBackStack(Route.HOME, inclusive = false)
        return
    }
    navigate(route) {
        launchSingleTop = true
        popUpTo(Route.HOME) { saveState = true }
        restoreState = true
    }
}

private fun NavGraphBuilder.myPageComposable(
    navController: NavHostController,
    route: String,
    content: @Composable (
        MyPageViewModel,
        MyPageUiState
    ) -> Unit
) {
    composable(route) { entry ->

        val ownerEntry = remember(entry) {

            val previousEntry =
                navController.previousBackStackEntry

            if (
                previousEntry?.destination?.route ==
                Route.WORKOUT_LOCATION
            ) {
                entry
            } else {
                try {
                    navController.getBackStackEntry(
                        Route.MYPAGE
                    )
                } catch (_: IllegalArgumentException) {
                    entry
                }
            }
        }

        val viewModel: MyPageViewModel =
            hiltViewModel(ownerEntry)

        val state by viewModel.uiState
            .collectAsStateWithLifecycle()

        LaunchedEffect(state.isSessionEnded) {
            if (state.isSessionEnded) {
                navController.navigate(Route.LOGIN) {
                    popUpTo(navController.graph.id) {
                        inclusive = true
                    }
                    launchSingleTop = true
                }
            }
        }

        content(viewModel, state)
    }
}


// AI 추천 중 고른 변경사항을 다음 운동에 적용하는 요청. 직접 선택 모드에서 바꿀 게 없으면 null (바로 홈으로)
private fun adjustmentRequest(
    recommendation: WorkoutAdjustmentRecommendation,
    selectedItems: List<NextWorkoutAdjustmentItem>,
    isAutoApply: Boolean
): ApplyWorkoutAdjustments? {
    val selectedIds = selectedItems.map { it.id }.toSet()
    val changes = recommendation.exercises.mapIndexed { index, exercise ->
        index + 1 in selectedIds &&
            (isAutoApply || exercise.current != exercise.recommended)
    }
    if (!isAutoApply && changes.none { it }) return null
    return ApplyWorkoutAdjustments(
        exercises = recommendation.exercises.mapIndexed { index, exercise ->
            ApplyWorkoutAdjustmentExercise(
                exerciseId = exercise.exerciseId,
                weightKg = exercise.recommended.weightKg,
                reps = exercise.recommended.reps,
                setCount = exercise.recommended.setCount,
                durationSeconds = exercise.recommended.durationSeconds,
                apply = changes[index]
            )
        }
    )
}
