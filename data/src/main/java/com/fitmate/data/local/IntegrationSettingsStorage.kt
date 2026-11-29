package com.fitmate.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.fitmate.domain.model.IntegrationSettings
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.integrationSettingsDataStore
        by preferencesDataStore(
            name = "integration_settings"
        )

@Singleton
class IntegrationSettingsStorage @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private fun watchKey(memberId: Long) =
        booleanPreferencesKey("watch_enabled_$memberId")

    // 회원별 워치 연동 설정 조회
    fun observeSettings(
        memberId: Long
    ): Flow<IntegrationSettings> {

        return context.integrationSettingsDataStore.data
            .map { preferences ->

                IntegrationSettings(
                    watchEnabled =
                        preferences[watchKey(memberId)] ?: false
                )
            }
    }

    // 워치 연동 설정 저장
    suspend fun setWatchEnabled(
        memberId: Long,
        enabled: Boolean
    ) {

        context.integrationSettingsDataStore.edit { preferences ->
            preferences[watchKey(memberId)] = enabled
        }
    }

    // 회원 탈퇴 시 연동 설정 삭제
    suspend fun clearSettings(memberId: Long) {

        context.integrationSettingsDataStore.edit { preferences ->
            preferences.remove(watchKey(memberId))

            // 이전 건강 데이터 설정이 남아 있다면 함께 제거
            preferences.remove(
                booleanPreferencesKey("health_enabled_$memberId")
            )
        }
    }
}