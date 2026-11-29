package com.fitmate.domain.repository

import com.fitmate.domain.model.IntegrationSettings
import kotlinx.coroutines.flow.Flow

interface IntegrationSettingsRepository {

    fun observeSettings(
        memberId: Long
    ): Flow<IntegrationSettings>

    suspend fun setWatchEnabled(
        memberId: Long,
        enabled: Boolean
    )

    suspend fun clearSettings(
        memberId: Long
    )
}