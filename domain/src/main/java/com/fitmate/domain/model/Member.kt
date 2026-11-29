package com.fitmate.domain.model

// 회원 정보
data class MemberInfo(
    val height: Double,
    val weight: Double?,
    val exerciseLevel: ExerciseLevel,
    val primaryGoal: PrimaryGoal,
    val goalStrategy: GoalStrategy,
    val sessionMinutes: Int,
    val availableDays: Set<WorkoutDay>,
    val exerciseLocation: ExerciseLocation,

    val id: Long,
    val loginId: String,
    val gender: Gender,
    val age: Int,
    val currentExerciseStatus: CurrentExerciseStatus,
    val weeklyFrequency: Int,
    val avoidBodyAreas: Set<BodyArea> = emptySet(),
    val excludedExerciseCodes: Set<String> = emptySet(),
    val skeletalMuscleMass: Double? = null,
    val bodyFatPercentage: Double? = null,
    val bodyFatMass: Double? = null
)

// 회원 프로필 수정
data class UpdateMemberProfile(
    val gender: Gender,
    val age: Int,
    val height: Double,
    val exerciseLevel: ExerciseLevel,
    val currentExerciseStatus: CurrentExerciseStatus,
    val primaryGoal: PrimaryGoal,
    val goalStrategy: GoalStrategy,
    val sessionMinutes: Int,
    val availableDays: Set<WorkoutDay>,
    val avoidBodyAreas: Set<BodyArea>,
    val excludedExerciseCodes: Set<String>
)

// 기존 회원 정보를 프로필 수정 모델로 변환
fun MemberInfo.toUpdateProfile(): UpdateMemberProfile {
    return UpdateMemberProfile(
        gender = gender,
        age = age,
        height = height,
        exerciseLevel = exerciseLevel,
        currentExerciseStatus = currentExerciseStatus,
        primaryGoal = primaryGoal,
        goalStrategy = goalStrategy,
        sessionMinutes = sessionMinutes,
        availableDays = availableDays,
        avoidBodyAreas = avoidBodyAreas,
        excludedExerciseCodes = excludedExerciseCodes
    )
}

// 회원 프로필에서 등록한 운동 환경
data class MemberWorkoutEnvironment(
    val id: Long,
    val location: ExerciseLocation,
    val gymName: String?,
    val equipmentCodes: List<String>
)

// 회원의 기본 운동 장소 및 등록 환경 목록
data class MemberWorkoutEnvironments(
    val primaryLocation: ExerciseLocation,
    val environments: List<MemberWorkoutEnvironment>
)