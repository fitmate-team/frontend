package com.fitmate.domain.model

// 갤럭시 워치에서 받은 운동 기록 (휴대폰 로컬 DB에 저장된 것)
data class WatchSession(
    val sessionId: String,
    val dailyRoutineId: Long,
    // yyyy-MM-dd
    val workoutDate: String,
    val finished: Boolean,
    // epoch millis
    val startedAt: Long,
    val endedAt: Long?,
    val exerciseSeconds: Long,
    val restSeconds: Long,
    val minHeartRate: Int?,
    val maxHeartRate: Int?,
    val avgHeartRate: Int?,
    val exercises: List<WatchExerciseResult>,
    // 10초 평균 심박
    val heartRates: List<WatchHeartRate>,
    val heartRateWarnings: List<WatchHeartRate>
)

data class WatchExerciseResult(
    val routineExerciseId: Long,
    val completedSets: Int,
    val minHeartRate: Int?,
    val maxHeartRate: Int?,
    // 이 운동 세트를 하는 데 쓴 시간 (휴식 제외)
    val exerciseSeconds: Long
)

enum class WatchOpenResult {
    OPENED,

    // 연결된 워치가 없음 (워치를 안 쓰거나 Galaxy Wearable / 블루투스 연결이 없음)
    NO_WATCH,

    // 워치는 연결됐지만 워치에 FitMate 앱이 없음
    NO_WATCH_APP,

    FAILED,

    // 마이페이지 앱 설정에서 워치 연동이 꺼져 있음
    DISABLED
}

data class WatchHeartRate(
    // epoch millis
    val time: Long,
    val bpm: Int
)
