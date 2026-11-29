package com.fitmate.presentation.home

import android.widget.Toast
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fitmate.domain.model.HomeSummary
import com.fitmate.domain.model.HomeTodayWorkout
import com.fitmate.domain.model.WatchOpenResult
import com.fitmate.domain.repository.RoutineRepository
import com.fitmate.domain.repository.WatchRepository
import com.fitmate.domain.repository.MemberRepository
import com.fitmate.domain.repository.IntegrationSettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import javax.inject.Inject

private val WeekDayLabels =
    listOf("월", "화", "수", "목", "금", "토", "일")

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val routineRepository: RoutineRepository,
    private val watchRepository: WatchRepository,
    private val memberRepository: MemberRepository,
    private val integrationSettingsRepository: IntegrationSettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        HomeUiState(
            weekly = null,
            today = TodayWorkout.None,
            isLoading = true
        )
    )

    val uiState: StateFlow<HomeUiState> =
        _uiState.asStateFlow()

    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    private var integrationSettingsJob: Job? = null

    // 홈에 들어올 때마다 다시 불러온다
    fun refresh() {

        observeIntegrationSettings()

        viewModelScope.launch {
            routineRepository.getHomeSummary()
                .onSuccess { summary ->

                    _uiState.update { currentState ->
                        summary.toUiState().copy(
                            watchEnabled = currentState.watchEnabled
                        )
                    }
                }
                .onFailure { error ->

                    _uiState.update {
                        it.copy(isLoading = false)
                    }

                    _messages.send(
                        error.message
                            ?: "홈 정보를 불러오지 못했어요."
                    )
                }
        }
    }

    // 현재 회원의 워치 연동 설정 감지
    private fun observeIntegrationSettings() {

        integrationSettingsJob?.cancel()

        _uiState.update {
            it.copy(watchEnabled = false)
        }

        integrationSettingsJob = viewModelScope.launch {

            try {

                val member = memberRepository
                    .getMyInfo()
                    .getOrThrow()

                integrationSettingsRepository
                    .observeSettings(member.id.toLong())
                    .collect { settings ->

                        _uiState.update {
                            it.copy(
                                watchEnabled = settings.watchEnabled
                            )
                        }
                    }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                Log.w(
                    "HomeViewModel",
                    "워치 연동 설정 조회 실패",
                    e
                )

                _uiState.update {
                    it.copy(watchEnabled = false)
                }
            }
        }
    }

    // 워치로 오늘 운동 시작하기
    fun startWorkoutOnWatch() {

        if (!_uiState.value.watchEnabled) return

        viewModelScope.launch {

            val message = when (
                watchRepository.openWorkoutOnWatch()
            ) {

                WatchOpenResult.OPENED ->
                    "워치에서 오늘 운동을 시작해주세요."

                WatchOpenResult.NO_WATCH ->
                    "연결된 갤럭시 워치가 없어요.\n워치를 먼저 연결해주세요."

                WatchOpenResult.NO_WATCH_APP ->
                    "워치에 FitMate 앱이 없어요.\n워치에 앱을 설치해주세요."

                WatchOpenResult.FAILED ->
                    "워치와 연결하지 못했어요.\n잠시 후 다시 시도해주세요."

                WatchOpenResult.DISABLED ->
                    "마이페이지 > 앱 설정에서 워치 연동을 켜주세요."
            }

            _messages.send(message)
        }
    }
}

@Composable
fun HomeMessageEffect(viewModel: HomeViewModel) {

    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.messages.collect {
            Toast.makeText(
                context,
                it,
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}

private fun HomeSummary.toUiState(): HomeUiState {

    if (!hasWeeklyRoutine) {
        return HomeUiState(
            weekly = null,
            today = TodayWorkout.None
        )
    }

    return HomeUiState(
        weekly = WeeklyProgress(
            doneCount = completedWorkoutCount,
            goalCount = targetWorkoutCount,
            streakDays = consecutiveWorkoutDays
        ),
        today = today?.toPlanned()
            ?: TodayWorkout.RestDay
    )
}

private fun HomeTodayWorkout.toPlanned() =
    TodayWorkout.Planned(
        title = title,
        dateLabel = "${date.monthValue}월 ${date.dayOfMonth}일 (${WeekDayLabels[date.dayOfWeek.ordinal]})",

        exerciseSummary = if (exerciseNames.size <= 3) {
            exerciseNames.joinToString(", ")
        } else {
            "${exerciseNames.take(3).joinToString(", ")} 외 ${exerciseNames.size - 3}종"
        },

        durationMinutes = estimatedMinutes,
        exerciseCount = exerciseNames.size,
        restSeconds = averageRestSeconds,
        completed = completed
    )