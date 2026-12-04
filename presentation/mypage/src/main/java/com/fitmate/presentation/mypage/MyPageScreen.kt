package com.fitmate.presentation.mypage

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitmate.domain.model.*
import com.fitmate.presentation.designsystem.R
import com.fitmate.presentation.designsystem.component.FitMateSkeleton
import com.fitmate.presentation.designsystem.theme.*

// ========================================
// 1. 마이페이지 메뉴 데이터
// ========================================

private data class MyPageMenu(
    val title: String,
    val iconRes: Int
)

private val myPageMenus = listOf(
    MyPageMenu(
        title = "운동 프로필",
        iconRes = R.drawable.ic_mypage_profile
    ),
    MyPageMenu(
        title = "내 운동 환경",
        iconRes = R.drawable.ic_mypage_location
    ),
    MyPageMenu(
        title = "앱 설정",
        iconRes = R.drawable.ic_mypage_app_settings
    ),
    MyPageMenu(
        title = "AI Trainer 설정",
        iconRes = R.drawable.ic_mypage_ai_trainer
    )
)

// ========================================
// 2. 마이페이지 메인 화면
// ========================================

@Composable
fun MyPageScreen(
    onOpenMenu: (String) -> Unit = {},
    member: MemberInfo? = null,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRetry: () -> Unit = {},
    workoutEnvironments: MemberWorkoutEnvironments? = null
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
            .verticalScroll(rememberScrollState())
    ) {

        // ========================================
        // 상단 파란 배경 + 프로필 카드
        // ========================================

        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth()
        ) {
            // 화면 너비에 따른 배경 높이
            val backgroundHeight = maxWidth * 0.48f

            // 작은 화면에서도 카드 내부 공간 확보
            val cardHorizontalPadding =
                if (maxWidth < 360.dp) {
                    24.dp
                } else {
                    37.dp
                }

            // ========================================
            // 파란색 배경
            // ========================================

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(backgroundHeight)
                    .clip(
                        RoundedCornerShape(
                            topStart = 0.dp,
                            topEnd = 0.dp,
                            bottomStart = 24.dp,
                            bottomEnd = 24.dp
                        )
                    )
                    .background(Blue500)
            ) {

                // 배경 장식용 원형 곡선
                Canvas(
                    modifier = Modifier.fillMaxSize()
                ) {
                    drawCircle(
                        color = Color.White.copy(
                            alpha = 0.65f
                        ),
                        radius = size.width * 0.38f,
                        center = Offset(
                            x = size.width * 0.77f,
                            y = size.height * 0.46f
                        ),
                        style = Stroke(
                            width = 1.dp.toPx()
                        )
                    )
                }
            }

            // ========================================
            // 마이페이지 제목 + 프로필 카드
            // ========================================

            Column(
                modifier = Modifier.fillMaxWidth()
            ) {

                Text(
                    text = "마이페이지",
                    modifier = Modifier.padding(
                        start = 24.dp,
                        top = 24.dp
                    ),
                    fontFamily = FitMateNumberFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 20.sp,
                    color = White
                )

                // 제목과 흰색 프로필 카드 사이 간격
                Spacer(Modifier.height(86.dp))

                // ========================================
                // 프로필 정보 카드
                // ========================================

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = cardHorizontalPadding
                        ),
                    shape = RoundedCornerShape(20.dp),
                    color = White,
                    border = BorderStroke(
                        width = 1.dp,
                        color = BorderDefault
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(
                            horizontal = 24.dp,
                            vertical = 24.dp
                        )
                    ) {

                        when {

                            // ========================================
                            // 회원 정보 로딩
                            // ========================================

                            isLoading && member == null -> {

                                FitMateSkeleton(
                                    modifier = Modifier
                                        .fillMaxWidth(0.7f)
                                        .height(24.dp)
                                )

                                Spacer(
                                    Modifier.height(27.dp)
                                )

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth(),
                                    horizontalArrangement =
                                        Arrangement.spacedBy(12.dp)
                                ) {
                                    repeat(3) {
                                        Column(
                                            modifier = Modifier
                                                .weight(1f),
                                            horizontalAlignment =
                                                Alignment.CenterHorizontally
                                        ) {

                                            FitMateSkeleton(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(20.dp)
                                            )

                                            Spacer(
                                                Modifier.height(6.dp)
                                            )

                                            FitMateSkeleton(
                                                modifier = Modifier
                                                    .width(44.dp)
                                                    .height(14.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // ========================================
                            // 회원 정보 조회 실패
                            // ========================================

                            errorMessage != null &&
                                    member == null -> {

                                SettingsErrorContent(
                                    message = errorMessage,
                                    onRetry = onRetry
                                )
                            }

                            // ========================================
                            // 회원 정보 조회 성공
                            // ========================================

                            member != null -> {

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth(),
                                    verticalAlignment =
                                        Alignment.CenterVertically
                                ) {

                                    Text(
                                        text = member.loginId,
                                        modifier = Modifier.weight(
                                            weight = 1f,
                                            fill = false
                                        ),
                                        fontFamily =
                                            FitMateNumberFontFamily,
                                        fontWeight =
                                            FontWeight.Normal,
                                        fontSize = 20.sp,
                                        color = Blue700,
                                        maxLines = 1,
                                        overflow =
                                            TextOverflow.Ellipsis
                                    )

                                    Spacer(
                                        Modifier.width(10.dp)
                                    )

                                    Text(
                                        text = "${member.exerciseLevel.toUiLabel()} · 주 ${member.weeklyFrequency}회",
                                        fontFamily =
                                            FitMateFontFamily,
                                        fontSize = 12.sp,
                                        color = Gray500
                                    )
                                }

                                // 아이디와 운동 정보 사이 간격
                                Spacer(
                                    Modifier.height(27.dp)
                                )

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth(),
                                    horizontalArrangement =
                                        Arrangement.SpaceBetween
                                ) {

                                    ProfileInfoItem(
                                        value = member.primaryGoal
                                            .toUiLabel(),
                                        label = "목표",
                                        modifier = Modifier
                                            .weight(1f)
                                    )

                                    ProfileInfoItem(
                                        value = member.goalStrategy
                                            .toUiLabel(),
                                        label = "운동 방식",
                                        modifier = Modifier
                                            .weight(1f)
                                    )

                                    val location = workoutEnvironments?.primaryLocation
                                        ?: member.exerciseLocation
                                    val gymName = if (location == ExerciseLocation.GYM) {
                                        workoutEnvironments?.environments?.firstNotNullOfOrNull {
                                            it.gymName?.takeIf { name ->
                                                it.location == ExerciseLocation.GYM && name.isNotBlank()
                                            }
                                        }
                                    } else {
                                        null
                                    }

                                    ProfileInfoItem(
                                        value = gymName ?: location.toUiLabel(),
                                        label = "운동 장소",
                                        modifier = Modifier
                                            .weight(1f)
                                    )
                                }
                            }

                            // ========================================
                            // 회원 정보 없음
                            // ========================================

                            else -> {
                                SettingsErrorContent(
                                    message = "회원 정보가 없어요.",
                                    onRetry = onRetry
                                )
                            }
                        }
                    }
                }
            }
        }

        // ========================================
        // 내 정보 · 설정
        // ========================================

        Spacer(Modifier.height(23.dp))

        Column(
            modifier = Modifier.padding(
                horizontal = 24.dp
            )
        ) {

            Text(
                text = "내 정보 · 설정",
                fontFamily = FitMateFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Gray900
            )

            Spacer(Modifier.height(12.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = White,
                border = BorderStroke(
                    width = 1.dp,
                    color = BorderDefault
                )
            ) {

                Column {
                    myPageMenus.forEach { menu ->

                        MyPageMenuItem(
                            menu = menu,
                            onClick = {
                                onOpenMenu(menu.title)
                            }
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(30.dp))
    }
}

// ========================================
// 3. 프로필 정보 아이템
// ========================================

@Composable
private fun ProfileInfoItem(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = value,
            fontFamily = FitMateFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = Gray900,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = label,
            fontFamily = FitMateFontFamily,
            fontSize = 14.sp,
            color = Gray500,
            textAlign = TextAlign.Center
        )
    }
}

// ========================================
// 4. 마이페이지 메뉴 아이템
// ========================================

@Composable
private fun MyPageMenuItem(
    menu: MyPageMenu,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(
                horizontal = 14.dp,
                vertical = 16.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {

        // 왼쪽 아이콘 배경
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Gray50),
            contentAlignment = Alignment.Center
        ) {

            Icon(
                painter = painterResource(
                    id = menu.iconRes
                ),
                contentDescription = null,
                tint = Color.Unspecified,
                modifier = Modifier.size(12.dp)
            )
        }

        Spacer(Modifier.width(12.dp))

        Text(
            text = menu.title,
            modifier = Modifier.weight(1f),
            fontFamily = FitMateFontFamily,
            fontSize = 14.sp,
            color = Gray900
        )

        Icon(
            painter = painterResource(
                id = R.drawable.ic_mypage_arrow_right
            ),
            contentDescription = null,
            tint = Color.Unspecified,
            modifier = Modifier.size(12.dp)
        )
    }
}

