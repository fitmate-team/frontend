package com.fitmate.presentation.mypage

import androidx.activity.compose.BackHandler
import com.fitmate.presentation.designsystem.component.FitHeightColumn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitmate.presentation.designsystem.theme.*

private enum class EquipmentEditType {
    GYM, HOME, OUTDOOR
}

// 화면 표시용 운동기구 모델
data class EquipmentOptionUi(
    val code: String,
    val name: String
)

// 운동기구 카테고리 모델
data class EquipmentGroupUi(
    val name: String,
    val equipments: List<EquipmentOptionUi>
)

// ========================================
// 1. 헬스장 추가 및 수정
// ========================================

@Composable
fun GymEditScreen(
    isAddMode: Boolean,
    initialName: String = "",
    initialEquipment: List<String> = emptyList(),
    onBack: () -> Unit = {},
    onSave: (String, List<String>) -> Unit = { _, _ -> },
    equipmentGroups: List<EquipmentGroupUi> = emptyList(),
    isLoading: Boolean = false,
    isSaving: Boolean = false,
    errorMessage: String? = null,
    onRetry: () -> Unit = {}
) {
    EquipmentEditContent(
        type = EquipmentEditType.GYM,
        isAddMode = isAddMode,
        initialName = initialName,
        initialEquipment = initialEquipment,
        equipmentGroups = equipmentGroups,
        isLoading = isLoading,
        isSaving = isSaving,
        errorMessage = errorMessage,
        onRetry = onRetry,
        onBack = onBack,
        onSave = onSave
    )
}

// ========================================
// 2. 집 운동기구 수정
// ========================================

@Composable
fun HomeEquipmentEditScreen(
    initialEquipment: List<String> = emptyList(),
    onBack: () -> Unit = {},
    onSave: (List<String>) -> Unit = {},
    equipmentGroups: List<EquipmentGroupUi> = emptyList(),
    isLoading: Boolean = false,
    isSaving: Boolean = false,
    errorMessage: String? = null,
    onRetry: () -> Unit = {}
) {
    EquipmentEditContent(
        type = EquipmentEditType.HOME,
        initialEquipment = initialEquipment,
        equipmentGroups = equipmentGroups,
        isLoading = isLoading,
        isSaving = isSaving,
        errorMessage = errorMessage,
        onRetry = onRetry,
        onBack = onBack,
        onSave = { _, equipmentCodes ->
            onSave(equipmentCodes)
        }
    )
}

// ========================================
// 3. 야외 운동기구 수정
// ========================================

@Composable
fun OutdoorEquipmentEditScreen(
    initialEquipment: List<String> = emptyList(),
    onBack: () -> Unit = {},
    onSave: (List<String>) -> Unit = {},
    equipmentGroups: List<EquipmentGroupUi> = emptyList(),
    isLoading: Boolean = false,
    isSaving: Boolean = false,
    errorMessage: String? = null,
    onRetry: () -> Unit = {}
) {
    EquipmentEditContent(
        type = EquipmentEditType.OUTDOOR,
        initialEquipment = initialEquipment,
        equipmentGroups = equipmentGroups,
        isLoading = isLoading,
        isSaving = isSaving,
        errorMessage = errorMessage,
        onRetry = onRetry,
        onBack = onBack,
        onSave = { _, equipmentCodes ->
            onSave(equipmentCodes)
        }
    )
}

// ========================================
// 4. 공통 운동기구 수정 화면
// ========================================

