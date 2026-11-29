package com.fitmate.data.repository

import com.fitmate.data.remote.api.MemberApi
import com.fitmate.data.remote.apiCall
import com.fitmate.data.remote.dto.*
import com.fitmate.data.remote.toEnumOrNull
import com.fitmate.domain.model.*
import com.fitmate.domain.repository.MemberRepository
import javax.inject.Inject

class MemberRepositoryImpl @Inject constructor(
    private val memberApi: MemberApi
) : MemberRepository {

    // 회원 정보 조회
    override suspend fun getMyInfo(): Result<MemberInfo> = apiCall {
        memberApi.getMe().toDomain()
    }

    // 회원 프로필 수정
    override suspend fun updateProfile(
        profile: UpdateMemberProfile
    ): Result<MemberInfo> = apiCall {
        memberApi.updateProfile(profile.toDto()).toDomain()
    }

    // 회원 탈퇴
    override suspend fun deleteMe(): Result<Unit> = apiCall {
        memberApi.deleteMe()
    }

    // 운동 환경 조회
    override suspend fun getWorkoutEnvironments():
            Result<MemberWorkoutEnvironments> = apiCall {

        val response = memberApi.getWorkoutEnvironments()

        MemberWorkoutEnvironments(
            primaryLocation = response.primaryLocation
                .toEnumOrNull<ExerciseLocation>()
                ?: ExerciseLocation.GYM,

            environments = response.environments.mapNotNull {
                it.toDomain()
            }
        )
    }

    // 운동 환경 수정
    override suspend fun updateWorkoutEnvironment(
        environmentId: Long,
        gymName: String?,
        equipmentCodes: List<String>
    ): Result<MemberWorkoutEnvironment> = apiCall {

        val request = UpdateWorkoutEnvironmentRequestDto(
            gymName = gymName,
            equipmentCodes = equipmentCodes
        )

        checkNotNull(
            memberApi.updateWorkoutEnvironment(
                environmentId = environmentId,
                request = request
            ).toDomain()
        )
    }

    // 기본 운동 장소 변경
    override suspend fun updatePrimaryLocation(
        location: ExerciseLocation
    ): Result<Unit> = apiCall {

        memberApi.updatePrimaryLocation(
            UpdatePrimaryLocationRequestDto(
                location = location.name
            )
        )
    }

    // 헬스장 추가
    override suspend fun addGym(
        gymName: String,
        equipmentCodes: List<String>
    ): Result<MemberWorkoutEnvironment> = apiCall {

        val request = AddGymRequestDto(
            gymName = gymName,
            equipmentCodes = equipmentCodes
        )

        checkNotNull(
            memberApi.addGym(request).toDomain()
        )
    }
}

// 회원 응답 DTO -> Domain
private fun MemberResponseDto.toDomain(): MemberInfo {
    return MemberInfo(
        height = height,
        weight = weight,

        exerciseLevel = checkNotNull(
            exerciseLevel.toEnumOrNull<ExerciseLevel>()
        ),

        primaryGoal = checkNotNull(
            primaryGoal.toEnumOrNull<PrimaryGoal>()
        ),

        goalStrategy = checkNotNull(
            goalStrategy.toEnumOrNull<GoalStrategy>()
        ),

        sessionMinutes = sessionMinutes,

        availableDays = availableDays.mapNotNull {
            it.toEnumOrNull<WorkoutDay>()
        }.toSet(),

        exerciseLocation = checkNotNull(
            exerciseLocation.toEnumOrNull<ExerciseLocation>()
        ),

        id = id,
        loginId = loginId,

        gender = checkNotNull(
            gender.toEnumOrNull<Gender>()
        ),

        age = age,

        currentExerciseStatus = checkNotNull(
            currentExerciseStatus
                .toEnumOrNull<CurrentExerciseStatus>()
        ),

        weeklyFrequency = weeklyFrequency,

        avoidBodyAreas = avoidBodyAreas.map {
            checkNotNull(it.toEnumOrNull<BodyArea>())
        }.toSet(),

        excludedExerciseCodes = excludedExerciseCodes.toSet(),

        skeletalMuscleMass = skeletalMuscleMass,
        bodyFatPercentage = bodyFatPercentage,
        bodyFatMass = bodyFatMass
    )
}

// 회원 프로필 수정 Domain -> Request DTO
private fun UpdateMemberProfile.toDto():
        UpdateMemberProfileRequestDto {

    return UpdateMemberProfileRequestDto(
        gender = gender.name,
        age = age,
        height = height,
        exerciseLevel = exerciseLevel.name,
        currentExerciseStatus = currentExerciseStatus.name,
        primaryGoal = primaryGoal.name,
        goalStrategy = goalStrategy.name,
        sessionMinutes = sessionMinutes,

        availableDays = availableDays.sorted().map {
            it.name
        },

        avoidBodyAreas = avoidBodyAreas.map {
            it.name
        },

        excludedExerciseCodes = excludedExerciseCodes.toList()
    )
}

// 운동 환경 응답 DTO -> Domain
private fun WorkoutEnvironmentResponseDto.toDomain():
        MemberWorkoutEnvironment? {

    return MemberWorkoutEnvironment(
        id = id,

        location = locationType
            .toEnumOrNull<ExerciseLocation>()
            ?: return null,

        gymName = gymName,
        equipmentCodes = equipmentCodes
    )
}