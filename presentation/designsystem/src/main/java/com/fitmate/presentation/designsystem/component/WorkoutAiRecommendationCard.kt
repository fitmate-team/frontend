package com.fitmate.presentation.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitmate.presentation.designsystem.theme.Blue100
import com.fitmate.presentation.designsystem.theme.Blue200
import com.fitmate.presentation.designsystem.theme.Blue700
import com.fitmate.presentation.designsystem.theme.Blue900
import com.fitmate.presentation.designsystem.theme.Spacing4
import com.fitmate.presentation.designsystem.theme.TextSecondary
import com.fitmate.presentation.designsystem.theme.fitMateTextStyle
import com.fitmate.presentation.designsystem.theme.withFullLineHeight

@Composable
fun WorkoutAiRecommendationCard(exerciseName: String, values: String?) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Blue100, shape)
            .border(1.dp, Blue200, shape)
            .padding(horizontal = Spacing4, vertical = 14.dp)
        // 제목(18) + 추천 값(20). 줄 사이 간격 없음 (Figma)
    ) {
        Text(
            text = "AI 추천 — $exerciseName",
            style = fitMateTextStyle(12.sp, 18.sp, FontWeight.Bold).withFullLineHeight(),
            color = Blue700
        )
        Text(
            text = values ?: "해당 운동의 AI 추천 정보가 없습니다.",
            style = fitMateTextStyle(13.sp, 20.sp).withFullLineHeight(),
            color = if (values == null) TextSecondary else Blue900
        )
    }
}
