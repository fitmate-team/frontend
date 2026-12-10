package com.fitmate.presentation.routine

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitmate.presentation.designsystem.R
import com.fitmate.presentation.designsystem.component.FitMateTitleTopBar
import com.fitmate.presentation.designsystem.component.FormTitle
import com.fitmate.presentation.designsystem.theme.Blue200
import com.fitmate.presentation.designsystem.theme.Blue300
import com.fitmate.presentation.designsystem.theme.Blue400
import com.fitmate.presentation.designsystem.theme.Blue500
import com.fitmate.presentation.designsystem.theme.Blue700
import com.fitmate.presentation.designsystem.theme.FitMateTheme
import com.fitmate.presentation.designsystem.theme.ShapeLarge
import com.fitmate.presentation.designsystem.theme.Spacing3
import com.fitmate.presentation.designsystem.theme.Spacing4
import com.fitmate.presentation.designsystem.theme.Spacing5
import com.fitmate.presentation.designsystem.theme.Spacing6
import com.fitmate.presentation.designsystem.theme.TextPrimary
import com.fitmate.presentation.designsystem.theme.TextSecondary
import com.fitmate.presentation.designsystem.theme.White
import com.fitmate.presentation.designsystem.theme.fitMateTextStyle
import com.fitmate.presentation.designsystem.theme.keepWordsTogether
import com.fitmate.presentation.designsystem.theme.readAs
import com.fitmate.presentation.designsystem.theme.withFullLineHeight

private val MethodIconShape = RoundedCornerShape(8.dp)
// Figma 카드 테두리 1.332
private val MethodCardBorderWidth = 1.332.dp
private val RecommendBadgeShape = RoundedCornerShape(topEnd = 12.dp, bottomStart = 12.dp)
// Figma 카드 높이. 작은 화면이나 큰 글씨에서 설명이 더 줄바꿈되면 글자가 잘리지 않게 늘어난다
private val MethodCardMinHeight = 110.dp

// 3.3 루틴 만들기 - 방식 선택
@Composable
fun RoutineCreationMethodScreen(
    onBack: () -> Unit = {},
    onAiHandsOff: () -> Unit = {},
    onAiTogether: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
    ) {
        FitMateTitleTopBar(title = "루틴 만들기", onBack = onBack)
        Column(modifier = Modifier.padding(horizontal = Spacing6)) {
            Spacer(modifier = Modifier.height(Spacing6))
            FormTitle(text = "어떻게 루틴을 만들까요?")
            Spacer(modifier = Modifier.height(Spacing6))
            RoutineMethodCard(
                title = "AI에게 맡기기",
                titleColor = Blue500,
                description = "내 목표와 운동 환경에 맞게\n주간 루틴 전체를 만들어드려요.",
                borderColor = Blue400,
                iconBackground = Blue500,
                recommended = true,
                onClick = onAiHandsOff
            ) {
                Image(
                    painter = painterResource(R.drawable.img_robot),
                    contentDescription = null,
                    modifier = Modifier
                        .offset(x = 3.67.dp, y = 4.dp)
                        .size(54.dp)
                )
            }
            Spacer(modifier = Modifier.height(Spacing3))
            RoutineMethodCard(
                title = "AI와 함께 만들기",
                titleColor = TextPrimary,
                description = "내가 정한 운동은 유지하고\n빈 부분은 AI가 채워드려요.",
                borderColor = Blue200,
                iconBackground = Blue300,
                recommended = false,
                onClick = onAiTogether
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.ic_symbol_auto_awesome),
                    contentDescription = null,
                    tint = White,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(28.dp)
                )
            }
        }
    }
}

@Composable
private fun RoutineMethodCard(
    title: String,
    titleColor: Color,
    description: String,
    borderColor: Color,
    iconBackground: Color,
    recommended: Boolean,
    onClick: () -> Unit,
    icon: @Composable BoxScope.() -> Unit
) {
    // 추천 배지 높이만큼 위아래 여백을 둬 제목이 배지 밑으로 들어가지 않게 한다.
    // 위아래를 같이 늘리므로 기본 크기(배지 23dp)에서도 내용은 Figma처럼 카드 가운데에 온다
    val density = LocalDensity.current
    var badgeHeight by remember { mutableStateOf(0.dp) }
    val verticalPadding: Dp = maxOf(Spacing5, badgeHeight)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(ShapeLarge)
            .background(White)
            .border(MethodCardBorderWidth, borderColor, ShapeLarge)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = MethodCardMinHeight)
                .padding(horizontal = Spacing5, vertical = verticalPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(MethodIconShape)
                    .background(iconBackground),
                content = icon
            )
            Spacer(modifier = Modifier.width(Spacing4))
            Column(modifier = Modifier.weight(1f)) {
                // Figma: 제목(줄 높이 24)과 설명(19 x 2줄)이 간격 없이 붙어 있다
                // 좁은 화면에서 "맡기 / 기"처럼 단어 중간에서 끊기지 않게 띄어쓰기에서만 줄을 바꾼다
                Text(
                    text = title.keepWordsTogether(),
                    style = fitMateTextStyle(16.sp, 24.sp, FontWeight.Bold).withFullLineHeight(),
                    color = titleColor,
                    modifier = Modifier.readAs(title)
                )
                Text(
                    text = description.keepWordsTogether(),
                    style = fitMateTextStyle(13.sp, 19.sp).withFullLineHeight(),
                    color = TextSecondary,
                    modifier = Modifier.readAs(description)
                )
            }
            Spacer(modifier = Modifier.width(Spacing4))
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.ic_symbol_chevron_right_regular),
                contentDescription = null,
                tint = Blue700,
                modifier = Modifier.size(20.dp)
            )
        }
        if (recommended) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .onSizeChanged { badgeHeight = with(density) { it.height.toDp() } }
                    .clip(RecommendBadgeShape)
                    .background(Blue500)
                    .padding(start = 10.dp, top = 4.dp, end = Spacing3, bottom = 4.dp)
            ) {
                Text(
                    text = "FitMate 추천",
                    style = fitMateTextStyle(10.sp, 15.sp, FontWeight.Medium, FontFamily.Default).withFullLineHeight(),
                    color = White
                )
            }
        }
    }
}

@Preview(widthDp = 394, heightDp = 892)
@Composable
private fun RoutineCreationMethodScreenPreview() {
    FitMateTheme { RoutineCreationMethodScreen() }
}

// 작은 화면 + 큰 글씨: 카드가 늘어나 설명이 잘리지 않는지 확인
@Preview(name = "작은 화면 / 큰 글씨", widthDp = 320, heightDp = 640, fontScale = 1.3f)
@Composable
private fun RoutineCreationMethodScreenSmallPreview() {
    FitMateTheme { RoutineCreationMethodScreen() }
}
