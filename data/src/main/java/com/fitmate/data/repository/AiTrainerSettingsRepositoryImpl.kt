package com.fitmate.data.repository

import com.fitmate.data.local.AiTrainerSettingsStorage
import com.fitmate.domain.model.AiTrainerSettings
import com.fitmate.domain.repository.AiTrainerSettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class AiTrainerSettingsRepositoryImpl @Inject constructor(
    private val storage: AiTrainerSettingsStorage
) : AiTrainerSettingsRepository {

    override fun observeSettings(
        memberId: Long
    ): Flow<AiTrainerSettings> {
        return storage.observeSettings(memberId)
    }

    override suspend fun setRoutineAdjustmentEnabled(
        memberId: Long,
        enabled: Boolean
    ) {
        storage.setRoutineAdjustmentEnabled(
            memberId,
            enabled
        )
    }

    override suspend fun setDifficultyQuestionEnabled(
        memberId: Long,
        enabled: Boolean
    ) {
        storage.setDifficultyQuestionEnabled(
            memberId,
            enabled
        )
    }

    override suspend fun setRecommendationReasonEnabled(
        memberId: Long,
        enabled: Boolean
    ) {
        storage.setRecommendationReasonEnabled(
            memberId,
            enabled
        )
    }

    override suspend fun setAutoApplyEnabled(
        memberId: Long,
        enabled: Boolean
    ) {
        storage.setAutoApplyEnabled(
            memberId,
            enabled
        )
    }

    override suspend fun clearSettings(
        memberId: Long
    ) {
        storage.clearSettings(memberId)
    }
}