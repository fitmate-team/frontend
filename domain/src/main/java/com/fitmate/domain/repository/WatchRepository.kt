package com.fitmate.domain.repository

import com.fitmate.domain.model.WatchOpenResult
import com.fitmate.domain.model.WatchSession
import kotlinx.coroutines.flow.Flow

// 갤럭시 워치 연동. 워치에서 받은 운동 기록은 휴대폰 로컬 DB에 저장되어 있다
interface WatchRepository {

    // FitMate 워치 앱 연결 상태 조회
    suspend fun isWatchConnected(): Boolean

    // FitMate 워치 앱 연결 상태 실시간 관찰
    fun observeWatchConnection(): Flow<Boolean>

    // 연결된 워치에서 FitMate 운동 화면을 연다
    suspend fun openWorkoutOnWatch(): WatchOpenResult

    // 워치에서 끝난 가장 최근 운동. 새로 끝난 운동이 들어오면 다시 알려준다
    fun observeLatestFinishedSession(): Flow<WatchSession?>

    // 서버에 아직 못 올린 워치 운동을 다시 올린다
    suspend fun uploadPendingSessions()

    // 워치 운동에 고른 체감 난이도를 담아 서버에 운동 종료를 보낸다. 성공하면 서버 운동 기록 ID
    suspend fun submitDifficulty(sessionId: String, perceivedDifficulty: String): Result<Long>

    // 그 루틴으로 워치에서 한 가장 최근 운동. 운동 종료 요청의 심박수(min / max)를 채울 때 쓴다
    suspend fun getLatestSession(dailyRoutineId: Long): WatchSession?
}
