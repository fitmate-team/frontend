package com.fitmate.presentation.mypage

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fitmate.domain.model.*
import com.fitmate.domain.repository.AuthRepository
import com.fitmate.domain.repository.CatalogRepository
import com.fitmate.domain.repository.MemberRepository
import com.fitmate.domain.repository.GymFavoriteRepository
import kotlinx.coroutines.Job
import com.fitmate.domain.model.AiTrainerSettings
import com.fitmate.domain.repository.AiTrainerSettingsRepository
import com.fitmate.domain.repository.IntegrationSettingsRepository
import com.fitmate.domain.repository.WatchRepository
import kotlinx.coroutines.flow.collect
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect

import javax.inject.Inject

data class MyPageUiState(
    val member: MemberInfo? = null,
    val workoutEnvironments: MemberWorkoutEnvironments? = null,

    val favoriteGymIds: Set<Long> = emptySet(),

    val equipmentsByLocation: Map<ExerciseLocation, List<Equipment>> =
        emptyMap(),

    val exercises: List<Exercise> = emptyList(),

    val profileDraft: UpdateMemberProfile? = null,

    val isMemberLoading: Boolean = false,
    val isEnvironmentLoading: Boolean = false,
    val isEquipmentLoading: Boolean = false,
    val isExerciseLoading: Boolean = false,
    val isSaving: Boolean = false,

    val memberErrorMessage: String? = null,
    val environmentErrorMessage: String? = null,
    val equipmentErrorMessage: String? = null,
    val exerciseErrorMessage: String? = null,
    val actionErrorMessage: String? = null,

    val isSessionEnded: Boolean = false,

    val aiTrainerSettings: AiTrainerSettings = AiTrainerSettings(),
    val isAiTrainerSettingsLoading: Boolean = true,
    val aiTrainerSettingsErrorMessage: String? = null,

    // 기기 및 건강 데이터 연동 설정
    val integrationSettings: IntegrationSettings = IntegrationSettings(),
    val isIntegrationSettingsLoading: Boolean = true,
    val integrationSettingsErrorMessage: String? = null,

    // 실제 기기 연결 및 권한 상태
    val isWatchConnected: Boolean = false,
    val isWatchConnectionChecking: Boolean = true,
)

