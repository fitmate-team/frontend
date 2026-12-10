package com.fitmate.data.wear

import com.fitmate.data.local.watch.WatchExerciseResultEntity
import com.fitmate.data.local.watch.WatchHeartRateEntity
import com.fitmate.data.local.watch.WatchLocalDao
import com.fitmate.data.local.watch.WatchSessionEntity
import com.fitmate.data.local.watch.WatchWorkoutPushEntity
import com.fitmate.domain.model.ApplyWorkoutAdjustments
import com.fitmate.domain.model.AvailableWorkoutExercise
import com.fitmate.domain.model.ExerciseCatalogItem
import com.fitmate.domain.model.ExerciseGuide
import com.fitmate.domain.model.FinishWorkout
import com.fitmate.domain.model.TodayWorkout
import com.fitmate.domain.model.WorkoutAdjustmentRecommendation
import com.fitmate.domain.model.WorkoutEnvironments
import com.fitmate.domain.model.WorkoutExercise
import com.fitmate.domain.model.WorkoutLocationValidation
import com.fitmate.domain.repository.WorkoutRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

// 워치 운동은 체감 난이도를 고른 뒤에만 운동 종료 API를 보내고, 고른 난이도를 그대로 보낸다
class WatchServerUploaderTest {

    private lateinit var dao: FakeWatchDao
    private lateinit var workout: FakeWorkoutRepository
    private lateinit var uploader: WatchServerUploader

    @Before
    fun setUp() {
        dao = FakeWatchDao()
        workout = FakeWorkoutRepository()
        uploader = WatchServerUploader(dao, workout)
    }

    @Test
    fun `끝난 워치 기록이 와도 난이도를 고르기 전에는 종료 API를 보내지 않는다`() = runBlocking {
        dao.add(session("s1", status = "FINISHED"))

        uploader.sync("s1")

        assertEquals(1, workout.startCalls)
        assertTrue(workout.finishRequests.isEmpty())
        assertNull(dao.getSession("s1")!!.uploadedAt)
    }

    @Test
    fun `앱을 열 때 다시 올리기도 난이도를 고르기 전에는 종료하지 않는다`() = runBlocking {
        dao.add(session("s1", status = "FINISHED"))

        uploader.syncPending()

        assertTrue(workout.finishRequests.isEmpty())
    }

    @Test
    fun `고른 난이도를 그대로 담아 종료 API를 보내고 기록 ID를 돌려준다`() = runBlocking {
        dao.add(session("s1", status = "FINISHED", maxHeartRate = 190))
        uploader.sync("s1")

        val result = uploader.submitDifficulty("s1", "TOO_EASY")

        assertEquals(77L, result.getOrNull())
        assertEquals(1, workout.finishRequests.size)
        // 예전처럼 심박이 높다고 NEAR_LIMIT으로 바꾸지 않는다
        assertEquals("TOO_EASY", workout.finishRequests.single().perceivedDifficulty)
        assertEquals(77L, workout.finishRequests.single().workoutRecordId)
        assertTrue(dao.getSession("s1")!!.uploadedAt != null)
    }

    @Test
    fun `시작 API를 아직 못 불렀어도 난이도를 고르면 시작부터 종료까지 보낸다`() = runBlocking {
        dao.add(session("s1", status = "FINISHED"))

        val result = uploader.submitDifficulty("s1", "APPROPRIATE")

        assertEquals(77L, result.getOrNull())
        assertEquals(1, workout.startCalls)
        assertEquals("APPROPRIATE", workout.finishRequests.single().perceivedDifficulty)
    }

    @Test
    fun `종료 API가 실패하면 실패를 돌려주고 고른 난이도는 남겨 다음에 다시 보낸다`() = runBlocking {
        dao.add(session("s1", status = "FINISHED"))
        workout.finishFails = true

        val result = uploader.submitDifficulty("s1", "NEAR_LIMIT")

        assertTrue(result.isFailure)
        assertEquals("NEAR_LIMIT", dao.getSession("s1")!!.perceivedDifficulty)
        assertNull(dao.getSession("s1")!!.uploadedAt)

        // 앱을 다시 열면 같은 난이도로 다시 보낸다
        workout.finishFails = false
        uploader.syncPending()
        assertEquals(listOf("NEAR_LIMIT", "NEAR_LIMIT"), workout.finishRequests.map { it.perceivedDifficulty })
        assertTrue(dao.getSession("s1")!!.uploadedAt != null)
    }

    @Test
    fun `이미 저장된 운동은 다시 보내지 않는다`() = runBlocking {
        dao.add(session("s1", status = "FINISHED"))
        uploader.submitDifficulty("s1", "APPROPRIATE")

        uploader.syncPending()
        uploader.sync("s1")

        assertEquals(1, workout.finishRequests.size)
    }

