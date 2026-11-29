package com.fitmate.domain.model

data class AiTrainerSettings(
    val routineAdjustmentEnabled: Boolean = true,
    val difficultyQuestionEnabled: Boolean = true,
    val recommendationReasonEnabled: Boolean = true,
    val autoApplyEnabled: Boolean = false
)