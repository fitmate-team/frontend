package com.fitmate.presentation.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitmate.presentation.designsystem.R
import com.fitmate.presentation.designsystem.theme.BorderDefault
import com.fitmate.presentation.designsystem.theme.FitMateNumberFontFamily
import com.fitmate.presentation.designsystem.theme.Gray100
import com.fitmate.presentation.designsystem.theme.Gray900
import com.fitmate.presentation.designsystem.theme.Spacing3
import com.fitmate.presentation.designsystem.theme.White

val WorkoutTitleDescriptionSpacing = 10.dp

@Composable
fun FitMateMainTopBar(
    title: String,
    action: (@Composable () -> Unit)? = null
) {
    Column(modifier = Modifier.fillMaxWidth().background(White)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                modifier = Modifier.weight(1f),
                style = TextStyle(
                    fontFamily = FitMateNumberFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 20.sp,
                    lineHeight = 28.sp
                ),
                color = Color.Black,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (action != null) {
                Spacer(modifier = Modifier.width(Spacing3))
                action()
            }
        }
        HorizontalDivider(color = Gray100)
    }
}

@Composable
fun WorkoutTopBar(
    title: String? = null,
    onBack: () -> Unit,
    backEnabled: Boolean = true,
    showDivider: Boolean = true,
    action: (@Composable () -> Unit)? = null
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 9.dp, end = 24.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clickable(
                        enabled = backEnabled,
                        role = Role.Button,
                        onClickLabel = "뒤로가기",
                        onClick = onBack
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_settings_chevron_left),
                    contentDescription = "뒤로가기",
                    tint = Gray900,
                    modifier = Modifier.size(width = 13.dp, height = 24.dp)
                )
            }
            Spacer(modifier = Modifier.width(7.dp))

            if (title != null) {
                Text(
                    text = title,
                    modifier = Modifier.weight(1f),
                    fontFamily = FitMateNumberFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 20.sp,
                    color = Gray900
                )
                if (action != null) {
                    Spacer(modifier = Modifier.width(Spacing3))
                    action()
                }
            } else if (action != null) {
                Box(modifier = Modifier.weight(1f)) {
                    action()
                }
            }
        }
        if (showDivider) {
            HorizontalDivider(thickness = 1.dp, color = BorderDefault)
        }
    }
}