@HiltViewModel
class MyPageViewModel @Inject constructor(
    private val memberRepository: MemberRepository,
    private val catalogRepository: CatalogRepository,
    private val authRepository: AuthRepository,
    private val gymFavoriteRepository: GymFavoriteRepository,
    private val aiTrainerSettingsRepository: AiTrainerSettingsRepository,
    private val integrationSettingsRepository: IntegrationSettingsRepository,
    private val watchRepository: WatchRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MyPageUiState())

    val uiState: StateFlow<MyPageUiState> =
        _uiState.asStateFlow()

    private var favoriteJob: Job? = null
    private var observedMemberId: Long? = null

    private var aiTrainerSettingsJob: Job? = null
    private var aiTrainerSettingsMemberId: Long? = null

    // 연동 설정 관찰
    private var integrationSettingsJob: Job? = null
    private var integrationSettingsMemberId: Long? = null

    // 워치 연결 상태 관찰
    private var watchConnectionJob: Job? = null

    // ========================================
    // 1. 마이페이지 및 회원 정보 조회
    // ========================================

    fun loadMyPage() {
        loadMember()
        loadWorkoutEnvironments()
    }

    fun loadMember() {
        if (_uiState.value.isMemberLoading ||
            _uiState.value.isSessionEnded
        ) {
            return
        }

        _uiState.update {
            it.copy(
                isMemberLoading = true,
                memberErrorMessage = null
            )
        }

        viewModelScope.launch {
            memberRepository.getMyInfo()
                .onSuccess { member ->

                    if (_uiState.value.isSessionEnded) {
                        return@onSuccess
                    }

                    _uiState.update {
                        it.copy(
                            member = member,
                            isMemberLoading = false
                        )
                    }

                    observeGymFavorites(member.id.toLong())
                    observeAiTrainerSettings(member.id.toLong())
                    observeIntegrationSettings(member.id.toLong())
                }
                .onFailure { error ->
                    error.rethrowCancellation()

                    _uiState.update {
                        it.copy(
                            isMemberLoading = false,
                            memberErrorMessage =
                                error.message
                                    ?: "회원 정보를 불러오지 못했어요."
                        )
                    }
                }
        }
    }

    // ========================================
    // 2. 운동 프로필 수정
    // ========================================

    fun startProfileEdit() {
        val member = _uiState.value.member ?: return

        _uiState.update {
            it.copy(
                profileDraft = member.toUpdateProfile(),
                actionErrorMessage = null
            )
        }
    }

    fun updateProfileDraft(
        transform: (UpdateMemberProfile) -> UpdateMemberProfile
    ) {
        _uiState.update { state ->
            val draft = state.profileDraft
                ?: return@update state

            state.copy(
                profileDraft = transform(draft)
            )
        }
    }

    fun discardProfileDraft() {
        if (_uiState.value.isSaving) return

        _uiState.update {
            it.copy(
                profileDraft = null,
                actionErrorMessage = null
            )
        }
    }

    fun saveProfile(
        onSuccess: () -> Unit = {}
    ) {
        val profile = _uiState.value.profileDraft ?: return

        if (profile.age <= 0 ||
            !profile.height.isFinite() ||
            profile.height <= 0 ||
            profile.availableDays.isEmpty() ||
            profile.sessionMinutes <= 0
        ) {
            _uiState.update {
                it.copy(
                    actionErrorMessage =
                        "운동 프로필을 다시 확인해주세요."
                )
            }
            return
        }

        executeSave(
            fallbackMessage = "프로필 수정에 실패했어요.",
            action = {
                memberRepository.updateProfile(profile)
            },
            onSuccess = { updatedMember ->
                _uiState.update {
                    it.copy(
                        member = updatedMember,
                        profileDraft = null
                    )
                }

                onSuccess()
            }
        )
    }

    // ========================================
    // 3. 제외 운동 관리
    // ========================================

    fun loadExercises(
        forceRefresh: Boolean = false
    ) {
        val state = _uiState.value

        if (state.isExerciseLoading) return

        if (!forceRefresh && state.exercises.isNotEmpty()) {
            return
        }

        _uiState.update {
            it.copy(
                isExerciseLoading = true,
                exerciseErrorMessage = null
            )
        }

        viewModelScope.launch {
            catalogRepository.getExercises()
                .onSuccess { exercises ->
                    _uiState.update {
                        it.copy(
                            exercises = exercises,
                            isExerciseLoading = false
                        )
                    }
                }
                .onFailure { error ->
                    error.rethrowCancellation()

                    _uiState.update {
                        it.copy(
                            isExerciseLoading = false,
                            exerciseErrorMessage =
                                error.message
                                    ?: "운동 목록을 불러오지 못했어요."
                        )
                    }
                }
        }
    }

    fun setExcludedExercises(
        exerciseCodes: Set<String>
    ) {
        updateProfileDraft {
            it.copy(
                excludedExerciseCodes = exerciseCodes
            )
        }
    }

    fun removeExcludedExercise(
        exerciseCode: String
    ) {
        updateProfileDraft {
            it.copy(
                excludedExerciseCodes =
                    it.excludedExerciseCodes - exerciseCode
            )
        }
    }

    // ========================================
    // 4. 운동 환경 조회
    // ========================================

    fun loadWorkoutEnvironments() {
        if (_uiState.value.isEnvironmentLoading) return

        _uiState.update {
            it.copy(
                isEnvironmentLoading = true,
                environmentErrorMessage = null
            )
        }

        viewModelScope.launch {
            memberRepository.getWorkoutEnvironments()
                .onSuccess { environments ->
                    _uiState.update {
                        it.copy(
                            workoutEnvironments = environments,
                            isEnvironmentLoading = false
                        )
                    }
                }
                .onFailure { error ->
                    error.rethrowCancellation()

                    _uiState.update {
                        it.copy(
                            isEnvironmentLoading = false,
                            environmentErrorMessage =
                                error.message
                                    ?: "운동 환경을 불러오지 못했어요."
                        )
                    }
                }
        }
    }

    // ========================================
    // 5. 기본 운동 장소 변경
    // ========================================

    fun updatePrimaryLocation(
        location: ExerciseLocation,
        onSuccess: () -> Unit = {}
    ) {
        executeSave(
            fallbackMessage = "운동 장소 변경에 실패했어요.",
            action = {
                memberRepository.updatePrimaryLocation(location)
            },
            onSuccess = {
                _uiState.update { state ->
                    state.copy(
                        member = state.member?.copy(
                            exerciseLocation = location
                        ),
                        workoutEnvironments =
                            state.workoutEnvironments?.copy(
                                primaryLocation = location
                            )
                    )
                }

                loadWorkoutEnvironments()
                loadMember()

                onSuccess()
            }
        )
    }

    // ========================================
    // 6. 운동기구 조회
    // ========================================

    fun loadEquipments(
        location: ExerciseLocation,
        forceRefresh: Boolean = false
    ) {
        val state = _uiState.value

        if (state.isEquipmentLoading) return

        if (!forceRefresh &&
            state.equipmentsByLocation.containsKey(location)
        ) {
            return
        }

        _uiState.update {
            it.copy(
                isEquipmentLoading = true,
                equipmentErrorMessage = null
            )
        }

        viewModelScope.launch {
            catalogRepository.getEquipments(location)
                .onSuccess { equipments ->
                    _uiState.update {
                        it.copy(
                            equipmentsByLocation =
                                it.equipmentsByLocation +
                                        (location to equipments),

                            isEquipmentLoading = false
                        )
                    }
                }
                .onFailure { error ->
                    error.rethrowCancellation()

                    _uiState.update {
                        it.copy(
                            isEquipmentLoading = false,
                            equipmentErrorMessage =
                                error.message
                                    ?: "운동기구를 불러오지 못했어요."
                        )
                    }
                }
        }
    }

    // ========================================
    // 7. 운동 환경 및 운동기구 수정
    // ========================================

    fun updateWorkoutEnvironment(
        environmentId: Long,
        gymName: String?,
        equipmentCodes: List<String>,
        onSuccess: () -> Unit = {}
    ) {
        executeSave(
            fallbackMessage = "운동 환경 수정에 실패했어요.",
            action = {
                memberRepository.updateWorkoutEnvironment(
                    environmentId = environmentId,
                    gymName = gymName,
                    equipmentCodes = equipmentCodes.distinct()
                )
            },
            onSuccess = { updatedEnvironment ->
                _uiState.update { state ->
                    state.copy(
                        workoutEnvironments =
                            state.workoutEnvironments?.let { current ->
                                current.copy(
                                    environments =
                                        current.environments.map {
                                            if (it.id == updatedEnvironment.id) {
                                                updatedEnvironment
                                            } else {
                                                it
                                            }
                                        }
                                )
                            }
                    )
                }

                loadWorkoutEnvironments()

                onSuccess()
            }
        )
    }

    // ========================================
    // 8. 헬스장 추가
    // ========================================

    fun addGym(
        gymName: String,
        equipmentCodes: List<String>,
        onSuccess: () -> Unit = {}
    ) {
        val trimmedName = gymName.trim()

        if (trimmedName.isBlank()) {
            _uiState.update {
                it.copy(
                    actionErrorMessage =
                        "헬스장 이름을 입력해주세요."
                )
            }
            return
        }

        executeSave(
            fallbackMessage = "헬스장 추가에 실패했어요.",
            action = {
                memberRepository.addGym(
                    gymName = trimmedName,
                    equipmentCodes = equipmentCodes.distinct()
                )
            },
            onSuccess = { addedGym ->
                _uiState.update { state ->
                    state.copy(
                        workoutEnvironments =
                            state.workoutEnvironments?.let { current ->
                                current.copy(
                                    environments =
                                        current.environments
                                            .filterNot {
                                                it.id == addedGym.id
                                            } + addedGym
                                )
                            }
                    )
                }

                loadWorkoutEnvironments()

                onSuccess()
            }
        )
    }

    // ========================================
    // 헬스장 즐겨찾기 관리
    // ========================================

    private fun observeGymFavorites(memberId: Long) {

        if (observedMemberId == memberId &&
            favoriteJob?.isActive == true
        ) {
            return
        }

        favoriteJob?.cancel()
        observedMemberId = memberId

        _uiState.update {
            it.copy(favoriteGymIds = emptySet())
        }

        favoriteJob = viewModelScope.launch {
            try {
                gymFavoriteRepository
                    .observeFavorites(memberId)
                    .collect { favoriteIds ->

                        _uiState.update {
                            it.copy(
                                favoriteGymIds = favoriteIds
                            )
                        }
                    }

            } catch (error: CancellationException) {
                throw error

            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        actionErrorMessage =
                            "즐겨찾기를 불러오지 못했어요."
                    )
                }
            }
        }
    }

    fun toggleGymFavorite(gymId: Long) {

        val memberId = _uiState.value.member
            ?.id
            ?.toLong()
            ?: return

        if (_uiState.value.isSessionEnded) return

        executeSave(
            fallbackMessage = "즐겨찾기 저장에 실패했어요.",
            action = {
                gymFavoriteRepository.toggleFavorite(
                    memberId = memberId,
                    gymId = gymId
                )

                Result.success(Unit)
            },
            onSuccess = {}
        )
    }

    // ========================================
    // 9. 로그아웃
    // ========================================

    fun logout() {
        executeSave(
            fallbackMessage = "로그아웃에 실패했어요.",
            action = {
                authRepository.logout()
            },
            onSuccess = {
                finishSession()
            }
        )
    }

    // ========================================
    // 10. 회원 탈퇴
    // ========================================

    fun deleteAccount() {
        executeSave(
            fallbackMessage = "회원 탈퇴에 실패했어요.",
            action = {
                memberRepository.deleteMe()
            },
            onSuccess = {
                clearDeletedAccountSession()
            }
        )
    }

    private fun clearDeletedAccountSession() {

        val memberId = _uiState.value.member
            ?.id
            ?.toLong()

        favoriteJob?.cancel()
        observedMemberId = null

        _uiState.update {
            it.copy(isSaving = true)
        }

        viewModelScope.launch {

            if (memberId != null) {
                try {
                    aiTrainerSettingsRepository.clearSettings(memberId)

                } catch (error: CancellationException) {
                    throw error

                } catch (error: Exception) {
                    android.util.Log.e(
                        "MyPageViewModel",
                        "AI Trainer 설정 삭제 실패",
                        error
                    )
                }
            }

            // 회원 탈퇴 시 로컬 연동 설정 삭제
            if (memberId != null) {
                try {
                    integrationSettingsRepository
                        .clearSettings(memberId)

                } catch (error: CancellationException) {
                    throw error

                } catch (error: Exception) {
                    android.util.Log.e(
                        "MyPageViewModel",
                        "연동 설정 삭제 실패",
                        error
                    )
                }
            }

            authRepository.clearSession()
                .onSuccess {
                    finishSession()
                }
                .onFailure { error ->
                    error.rethrowCancellation()

                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            actionErrorMessage =
                                "회원 탈퇴는 완료됐지만 로그인 정보 삭제에 실패했어요."
                        )
                    }
                }
        }
    }

    private fun finishSession() {

        // 헬스장 즐겨찾기 조회 중단
        favoriteJob?.cancel()
        favoriteJob = null
        observedMemberId = null

        // AI Trainer 설정 조회 중단
        aiTrainerSettingsJob?.cancel()
        aiTrainerSettingsJob = null
        aiTrainerSettingsMemberId = null

        // 연동 설정 조회 중단
        integrationSettingsJob?.cancel()
        integrationSettingsJob = null
        integrationSettingsMemberId = null

        // 워치 연결 상태 조회 중단
        watchConnectionJob?.cancel()
        watchConnectionJob = null

        _uiState.value = MyPageUiState(
            isSessionEnded = true
        )
    }

    // ========================================
    // 11. 공통 저장 및 오류 처리
    // ========================================

    fun clearActionError() {
        _uiState.update {
            it.copy(actionErrorMessage = null)
        }
    }

    private fun <T> executeSave(
        fallbackMessage: String,
        action: suspend () -> Result<T>,
        onSuccess: (T) -> Unit
    ) {
        if (_uiState.value.isSaving ||
            _uiState.value.isSessionEnded
        ) {
            return
        }

        _uiState.update {
            it.copy(
                isSaving = true,
                actionErrorMessage = null
            )
        }

        viewModelScope.launch {
            val result = try {
                action()
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                Result.failure(error)
            }

            result
                .onSuccess { data ->
                    _uiState.update {
                        it.copy(isSaving = false)
                    }

                    onSuccess(data)
                }
                .onFailure { error ->
                    error.rethrowCancellation()

                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            actionErrorMessage =
                                error.message ?: fallbackMessage
                        )
                    }
                }
        }
    }

    // =========================
