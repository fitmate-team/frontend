package com.fitmate.app.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fitmate.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

// 자동 로그인: 저장된 로그인 정보로 시작 화면을 정하고, 로그인이 풀리면 알린다
@HiltViewModel
class SessionViewModel @Inject constructor(
    authRepository: AuthRepository
) : ViewModel() {

    // 확인 전에는 null
    val isLoggedIn: StateFlow<Boolean?> = authRepository.observeLoggedIn()
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)
}
