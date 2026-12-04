
package com.fitmate.presentation.mypage

import com.fitmate.domain.model.*

// 성별
internal fun Gender.toUiLabel(): String =
    when (this) {
        Gender.MALE -> "남성"
        Gender.FEMALE -> "여성"
    }

// 운동 경력
internal fun ExerciseLevel.toUiLabel(): String =
    when (this) {
        ExerciseLevel.FIRST_TIME -> "처음이에요"
        ExerciseLevel.BEGINNER -> "초급"
        ExerciseLevel.INTERMEDIATE -> "중급"
        ExerciseLevel.ADVANCED -> "상급"
    }

// 현재 운동 상태
internal fun CurrentExerciseStatus.toUiLabel(): String =
    when (this) {
        CurrentExerciseStatus.STARTING ->
            "처음 시작"

        CurrentExerciseStatus.REGULARLY_EXERCISING ->
            "꾸준히 운동 중"

        CurrentExerciseStatus.RESTARTING ->
            "다시 운동 시작"
    }

// 운동 목표
internal fun PrimaryGoal.toUiLabel(): String =
    when (this) {
        PrimaryGoal.FAT_LOSS ->
            "체지방 감량"

        PrimaryGoal.MUSCLE_GAIN ->
            "근육 성장"

        PrimaryGoal.STRENGTH_GAIN ->
            "근력 향상"

        PrimaryGoal.BODY_RECOMPOSITION ->
            "신체 재구성"

        PrimaryGoal.FITNESS_IMPROVEMENT ->
            "체력 향상"

        PrimaryGoal.HABIT_FORMATION ->
            "운동 습관 형성"
    }

// 운동 목표 설명
internal fun PrimaryGoal.toProfileDescription(): String =
    when (this) {
        PrimaryGoal.FAT_LOSS ->
            "체지방을 줄이고 더 가벼운 몸을 만들어요"

        PrimaryGoal.MUSCLE_GAIN ->
            "근육량과 운동 볼륨을 늘려요"

        PrimaryGoal.STRENGTH_GAIN ->
            "주요 운동의 수행 능력과 중량을 높여요"

        PrimaryGoal.BODY_RECOMPOSITION ->
            "근육은 유지하거나 늘리고 체지방은 줄여요"

        PrimaryGoal.FITNESS_IMPROVEMENT ->
            "심폐지구력과 전반적인 운동 능력을 높여요"

        PrimaryGoal.HABIT_FORMATION ->
            "무리하지 않고 꾸준한 운동 습관을 만들어요"
    }

// 운동 방법
internal fun GoalStrategy.toUiLabel(): String =
    when (this) {
        GoalStrategy.FAT_LOSS_STRENGTH_FOCUS ->
            "웨이트 중심"

        GoalStrategy.FAT_LOSS_CARDIO_FOCUS ->
            "유산소 중심"

        GoalStrategy.FAT_LOSS_BALANCED ->
            "균형형"

        GoalStrategy.MUSCLE_GAIN_HYPERTROPHY_FOCUS ->
            "근비대 중심"

        GoalStrategy.MUSCLE_GAIN_BODY_PART_FOCUS ->
            "특정 부위 집중"

        GoalStrategy.MUSCLE_GAIN_FULL_BODY_BALANCED ->
            "전신 균형형"

        GoalStrategy.STRENGTH_BIG_THREE_FOCUS ->
            "3대 운동 중심"

        GoalStrategy.STRENGTH_UPPER_BODY_FOCUS ->
            "상체 근력 중심"

        GoalStrategy.STRENGTH_LOWER_BODY_FOCUS ->
            "하체 근력 중심"

        GoalStrategy.STRENGTH_OVERALL ->
            "전신 근력 향상"

        GoalStrategy.RECOMPOSITION_FAT_LOSS_PRIORITY ->
            "체지방 감량 우선"

        GoalStrategy.RECOMPOSITION_MUSCLE_GAIN_PRIORITY ->
            "근육량 증가 우선"

        GoalStrategy.RECOMPOSITION_BALANCED ->
            "균형형"

        GoalStrategy.FITNESS_CARDIORESPIRATORY_FOCUS ->
            "심폐 지구력 중심"

        GoalStrategy.FITNESS_MUSCULAR_ENDURANCE_FOCUS ->
            "근지구력 중심"

        GoalStrategy.FITNESS_OVERALL ->
            "종합 체력 향상"

        GoalStrategy.HABIT_SHORT_AND_FREQUENT ->
            "짧고 자주 운동하기"

        GoalStrategy.HABIT_THREE_TIMES_A_WEEK ->
            "주 3회 운동하기"

        GoalStrategy.HABIT_GRADUAL_INTENSITY ->
            "점진적 강도 증가"
    }

