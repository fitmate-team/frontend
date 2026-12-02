# 아키텍처

FitMate의 휴대폰 앱은 기능별 Compose UI와 MVVM을 사용한다. 기능 ViewModel은 도메인 Repository 계약을 호출하고, Hilt가 데이터 구현체를 연결한다. 모듈 목록은 [Gradle 설정](../settings.gradle.kts)을 기준으로 한다.

| 모듈 | 책임 | 직접 프로젝트 의존성 |
| --- | --- | --- |
| `:app` | 휴대폰 진입점, Hilt, 전체 내비게이션 | 기능 UI 6개, 디자인 시스템, 도메인, 데이터 |
| `:domain` | Kotlin/JVM 도메인 모델과 Repository 계약 | 없음 |
| `:data` | API·DTO·Repository 구현, 로컬 저장, 휴대폰 측 워치 연동 | 도메인, 워치 프로토콜 |
| `:presentation:designsystem` | 공통 Compose 테마와 컴포넌트 | 없음 |
| `:presentation:auth` | 로그인, 가입, 온보딩 | 도메인, 디자인 시스템 |
| `:presentation:home` | 홈 요약, 오늘 운동 및 워치 진입 | 도메인, 디자인 시스템 |
| `:presentation:routine` | 루틴 조회·생성·추천 | 도메인, 디자인 시스템 |
| `:presentation:workout` | 운동 설정·수행·종료·분석 UI | 도메인, 디자인 시스템 |
| `:presentation:record` | 운동 기록·성장 분석 | 도메인, 디자인 시스템 |
| `:presentation:mypage` | 프로필·운동 환경·앱 설정 | 도메인, 디자인 시스템 |
| `:wear` | 워치 앱과 운동 상태, 심박, 로컬 저장 및 동기화 | 디자인 시스템, 워치 프로토콜 |
| `:wearprotocol` | Kotlin/JVM 통신 경로와 직렬화 모델 | 없음 |

## 운동과 자세 분석 경계

현재 휴대폰은 운동 시작 API에서 받은 기록 ID와 루틴 ID로 수행 화면에 진입한다. 수행 화면이 세트와 시간을 관리하고, 종료 시 ViewModel이 Repository를 통해 저장한다. 워치는 자체 운동 상태와 Room 저장소를 사용하며 휴대폰으로 세션을 전달한다.

**설계 제안**은 실제 수행 경로의 지원 종목에 선택형 자세 분석을 연결하는 것이다. 프레임과 SDK는 Android 어댑터에서 처리하고 각도·반복 판정은 순수 Kotlin으로 검증한다. 초기 범위는 현재 세트의 횟수 표시와 피드백이며, 수동 완료와 서버·워치 계약을 보존한다.
