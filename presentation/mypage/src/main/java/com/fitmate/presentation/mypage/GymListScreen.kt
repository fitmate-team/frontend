package com.fitmate.presentation.mypage

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitmate.presentation.designsystem.theme.*
import com.fitmate.presentation.designsystem.R

data class GymInfo(
    val id: Long,
    val name: String,
    val equipment: List<String>,
    val isFavorite: Boolean = false
)

@Composable
fun GymListScreen(
    gyms: List<GymInfo> = emptyList(),
    isLoading: Boolean = false,
    isSaving: Boolean = false,
    errorMessage: String? = null,
    onRetry: () -> Unit = {},
    onBack: () -> Unit = {},
    onEditGym: (Long) -> Unit = {},
    onAddGym: () -> Unit = {},
    onToggleFavorite: ((Long) -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
    ) {
        SettingsHeader(
            title = "내 헬스장",
            onBack = onBack
        )

        // 최초 데이터 조회 중
        if (isLoading && gyms.isEmpty()) {
            SettingsLoadingContent()
            return@Column
        }

        // 최초 데이터 조회 실패
        if (errorMessage != null && gyms.isEmpty()) {
            SettingsErrorContent(
                message = errorMessage,
                onRetry = onRetry
            )
            return@Column
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = 24.dp,
                    vertical = 20.dp
                ),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 등록된 헬스장이 없는 경우
            if (gyms.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = White,
                    border = BorderStroke(
                        1.dp,
                        BorderDefault
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        horizontalAlignment =
                            Alignment.CenterHorizontally,
                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            painter = painterResource(
                                R.drawable.ic_mypage_fitness_center
                            ),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(36.dp)
                        )

                        Text(
                            text = "등록된 헬스장이 없어요.",
                            fontFamily = FitMateFontFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Gray900
                        )

                        Text(
                            text = "이용하는 헬스장을 추가해주세요.",
                            fontFamily = FitMateFontFamily,
                            fontSize = 12.sp,
                            color = Gray500
                        )
                    }
                }
            }

            // 즐겨찾기한 헬스장을 상단에 배치
            gyms.sortedWith(
                compareByDescending<GymInfo> {
                    it.isFavorite
                }
            ).forEach { gym ->

                GymListCard(
                    gym = gym,
                    enabled = !isSaving && !isLoading,
                    onEdit = {
                        onEditGym(gym.id)
                    },
                    onToggleFavorite =
                        onToggleFavorite?.let { callback ->
                            { callback(gym.id) }
                        }
                )
            }

            // 헬스장 추가
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                onClick = onAddGym,
                enabled = !isSaving && !isLoading,
                shape = RoundedCornerShape(12.dp),
                color = White,
                border = BorderStroke(1.dp, Blue600)
            ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "헬스장 추가",
                        fontFamily = FitMateFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Blue600
                    )
                }
            }

            // 기존 데이터가 있는 상태에서 오류 발생
            if (errorMessage != null) {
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

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onRetry,
                    enabled = !isLoading && !isSaving,
                    shape = RoundedCornerShape(12.dp),
                    color = White,
                    border = BorderStroke(1.dp, Blue600)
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
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GymListCard(
    gym: GymInfo,
    enabled: Boolean = true,
    onEdit: () -> Unit,
    onToggleFavorite: (() -> Unit)? = null
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = White,
        border = BorderStroke(1.dp, BorderDefault)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment =
                        Alignment.CenterVertically,
                    horizontalArrangement =
                        Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = gym.name,
                        modifier = Modifier.weight(
                            weight = 1f,
                            fill = false
                        ),
                        fontFamily = FitMateFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Gray900,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    // 헬스장 즐겨찾기
                    Icon(
                        painter = painterResource(
                            if (gym.isFavorite) {
                                R.drawable.ic_mypage_star_filled
                            } else {
                                R.drawable.ic_mypage_star_outline
                            }
                        ),
                        contentDescription =
                            if (gym.isFavorite) {
                                "즐겨찾기 해제"
                            } else {
                                "즐겨찾기 설정"
                            },
                        tint = Color.Unspecified,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable(
                                enabled = enabled &&
                                        onToggleFavorite != null,
                                onClick = {
                                    onToggleFavorite?.invoke()
                                }
                            )
                    )
                }

                Surface(
                    onClick = onEdit,
                    enabled = enabled,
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
                            vertical = 3.dp
                        ),
                        verticalAlignment =
                            Alignment.CenterVertically,
                        horizontalArrangement =
                            Arrangement.spacedBy(6.dp)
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
                            text = "운동 기구 수정",
                            fontFamily = FitMateFontFamily,
                            fontSize = 12.sp,
                            color = Gray500
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Gray300)
            )

            Spacer(Modifier.height(16.dp))

            // 등록된 운동기구가 없는 경우
            if (gym.equipment.isEmpty()) {
                Text(
                    text = "등록된 운동기구가 없어요.",
                    fontFamily = FitMateFontFamily,
                    fontSize = 12.sp,
                    color = Gray500
                )
            } else {

                // 가로 공간이 부족하면 다음 줄로 이동
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.spacedBy(4.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {
                    gym.equipment.take(3).forEach { equipment ->
                        GymEquipmentChip(
                            text = equipment
                        )
                    }

                    if (gym.equipment.size > 3) {
                        GymEquipmentChip(
                            text = "+${gym.equipment.size - 3}"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GymEquipmentChip(
    text: String
) {
    Surface(
        shape = RoundedCornerShape(100.dp),
        color = White,
        border = BorderStroke(1.dp, BorderDefault)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(
                horizontal = 18.dp,
                vertical = 8.dp
            ),
            fontFamily = FitMateFontFamily,
            fontSize = 14.sp,
            color = Gray900,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Preview(
    showBackground = true,
    showSystemUi = false,
    name = "내 헬스장"
)
@Composable
private fun GymListScreenPreview() {
    FitMateTheme {

        var gyms by remember {
            mutableStateOf(
                listOf(
                    GymInfo(
                        id = 1L,
                        name = "FitGym",
                        equipment = listOf(
                            "케이블 머신",
                            "백 익스텐션 머신",
                            "바벨",
                            "케틀벨",
                            "벤치",
                            "랫풀다운",
                            "레그 프레스",
                            "러닝머신",
                            "실내 자전거",
                            "스텝박스",
                            "케이블",
                            "스쿼트 랙"
                        ),
                        isFavorite = true
                    ),
                    GymInfo(
                        id = 2L,
                        name = "벨네피트니스센터",
                        equipment = listOf(
                            "덤벨",
                            "바벨",
                            "EZ바",
                            "케틀벨",
                            "벤치",
                            "랫풀다운",
                            "레그 프레스",
                            "러닝머신",
                            "실내 자전거",
                            "스텝박스",
                            "케이블",
                            "스쿼트 랙"
                        )
                    )
                )
            )
        }

        GymListScreen(
            gyms = gyms,
            onToggleFavorite = { gymId ->
                gyms = gyms.map { gym ->
                    if (gym.id == gymId) {
                        gym.copy(
                            isFavorite = !gym.isFavorite
                        )
                    } else {
                        gym
                    }
                }
            }
        )
    }
}

@Preview(
    showBackground = true,
    name = "내 헬스장 - 빈 화면"
)
@Composable
private fun GymListEmptyPreview() {
    FitMateTheme {
        GymListScreen(
            gyms = emptyList()
        )
    }
}