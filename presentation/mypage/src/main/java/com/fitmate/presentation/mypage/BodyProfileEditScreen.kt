
package com.fitmate.presentation.mypage

import androidx.compose.foundation.BorderStroke
import com.fitmate.presentation.designsystem.component.FitHeightColumn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitmate.domain.model.*
import com.fitmate.presentation.designsystem.R
import com.fitmate.presentation.designsystem.theme.*

private enum class ProfileEditSection {
    BASIC, GOAL, METHOD, EXPERIENCE, SCHEDULE, INJURY
}

@Composable
fun BodyProfileEditScreen(
    onBack: () -> Unit = {},
    member: MemberInfo? = null,
    exercises: List<Exercise> = emptyList(),
    avoidedExerciseCodes: Set<String>? = null,
    isLoading: Boolean = false,
    isSaving: Boolean = false,
    errorMessage: String? = null,
    onRetry: () -> Unit = {},
    onSave: (UpdateMemberProfile) -> Unit = {},
    onOpenExerciseSelect: () -> Unit = {},
    onRemoveExercise: (String) -> Unit = {}
) {
    if (member == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(White)
        ) {
            SettingsHeader(
                title = "운동 프로필 수정",
                onBack = onBack
            )

            if (isLoading) {
                SettingsLoadingContent()
            } else {
                SettingsErrorContent(
                    message = errorMessage
                        ?: "회원 정보를 불러오지 못했어요.",
                    onRetry = onRetry
                )
            }
        }
        return
    }

    var expandedSection by rememberSaveable(member.id) {
        mutableStateOf<ProfileEditSection?>(null)
    }

    var gender by rememberSaveable(member.id) {
        mutableStateOf(member.gender)
    }

    var age by rememberSaveable(member.id) {
        mutableStateOf(member.age.toString())
    }

    var height by rememberSaveable(member.id) {
        mutableStateOf(member.height.toProfileNumber())
    }

    var goal by rememberSaveable(member.id) {
        mutableStateOf(member.primaryGoal)
    }

    var method by rememberSaveable(member.id) {
        mutableStateOf(member.goalStrategy)
    }

    var experience by rememberSaveable(member.id) {
        mutableStateOf(member.exerciseLevel)
    }

    var exerciseStatus by rememberSaveable(member.id) {
        mutableStateOf(member.currentExerciseStatus)
    }

    var selectedDayNames by rememberSaveable(member.id) {
        mutableStateOf(
            ArrayList(member.availableDays.map { it.name })
        )
    }

    var duration by rememberSaveable(member.id) {
        mutableStateOf(member.sessionMinutes)
    }

    var injuryPartNames by rememberSaveable(member.id) {
        mutableStateOf(
            ArrayList(member.avoidBodyAreas.map { it.name })
        )
    }

    var validationMessage by rememberSaveable(member.id) {
        mutableStateOf<String?>(null)
    }

    val selectedDays = WorkoutDay.entries.filter {
        it.name in selectedDayNames
    }.toSet()

    val injuryParts = BodyArea.entries.filter {
        it.name in injuryPartNames
    }.toSet()

    val excludedCodes =
        avoidedExerciseCodes ?: member.excludedExerciseCodes

    val dayCount = selectedDays.size

    val injurySummary = injuryParts
        .joinToString(" · ") { it.toUiLabel() }
        .ifEmpty { "없음" }

    val availableStrategies = GoalStrategy.entries.filter {
        it.goal == goal
    }

    val availableDurations = (
            listOf(20, 30, 45, 60) + member.sessionMinutes
            ).filter { it > 0 }.distinct().sorted()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
    ) {
        SettingsHeader(
            title = "운동 프로필 수정",
            onBack = {
                if (!isSaving) onBack()
            }
        )

        FitHeightColumn(Modifier.weight(1f).imePadding()) {
            Column(
                modifier = Modifier

                    .padding(horizontal = 24.dp)
                    .padding(top = 24.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {

                // 1. 기본 정보
                ProfileAccordionCard(
                    title = "기본 정보",
                    summary = "${gender.toUiLabel()} · ${age}세 · ${height}cm",
                    iconRes = R.drawable.ic_mypage_profile,
                    expanded = expandedSection == ProfileEditSection.BASIC,
                    onClick = {
                        expandedSection =
                            if (expandedSection == ProfileEditSection.BASIC) null
                            else ProfileEditSection.BASIC
                    }
                ) {
                    Text(
                        text = "성별",
                        fontFamily = FitMateFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Gray900
                    )

                    Spacer(Modifier.height(4.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Gender.entries.forEach { option ->
                            ProfileChoiceChip(
                                text = option.toUiLabel(),
                                selected = gender == option,
                                modifier = Modifier.weight(1f),
                                height = 42.dp,
                                horizontalPadding = 18.dp,
                                cornerRadius = 100.dp,
                                fontSize = 14.sp,
                                onClick = {
                                    if (!isSaving) gender = option
                                }
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    ProfileInputRow(
                        label = "나이",
                        value = age,
                        suffix = "세",
                        enabled = !isSaving,
                        onValueChange = { age = it }
                    )

                    Spacer(Modifier.height(12.dp))

                    ProfileInputRow(
                        label = "키",
                        value = height,
                        suffix = "cm",
                        decimal = true,
                        enabled = !isSaving,
                        onValueChange = { height = it }
                    )
                }

                // 2. 운동 목표
                ProfileAccordionCard(
                    title = "운동 목표",
                    summary = goal.toUiLabel(),
                    iconRes = R.drawable.ic_profile_goal,
                    expanded = expandedSection == ProfileEditSection.GOAL,
                    onClick = {
                        expandedSection =
                            if (expandedSection == ProfileEditSection.GOAL) null
                            else ProfileEditSection.GOAL
                    }
                ) {
                    ProfileOptionList(
                        options = PrimaryGoal.entries.map {
                            it.toUiLabel() to it.toProfileDescription()
                        },
                        selected = goal.toUiLabel(),
                        onSelect = { label ->
                            if (!isSaving) {
                                val selectedGoal = PrimaryGoal.entries.first {
                                    it.toUiLabel() == label
                                }

                                if (goal != selectedGoal) {
                                    goal = selectedGoal

                                    method = GoalStrategy.entries.first {
                                        it.goal == selectedGoal
                                    }
                                }
                            }
                        }
                    )
                }

                // 3. 운동 방법
                ProfileAccordionCard(
                    title = "운동 방법",
                    summary = method.toUiLabel(),
                    iconRes = R.drawable.ic_profile_method,
                    expanded = expandedSection == ProfileEditSection.METHOD,
                    onClick = {
                        expandedSection =
                            if (expandedSection == ProfileEditSection.METHOD) null
                            else ProfileEditSection.METHOD
                    }
                ) {
                    ProfileOptionList(
                        options = availableStrategies.map {
                            it.toUiLabel() to it.toProfileDescription()
                        },
                        selected = method.toUiLabel(),
                        onSelect = { label ->
                            if (!isSaving) {
                                method = availableStrategies.first {
                                    it.toUiLabel() == label
                                }
                            }
                        }
                    )
                }

                // 4. 운동 경력
                ProfileAccordionCard(
                    title = "운동 경력",
                    summary = experience.toUiLabel(),
                    iconRes = R.drawable.ic_profile_experience,
                    expanded = expandedSection == ProfileEditSection.EXPERIENCE,
                    onClick = {
                        expandedSection =
                            if (expandedSection == ProfileEditSection.EXPERIENCE) null
                            else ProfileEditSection.EXPERIENCE
                    }
                ) {
                    ProfileOptionList(
                        options = listOf(
                            "처음이에요" to "거의 운동해본 적이 없어요",
                            "초급" to "운동 경력 1년 미만",
                            "중급" to "운동 경력 1~3년",
                            "상급" to "운동 경력 3년 이상"
                        ),
                        selected = experience.toUiLabel(),
                        onSelect = { label ->
                            if (!isSaving) {
                                experience = ExerciseLevel.entries.first {
                                    it.toUiLabel() == label
                                }
                            }
                        }
                    )

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = "현재 운동 상태",
                        fontFamily = FitMateFontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Gray900
                    )

                    Spacer(Modifier.height(12.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        CurrentExerciseStatus.entries.forEach { option ->
                            ProfileChoiceChip(
                                text = option.toUiLabel(),
                                selected = exerciseStatus == option,
                                modifier = Modifier.weight(1f),
                                height = 35.dp,
                                horizontalPadding = 4.dp,
                                cornerRadius = 100.dp,
                                fontSize = 14.sp,
                                onClick = {
                                    if (!isSaving) {
                                        exerciseStatus = option
                                    }
                                }
                            )
                        }
                    }
                }

                // 5. 운동 가능 조건
                ProfileAccordionCard(
                    title = "운동 가능 조건",
                    summary = "주 ${dayCount}회 · ${duration}분",
                    iconRes = R.drawable.ic_profile_calendar,
                    expanded = expandedSection == ProfileEditSection.SCHEDULE,
                    onClick = {
                        expandedSection =
                            if (expandedSection == ProfileEditSection.SCHEDULE) null
                            else ProfileEditSection.SCHEDULE
                    }
                ) {
                    Text(
                        text = "운동 가능한 요일",
                        fontFamily = FitMateFontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Gray900
                    )

                    Spacer(Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        WorkoutDay.entries.forEach { day ->
                            ProfileChoiceChip(
                                text = day.toUiLabel(),
                                selected = day in selectedDays,
                                modifier = Modifier.weight(1f),
                                height = 40.dp,
                                cornerRadius = 12.dp,
                                fontSize = 14.sp,
                                onClick = {
                                    if (!isSaving) {
                                        selectedDayNames = ArrayList(
                                            if (day.name in selectedDayNames) {
                                                selectedDayNames - day.name
                                            } else {
                                                selectedDayNames + day.name
                                            }
                                        )
                                    }
                                }
                            )
                        }
                    }

                    Spacer(Modifier.height(38.dp))

                    Text(
                        text = "한 번에 운동할 수 있는 시간",
                        fontFamily = FitMateFontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Gray900
                    )

                    Spacer(Modifier.height(8.dp))

                    availableDurations.forEach { option ->
                        ProfileSelectableRow(
                            title = "${option}분",
                            selected = duration == option,
                            onClick = {
                                if (!isSaving) duration = option
                            }
                        )

                        Spacer(Modifier.height(6.dp))
                    }
                }

                // 6. 부담 부위
                ProfileAccordionCard(
                    title = "부담 부위",
                    summary = injurySummary,
                    iconRes = R.drawable.ic_profile_injury,
                    expanded = expandedSection == ProfileEditSection.INJURY,
                    onClick = {
                        expandedSection =
                            if (expandedSection == ProfileEditSection.INJURY) null
                            else ProfileEditSection.INJURY
                    }
                ) {
                    Spacer(Modifier.height(9.dp))

                    BodyArea.entries.chunked(3).forEach { rowItems ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { part ->
                                ProfileChoiceChip(
                                    text = part.toUiLabel(),
                                    selected = part in injuryParts,
                                    modifier = Modifier.weight(1f),
                                    height = 38.dp,
                                    horizontalPadding = 12.dp,
                                    cornerRadius = 100.dp,
                                    fontSize = 13.sp,
                                    onClick = {
                                        if (!isSaving) {
                                            injuryPartNames = ArrayList(
                                                if (part.name in injuryPartNames) {
                                                    injuryPartNames - part.name
                                                } else {
                                                    injuryPartNames + part.name
                                                }
                                            )
                                        }
                                    }
                                )
                            }
                        }

                        Spacer(Modifier.height(4.dp))
                    }

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = "피하고 싶은 운동",
                        fontFamily = FitMateFontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Gray900
                    )

                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = onOpenExerciseSelect,
                            enabled = !isSaving,
                            color = White,
                            shape = RoundedCornerShape(100.dp),
                            border = BorderStroke(1.dp, BorderDefault)
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    horizontal = 12.dp,
                                    vertical = 8.dp
                                ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    painter = painterResource(
                                        R.drawable.ic_profile_add
                                    ),
                                    contentDescription = null,
                                    tint = Color.Unspecified,
                                    modifier = Modifier.size(12.dp)
                                )

                                Text(
                                    text = "운동 추가",
                                    fontFamily = FitMateFontFamily,
                                    fontSize = 12.sp,
                                    color = Gray500
                                )
                            }
                        }

                        excludedCodes.forEach { exerciseCode ->
                            val exerciseName = exercises
                                .firstOrNull { it.code == exerciseCode }
                                ?.name ?: exerciseCode

                            Surface(
                                onClick = {
                                    onRemoveExercise(exerciseCode)
                                },
                                enabled = !isSaving,
                                color = Blue100,
                                shape = RoundedCornerShape(100.dp),
                                border = BorderStroke(1.dp, Blue500)
                            ) {
                                Box(
                                    modifier = Modifier.padding(
                                        horizontal = 12.dp,
                                        vertical = 8.dp
                                    ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = exerciseName,
                                        fontFamily = FitMateFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Blue600,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 하단 저장 버튼
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(White)
                    .padding(
                        horizontal = 24.dp,
                        vertical = 16.dp
                    )
            ) {
                val message = validationMessage ?: errorMessage

                if (message != null) {
                    Text(
                        text = message,
                        fontFamily = FitMateFontFamily,
                        fontSize = 12.sp,
                        color = Red500
                    )

                    Spacer(Modifier.height(8.dp))
                }

                Surface(
                    onClick = {
                        val ageValue = age.toIntOrNull()
                        val heightValue = height.toDoubleOrNull()

                        validationMessage = when {
                            ageValue == null || ageValue <= 0 ->
                                "올바른 나이를 입력해주세요."

                            heightValue == null ||
                                    !heightValue.isFinite() ||
                                    heightValue <= 0 ->
                                "올바른 키를 입력해주세요."

                            selectedDays.isEmpty() ->
                                "운동 가능한 요일을 선택해주세요."

                            duration <= 0 ->
                                "운동 시간을 선택해주세요."

                            method.goal != goal ->
                                "운동 방법을 다시 선택해주세요."

                            else -> null
                        }

                        if (validationMessage == null) {
                            val request = UpdateMemberProfile(
                                gender = gender,
                                age = requireNotNull(ageValue),
                                height = requireNotNull(heightValue),
                                exerciseLevel = experience,
                                currentExerciseStatus = exerciseStatus,
                                primaryGoal = goal,
                                goalStrategy = method,
                                sessionMinutes = duration,
                                availableDays = selectedDays,
                                avoidBodyAreas = injuryParts,
                                excludedExerciseCodes = excludedCodes
                            )

                            onSave(request)
                        }
                    },
                    enabled = !isSaving,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    color = if (isSaving) Gray300 else Blue600,
                    shape = RoundedCornerShape(9.dp)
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
                            fontFamily = FitMateFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileAccordionCard(
    title: String,
    summary: String,
    iconRes: Int,
    expanded: Boolean,
    onClick: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = White,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, BorderDefault)
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = 16.dp,
                vertical = 14.dp
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onClick),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(
                            color = Gray50,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = BorderDefault,
                            shape = RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(iconRes),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = title,
                        fontFamily = FitMateFontFamily,
                        fontSize = 12.sp,
                        color = Gray500
                    )

                    Text(
                        text = summary,
                        fontFamily = FitMateFontFamily,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Gray900,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Icon(
                    painter = painterResource(
                        R.drawable.ic_record_dropdown_arrow
                    ),
                    contentDescription =
                        if (expanded) "접기" else "펼치기",
                    tint = Gray600,
                    modifier = Modifier
                        .size(20.dp)
                        .graphicsLayer {
                            rotationZ = if (expanded) 180f else 0f
                        }
                )
            }

            if (expanded) {
                Spacer(Modifier.height(12.dp))

                HorizontalDivider(
                    thickness = 1.dp,
                    color = BorderDefault
                )

                Spacer(Modifier.height(8.dp))

                content()
            }
        }
    }
}

@Composable
private fun ProfileChoiceChip(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    height: Dp = 40.dp,
    horizontalPadding: Dp = 12.dp,
    cornerRadius: Dp = 100.dp,
    fontSize: TextUnit = 14.sp,
    selectedFontWeight: FontWeight = FontWeight.Bold,
    unselectedFontWeight: FontWeight = FontWeight.Normal,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.height(height),
        onClick = onClick,
        shape = RoundedCornerShape(cornerRadius),
        color = if (selected) Blue100 else White,
        border = BorderStroke(
            1.dp,
            if (selected) Blue500 else BorderDefault
        )
    ) {
        Box(
            modifier = Modifier.padding(
                horizontal = horizontalPadding
            ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                fontFamily = FitMateFontFamily,
                fontSize = fontSize,
                fontWeight = if (selected) {
                    selectedFontWeight
                } else {
                    unselectedFontWeight
                },
                color = if (selected) Blue600 else Gray500,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ProfileSelectableRow(
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) Blue100 else White,
        border = BorderStroke(
            1.dp,
            if (selected) Blue500 else BorderDefault
        )
    ) {
        Text(
            text = title,
            modifier = Modifier.padding(
                horizontal = 12.dp,
                vertical = 10.dp
            ),
            fontFamily = FitMateFontFamily,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Gray900
        )
    }
}

@Composable
private fun ProfileOptionList(
    options: List<Pair<String, String>>,
    selected: String,
    onSelect: (String) -> Unit
) {
    options.forEach { (title, description) ->
        Surface(
            modifier = Modifier.fillMaxWidth(),
            onClick = { onSelect(title) },
            shape = RoundedCornerShape(16.dp),
            color = if (selected == title) Blue100 else White,
            border = BorderStroke(
                1.dp,
                if (selected == title) Blue500 else BorderDefault
            )
        ) {
            Column(
                modifier = Modifier.padding(
                    horizontal = 12.dp,
                    vertical = 10.dp
                )
            ) {
                Text(
                    text = title,
                    fontFamily = FitMateFontFamily,
                    fontSize = 14.sp,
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
        }

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun ProfileInputRow(
    label: String,
    value: String,
    suffix: String,
    numeric: Boolean = true,
    decimal: Boolean = false,
    enabled: Boolean = true,
    onValueChange: (String) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = White,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, BorderDefault)
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = 16.dp,
                vertical = 10.dp
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                modifier = Modifier.weight(1f),
                fontFamily = FitMateFontFamily,
                fontSize = 12.sp,
                color = Gray900
            )

            BasicTextField(
                value = value,
                enabled = enabled,
                onValueChange = { input ->
                    when {
                        decimal -> {
                            if (
                                input.matches(
                                    Regex("[0-9]*\\.?[0-9]*")
                                )
                            ) {
                                onValueChange(input)
                            }
                        }

                        numeric -> {
                            onValueChange(
                                input.filter { it.isDigit() }
                            )
                        }

                        else -> onValueChange(input)
                    }
                },
                modifier = Modifier.width(90.dp),
                singleLine = true,
                textStyle = androidx.compose.ui.text.TextStyle(
                    fontFamily = FitMateFontFamily,
                    fontSize = 14.sp,
                    color = Gray900,
                    textAlign = TextAlign.End
                ),
                keyboardOptions = KeyboardOptions(
                    keyboardType = when {
                        decimal -> KeyboardType.Decimal
                        numeric -> KeyboardType.Number
                        else -> KeyboardType.Text
                    }
                )
            )

            if (suffix.isNotEmpty()) {
                Spacer(Modifier.width(8.dp))

                Text(
                    text = suffix,
                    fontFamily = FitMateFontFamily,
                    fontSize = 12.sp,
                    color = Gray500
                )
            }
        }
    }
}

@Preview(
    widthDp = 360,
    heightDp = 640,
    showBackground = true,
    showSystemUi = false,
    name = "운동 프로필 수정"
)
@Composable
private fun BodyProfileEditScreenPreview() {
    FitMateTheme {
        BodyProfileEditScreen(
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