// AI Trainer 설정
// =========================

    private fun observeAiTrainerSettings(
        memberId: Long
    ) {
        if (
            aiTrainerSettingsMemberId == memberId &&
            aiTrainerSettingsJob?.isActive == true
        ) {
            return
        }

        aiTrainerSettingsJob?.cancel()
        aiTrainerSettingsMemberId = memberId

        _uiState.update {
            it.copy(
                aiTrainerSettings = AiTrainerSettings(),
                isAiTrainerSettingsLoading = true,
                aiTrainerSettingsErrorMessage = null
            )
        }

        aiTrainerSettingsJob = viewModelScope.launch {
            try {
                aiTrainerSettingsRepository
                    .observeSettings(memberId)
                    .collect { settings ->

                        _uiState.update {
                            it.copy(
                                aiTrainerSettings = settings,
                                isAiTrainerSettingsLoading = false,
                                aiTrainerSettingsErrorMessage = null
                            )
                        }
                    }

            } catch (error: CancellationException) {
                throw error

            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        isAiTrainerSettingsLoading = false,
                        aiTrainerSettingsErrorMessage =
                            error.message
                                ?: "AI Trainer 설정을 불러오지 못했어요."
                    )
                }
            }
        }
    }

    // AI 루틴 조정 제안
    fun setRoutineAdjustmentEnabled(
        enabled: Boolean
    ) {
        updateAiTrainerSetting { memberId ->
            aiTrainerSettingsRepository
                .setRoutineAdjustmentEnabled(
                    memberId,
                    enabled
                )
        }
    }

    // 운동 후 난이도 질문
    fun setDifficultyQuestionEnabled(
        enabled: Boolean
    ) {
        updateAiTrainerSetting { memberId ->
            aiTrainerSettingsRepository
                .setDifficultyQuestionEnabled(
                    memberId,
                    enabled
                )
        }
    }

    // AI 추천 이유 표시
    fun setRecommendationReasonEnabled(
        enabled: Boolean
    ) {
        updateAiTrainerSetting { memberId ->
            aiTrainerSettingsRepository
                .setRecommendationReasonEnabled(
                    memberId,
                    enabled
                )
        }
    }

    // 루틴 변경 자동 적용
    fun setAutoApplyEnabled(
        enabled: Boolean
    ) {
        updateAiTrainerSetting { memberId ->
            aiTrainerSettingsRepository
                .setAutoApplyEnabled(
                    memberId,
                    enabled
                )
        }
    }

    // 공통 설정 저장 함수
    private fun updateAiTrainerSetting(
        action: suspend (Long) -> Unit
    ) {
        val state = _uiState.value

        val memberId = state.member
            ?.id
            ?.toLong()
            ?: return

        if (
            state.isSessionEnded ||
            state.isAiTrainerSettingsLoading
        ) {
            return
        }

        viewModelScope.launch {
            try {
                _uiState.update {
                    it.copy(
                        aiTrainerSettingsErrorMessage = null
                    )
                }

                action(memberId)

            } catch (error: CancellationException) {
                throw error

            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        aiTrainerSettingsErrorMessage =
                            error.message
                                ?: "설정을 저장하지 못했어요."
                    )
                }
            }
        }
    }

    // 설정 조회 재시도
    fun reloadAiTrainerSettings() {
        val memberId = _uiState.value.member
            ?.id
            ?.toLong()

        if (memberId == null) {
            loadMember()
            return
        }

        aiTrainerSettingsJob?.cancel()
        aiTrainerSettingsJob = null

        observeAiTrainerSettings(memberId)
    }

    // 설정 오류 초기화
    fun clearAiTrainerSettingsError() {
        _uiState.update {
            it.copy(
                aiTrainerSettingsErrorMessage = null
            )
        }
    }

    // ========================================
    // 기기 및 건강 데이터 연동 설정
    // ========================================

    private fun observeIntegrationSettings(
        memberId: Long
    ) {
        if (
            integrationSettingsMemberId == memberId &&
            integrationSettingsJob?.isActive == true
        ) {
            return
        }

        integrationSettingsJob?.cancel()
        integrationSettingsMemberId = memberId

        _uiState.update {
            it.copy(
                integrationSettings = IntegrationSettings(),
                isIntegrationSettingsLoading = true,
                integrationSettingsErrorMessage = null
            )
        }

        integrationSettingsJob = viewModelScope.launch {
            try {
                integrationSettingsRepository
                    .observeSettings(memberId)
                    .collect { settings ->

                        _uiState.update {
                            it.copy(
                                integrationSettings = settings,
                                isIntegrationSettingsLoading = false,
                                integrationSettingsErrorMessage = null
                            )
                        }
                    }

            } catch (error: CancellationException) {
                throw error

            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        isIntegrationSettingsLoading = false,
                        integrationSettingsErrorMessage =
                            "연동 설정을 불러오지 못했어요."
                    )
                }
            }
        }
    }

    // 앱 설정 화면 진입 시 호출
    fun loadIntegrationSettings() {

        if (_uiState.value.isSessionEnded) return

        val memberId = _uiState.value.member
            ?.id
            ?.toLong()

        if (memberId == null) {
            loadMember()
        } else {
            observeIntegrationSettings(memberId)
        }

        observeWatchConnection()
    }

    // 실제 워치 연결 상태 관찰
    private fun observeWatchConnection() {

        if (watchConnectionJob?.isActive == true) {
            return
        }

        _uiState.update {
            it.copy(isWatchConnectionChecking = true)
        }

        watchConnectionJob = viewModelScope.launch {
            try {
                watchRepository
                    .observeWatchConnection()
                    .collect { connected ->

                        _uiState.update {
                            it.copy(
                                isWatchConnected = connected,
                                isWatchConnectionChecking = false
                            )
                        }
                    }

            } catch (error: CancellationException) {
                throw error

            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        isWatchConnected = false,
                        isWatchConnectionChecking = false,
                        integrationSettingsErrorMessage =
                            "워치 연결 상태를 확인하지 못했어요."
                    )
                }
            }
        }
    }

    // 워치 연결 상태 다시 확인
    fun refreshWatchConnection() {

        watchConnectionJob?.cancel()
        watchConnectionJob = null

        observeWatchConnection()
    }

    // 앱 설정 화면 이탈 시 연결 상태 관찰 중단
    fun stopWatchConnectionObservation() {

        watchConnectionJob?.cancel()
        watchConnectionJob = null
    }

    // Galaxy Watch 연동 ON / OFF
    fun setWatchEnabled(enabled: Boolean) {

        val state = _uiState.value

        val memberId = state.member
            ?.id
            ?.toLong()
            ?: return

        if (
            state.isSessionEnded ||
            state.isIntegrationSettingsLoading ||
            state.isSaving
        ) {
            return
        }

        executeSave(
            fallbackMessage = "워치 연동 설정을 저장하지 못했어요.",
            action = {
                integrationSettingsRepository
                    .setWatchEnabled(
                        memberId = memberId,
                        enabled = enabled
                    )

                Result.success(Unit)
            },
            onSuccess = {
                if (enabled) {
                    refreshWatchConnection()
                }
            }
        )
    }

    // 연동 설정 조회 재시도
    fun reloadIntegrationSettings() {

        integrationSettingsJob?.cancel()
        integrationSettingsJob = null

        loadIntegrationSettings()
        refreshWatchConnection()
    }

    // 연동 설정 오류 초기화
    fun clearIntegrationSettingsError() {

        _uiState.update {
            it.copy(
                integrationSettingsErrorMessage = null
            )
        }
    }

    private fun Throwable.rethrowCancellation() {
        if (this is CancellationException) {
            throw this
        }
    }
}