
package com.fitmate.presentation.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitmate.presentation.designsystem.theme.Blue500
import com.fitmate.presentation.designsystem.theme.BorderDefault
import com.fitmate.presentation.designsystem.theme.FitMateTheme
import com.fitmate.presentation.designsystem.theme.Gray200
import com.fitmate.presentation.designsystem.theme.Gray50
import com.fitmate.presentation.designsystem.theme.ShapeFull
import com.fitmate.presentation.designsystem.theme.ShapeLarge
import com.fitmate.presentation.designsystem.theme.Spacing2
import com.fitmate.presentation.designsystem.theme.Spacing3
import com.fitmate.presentation.designsystem.theme.Spacing4
import com.fitmate.presentation.designsystem.theme.TextPrimary
import com.fitmate.presentation.designsystem.theme.TextSecondary
import com.fitmate.presentation.designsystem.theme.White
import com.fitmate.presentation.designsystem.theme.fitMateTextStyle
import com.fitmate.presentation.designsystem.theme.withFullLineHeight

private val ExerciseIconShape = RoundedCornerShape(10.dp)

// 줄 높이를 그대로 쓴다. Figma처럼 줄 사이 간격 없이 줄 높이만으로 세로 여백을 맞춘다
private fun itemTextStyle(
    fontSize: TextUnit,
    lineHeight: TextUnit,
    fontWeight: FontWeight = FontWeight.Normal
): TextStyle = fitMateTextStyle(fontSize, lineHeight, fontWeight).withFullLineHeight()

// 루틴 운동 목록 항목
// needWeight = true이면 "중량 설정 필요" 배지 표시
// 휴식 시간이 없으면 restTime = null
@Composable
fun ExerciseListItem(
    order: String,
    name: String,
    detail: String,
    restTime: String?,
    modifier: Modifier = Modifier,
    needWeight: Boolean = false,
    icon: ImageVector = Icons.Rounded.FitnessCenter
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 94.dp)
            .clip(ShapeLarge)
            .background(White)
            .border(1.dp, BorderDefault, ShapeLarge)
            .padding(Spacing4),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        // 운동 아이콘 및 순서
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(ExerciseIconShape)
                    .background(Gray50)
                    .border(1.dp, Gray200, ExerciseIconShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }

            Text(
                text = order,
                style = itemTextStyle(11.sp, 16.5.sp),
                color = TextSecondary
            )
        }

        // 운동 이름(22.5), 세트 정보(18), 휴식 시간(18). 줄 사이 간격은 없다
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing2)
            ) {
                // 이름이 길면 이름이 단어 단위로 줄바꿈되고, 배지는 줄어들지 않고 한 줄을 유지한다
                Text(
                    text = name.keepWordsTogether(),
                    style = itemTextStyle(15.sp, 22.5.sp, FontWeight.Bold),
                    color = TextPrimary,
                    modifier = Modifier.weight(1f, fill = false)
                )

                if (needWeight) {
                    WeightRequiredBadge()
                }
            }

            Text(
                text = detail,
                style = itemTextStyle(13.sp, 18.sp),
                color = TextSecondary
            )

            if (!restTime.isNullOrBlank()) {
                Text(
                    text = restTime,
                    style = itemTextStyle(12.sp, 18.sp),
                    color = Blue500
                )
            }
        }
    }
}

@Composable
private fun WeightRequiredBadge() {
    Box(
        modifier = Modifier
            .height(20.dp)
            .clip(ShapeFull)
            .background(Blue500)
            .padding(horizontal = Spacing2),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "중량 설정 필요",
            style = fitMateTextStyle(
                10.sp,
                15.sp,
                FontWeight.Medium
            ),
            color = White,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ExerciseListItemPreview() {
    FitMateTheme {
        Column(
            modifier = Modifier.padding(Spacing4),
            verticalArrangement = Arrangement.spacedBy(Spacing3)
        ) {
            ExerciseListItem(
                order = "01",
                name = "벤치프레스",
                detail = "8회 × 4세트",
                restTime = "휴식 90초",
                needWeight = true
            )

            ExerciseListItem(
                order = "02",
                name = "숄더프레스",
                detail = "40kg / 8회 × 4세트",
                restTime = "휴식 90초"
            )

            ExerciseListItem(
                order = "03",
                name = "러닝머신",
                detail = "15분",
                restTime = null
            )
        }
    }
}

// 한글은 글자 단위로 줄바꿈되므로, 단어 안 글자 사이에 줄바꿈 금지 문자(U+2060)를 넣어 띄어쓰기에서만 줄이 바뀌게 한다
private fun String.keepWordsTogether(): String =
    split(" ").joinToString(" ") { word -> word.toList().joinToString("\u2060") }