@Composable
private fun EquipmentEditContent(
    type: EquipmentEditType,
    isAddMode: Boolean = false,
    initialName: String = "",
    initialEquipment: List<String> = emptyList(),
    equipmentGroups: List<EquipmentGroupUi>,
    isLoading: Boolean,
    isSaving: Boolean,
    errorMessage: String?,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    onSave: (String, List<String>) -> Unit
) {
    val isGym = type == EquipmentEditType.GYM

    val title = when (type) {
        EquipmentEditType.GYM ->
            if (isAddMode) {
                "내 헬스장 추가"
            } else {
                "내 헬스장 수정"
            }

        EquipmentEditType.HOME -> "집"

        EquipmentEditType.OUTDOOR -> "야외"
    }

    var gymName by rememberSaveable(
        type,
        isAddMode,
        initialName
    ) {
        mutableStateOf(initialName)
    }

    // 운동기구 이름이 아닌 서버 코드 저장
    var selectedEquipment by rememberSaveable(
        type,
        isAddMode,
        initialEquipment
    ) {
        mutableStateOf(
            ArrayList(initialEquipment.distinct())
        )
    }

    LaunchedEffect(initialEquipment, equipmentGroups) {
        android.util.Log.d(
            "FitMateEquipment",
            "운동 장소: $type"
        )

        android.util.Log.d(
            "FitMateEquipment",
            "기존 저장 기구: $initialEquipment"
        )

        android.util.Log.d(
            "FitMateEquipment",
            "선택 가능한 기구: ${
                equipmentGroups.flatMap { group ->
                    group.equipments.map { it.code }
                }
            }"
        )
    }

    val canSave =
        !isLoading &&
                !isSaving &&
                equipmentGroups.isNotEmpty() &&
                (!isGym || gymName.isNotBlank())

    BackHandler(enabled = isSaving) {
        // 저장 중 화면 이탈 방지
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
    ) {
        SettingsHeader(
            title = title,
            onBack = {
                if (!isSaving) {
                    onBack()
                }
            }
        )

        // 최초 운동기구 목록 조회 중
        if (isLoading && equipmentGroups.isEmpty()) {
            SettingsLoadingContent()
            return@Column
        }

        // 최초 운동기구 목록 조회 실패
        if (
            errorMessage != null &&
            equipmentGroups.isEmpty()
        ) {
            SettingsErrorContent(
                message = errorMessage,
                onRetry = onRetry
            )
            return@Column
        }

        FitHeightColumn(Modifier.weight(1f).imePadding()) {
            Column(
                modifier = Modifier

                    .padding(horizontal = 24.dp)
                    .padding(
                        top = 20.dp,
                        bottom = 20.dp
                    ),
                verticalArrangement =
                    Arrangement.spacedBy(18.dp)
            ) {
                // 헬스장 화면에서만 이름 입력 표시
                if (isGym) {
                    Column(
                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {
                        EquipmentFormLabel("헬스장 명")

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            color = White,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                1.dp,
                                BorderDefault
                            )
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp),
                                contentAlignment =
                                    Alignment.CenterStart
                            ) {
                                BasicTextField(
                                    value = gymName,
                                    onValueChange = {
                                        gymName = it
                                    },
                                    enabled = !isSaving &&
                                            !isLoading,
                                    singleLine = true,
                                    modifier =
                                        Modifier.fillMaxWidth(),
                                    textStyle = TextStyle(
                                        fontFamily =
                                            FitMateFontFamily,
                                        fontSize = 14.sp,
                                        color = Gray900
                                    ),
                                    decorationBox = { inner ->
                                        Box {
                                            if (gymName.isEmpty()) {
                                                Text(
                                                    text =
                                                        "헬스장 이름을 입력해주세요.",
                                                    fontFamily =
                                                        FitMateFontFamily,
                                                    fontSize = 14.sp,
                                                    color = Gray500
                                                )
                                            }

                                            inner()
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                // 서버에서 조회한 운동기구 목록
                equipmentGroups.forEach { group ->
                    Column(
                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {
                        EquipmentFormLabel(group.name)

                        EquipmentChipFlow(
                            options = group.equipments,
                            selected = selectedEquipment,
                            isGym = isGym,
                            enabled = !isSaving && !isLoading,
                            onToggle = { code ->
                                selectedEquipment =
                                    ArrayList(
                                        if (
                                            code in selectedEquipment
                                        ) {
                                            selectedEquipment - code
                                        } else {
                                            selectedEquipment + code
                                        }
                                    )
                            }
                        )
                    }
                }

                // 운동기구 목록이 비어 있는 경우
                if (
                    equipmentGroups.isEmpty() &&
                    !isLoading
                ) {
                    Text(
                        text = "조회된 운동기구가 없어요.",
                        fontFamily = FitMateFontFamily,
                        fontSize = 14.sp,
                        color = Gray500
                    )

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onRetry,
                        enabled = !isSaving,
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

                // 저장 또는 추가 조회 실패
                if (errorMessage != null && !isSaving) {
                    Text(
                        text = errorMessage,
                        fontFamily = FitMateFontFamily,
                        fontSize = 12.sp,
                        color = Red500
                    )
                }
            }

            // 공통 저장 버튼
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(White)
                    .padding(
                        horizontal = 24.dp,
                        vertical = 14.dp
                    )
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    enabled = canSave,
                    onClick = {
                        val trimmedName = gymName.trim()

                        onSave(
                            trimmedName,
                            selectedEquipment.distinct()
                        )
                    },
                    color = if (canSave) {
                        Blue600
                    } else {
                        Gray500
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
                                "저장"
                            },
                            fontFamily =
                                FitMateNumberFontFamily,
                            fontSize = 16.sp,
                            color = White
                        )
                    }
                }
            }
        }
    }
}

// ========================================
// 5. 운동기구 카테고리 제목
// ========================================

@Composable
private fun EquipmentFormLabel(
    text: String
) {
    Text(
        text = text,
        fontFamily = FitMateFontFamily,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = Gray900
    )
}

// ========================================
// 6. 운동기구 선택 칩
// ========================================

@Composable
private fun EquipmentChipFlow(
    options: List<EquipmentOptionUi>,
    selected: List<String>,
    isGym: Boolean,
    enabled: Boolean = true,
    onToggle: (String) -> Unit
) {
    Layout(
        content = {
            options.forEach { option ->

                // 선택 여부는 서버 코드로 비교
                val isSelected = option.code in selected

                val chipShape =
                    RoundedCornerShape(100.dp)

                Box(
                    modifier = Modifier
                        .padding(vertical = 2.dp)
                        .background(
                            color = if (isSelected) {
                                Blue100
                            } else {
                                White
                            },
                            shape = chipShape
                        )
                        .border(
                            width = 1.dp,
                            color = if (isSelected) {
                                Blue500
                            } else {
                                BorderDefault
                            },
                            shape = chipShape
                        )
                        .clip(chipShape)
                        .clickable(
                            enabled = enabled
                        ) {
                            onToggle(option.code)
                        }
                        .padding(
                            horizontal = if (isGym) {
                                18.dp
                            } else {
                                14.dp
                            },
                            vertical = if (isGym) {
                                8.dp
                            } else {
                                7.dp
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        // 화면에는 한글 이름 표시
                        text = option.name,
                        fontFamily = FitMateFontFamily,
                        fontSize = if (isGym) {
                            14.sp
                        } else {
                            12.sp
                        },
                        fontWeight = if (isSelected) {
                            FontWeight.Bold
                        } else {
                            FontWeight.Normal
                        },
                        color = if (isSelected) {
                            Blue600
                        } else {
                            Gray900
                        }
                    )
                }
            }
        },
        modifier = Modifier.fillMaxWidth()
    ) { measurables, constraints ->

        val horizontalGap = 4.dp.roundToPx()
        val verticalGap = 8.dp.roundToPx()
        val maxWidth = constraints.maxWidth

        val placeables = measurables.map { measurable ->
            measurable.measure(
                Constraints(
                    minWidth = 0,
                    maxWidth = maxWidth,
                    minHeight = 0,
                    maxHeight = Constraints.Infinity
                )
            )
        }

        val positions =
            mutableListOf<Pair<Int, Int>>()

        var x = 0
        var y = 0
        var rowHeight = 0

        placeables.forEach { placeable ->
            if (
                x > 0 &&
                x + placeable.width > maxWidth
            ) {
                x = 0
                y += rowHeight + verticalGap
                rowHeight = 0
            }

            positions.add(x to y)

            x += placeable.width + horizontalGap

            rowHeight = maxOf(
                rowHeight,
                placeable.height
            )
        }

        layout(
            width = maxWidth,
            height = constraints.constrainHeight(
                y + rowHeight
            )
        ) {
            placeables.forEachIndexed { index, placeable ->
                val (px, py) = positions[index]

                placeable.placeRelative(px, py)
            }
        }
    }
}

// ========================================
// 7. Preview 전용 데이터
// ========================================

private val previewEquipmentGroups = listOf(
    EquipmentGroupUi(
        name = "프리웨이트",
        equipments = listOf(
            EquipmentOptionUi("DUMBBELL", "덤벨"),
            EquipmentOptionUi("BARBELL", "바벨"),
            EquipmentOptionUi("EZ_BAR", "EZ바"),
            EquipmentOptionUi("KETTLEBELL", "케틀벨")
        )
    ),
    EquipmentGroupUi(
        name = "밴드/저항",
        equipments = listOf(
            EquipmentOptionUi("RESISTANCE_BAND", "저항 밴드"),
            EquipmentOptionUi("MINI_BAND", "미니 밴드")
        )
    ),
    EquipmentGroupUi(
        name = "벤치/랙",
        equipments = listOf(
            EquipmentOptionUi("BENCH", "벤치"),
            EquipmentOptionUi("POWER_RACK", "파워랙/스쿼트랙"),
            EquipmentOptionUi("PULL_UP_BAR", "풀업바/철봉")
        )
    ),
    EquipmentGroupUi(
        name = "보조 기구",
        equipments = listOf(
            EquipmentOptionUi("AB_ROLLER", "AB 롤러"),
            EquipmentOptionUi("STEP_BOX", "스텝박스")
        )
    ),
    EquipmentGroupUi(
        name = "머신/케이블",
        equipments = listOf(
            EquipmentOptionUi("CABLE", "케이블"),
            EquipmentOptionUi("CHEST_PRESS", "체스트 프레스"),
            EquipmentOptionUi("LAT_PULLDOWN", "랫풀다운"),
            EquipmentOptionUi("LEG_PRESS", "레그 프레스")
        )
    ),
    EquipmentGroupUi(
        name = "유산소",
        equipments = listOf(
            EquipmentOptionUi("JUMP_ROPE", "줄넘기"),
            EquipmentOptionUi("TREADMILL", "러닝머신"),
            EquipmentOptionUi("ROWING_MACHINE", "로잉 머신"),
            EquipmentOptionUi("STATIONARY_BIKE", "실내 자전거")
        )
    )
)

@Preview(
    widthDp = 360,
    heightDp = 640,
    showBackground = true,
    name = "헬스장 수정"
)
@Composable
private fun GymEditScreenPreview() {
    FitMateTheme {
        GymEditScreen(
            isAddMode = false,
            initialName = "FitGym",
            initialEquipment = listOf(
                "DUMBBELL",
                "BARBELL",
                "BENCH",
                "TREADMILL"
            ),
            equipmentGroups = previewEquipmentGroups
        )
    }
}

@Preview(
    widthDp = 360,
    heightDp = 640,
    showBackground = true,
    name = "헬스장 추가"
)
@Composable
private fun GymAddScreenPreview() {
    FitMateTheme {
        GymEditScreen(
            isAddMode = true,
            equipmentGroups = previewEquipmentGroups
        )
    }
}

@Preview(
    widthDp = 360,
    heightDp = 640,
    showBackground = true,
    name = "집 운동기구 수정"
)
@Composable
private fun HomeEquipmentEditScreenPreview() {
    FitMateTheme {
        HomeEquipmentEditScreen(
            initialEquipment = listOf(
                "DUMBBELL",
                "MINI_BAND"
            ),
            equipmentGroups =
                previewEquipmentGroups.filterNot {
                    it.name == "머신/케이블"
                }
        )
    }
}

@Preview(
    widthDp = 360,
    heightDp = 640,
    showBackground = true,
    name = "야외 운동기구 수정"
)
@Composable
private fun OutdoorEquipmentEditScreenPreview() {
    FitMateTheme {
        OutdoorEquipmentEditScreen(
            initialEquipment = listOf("BICYCLE"),
            equipmentGroups = listOf(
                EquipmentGroupUi(
                    name = "유산소",
                    equipments = listOf(
                        EquipmentOptionUi(
                            "JUMP_ROPE",
                            "줄넘기"
                        ),
                        EquipmentOptionUi(
                            "BICYCLE",
                            "자전거"
                        )
                    )
                )
            )
        )
    }
}