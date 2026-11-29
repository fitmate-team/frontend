package com.fitmate.domain.repository

import com.fitmate.domain.model.ExerciseLocation
import com.fitmate.domain.model.MemberInfo
import com.fitmate.domain.model.MemberWorkoutEnvironment
import com.fitmate.domain.model.MemberWorkoutEnvironments
import com.fitmate.domain.model.UpdateMemberProfile

interface MemberRepository {

    // 회원 정보 조회
    suspend fun getMyInfo(): Result<MemberInfo>

    // 회원 프로필 수정
    suspend fun updateProfile(
        profile: UpdateMemberProfile
    ): Result<MemberInfo>

    // 회원 탈퇴
    suspend fun deleteMe(): Result<Unit>

    // 운동 환경 조회
    suspend fun getWorkoutEnvironments(): Result<MemberWorkoutEnvironments>

    // 운동 환경 수정
    suspend fun updateWorkoutEnvironment(
        environmentId: Long,
        gymName: String?,
        equipmentCodes: List<String>
    ): Result<MemberWorkoutEnvironment>

    // 기본 운동 장소 변경
    suspend fun updatePrimaryLocation(
        location: ExerciseLocation
    ): Result<Unit>

    // 헬스장 추가
    suspend fun addGym(
        gymName: String,
        equipmentCodes: List<String>
    ): Result<MemberWorkoutEnvironment>
}