package com.fitmate.presentation.workout.setup

import androidx.compose.foundation.BorderStroke
import com.fitmate.presentation.designsystem.component.FitHeightColumn
import com.fitmate.presentation.designsystem.component.WorkoutTopBar
import com.fitmate.presentation.designsystem.component.WorkoutTitleDescriptionSpacing
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.fitmate.presentation.designsystem.R
import com.fitmate.presentation.designsystem.theme.*
import com.fitmate.presentation.workout.today.PrimaryWorkoutButton

enum class WorkoutPlace {
    GYM,
    HOME,
    OUTDOOR
}

@Composable
fun WorkoutLocationScreen(
    currentGym: String = "Fit Gym",
    gymOptions: List<String> = emptyList(),
    initialPlace: WorkoutPlace = WorkoutPlace.GYM,
    isLoading: Boolean = false,
    onBack: () -> Unit = {},
    onConfirm: (WorkoutPlace, String?) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
    requiresEquipmentSetup: (WorkoutPlace, String?) -> Boolean = { _, _ -> false },
    onOpenEquipmentSettings: (WorkoutPlace, String?) -> Unit = { _, _ -> }
) {

    var selectedPlace by remember(initialPlace) {
        mutableStateOf(initialPlace)
    }

    val validGymOptions = gymOptions.filter { it.isNotBlank() }

    val defaultGym = currentGym
        .takeIf { it in validGymOptions }
        ?: validGymOptions.firstOrNull()
        ?: ""

    var selectedGym by remember(defaultGym) {
        mutableStateOf(defaultGym)
    }

    var expanded by remember {
        mutableStateOf(false)
    }

    var showEquipmentSetupDialog by remember {
        mutableStateOf(false)
    }

    val selectedGymName =
        if (selectedPlace == WorkoutPlace.GYM) {
            selectedGym.takeIf { it.isNotBlank() }
        } else {
            null
        }

    val selectedPlaceName = when (selectedPlace) {
        WorkoutPlace.GYM -> "헬스장"
        WorkoutPlace.HOME -> "집"
        WorkoutPlace.OUTDOOR -> "야외"
    }

    val isChanged =
        selectedPlace != initialPlace ||
                (selectedPlace == WorkoutPlace.GYM &&
                        initialPlace == WorkoutPlace.GYM &&
                        selectedGym != currentGym)

    // =========================
    // 운동 환경 미설정 안내 팝업
    // =========================

    if (showEquipmentSetupDialog) {
        WorkoutEquipmentSetupDialog(
            placeName = selectedPlaceName,
            canContinueWithoutEquipment =
                selectedPlace != WorkoutPlace.GYM ||
                        selectedGymName != null,
            onDismiss = {
                showEquipmentSetupDialog = false
            },
            onSetup = {
                showEquipmentSetupDialog = false

                onOpenEquipmentSettings(
                    selectedPlace,
                    selectedGymName
                )
            },
            onContinueWithoutEquipment = {
                showEquipmentSetupDialog = false

                onConfirm(
                    selectedPlace,
                    selectedGymName
                )
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(White)
    ) {

        WorkoutTopBar(title = "운동 장소 변경", onBack = onBack)

        // =========================
        // 본문
        // =========================

        FitHeightColumn(Modifier.weight(1f)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 24.dp,
                        vertical = 24.dp
                    )
            ) {

                Text(
                    text = "오늘은 어디에서 운동하나요?",
                    style = MaterialTheme.typography.headlineSmall,
                    fontFamily = FitMateNumberFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Spacer(
                    modifier = Modifier.height(WorkoutTitleDescriptionSpacing)
                )

                Text(
                    text = "현재 루틴: $currentGym 기준 루틴",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                Spacer(
                    modifier = Modifier.height(24.dp)
                )

                // =========================
                // 헬스장 카드
                // =========================

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = if (selectedPlace == WorkoutPlace.GYM)
                                Blue100
                            else
                                White,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .border(
                            width = 1.2.dp,
                            color = if (selectedPlace == WorkoutPlace.GYM)
                                Blue500
                            else
                                BorderDefault,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable {
                            selectedPlace = WorkoutPlace.GYM
                        }
                        .padding(16.dp)
                ) {

                    // 헬스장 정보
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        WorkoutLocationIcon(
                            place = WorkoutPlace.GYM,
                            selected = selectedPlace == WorkoutPlace.GYM
                        )

                        Column {

                            Text(
                                text = "헬스장",
                                // Figma: 제목(16/24) + 설명(12/18), 줄 사이 간격 없음
                                style = fitMateTextStyle(16.sp, 24.sp, FontWeight.Bold).withFullLineHeight(),
                                color = TextPrimary
                            )

                            Text(
                                text = "다양한 머신과 프리웨이트",
                                style = fitMateTextStyle(12.sp, 18.sp).withFullLineHeight(),
                                color = TextSecondary
                            )
                        }
                    }

                    // 헬스장 선택 시 카드 내부 드롭다운
                    if (selectedPlace == WorkoutPlace.GYM) {

                        Spacer(
                            modifier = Modifier.height(20.dp)
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    White,
                                    RoundedCornerShape(12.dp)
                                )
                                .border(
                                    1.dp,
                                    BorderDefault,
                                    RoundedCornerShape(12.dp)
                                )
                        ) {

                            // 선택된 헬스장
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clickable {
                                        expanded = !expanded
                                    }
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Text(
                                    text = selectedGym.ifBlank {
                                        "등록된 헬스장이 없어요."
                                    },
                                    modifier = Modifier.weight(1f),
                                    // Figma: 선택된 헬스장은 감탄로드 Bold 14 (안내 문구는 보통 굵기)
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (selectedGym.isBlank()) FontWeight.Normal else FontWeight.Bold
                                    ),
                                    color = if (selectedGym.isBlank())
                                        TextSecondary
                                    else
                                        TextPrimary
                                )

                                Icon(
                                    painter = painterResource(R.drawable.ic_record_dropdown_arrow),
                                    contentDescription = "헬스장 목록",
                                    tint = Color.Unspecified,
                                    // Figma: 펼친 상태에서도 화살표 방향은 그대로다
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            // 펼쳐지는 목록
                            if (expanded) {

                                HorizontalDivider(
                                    color = BorderDefault
                                )

                                validGymOptions.forEachIndexed { index, gym ->

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .clickable {
                                                selectedGym = gym
                                                expanded = false
                                            }
                                            .padding(horizontal = 16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {

                                        Text(
                                            text = gym,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextPrimary
                                        )
                                    }

                                    if (index != validGymOptions.lastIndex) {
                                        HorizontalDivider(
                                            color = BorderDefault
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                // =========================
                // 집 카드
                // =========================

                WorkoutLocationOption(
                    place = WorkoutPlace.HOME,
                    selectedPlace = selectedPlace,
                    title = "집",
                    subtitle = "홈트레이닝",
                    onClick = {
                        selectedPlace = WorkoutPlace.HOME
                        expanded = false
                    }
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                // =========================
                // 야외 카드
                // =========================

                WorkoutLocationOption(
                    place = WorkoutPlace.OUTDOOR,
                    selectedPlace = selectedPlace,
                    title = "야외",
                    subtitle = "러닝, 걷기 등",
                    onClick = {
                        selectedPlace = WorkoutPlace.OUTDOOR
                        expanded = false
                    }
                )

                // =========================
                // 루틴 변경 안내
                // =========================

                if (isChanged) {

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = Color(0xFFFFF8E8),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = Color(0xFFFFC04D),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .padding(
                                horizontal = 12.dp,
                                vertical = 12.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        Icon(
                            imageVector = Icons.Outlined.Warning,
                            contentDescription = null,
                            tint = Color(0xFFFF9800),
                            modifier = Modifier.size(18.dp)
                        )

                        Text(
                            text = "현재 루틴에는 헬스장 머신 운동이 포함되어 있어요.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFE58A00)
                        )
                    }
                }
            }

            // =========================
            // 하단 버튼
            // =========================

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 24.dp,
                        vertical = 16.dp
                    )
            ) {

                PrimaryWorkoutButton(
                    label = when {
                        isLoading -> "확인 중..."
                        isChanged -> "오늘 루틴 조정하기"
                        else -> "완료"
                    },
                    onClick = {
                        if (!isLoading) {

                            val hasNoGym =
                                selectedPlace == WorkoutPlace.GYM &&
                                        selectedGymName == null

                            if (
                                hasNoGym ||
                                (
                                        isChanged &&
                                                requiresEquipmentSetup(
                                                    selectedPlace,
                                                    selectedGymName
                                                )
                                        )
                            ) {
                                showEquipmentSetupDialog = true
                            } else {
                                onConfirm(
                                    selectedPlace,
                                    selectedGymName
                                )
                            }
                        }
                    }
                )
            }
        }
    }
}

// =========================
// 집 / 야외 선택 카드
// =========================

@Composable
private fun WorkoutLocationOption(
    place: WorkoutPlace,
    selectedPlace: WorkoutPlace,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {

    val isSelected = place == selectedPlace

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .background(
                color = if (isSelected)
                    Blue100
                else
                    White,
                shape = RoundedCornerShape(16.dp)
            )
            .border(
                width = 1.2.dp,
                color = if (isSelected)
                    Blue500
                else
                    BorderDefault,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        WorkoutLocationIcon(
            place = place,
            selected = isSelected
        )

        Column {

            Text(
                text = title,
                // Figma: 제목(16/24) + 설명(12/18), 줄 사이 간격 없음
                style = fitMateTextStyle(16.sp, 24.sp, FontWeight.Bold).withFullLineHeight(),
                color = TextPrimary
            )

            Text(
                text = subtitle,
                style = fitMateTextStyle(12.sp, 18.sp).withFullLineHeight(),
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// =========================
// 장소 아이콘
// =========================

@Composable
private fun WorkoutLocationIcon(
    place: WorkoutPlace,
    selected: Boolean
) {

    Box(
        modifier = Modifier
            .size(40.dp)
            .background(
                color = if (selected)
                    Blue500
                else
                    Gray50,
                shape = RoundedCornerShape(10.dp)
            )
            .border(
                width = if (selected) 0.dp else 1.dp,
                color = if (selected)
                    Color.Transparent
                else
                    BorderDefault,
                shape = RoundedCornerShape(10.dp)
            ),
        contentAlignment = Alignment.Center
    ) {

        when (place) {

            WorkoutPlace.GYM -> {

                Icon(
                    painter = painterResource(
                        R.drawable.ic_workout_fitness_center
                    ),
                    contentDescription = "헬스장",
                    modifier = Modifier.size(22.dp),
                    tint = if (selected)
                        White
                    else
                        Gray300
                )
            }

            WorkoutPlace.HOME -> {

                Icon(
                    imageVector = Icons.Rounded.Home,
                    contentDescription = "집",
                    modifier = Modifier.size(22.dp),
                    tint = if (selected)
                        White
                    else
                        Gray300
                )
            }

            WorkoutPlace.OUTDOOR -> {

                Icon(
                    imageVector = Icons.Rounded.Place,
                    contentDescription = "야외",
                    modifier = Modifier.size(22.dp),
                    tint = if (selected)
                        White
                    else
                        Gray300
                )
            }
        }
    }
}

// =========================
// 운동 환경 미설정 안내 팝업
// =========================

@Composable
private fun WorkoutEquipmentSetupDialog(
    placeName: String,
    canContinueWithoutEquipment: Boolean,
    onDismiss: () -> Unit,
    onSetup: () -> Unit,
    onContinueWithoutEquipment: () -> Unit
) {

    Dialog(
        onDismissRequest = onDismiss
    ) {

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = White
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Image(
                    painter = painterResource(
                        R.drawable.img_fitmate_robot
                    ),
                    contentDescription = null,
                    modifier = Modifier.size(72.dp)
                )

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                Text(
                    text = "운동 환경을 설정해주세요!",
                    fontFamily = FitMateNumberFontFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                Text(
                    text = if (canContinueWithoutEquipment) {
                        "${placeName}에서 사용할 운동기구가 등록되어 있지 않아요.\n" +
                                "운동 환경을 설정하면 더 정확한 맞춤 운동을 추천받을 수 있어요."
                    } else {
                        "아직 등록된 헬스장이 없어요.\n" +
                                "이용할 헬스장을 먼저 등록해주세요."
                    },
                    fontFamily = FitMateFontFamily,
                    fontSize = 14.sp,
                    color = TextSecondary,
                    lineHeight = 21.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(
                    modifier = Modifier.height(24.dp)
                )

                PrimaryWorkoutButton(
                    label = "운동 환경 설정하기",
                    onClick = onSetup
                )

                if (canContinueWithoutEquipment) {

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        onClick = onContinueWithoutEquipment,
                        shape = RoundedCornerShape(12.dp),
                        color = White,
                        border = BorderStroke(
                            1.dp,
                            BorderDefault
                        )
                    ) {

                        Box(
                            contentAlignment = Alignment.Center
                        ) {

                            Text(
                                text = "기구 없이 운동하기",
                                fontFamily = FitMateFontFamily,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextPrimary
                            )
                        }
                    }
                }

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                Text(
                    text = "취소",
                    modifier = Modifier
                        .clickable(onClick = onDismiss)
                        .padding(8.dp),
                    fontFamily = FitMateFontFamily,
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            }
        }
    }
}

@Preview(name = "운동 환경 미설정 안내", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun WorkoutEquipmentSetupDialogPreview() {
    FitMateTheme {
        WorkoutEquipmentSetupDialog("헬스장", true, {}, {}, {})
    }
}
