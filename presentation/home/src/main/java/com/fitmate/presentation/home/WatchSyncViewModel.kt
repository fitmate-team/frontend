package com.fitmate.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fitmate.domain.model.WatchSession
import com.fitmate.domain.repository.WatchRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

// 운동 마무리 흐름(난이도 → 신체 기록 → 분석 → 다음 운동 조정)에서 워치 운동을 저장하는 상태
data class WatchDifficultyUiState(
    val isSubmitting: Boolean = false,
    // 저장된 서버 운동 기록 ID
    val savedRecordId: Long? = null,
    val errorMessage: String? = null
)

// 2.2 워치 기록 동기화. 워치에서 운동이 끝나면 결과 화면 → 휴대폰 운동과 같은 마무리 흐름을 거쳐 서버에 저장한다
@HiltViewModel
class WatchSyncViewModel @Inject constructor(
    private val repository: WatchRepository
) : ViewModel() {

    init {
        // 난이도까지 골랐는데 서버에 못 올리고 남은 워치 운동이 있으면 앱을 열 때 다시 올린다
        viewModelScope.launch { repository.uploadPendingSessions() }
    }

    private val latest: Flow<WatchSession?> = repository.observeLatestFinishedSession()

    // 결과 화면에 보여줄 가장 최근 워치 운동
    val latestSession: StateFlow<WatchSession?> = latest
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    // 난이도를 골라야 하는 워치 운동이 생길 때마다 (운동마다 한 번).
    // 앱이 꺼져 있을 때 끝난 운동도 앱을 열면 알려준다
    val finishedEvents: SharedFlow<WatchSession> = latest
        .filterNotNull()
        .filter { it.awaitingDifficulty }
        .distinctUntilChangedBy { it.sessionId }
        .shareIn(viewModelScope, SharingStarted.Eagerly)

    private val _difficultyState = MutableStateFlow(WatchDifficultyUiState())
    val difficultyState: StateFlow<WatchDifficultyUiState> = _difficultyState.asStateFlow()

    // 저장할 워치 운동 (마무리 흐름을 시작할 때 정한다)
    private var targetSessionId: String? = null

    // 가장 최근 워치 운동으로 마무리 흐름을 새로 시작한다
    fun startCompletion() {
        targetSessionId = latestSession.value?.sessionId
        _difficultyState.value = WatchDifficultyUiState()
    }

    // 고른 체감 난이도(서버 값)로 워치 운동을 저장한다
    fun submitDifficulty(perceivedDifficulty: String) {
        val state = _difficultyState.value
        if (state.isSubmitting || state.savedRecordId != null) return
        val sessionId = targetSessionId ?: run {
            _difficultyState.update { it.copy(errorMessage = "워치 운동 기록을 찾을 수 없어요.") }
            return
        }
        _difficultyState.value = WatchDifficultyUiState(isSubmitting = true)
        viewModelScope.launch {
            repository.submitDifficulty(sessionId, perceivedDifficulty)
                .onSuccess { recordId ->
                    _difficultyState.value = WatchDifficultyUiState(savedRecordId = recordId)
                }
                .onFailure {
                    _difficultyState.value = WatchDifficultyUiState(
                        errorMessage = "운동 기록을 저장하지 못했어요. 잠시 후 다시 시도해주세요."
                    )
                }
        }
    }
}

val WatchSession.completedSetCount: Int get() = exercises.sumOf { it.completedSets }
