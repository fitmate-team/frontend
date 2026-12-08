package com.fitmate.presentation.routine

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.layout
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitmate.presentation.designsystem.R
import com.fitmate.presentation.designsystem.component.FitMateOutlinedButton
import com.fitmate.presentation.designsystem.component.FitMatePrimaryButton
import com.fitmate.presentation.designsystem.component.FitMateTabTopBar
import com.fitmate.presentation.designsystem.component.WeeklyPlanDayCard
import com.fitmate.presentation.designsystem.component.WeeklyPlanFooter
import com.fitmate.presentation.designsystem.theme.Blue100
import com.fitmate.presentation.designsystem.theme.Blue500
import com.fitmate.presentation.designsystem.theme.Blue700
import com.fitmate.presentation.designsystem.theme.BorderDefault
import com.fitmate.presentation.designsystem.theme.FitMateTheme
import com.fitmate.presentation.designsystem.theme.Gray200
import com.fitmate.presentation.designsystem.theme.ShapeFull
import com.fitmate.presentation.designsystem.theme.ShapeLarge
import com.fitmate.presentation.designsystem.theme.Spacing2
import com.fitmate.presentation.designsystem.theme.Spacing4
import com.fitmate.presentation.designsystem.theme.Spacing5
import com.fitmate.presentation.designsystem.theme.Spacing6
import com.fitmate.presentation.designsystem.theme.TextPrimary
import com.fitmate.presentation.designsystem.theme.White
import com.fitmate.presentation.designsystem.theme.fitMateTextStyle
import com.fitmate.presentation.designsystem.theme.withFullLineHeight

enum class PlanIcon { Upper, Lower, Cardio }

data class RecommendedDay(
    val dayLabel: String,
    val title: String,
    // 그날 운동 이름 전부. 카드에서 한 줄에 들어가는 만큼 보여주고 나머지는 "외 n종"으로 줄인다
    val exercises: List<String>,
    val duration: String,
    val icon: PlanIcon
)

// 미리보기용 예시 데이터
private val SampleRecommendedDays = listOf(
    RecommendedDay("월", "상체", listOf("벤치프레스", "숄더프레스", "체스트프레스", "레터럴레이즈"), "약 55분", PlanIcon.Upper),
    RecommendedDay("목", "하체", listOf("스쿼트", "레그프레스", "레그컬"), "약 60분", PlanIcon.Lower),
    RecommendedDay("금", "상체", listOf("랫풀다운", "시티드로우", "바벨컬"), "약 55분", PlanIcon.Upper),
    RecommendedDay("일", "유산소", listOf("러닝"), "약 65분", PlanIcon.Cardio)
)

// 루틴 아이콘과 크기. 하체 아이콘은 44dp 박스 전체를 기준으로 그려져 있다
@Composable
internal fun PlanIcon.toIcon(): Pair<ImageVector, Dp> = when (this) {
    PlanIcon.Upper -> ImageVector.vectorResource(R.drawable.ic_symbol_upload) to 22.dp
    PlanIcon.Lower -> ImageVector.vectorResource(R.drawable.ic_leg_day) to 44.dp
    PlanIcon.Cardio -> ImageVector.vectorResource(R.drawable.ic_symbol_directions_run) to 22.dp
}

private val ReasonButtonShape = RoundedCornerShape(14.dp)
private val WhyButtonExtraWidth = 5.dp
private val FigmaBorderWidth = 1.2.dp

