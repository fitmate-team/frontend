package com.fitmate.data.remote.api

import com.fitmate.data.remote.dto.*
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface MemberApi {

    @GET("api/members/me")
    suspend fun getMe(): MemberResponseDto

    @PUT("api/members/profile")
    suspend fun updateProfile(
        @Body request: UpdateMemberProfileRequestDto
    ): MemberResponseDto

    @DELETE("api/members/me")
    suspend fun deleteMe()

    @GET("api/members/workout-environments")
    suspend fun getWorkoutEnvironments(): WorkoutEnvironmentListResponseDto

    @PATCH("api/members/workout-environments/{environmentId}")
    suspend fun updateWorkoutEnvironment(
        @Path("environmentId") environmentId: Long,
        @Body request: UpdateWorkoutEnvironmentRequestDto
    ): WorkoutEnvironmentResponseDto

    @PATCH("api/members/workout-environments/primary-location")
    suspend fun updatePrimaryLocation(
        @Body request: UpdatePrimaryLocationRequestDto
    )

    @POST("api/members/workout-environments/gyms")
    suspend fun addGym(
        @Body request: AddGymRequestDto
    ): WorkoutEnvironmentResponseDto
}