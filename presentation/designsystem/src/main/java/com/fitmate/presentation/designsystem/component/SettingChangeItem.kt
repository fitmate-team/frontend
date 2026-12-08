package com.fitmate.presentation.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitmate.presentation.designsystem.theme.MinTouchTarget
import com.fitmate.presentation.designsystem.theme.Blue500
import com.fitmate.presentation.designsystem.theme.BorderDefault
import com.fitmate.presentation.designsystem.theme.FitMateTheme
import com.fitmate.presentation.designsystem.theme.Spacing3
import com.fitmate.presentation.designsystem.theme.Spacing4
import com.fitmate.presentation.designsystem.theme.TextPrimary
import com.fitmate.presentation.designsystem.theme.TextSecondary
import com.fitmate.presentation.designsystem.theme.White
import com.fitmate.presentation.designsystem.theme.fitMateTextStyle
import com.fitmate.presentation.designsystem.theme.withFullLineHeight

// 설정값 변경 항목 (목표, 운동 빈도 등). 하단 구분선 포함
// onEditClick이 null이면 수정 버튼 자리를 비워둔다 (수정할 수 없는 항목)
@Composable
fun SettingChangeItem(
    icon: ImageVector,
    label: String,
    value: String,
    onEditClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth().background(White)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(69.dp)
                .padding(start = Spacing4, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing3)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Blue500,
                modifier = Modifier.size(18.dp)
            )
            Column(
                // Figma: 라벨(16.5)과 값(21)이 간격 없이 붙어 있다
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = label,
                    style = fitMateTextStyle(11.sp, 16.5.sp).withFullLineHeight(),
                    color = TextSecondary
                )
                Text(
                    text = value,
                    style = fitMateTextStyle(14.sp, 21.sp, FontWeight.Bold).withFullLineHeight(),
                    color = TextPrimary
                )
            }
            // 36dp 버튼 영역 + 최소 터치 영역 48dp 보장
            if (onEditClick == null) {
                Spacer(modifier = Modifier.size(MinTouchTarget))
            } else IconButton(onClick = onEditClick) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "$label 수정",
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
        HorizontalDivider(thickness = 1.dp, color = BorderDefault)
    }
}

@Preview
@Composable
private fun SettingChangeItemPreview() {
    FitMateTheme {
        SettingChangeItem(
            icon = Icons.Rounded.Flag,
            label = "목표",
            value = "체지방 감량 · 균형형",
            onEditClick = {}
        )
    }
}
