package com.fitmate.data.local.watch

import android.content.Context
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.Upsert
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

// 휴대폰에 저장하는 갤럭시 워치 데이터: 워치에서 받은 운동 기록(세트 / 심박 / 경고)과 워치에 보낸 오늘 운동

@Entity(tableName = "watch_session", indices = [Index("dailyRoutineId")])
data class WatchSessionEntity(
    @PrimaryKey val sessionId: String,
    val dailyRoutineId: Long,
    val workoutDate: String,
    // WatchSessionStatus 이름
    val status: String,
    val startedAt: Long,
    val endedAt: Long?,
    val exerciseSeconds: Long,
    val restSeconds: Long,
    val minHeartRate: Int?,
    val maxHeartRate: Int?,
    val avgHeartRate: Int?,
    // 워치가 이 기록을 만든 시각 / 휴대폰이 받은 시각
    val watchUpdatedAt: Long,
    val receivedAt: Long,
    val sourceNodeId: String,
    // 서버 운동 기록 (운동 시작 API가 준 ID / 운동 종료까지 보낸 시각 / 마지막 실패 이유)
    val serverRecordId: Long? = null,
    // 운동 시작 API를 부른 시각. 서버는 종료 시각이 이보다 빠르면 거절한다
    val serverStartedAt: Long? = null,
    val uploadedAt: Long? = null,
    val uploadError: String? = null,
    // 휴대폰 난이도 화면에서 고른 체감 난이도 (서버 값). 고르기 전에는 운동 종료 API를 보내지 않는다
    val perceivedDifficulty: String? = null,
    // 워치에서 시작 전에 정한 중량 (WatchExerciseWeightPayload 목록 JSON). 운동 시작 API 전에 오늘 루틴에 저장한다
    val exerciseWeightsJson: String? = null
)

