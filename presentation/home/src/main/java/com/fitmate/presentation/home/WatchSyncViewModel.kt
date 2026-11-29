package com.fitmate.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fitmate.domain.model.WatchSession
import com.fitmate.domain.repository.WatchRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

// 2.2 워치 기록 동기화. 앱을 쓰는 동안 워치에서 운동이 끝나면 결과 화면을 연다
@HiltViewModel
class WatchSyncViewModel @Inject constructor(
    repository: WatchRepository
) : ViewModel() {

    init {
        // 서버에 못 올리고 남은 워치 운동이 있으면 앱을 열 때 다시 올린다
        viewModelScope.launch { repository.uploadPendingSessions() }
    }

    private val latest: Flow<WatchSession?> = repository.observeLatestFinishedSession()

    // 결과 화면에 보여줄 가장 최근 워치 운동
    val latestSession: StateFlow<WatchSession?> = latest
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    // 새로 끝난 워치 운동이 들어올 때마다. 앱을 열기 전에 받아둔 기록은 알리지 않는다
    val finishedEvents: SharedFlow<WatchSession> = latest
        .distinctUntilChanged { old, new -> old?.sessionId == new?.sessionId }
        .drop(1)
        .filterNotNull()
        .shareIn(viewModelScope, SharingStarted.Eagerly)
}

val WatchSession.completedSetCount: Int get() = exercises.sumOf { it.completedSets }
