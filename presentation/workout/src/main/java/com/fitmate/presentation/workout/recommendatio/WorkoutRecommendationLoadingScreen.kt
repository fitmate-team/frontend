package com.fitmate.presentation.workout.recommendatio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.fitmate.presentation.designsystem.component.AiAnalyzingScreen
import kotlinx.coroutines.delay

@Composable
fun WorkoutRecommendationLoadingScreen(
    modifier: Modifier = Modifier,
    onComplete: () -> Unit = {}
) {
    // 3초 후 다음 화면으로 이동
    LaunchedEffect(Unit) {
        delay(3000L)
        onComplete()
    }

    AiAnalyzingScreen(modifier = modifier)
}