@Entity(
    tableName = "watch_exercise_result",
    primaryKeys = ["sessionId", "routineExerciseId"],
    foreignKeys = [
        ForeignKey(
            entity = WatchSessionEntity::class,
            parentColumns = ["sessionId"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class WatchExerciseResultEntity(
    val sessionId: String,
    val routineExerciseId: Long,
    val completedSets: Int,
    val minHeartRate: Int?,
    val maxHeartRate: Int?,
    @ColumnInfo(defaultValue = "0") val exerciseSeconds: Long = 0,
    // 오늘 루틴에서의 순서. 서버 운동 ID가 바뀌었을 때 순서로 다시 찾는다 (예전 워치 기록은 -1)
    @ColumnInfo(defaultValue = "-1") val exerciseIndex: Int = -1
)

@Entity(
    tableName = "watch_heart_rate",
    primaryKeys = ["sessionId", "time", "warning"],
    foreignKeys = [
        ForeignKey(
            entity = WatchSessionEntity::class,
            parentColumns = ["sessionId"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class WatchHeartRateEntity(
    val sessionId: String,
    val time: Long,
    val bpm: Int,
    // true면 심박 경고가 뜬 시점
    val warning: Boolean
)

// 워치에 마지막으로 보낸 오늘 운동 (한 줄만 쓴다)
@Entity(tableName = "watch_workout_push")
data class WatchWorkoutPushEntity(
    @PrimaryKey val id: Int = 0,
    // TodayWorkoutStatus 이름
    val status: String,
    val dailyRoutineId: Long?,
    val payloadJson: String,
    val sentAt: Long,
    val requestedByNodeId: String
)

@Dao
interface WatchLocalDao {

    @Upsert
    suspend fun upsertSession(session: WatchSessionEntity)

    @Query("UPDATE watch_session SET serverRecordId = :recordId, serverStartedAt = :startedAt, uploadError = NULL WHERE sessionId = :sessionId")
    suspend fun setServerRecord(sessionId: String, recordId: Long, startedAt: Long)

    @Query("UPDATE watch_session SET uploadedAt = :uploadedAt, uploadError = NULL WHERE sessionId = :sessionId")
    suspend fun markUploaded(sessionId: String, uploadedAt: Long)

    @Query("UPDATE watch_session SET perceivedDifficulty = :difficulty WHERE sessionId = :sessionId")
    suspend fun setPerceivedDifficulty(sessionId: String, difficulty: String)

    @Query("UPDATE watch_session SET uploadError = :error WHERE sessionId = :sessionId")
    suspend fun setUploadError(sessionId: String, error: String)

    // 끝났는데 아직 서버에 못 보낸 워치 운동
    @Query("SELECT sessionId FROM watch_session WHERE status = 'FINISHED' AND uploadedAt IS NULL")
    suspend fun getPendingUploadSessionIds(): List<String>

    @Query("SELECT * FROM watch_workout_push WHERE id = 0")
    suspend fun getWorkoutPush(): WatchWorkoutPushEntity?

    @Query("DELETE FROM watch_exercise_result WHERE sessionId = :sessionId")
    suspend fun deleteExerciseResults(sessionId: String)

    @Query("DELETE FROM watch_heart_rate WHERE sessionId = :sessionId")
    suspend fun deleteHeartRates(sessionId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExerciseResults(results: List<WatchExerciseResultEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHeartRates(heartRates: List<WatchHeartRateEntity>)

    // 워치는 같은 세션을 계속 덮어써 보내므로 받은 내용으로 통째로 바꾼다
    @Transaction
    suspend fun replaceSession(
        session: WatchSessionEntity,
        exercises: List<WatchExerciseResultEntity>,
        heartRates: List<WatchHeartRateEntity>
    ) {
        upsertSession(session)
        deleteExerciseResults(session.sessionId)
        deleteHeartRates(session.sessionId)
        insertExerciseResults(exercises)
        insertHeartRates(heartRates)
    }

    @Query("SELECT * FROM watch_session WHERE sessionId = :sessionId")
    suspend fun getSession(sessionId: String): WatchSessionEntity?

    @Query("SELECT * FROM watch_session WHERE status = 'FINISHED' ORDER BY endedAt DESC LIMIT 1")
    fun observeLatestFinishedSession(): Flow<WatchSessionEntity?>

    @Query("SELECT * FROM watch_session WHERE dailyRoutineId = :dailyRoutineId ORDER BY startedAt DESC LIMIT 1")
    suspend fun getLatestSession(dailyRoutineId: Long): WatchSessionEntity?

    @Query("SELECT * FROM watch_exercise_result WHERE sessionId = :sessionId")
    suspend fun getExerciseResults(sessionId: String): List<WatchExerciseResultEntity>

    @Query("SELECT * FROM watch_heart_rate WHERE sessionId = :sessionId ORDER BY time")
    suspend fun getHeartRates(sessionId: String): List<WatchHeartRateEntity>

    @Upsert
    suspend fun upsertWorkoutPush(push: WatchWorkoutPushEntity)
}

@Database(
    entities = [
        WatchSessionEntity::class,
        WatchExerciseResultEntity::class,
        WatchHeartRateEntity::class,
        WatchWorkoutPushEntity::class
    ],
    version = 6,
    exportSchema = false
)
abstract class WatchLocalDatabase : RoomDatabase() {
    abstract fun dao(): WatchLocalDao

    companion object {
        fun create(context: Context): WatchLocalDatabase =
            Room.databaseBuilder(context, WatchLocalDatabase::class.java, "fitmate_watch_phone.db")
                .addMigrations(Migration1To2, Migration2To3, Migration3To4, Migration4To5, Migration5To6)
                .build()

        // 2: 서버 업로드 상태
        private val Migration1To2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE watch_session ADD COLUMN serverRecordId INTEGER")
                db.execSQL("ALTER TABLE watch_session ADD COLUMN uploadedAt INTEGER")
                db.execSQL("ALTER TABLE watch_session ADD COLUMN uploadError TEXT")
            }
        }

        // 3: 운동별 수행 시간
        private val Migration2To3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE watch_exercise_result ADD COLUMN exerciseSeconds INTEGER NOT NULL DEFAULT 0")
            }
        }

        // 4: 서버 운동 시작 시각
        private val Migration3To4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE watch_session ADD COLUMN serverStartedAt INTEGER")
            }
        }

        // 5: 사용자가 고른 체감 난이도
        private val Migration4To5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE watch_session ADD COLUMN perceivedDifficulty TEXT")
            }
        }

        // 6: 워치에서 정한 중량 / 운동 순서
        private val Migration5To6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE watch_session ADD COLUMN exerciseWeightsJson TEXT")
                db.execSQL("ALTER TABLE watch_exercise_result ADD COLUMN exerciseIndex INTEGER NOT NULL DEFAULT -1")
            }
        }
    }
}
