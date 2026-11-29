package com.fitmate.data.repository

import com.fitmate.data.local.IntegrationSettingsStorage
import com.fitmate.domain.model.IntegrationSettings
import com.fitmate.domain.repository.IntegrationSettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class IntegrationSettingsRepositoryImpl @Inject constructor(
    private val storage: IntegrationSettingsStorage
) : IntegrationSettingsRepository {

    override fun observeSettings(
        memberId: Long
    ): Flow<IntegrationSettings> {

        return storage.observeSettings(memberId)
    }

    override suspend fun setWatchEnabled(
        memberId: Long,
        enabled: Boolean
    ) {

        storage.setWatchEnabled(
            memberId = memberId,
            enabled = enabled
        )
    }

    override suspend fun clearSettings(
        memberId: Long
    ) {

        storage.clearSettings(memberId)
    }
}