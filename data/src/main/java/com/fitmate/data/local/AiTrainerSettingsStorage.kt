package com.fitmate.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.fitmate.domain.model.AiTrainerSettings
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.aiTrainerSettingsDataStore by preferencesDataStore(
    name = "ai_trainer_settings"
)

@Singleton
class AiTrainerSettingsStorage @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val dataStore = context.aiTrainerSettingsDataStore

    // =========================
    // 회원별 설정 저장 키
    // =========================

    private fun routineAdjustmentKey(memberId: Long) =
        booleanPreferencesKey(
            "routine_adjustment_$memberId"
        )

    private fun difficultyQuestionKey(memberId: Long) =
        booleanPreferencesKey(
            "difficulty_question_$memberId"
        )

    private fun recommendationReasonKey(memberId: Long) =
        booleanPreferencesKey(
            "recommendation_reason_$memberId"
        )

    private fun autoApplyKey(memberId: Long) =
        booleanPreferencesKey(
            "auto_apply_$memberId"
        )

    // =========================
    // AI Trainer 설정 조회
    // =========================

    fun observeSettings(
        memberId: Long
    ): Flow<AiTrainerSettings> {

        return dataStore.data.map { preferences ->

            AiTrainerSettings(
                routineAdjustmentEnabled =
                    preferences[routineAdjustmentKey(memberId)]
                        ?: true,

                difficultyQuestionEnabled =
                    preferences[difficultyQuestionKey(memberId)]
                        ?: true,

                recommendationReasonEnabled =
                    preferences[recommendationReasonKey(memberId)]
                        ?: true,

                autoApplyEnabled =
                    preferences[autoApplyKey(memberId)]
                        ?: false
            )
        }
    }

    // =========================
    // AI 루틴 조정 제안
    // =========================

    suspend fun setRoutineAdjustmentEnabled(
        memberId: Long,
        enabled: Boolean
    ) {
        dataStore.edit { preferences ->
            preferences[routineAdjustmentKey(memberId)] = enabled
        }
    }

    // =========================
    // 운동 후 난이도 질문
    // =========================

    suspend fun setDifficultyQuestionEnabled(
        memberId: Long,
        enabled: Boolean
    ) {
        dataStore.edit { preferences ->
            preferences[difficultyQuestionKey(memberId)] = enabled
        }
    }

    // =========================
    // AI 추천 이유 표시
    // =========================

    suspend fun setRecommendationReasonEnabled(
        memberId: Long,
        enabled: Boolean
    ) {
        dataStore.edit { preferences ->
            preferences[recommendationReasonKey(memberId)] = enabled
        }
    }

    // =========================
    // 루틴 변경 자동 적용
    // =========================

    suspend fun setAutoApplyEnabled(
        memberId: Long,
        enabled: Boolean
    ) {
        dataStore.edit { preferences ->
            preferences[autoApplyKey(memberId)] = enabled
        }
    }

    // =========================
    // 회원 탈퇴 시 설정 삭제
    // =========================

    suspend fun clearSettings(
        memberId: Long
    ) {
        dataStore.edit { preferences ->

            preferences.remove(
                routineAdjustmentKey(memberId)
            )

            preferences.remove(
                difficultyQuestionKey(memberId)
            )

            preferences.remove(
                recommendationReasonKey(memberId)
            )

            preferences.remove(
                autoApplyKey(memberId)
            )
        }
    }
}