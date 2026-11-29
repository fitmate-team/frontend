package com.fitmate.domain.repository

import com.fitmate.domain.model.SignUpForm

interface AuthRepository {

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