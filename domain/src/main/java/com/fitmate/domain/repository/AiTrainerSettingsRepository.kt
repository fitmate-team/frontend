package com.fitmate.domain.repository

import com.fitmate.domain.model.AiTrainerSettings
import kotlinx.coroutines.flow.Flow

interface AiTrainerSettingsRepository {

    fun observeSettings(
        memberId: Long
    ): Flow<AiTrainerSettings>

    suspend fun setRoutineAdjustmentEnabled(
        memberId: Long,
        enabled: Boolean
    )

    suspend fun setDifficultyQuestionEnabled(
        memberId: Long,
        enabled: Boolean
    )

    suspend fun setRecommendationReasonEnabled(
        memberId: Long,
        enabled: Boolean
    )

    suspend fun setAutoApplyEnabled(
        memberId: Long,
        enabled: Boolean
    )

    suspend fun clearSettings(
        memberId: Long
    )
}