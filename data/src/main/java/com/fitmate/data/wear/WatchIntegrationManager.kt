package com.fitmate.data.wear

import com.fitmate.domain.repository.IntegrationSettingsRepository
import com.fitmate.domain.repository.MemberRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WatchIntegrationManager @Inject constructor(
    private val memberRepository: MemberRepository,
    private val integrationSettingsRepository:
    IntegrationSettingsRepository
) {

    suspend fun isEnabled(): Boolean {
        return try {

            val member = memberRepository
                .getMyInfo()
                .getOrThrow()

            integrationSettingsRepository
                .observeSettings(member.id.toLong())
                .first()
                .watchEnabled

        } catch (error: CancellationException) {
            throw error

        } catch (error: Exception) {
            false
        }
    }
}