package com.fitmate.app.navigation

object Route {
    const val HOME = "home"
    const val ROUTINE = "routine"
    const val WORKOUT = "workout"
    const val RECORD = "record"
    const val MYPAGE = "mypage"

    // Auth / signup wizard
    const val LOGIN = "login"
    // 회원가입 단계 화면을 묶는 그래프. 그래프 범위로 SignupViewModel을 공유한다
    const val SIGNUP_GRAPH = "signup"
    const val SIGNUP_CREDENTIALS = "signup/credentials"
    const val AI_TRAINER_INTRO = "signup/intro"
    const val BASIC_BODY_INFO = "signup/basic-body-info"
    const val OPTIONAL_BODY_INFO = "signup/optional-body-info"
    const val EXERCISE_EXPERIENCE = "signup/exercise-experience"
    const val WORKOUT_GOAL = "signup/workout-goal"
    const val WORKOUT_METHOD = "signup/workout-method"
    const val WORKOUT_SCHEDULE = "signup/workout-schedule"
    const val WORKOUT_ENVIRONMENT = "signup/workout-environment"
    const val GYM_EQUIPMENT = "signup/gym-equipment"
    const val HOME_EQUIPMENT = "signup/home-equipment"
    const val OUTDOOR_EQUIPMENT = "signup/outdoor-equipment"
    const val EXERCISE_RESTRICTIONS = "signup/exercise-restrictions"
    const val EXERCISE_SEARCH = "signup/exercise-search"
    const val EXERCISE_ABILITY = "signup/exercise-ability"
    const val EXERCISE_RECORD_SEARCH = "signup/exercise-record-search"

    // Home
    const val WATCH_SYNC_RESULT = "home/watch-sync-result"
    // 워치 운동 마무리 (휴대폰 운동과 같은 난이도 → 신체 기록 → 분석 → 다음 운동 조정)
    const val WATCH_COMPLETION = "home/watch-completion"

    // Routine
    // 루틴 만들기 화면을 묶는 그래프. 그래프 범위로 RoutineCreateViewModel을 공유한다
    const val ROUTINE_CREATE_GRAPH = "routine/create"
    const val ROUTINE_CREATE_METHOD = "routine/create-method"
    const val ROUTINE_AI_HANDSOFF_SETUP = "routine/ai-handsoff-setup"
    const val ROUTINE_PLACE_CHANGE = "routine/place-change"
    const val ROUTINE_SCHEDULE_CHANGE = "routine/schedule-change"
    const val ROUTINE_AI_LOADING = "routine/ai-loading"
    const val ROUTINE_AI_RESULT = "routine/ai-result"
    const val ROUTINE_AI_REASON = "routine/ai-reason"
    const val ROUTINE_AI_DAY_PREVIEW = "routine/ai-day-preview"
    const val ROUTINE_MANUAL_AI_LOADING = "routine/manual-ai-loading"
    const val ROUTINE_MANUAL_DAY_DETAIL = "routine/manual-day-detail"
    const val ROUTINE_MANUAL_DAY_SELECT = "routine/manual-day-select"
    const val ROUTINE_MANUAL_EXERCISE_SELECT = "routine/manual-exercise-select"
    const val ROUTINE_EXERCISE_CONFIG = "routine/exercise-config"
    const val ROUTINE_WORKOUT_DETAIL = "routine/workout-detail"

    // Workout
    const val WORKOUT_LOCATION = "workout/location"
    const val WORKOUT_RECOMMENDATION_LOADING = "workout_recommendation_loading"
    const val WORKOUT_RECOMMENDATION = "workout_recommendation"
    const val WORKOUT_PREVIEW = "workout_preview"
    const val WORKOUT_EXERCISE_SELECT = "workout_exercise_select"
    const val WORKOUT_EXERCISE_SETTING = "workout_exercise_setting"
    const val WORKOUT_WEIGHT_SETTING = "workout_weight_setting"
    const val WORKOUT_PROGRESS = "workout_progress"

    // Record

    const val RECORD_WORKOUT_ANALYSIS = "record_workout_analysis"

    // MyPage
    const val MYPAGE_BODY_PROFILE = "mypage/body-profile"
    const val MYPAGE_WORKOUT_ENVIRONMENT = "mypage/workout-environment"
    const val MYPAGE_HOME_EQUIPMENT_EDIT = "mypage/home-equipment-edit"
    const val MYPAGE_AI_TRAINER_SETTINGS = "mypage/ai-trainer-settings"
    const val MYPAGE_APP_SETTINGS = "mypage/app-settings"
}
