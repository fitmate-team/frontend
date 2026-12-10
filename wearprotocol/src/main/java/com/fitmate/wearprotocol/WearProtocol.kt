package com.fitmate.wearprotocol

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// 휴대폰 ↔ 워치 통신 경로
// 1. 워치가 열리면 REQUEST_TODAY_WORKOUT 메시지를 보낸다
// 2. 휴대폰이 오늘 운동을 서버에서 받아 TODAY_WORKOUT 데이터 아이템으로 올린다
// 3. 워치는 세트를 끝낼 때마다 / 운동을 끝내면 SESSION_PREFIX + 세션 ID 데이터 아이템을 올린다
// 4. 휴대폰은 끝난 세션을 저장하면 SESSION_ACK_PREFIX + 세션 ID 메시지로 받았다고 알린다
object WearPaths {
    const val REQUEST_TODAY_WORKOUT = "/fitmate/request-today-workout"
    const val TODAY_WORKOUT = "/fitmate/today-workout"
    const val SESSION_PREFIX = "/fitmate/session/"
    const val SESSION_ACK_PREFIX = "/fitmate/session-ack/"

    // 휴대폰 홈의 "워치로 오늘 운동 시작하기": 워치에서 운동 화면을 연다
    const val OPEN_WORKOUT = "/fitmate/open-workout"

    // 데이터 아이템에 JSON을 담는 키
    const val KEY_PAYLOAD = "payload"
}

// 운동 중 이 심박수를 넘으면 워치가 경고한다. 나이 정보가 없어 고정값을 쓴다
const val DEFAULT_HEART_RATE_LIMIT_BPM = 170

val WearJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
    explicitNulls = false
}

// 휴대폰 → 워치: 오늘 운동
@Serializable
data class TodayWorkoutMessage(
    val status: TodayWorkoutStatus,
    val workout: WatchWorkoutPayload? = null,
    // ERROR일 때 워치에 보여줄 문구
    val message: String? = null,
    val sentAt: Long
)

@Serializable
enum class TodayWorkoutStatus {
    READY,

    // 오늘 운동하는 날이 아니거나 루틴이 없음
    NO_WORKOUT,

    // 로그인 안 됨 / 네트워크 오류 등
    ERROR
}

@Serializable
data class WatchWorkoutPayload(
    val dailyRoutineId: Long,
    // yyyy-MM-dd
    val workoutDate: String,
    val title: String,
    val restSeconds: Int,
    val heartRateLimitBpm: Int = DEFAULT_HEART_RATE_LIMIT_BPM,
    val exercises: List<WatchExercisePayload>
)

@Serializable
data class WatchExercisePayload(
    val routineExerciseId: Long,
    val name: String,
    val setCount: Int,
    val weightKg: Int? = null,
    val reps: Int? = null,
    // 시간 운동(유산소 등)
    val durationSeconds: Int? = null,
    val restSeconds: Int? = null,
    // 중량 운동. weightKg가 없으면 워치가 시작 전에 처음 쓸 중량을 정하게 한다
    val weightRequired: Boolean = false
)

// 워치 → 휴대폰: 운동 세션 기록. 같은 세션은 같은 경로로 덮어쓴다
@Serializable
data class WatchSessionPayload(
    val sessionId: String,
    val dailyRoutineId: Long,
    val workoutDate: String,
    val status: WatchSessionStatus,
    // epoch millis
    val startedAt: Long,
    val endedAt: Long? = null,
    val exerciseSeconds: Long,
    val restSeconds: Long,
    val minHeartRate: Int? = null,
    val maxHeartRate: Int? = null,
    val avgHeartRate: Int? = null,
    val exercises: List<WatchExerciseResultPayload>,
    // 10초 평균으로 줄인 심박. 원본은 워치 DB에 있다
    val heartRateSamples: List<HeartRateSamplePayload>,
    val heartRateWarnings: List<HeartRateSamplePayload>,
    val updatedAt: Long,
    // 워치에서 시작 전에 정한 중량. 휴대폰이 운동 시작 API 전에 오늘 루틴에 저장한다
    val exerciseWeights: List<WatchExerciseWeightPayload> = emptyList()
)

@Serializable
data class WatchExerciseWeightPayload(
    val routineExerciseId: Long,
    // 오늘 루틴에서의 순서. 중량을 저장하면 서버가 운동 ID를 새로 만들어 순서로 다시 찾는다
    val exerciseIndex: Int,
    val weightKg: Int
)

@Serializable
enum class WatchSessionStatus { IN_PROGRESS, FINISHED }

@Serializable
data class WatchExerciseResultPayload(
    val routineExerciseId: Long,
    // 오늘 루틴에서의 순서 (운동 ID가 바뀌었을 때 순서로 다시 찾는다). 예전 버전은 -1
    val exerciseIndex: Int = -1,
    val completedSets: Int,
    // 이 운동 세트를 하는 데 쓴 시간 (휴식 제외)
    val exerciseSeconds: Long = 0,
    val minHeartRate: Int? = null,
    val maxHeartRate: Int? = null
)

@Serializable
data class HeartRateSamplePayload(
    // epoch millis
    val time: Long,
    val bpm: Int
)
