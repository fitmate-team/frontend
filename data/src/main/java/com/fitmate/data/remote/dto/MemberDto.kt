package com.fitmate.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class MemberResponseDto(
    val height: Double,
    val weight: Double? = null,
    val exerciseLevel: String,
    val primaryGoal: String,
    val goalStrategy: String,
    val sessionMinutes: Int,
    val availableDays: List<String> = emptyList(),
    val exerciseLocation: String,

    val id: Long,
    val loginId: String,
    val gender: String,
    val age: Int,
    val currentExerciseStatus: String,
    val weeklyFrequency: Int,
    val avoidBodyAreas: List<String> = emptyList(),
    val excludedExerciseCodes: List<String> = emptyList(),
    val skeletalMuscleMass: Double? = null,
    val bodyFatPercentage: Double? = null,
    val bodyFatMass: Double? = null
)

// 회원 프로필 수정
@Serializable
data class UpdateMemberProfileRequestDto(
    val gender: String,
    val age: Int,
    val height: Double,
    val exerciseLevel: String,
    val currentExerciseStatus: String,
    val primaryGoal: String,
    val goalStrategy: String,
    val sessionMinutes: Int,
    val availableDays: List<String>,
    val avoidBodyAreas: List<String>,
    val excludedExerciseCodes: List<String>
)

// 개별 운동 환경
@Serializable
data class WorkoutEnvironmentResponseDto(
    val id: Long,
    val gymName: String? = null,
    val locationType: String,
    val equipmentCodes: List<String> = emptyList()
)

// 전체 운동 환경
@Serializable
data class WorkoutEnvironmentListResponseDto(
    val primaryLocation: String,
    val environments: List<WorkoutEnvironmentResponseDto> = emptyList()
)

// 운동 환경 수정
@Serializable
data class UpdateWorkoutEnvironmentRequestDto(
    val gymName: String? = null,
    val equipmentCodes: List<String>
)

// 기본 운동 장소 변경
@Serializable
data class UpdatePrimaryLocationRequestDto(
    val location: String
)

// 헬스장 추가
@Serializable
data class AddGymRequestDto(
    val gymName: String,
    val equipmentCodes: List<String>
)