// ========================================
// 5. Preview
// ========================================

@Preview(name = "마이페이지", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun MyPageScreenPreview() {
    FitMateTheme {
        MyPageScreen(
            member = MemberInfo(
                id = 1L,
                loginId = "FitMate",
                gender = Gender.FEMALE,
                age = 28,
                height = 163.0,
                weight = 70.0,
                exerciseLevel = ExerciseLevel.INTERMEDIATE,
                currentExerciseStatus = CurrentExerciseStatus.STARTING,
                primaryGoal = PrimaryGoal.FAT_LOSS,
                goalStrategy = GoalStrategy.FAT_LOSS_BALANCED,
                weeklyFrequency = 4,
                sessionMinutes = 60,
                availableDays = setOf(
                    WorkoutDay.MONDAY,
                    WorkoutDay.THURSDAY,
                    WorkoutDay.FRIDAY,
                    WorkoutDay.SUNDAY
                ),
                exerciseLocation = ExerciseLocation.GYM,
                avoidBodyAreas = emptySet(),
                excludedExerciseCodes = emptySet(),
                skeletalMuscleMass = null,
                bodyFatPercentage = null,
                bodyFatMass = null
            )
        )
    }
}

@Preview(name = "마이페이지 — 로딩", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun MyPageSmallScreenPreview() {
    FitMateTheme { MyPageScreen(isLoading = true) }
}