package com.fitmate.domain.repository

import com.fitmate.domain.model.SignUpForm
import kotlinx.coroutines.flow.Flow

interface AuthRepository {

    // 저장된 로그인 정보가 있는지 (자동 로그인). 로그아웃 / 토큰 재발급 실패로 지워지면 false가 된다
    fun observeLoggedIn(): Flow<Boolean>

    // 로그인 성공 시 토큰을 저장한다
    suspend fun login(
        loginId: String,
        password: String
    ): Result<Unit>

    // true면 사용 가능한 아이디
    suspend fun isLoginIdAvailable(
        loginId: String
    ): Result<Boolean>

    // 회원가입
    suspend fun signUp(
        form: SignUpForm
    ): Result<Unit>

    // 서버 로그아웃 및 로컬 토큰 삭제
    suspend fun logout(): Result<Unit>

    // 로컬 로그인 정보 삭제
    suspend fun clearSession(): Result<Unit>
}