// 운동 방법 설명
internal fun GoalStrategy.toProfileDescription(): String =
    when (this) {
        GoalStrategy.FAT_LOSS_STRENGTH_FOCUS ->
            "근력 운동 비중을 높여요"

        GoalStrategy.FAT_LOSS_CARDIO_FOCUS ->
            "러닝·사이클 등 유산소 비중을 높여요"

        GoalStrategy.FAT_LOSS_BALANCED ->
            "근력 운동과 유산소를 균형 있게 진행해요"

        GoalStrategy.MUSCLE_GAIN_HYPERTROPHY_FOCUS ->
            "근육의 크기를 키우는 운동에 집중해요"

        GoalStrategy.MUSCLE_GAIN_BODY_PART_FOCUS ->
            "특정 근육 부위의 발달에 집중해요"

        GoalStrategy.MUSCLE_GAIN_FULL_BODY_BALANCED ->
            "전신 근육을 균형 있게 발달시켜요"

        GoalStrategy.STRENGTH_BIG_THREE_FOCUS ->
            "스쿼트, 벤치프레스, 데드리프트에 집중해요"

        GoalStrategy.STRENGTH_UPPER_BODY_FOCUS ->
            "상체의 근력을 높이는 데 집중해요"

        GoalStrategy.STRENGTH_LOWER_BODY_FOCUS ->
            "하체의 근력을 높이는 데 집중해요"

        GoalStrategy.STRENGTH_OVERALL ->
            "전신의 근력을 균형 있게 높여요"

        GoalStrategy.RECOMPOSITION_FAT_LOSS_PRIORITY ->
            "체지방 감소를 우선으로 진행해요"

        GoalStrategy.RECOMPOSITION_MUSCLE_GAIN_PRIORITY ->
            "근육량 증가를 우선으로 진행해요"

        GoalStrategy.RECOMPOSITION_BALANCED ->
            "체지방 감소와 근육량 증가를 함께 목표로 해요"

        GoalStrategy.FITNESS_CARDIORESPIRATORY_FOCUS ->
            "심폐 기능과 지구력을 높여요"

        GoalStrategy.FITNESS_MUSCULAR_ENDURANCE_FOCUS ->
            "근육이 오랫동안 힘을 낼 수 있도록 운동해요"

        GoalStrategy.FITNESS_OVERALL ->
            "전반적인 신체 능력을 높여요"

        GoalStrategy.HABIT_SHORT_AND_FREQUENT ->
            "짧은 운동을 꾸준히 반복해요"

        GoalStrategy.HABIT_THREE_TIMES_A_WEEK ->
            "규칙적인 주간 운동 습관을 만들어요"

        GoalStrategy.HABIT_GRADUAL_INTENSITY ->
            "부담 없이 시작해 운동 강도를 조금씩 높여요"
    }

// 운동 장소
internal fun ExerciseLocation.toUiLabel(): String =
    when (this) {
        ExerciseLocation.GYM -> "헬스장"
        ExerciseLocation.HOME -> "집"
        ExerciseLocation.OUTDOOR -> "야외"
    }

// 운동 요일
internal fun WorkoutDay.toUiLabel(): String =
    when (this) {
        WorkoutDay.MONDAY -> "월"
        WorkoutDay.TUESDAY -> "화"
        WorkoutDay.WEDNESDAY -> "수"
        WorkoutDay.THURSDAY -> "목"
        WorkoutDay.FRIDAY -> "금"
        WorkoutDay.SATURDAY -> "토"
        WorkoutDay.SUNDAY -> "일"
    }

// 부담 부위
internal fun BodyArea.toUiLabel(): String =
    when (this) {
        BodyArea.LOWER_BACK -> "허리"
        BodyArea.KNEE -> "무릎"
        BodyArea.SHOULDER -> "어깨"
        BodyArea.WRIST -> "손목"
        BodyArea.ANKLE -> "발목"
        BodyArea.NECK -> "목"
    }

// 운동 기구 분류
internal fun EquipmentCategory.toUiLabel(): String =
    when (this) {
        EquipmentCategory.FREE_WEIGHT ->
            "프리웨이트"

        EquipmentCategory.BAND_RESISTANCE ->
            "밴드/저항"

        EquipmentCategory.BENCH_RACK ->
            "벤치/랙"

        EquipmentCategory.ACCESSORY ->
            "보조 기구"

        EquipmentCategory.MACHINE_CABLE ->
            "머신/케이블"

        EquipmentCategory.CARDIO ->
            "유산소"
    }

fun List<Equipment>.toEquipmentGroupsUi(): List<EquipmentGroupUi> {
    return groupBy { it.category }
        .toList()
        .sortedBy { (category, _) ->
            when (category) {
                EquipmentCategory.FREE_WEIGHT -> 0
                EquipmentCategory.BAND_RESISTANCE -> 1
                EquipmentCategory.BENCH_RACK -> 2
                EquipmentCategory.ACCESSORY -> 3
                EquipmentCategory.MACHINE_CABLE -> 4
                EquipmentCategory.CARDIO -> 5
            }
        }
        .map { (category, equipments) ->
            EquipmentGroupUi(
                name = category.toUiLabel(),
                equipments = equipments.map { equipment ->
                    EquipmentOptionUi(
                        code = equipment.code,
                        name = equipment.name
                    )
                }
            )
        }
}

// 불필요한 소수점 제거
// 163.0 -> 163
// 165.5 -> 165.5
internal fun Double.toProfileNumber(): String {
    return if (this % 1.0 == 0.0) {
        toLong().toString()
    } else {
        toString()
    }
}
