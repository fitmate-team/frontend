
package com.fitmate.presentation.mypage


import androidx.compose.foundation.BorderStroke
import com.fitmate.presentation.designsystem.component.FitHeightColumn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitmate.domain.model.ExerciseLocation
import com.fitmate.presentation.designsystem.R
import com.fitmate.presentation.designsystem.theme.*

@Composable
fun WorkoutEnvironmentSelectionScreen(
    onBack: () -> Unit = {},
    onOpenGym: () -> Unit = {},
    onOpenHome: () -> Unit = {},
    onOpenOutdoor: () -> Unit = {},
    primaryLocation: ExerciseLocation? = null,
    isLoading: Boolean = false,
    isSaving: Boolean = false,
    errorMessage: String? = null,
    onRetry: () -> Unit = {},
    onSavePrimaryLocation: (ExerciseLocation) -> Unit = {}
) {
    var isEditing by rememberSaveable {
        mutableStateOf(false)
    }

    var draftPlace by rememberSaveable {
        mutableStateOf<ExerciseLocation?>(null)
    }

    var pendingLocation by rememberSaveable {
        mutableStateOf<ExerciseLocation?>(null)
    }

    // 서버에서 조회한 기본 운동 장소 반영
    LaunchedEffect(primaryLocation, isEditing) {
        if (!isEditing) {
            draftPlace = primaryLocation
        }
    }

    // 저장한 운동 장소가 서버 상태에 반영되면 수정 모드 종료
    LaunchedEffect(
        primaryLocation,
        isSaving,
        errorMessage,
        pendingLocation
    ) {
        val requestedLocation = pendingLocation

        if (
            requestedLocation != null &&
            !isSaving
        ) {
            if (
                errorMessage == null &&
                primaryLocation == requestedLocation
            ) {
                isEditing = false
                pendingLocation = null
            } else if (errorMessage != null) {
                pendingLocation = null
            }
        }
    }

    val handleBack: () -> Unit = {
        if (!isSaving) {
            if (isEditing) {
                isEditing = false
                draftPlace = primaryLocation
                pendingLocation = null
            } else {
                onBack()
            }
        }
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
    ) {
        SettingsHeader(
            title = "내 운동 환경",
            onBack = handleBack
        )

        // 최초 운동 환경 조회
        if (primaryLocation == null) {
            if (isLoading) {
                SettingsLoadingContent()
            } else {
                SettingsErrorContent(
                    message = errorMessage
                        ?: "운동 환경을 불러오지 못했어요.",
                    onRetry = onRetry
                )
            }

            return@Column
        }

        val selectedPlace = if (isEditing) {
            draftPlace ?: primaryLocation
        } else {
            primaryLocation
        }

        FitHeightColumn(Modifier.weight(1f)) {
            Column(
                modifier = Modifier

                    .padding(horizontal = 16.dp)
                    .padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    if (!isEditing) {
                        Surface(
                            onClick = {
                                draftPlace = primaryLocation
                                isEditing = true
                            },
                            enabled = !isLoading && !isSaving,
                            shape = RoundedCornerShape(100.dp),
                            color = White,
                            border = BorderStroke(
                                1.dp,
                                BorderDefault
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    horizontal = 13.dp,
                                    vertical = 2.dp
                                ),
                                verticalAlignment =
                                    Alignment.CenterVertically,
                                horizontalArrangement =
                                    Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    painter = painterResource(
                                        R.drawable.ic_profile_edit
                                    ),
                                    contentDescription = null,
                                    tint = Color.Unspecified,
                                    modifier = Modifier.size(12.dp)
                                )

                                Text(
                                    text = "운동 환경 수정",
                                    fontFamily = FitMateFontFamily,
                                    fontSize = 12.sp,
                                    color = Gray500
                                )
                            }
                        }
                    }
                }

                // 집
                EnvironmentPlaceCard(
                    title = "집",
                    description = "홈트레이닝",
                    iconRes = R.drawable.ic_mypage_home,
                    isPrimary =
                        selectedPlace == ExerciseLocation.HOME,
                    enabled = !isSaving && !isLoading,
                    onClick = {
                        if (isEditing) {
                            draftPlace = ExerciseLocation.HOME
                        } else {
                            onOpenHome()
                        }
                    }
                )

                // 야외
                EnvironmentPlaceCard(
                    title = "야외",
                    description = "러닝, 걷기 등",
                    iconRes =
                        R.drawable.ic_mypage_fitness_center,
                    isPrimary =
                        selectedPlace == ExerciseLocation.OUTDOOR,
                    enabled = !isSaving && !isLoading,
                    onClick = {
                        if (isEditing) {
                            draftPlace = ExerciseLocation.OUTDOOR
                        } else {
                            onOpenOutdoor()
                        }
                    }
                )

                // 헬스장
                EnvironmentPlaceCard(
                    title = "헬스장",
                    description = "다양한 머신과 프리웨이트",
                    iconRes =
                        R.drawable.ic_mypage_fitness_center,
                    isPrimary =
                        selectedPlace == ExerciseLocation.GYM,
                    enabled = !isSaving && !isLoading,
                    onClick = {
                        if (isEditing) {
                            draftPlace = ExerciseLocation.GYM
                        } else {
                            onOpenGym()
                        }
                    }
                )

                // 운동 환경 안내
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = Blue100,
                    border = BorderStroke(1.dp, Blue200)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Text(
                            text = "운동 환경도 루틴에 반영돼요.",
                            fontFamily = FitMateFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Blue700
                        )

                        Text(
                            text = "FitMate는 등록된 운동장소와 운동기구를 확인해 실제로 할 수 있는 운동으로 루틴을 구성해요.",
                            fontFamily = FitMateFontFamily,
                            fontSize = 12.sp,
                            color = Blue900
                        )
                    }
                }

                // 조회 및 저장 실패 안내
                if (errorMessage != null && !isSaving) {
                    Text(
                        text = errorMessage,
                        modifier = Modifier.padding(
                            horizontal = 4.dp,
                            vertical = 8.dp
                        ),
                        fontFamily = FitMateFontFamily,
                        fontSize = 12.sp,
                        color = Red500
                    )

                    if (!isEditing) {
                        Surface(
                            onClick = onRetry,
                            enabled = !isLoading,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = White,
                            border = BorderStroke(
                                1.dp,
                                Blue600
                            )
                        ) {
                            Box(
                                modifier = Modifier.padding(
                                    vertical = 12.dp
                                ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "다시 시도",
                                    fontFamily = FitMateFontFamily,
                                    fontSize = 14.sp,
                                    color = Blue600
                                )
                            }
                        }
                    }
                }
            }

            // 수정 모드에서만 저장 버튼 표시
            if (isEditing) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 16.dp,
                            vertical = 14.dp
                        )
                ) {
                    Surface(
                        onClick = {
                            val location = draftPlace

                            if (location != null) {
                                if (location == primaryLocation) {
                                    // 변경된 값이 없으면 API 호출 생략
                                    isEditing = false
                                    pendingLocation = null
                                } else {
                                    pendingLocation = location
                                    onSavePrimaryLocation(location)
                                }
                            }
                        },
                        enabled =
                            !isSaving &&
                                    !isLoading &&
                                    pendingLocation == null &&
                                    draftPlace != null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        color = if (isSaving) {
                            Gray300
                        } else {
                            Blue600
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isSaving) {
                                    "저장 중..."
                                } else {
                                    "변경사항 저장"
                                },
                                fontFamily = FitMateNumberFontFamily,
                                fontSize = 16.sp,
                                color = White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EnvironmentPlaceCard(
    title: String,
    description: String,
    iconRes: Int,
    isPrimary: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        color = White,
        border = BorderStroke(
            1.dp,
            BorderDefault
        )
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = 16.dp,
                vertical = 16.dp
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(45.6.dp)
                    .border(
                        1.dp,
                        color = BorderDefault,
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    fontFamily = FitMateFontFamily,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Gray900
                )

                Text(
                    text = description,
                    fontFamily = FitMateFontFamily,
                    fontSize = 12.sp,
                    color = Gray500
                )
            }

            if (isPrimary) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = White,
                    border = BorderStroke(
                        1.dp,
                        Blue500
                    )
                ) {
                    Text(
                        text = "주로 이용",
                        modifier = Modifier.padding(
                            horizontal = 9.dp,
                            vertical = 3.dp
                        ),
                        fontFamily = FitMateFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Blue600
                    )
                }
            }
        }
    }
}

@Preview(
    widthDp = 360,
    heightDp = 640,
    showBackground = true,
    showSystemUi = false,
    name = "내 운동 환경"
)
@Composable
private fun WorkoutEnvironmentSelectionScreenPreview() {
    FitMateTheme {
        WorkoutEnvironmentSelectionScreen(
            primaryLocation = ExerciseLocation.GYM
        )
    }
}
