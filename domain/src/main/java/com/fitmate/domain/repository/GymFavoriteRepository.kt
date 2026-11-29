package com.fitmate.domain.repository

import kotlinx.coroutines.flow.Flow

interface GymFavoriteRepository {

    // 회원별 즐겨찾기 헬스장 조회
    fun observeFavorites(memberId: Long): Flow<Set<Long>>

    // 즐겨찾기 등록 및 해제
    suspend fun toggleFavorite(
        memberId: Long,
        gymId: Long
    )

    // 회원 탈퇴 시 즐겨찾기 삭제
    suspend fun clearFavorites(memberId: Long)
}