// 3.6 이번 주 추천 루틴. tags는 목표 / 운동 방식, summary는 "주 4회 · 회당 약 60분"
@Composable
fun RoutineAiResultScreen(
    tags: List<String> = listOf("체지방 감량", "균형형"),
    summary: String = "주 4회 · 회당 약 60분",
    days: List<RecommendedDay> = SampleRecommendedDays,
    onOpenDay: (String) -> Unit = {},
    onUseRoutine: () -> Unit = {},
    onWhy: () -> Unit = {},
    onRegenerate: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
    ) {
        FitMateTabTopBar(title = "이번 주 추천 루틴")
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing6)
        ) {
            Spacer(modifier = Modifier.height(Spacing6))
            RecommendSummaryCard(tags = tags, summary = summary)
            Spacer(modifier = Modifier.height(Spacing5))
            Column(verticalArrangement = Arrangement.spacedBy(Spacing2)) {
                days.forEach { day ->
                    val (icon, iconSize) = day.icon.toIcon()
                    WeeklyPlanDayCard(
                        dayLabel = day.dayLabel,
                        icon = icon,
                        iconSize = iconSize,
                        title = day.title,
                        exercises = day.exercises,
                        footer = WeeklyPlanFooter.Duration(day.duration),
                        onClick = { onOpenDay(day.dayLabel) },
                        // Figma: 제목과 운동 목록 사이 간격 없음
                        titleSpacing = 0.dp
                    )
                }
            }
            Spacer(modifier = Modifier.height(13.dp))
            WhyRecommendButton(onClick = onWhy)
            Spacer(modifier = Modifier.height(Spacing6))
        }
        Column(
            modifier = Modifier.padding(start = Spacing6, end = Spacing6, bottom = Spacing6),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FitMatePrimaryButton(text = "이 루틴 사용하기", onClick = onUseRoutine)
            FitMateOutlinedButton(text = "다시 만들기", onClick = onRegenerate)
        }
    }
}

// 목표 태그 + 주간 요약
@Composable
private fun RecommendSummaryCard(tags: List<String>, summary: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(90.dp)
            .clip(ShapeLarge)
            .background(Blue100)
            .border(FigmaBorderWidth, Blue500, ShapeLarge)
            // Figma: 내용(56dp)이 카드 가운데에 와서 위 여백이 17dp
            .padding(start = Spacing5, end = Spacing5, top = 17.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            tags.forEachIndexed { index, tag ->
                // 첫 태그는 채운 스타일, 나머지는 테두리 스타일
                val filled = index == 0
                Box(
                    modifier = Modifier
                        .height(24.dp)
                        .clip(ShapeFull)
                        .background(if (filled) Blue500 else Blue100)
                        .border(FigmaBorderWidth, Blue500, ShapeFull)
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tag,
                        style = fitMateTextStyle(11.sp, 16.5.sp, FontWeight.Bold).withFullLineHeight(),
                        color = if (filled) White else Blue500
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(Spacing2))
        Text(text = summary, style = fitMateTextStyle(13.sp, 20.sp, FontWeight.Bold).withFullLineHeight(), color = Blue700)
    }
}

@Composable
private fun WhyRecommendButton(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            // Figma: 이 버튼만 폭이 351dp라 위 카드(346dp)보다 오른쪽으로 5dp 더 나온다.
            // 화면 폭이 달라도 카드보다 5dp 넓게 그린다
            .layout { measurable, constraints ->
                val extra = WhyButtonExtraWidth.roundToPx()
                val width = constraints.maxWidth + extra
                val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
                layout(constraints.maxWidth, placeable.height) { placeable.place(0, 0) }
            }
            .clip(ReasonButtonShape)
            .background(White)
            .border(FigmaBorderWidth, BorderDefault, ReasonButtonShape)
            .clickable(onClick = onClick)
            .padding(horizontal = Spacing4, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = ImageVector.vectorResource(R.drawable.ic_symbol_psychology), contentDescription = null, tint = Blue500, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Text(text = "왜 이렇게 추천했나요?", style = fitMateTextStyle(14.sp, 21.sp, FontWeight.Bold).withFullLineHeight(), color = TextPrimary)
        Spacer(modifier = Modifier.width(10.dp))
        Icon(imageVector = ImageVector.vectorResource(R.drawable.ic_symbol_chevron_right), contentDescription = null, tint = Gray200, modifier = Modifier.size(20.dp))
    }
}

@Preview(widthDp = 394, heightDp = 892)
@Composable
private fun RoutineAiResultScreenPreview() {
    FitMateTheme { RoutineAiResultScreen() }
}