    private fun session(id: String, status: String, maxHeartRate: Int? = null) = WatchSessionEntity(
        sessionId = id,
        dailyRoutineId = 10L,
        workoutDate = "2026-12-10",
        status = status,
        startedAt = 1_000L,
        endedAt = 600_000L,
        exerciseSeconds = 500L,
        restSeconds = 100L,
        minHeartRate = 80,
        maxHeartRate = maxHeartRate,
        avgHeartRate = 110,
        watchUpdatedAt = 600_000L,
        receivedAt = 600_000L,
        sourceNodeId = "node"
    )
}

private class FakeWatchDao : WatchLocalDao {
    private val sessions = mutableMapOf<String, WatchSessionEntity>()
    private val results = mutableMapOf<String, List<WatchExerciseResultEntity>>()

    fun add(session: WatchSessionEntity) {
        sessions[session.sessionId] = session
        results[session.sessionId] = listOf(WatchExerciseResultEntity(session.sessionId, 1L, 3, 80, 150, 300L))
    }

    private fun update(id: String, block: (WatchSessionEntity) -> WatchSessionEntity) {
        sessions[id]?.let { sessions[id] = block(it) }
    }

    override suspend fun upsertSession(session: WatchSessionEntity) { sessions[session.sessionId] = session }
    override suspend fun setServerRecord(sessionId: String, recordId: Long, startedAt: Long) =
        update(sessionId) { it.copy(serverRecordId = recordId, serverStartedAt = startedAt, uploadError = null) }
    override suspend fun markUploaded(sessionId: String, uploadedAt: Long) =
        update(sessionId) { it.copy(uploadedAt = uploadedAt, uploadError = null) }
    override suspend fun setPerceivedDifficulty(sessionId: String, difficulty: String) =
        update(sessionId) { it.copy(perceivedDifficulty = difficulty) }
    override suspend fun setUploadError(sessionId: String, error: String) =
        update(sessionId) { it.copy(uploadError = error) }
    override suspend fun getPendingUploadSessionIds(): List<String> =
        sessions.values.filter { it.status == "FINISHED" && it.uploadedAt == null }.map { it.sessionId }
    override suspend fun getWorkoutPush(): WatchWorkoutPushEntity? = null
    override suspend fun deleteExerciseResults(sessionId: String) { results.remove(sessionId) }
    override suspend fun deleteHeartRates(sessionId: String) = Unit
    override suspend fun insertExerciseResults(results: List<WatchExerciseResultEntity>) = Unit
    override suspend fun insertHeartRates(heartRates: List<WatchHeartRateEntity>) = Unit
    override suspend fun getSession(sessionId: String): WatchSessionEntity? = sessions[sessionId]
    override fun observeLatestFinishedSession(): Flow<WatchSessionEntity?> = flowOf(null)
    override suspend fun getLatestSession(dailyRoutineId: Long): WatchSessionEntity? = null
    override suspend fun getExerciseResults(sessionId: String): List<WatchExerciseResultEntity> =
        results[sessionId].orEmpty()
    override suspend fun getHeartRates(sessionId: String): List<WatchHeartRateEntity> = emptyList()
    override suspend fun upsertWorkoutPush(push: WatchWorkoutPushEntity) = Unit
}

private class FakeWorkoutRepository : WorkoutRepository {
    var startCalls = 0
    var finishFails = false
    val finishRequests = mutableListOf<FinishWorkout>()

    override suspend fun startWorkout(dailyRoutineId: Long): Result<Long> {
        startCalls++
        return Result.success(77L)
    }

    override suspend fun finishWorkout(request: FinishWorkout): Result<Unit> {
        finishRequests += request
        return if (finishFails) Result.failure(RuntimeException("서버 오류")) else Result.success(Unit)
    }

    private fun no(): Nothing = throw UnsupportedOperationException()
    override suspend fun getTodayWorkout(): Result<TodayWorkout> = no()
    override suspend fun getWorkoutEnvironments(): Result<WorkoutEnvironments> = no()
    override suspend fun getExerciseCatalog(): Result<List<ExerciseCatalogItem>> = no()
    override suspend fun validateWorkoutLocation(workoutEnvironmentId: Long): Result<WorkoutLocationValidation> = no()
    override suspend fun updateWorkoutLocation(workoutEnvironmentId: Long): Result<Unit> = no()
    override suspend fun recommendAdjustments(workoutRecordId: Long): Result<WorkoutAdjustmentRecommendation> = no()
    override suspend fun applyAdjustments(workoutRecordId: Long, request: ApplyWorkoutAdjustments): Result<Unit> = no()
    override suspend fun getAvailableExercises(dailyRoutineId: Long): Result<List<AvailableWorkoutExercise>> = no()
    override suspend fun getExerciseGuides(exerciseIds: List<Long>): Result<List<ExerciseGuide>> = no()
    override suspend fun updateDailyRoutineExercises(dailyRoutineId: Long, exercises: List<WorkoutExercise>): Result<Unit> = no()
    override suspend fun getExercisesAvailableByEnvironment(environmentId: Long): Result<List<ExerciseCatalogItem>> = no()
}
