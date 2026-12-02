# FitMate-Extended

FitMate-Extended는 팀 졸업 프로젝트 FitMate를 기반으로 한 개인 포트폴리오 프로젝트입니다. 기존 운동 수행 경험을 확장하고, AI 개발 도구의 제안을 실제 코드와 테스트로 검증한 과정을 GitHub에 남깁니다.

| 기여 범위 | 내용 |
| --- | --- |
| 팀 프로젝트 · FitMate | AI 기반 맞춤 운동 루틴 추천, Android 운동 관리, 스마트워치 연동. 아래의 기능 설명, 화면 자료와 팀원 정보는 원 프로젝트를 소개합니다. |
| 개인 확장 · FitMate-Extended | 개발 절차·기술 결정·검증 기록 정비. **개발 예정**인 기능은 스마트폰 카메라 기반 실시간 자세 분석, 관절 각도 측정, 반복 횟수 자동 집계, 자세 교정 피드백입니다. |

## AI-Assisted Development

ChatGPT는 기능 범위와 대안 비교, 검증 시나리오 정리에 활용합니다. Codex는 저장소 탐색, 변경 초안, 빌드·테스트와 diff 검토를 지원합니다. 개발자는 제안을 검토·수정하고 직접 확인한 결과를 PR에 기록합니다.

- [개발 로드맵](docs/roadmap.md) · [모듈 아키텍처](docs/architecture.md)
- [기술 의사결정](docs/decisions/README.md) · [기술 실험](docs/experiments/README.md)
- [AI 개발 기록](docs/ai-development/README.md) · [Phase 0 환경 및 빌드 검증](docs/ai-development/phase-0-environment-verification.md)

## 개인 저장소에서 실행

```bash
git clone https://github.com/kimdoyeon1234/FitMate-Extended.git
cd FitMate-Extended
```

Android Studio에서 프로젝트를 열고 Gradle JDK **21** 및 Android SDK **36**을 설정한 뒤 Gradle Sync를 실행합니다. Windows에서 `.\gradlew.bat assembleDebug`로 휴대폰과 워치 Debug 빌드를 확인할 수 있습니다. macOS·Linux에서는 `./gradlew assembleDebug`를 사용합니다. 실행 구성은 휴대폰 `app`, Wear OS `wear`입니다. 서버 연결 준비는 아래의 기존 FitMate 실행 안내를 참고하세요.

## 기존 팀 프로젝트 · FitMate

<div align="center">
<h1>FitMate 🏋️</h1>

<h3>운동은 나에게 맞아야 하니까</h3>

<p><strong>Fitness Should Fit You</strong></p>
<p>AI 기반 개인 맞춤형 운동 관리 서비스</p>

<p align="center">
  <img src="images/fitmate-cover.png" alt="대표 이미지" width="100%" />
</p>

</div>

## ✨ 주요 기능

### 1. 맞춤형 루틴 만들기

**AI에게 맡기기**

운동할 요일과 시간, 환경을 설정하면 AI가 개인의 목표와 운동 수준에 맞춰 주간 루틴을 생성합니다. 운동 종목과 순서, 중량과 반복 횟수 등을 제안하고 추천 이유와 예상 소요 시간을 함께 제공합니다. 사용자는 매일 어떤 운동을 얼마나 해야 할지 정하는 부담을 줄일 수 있습니다.

<p align="center">
  <img src="images/flow-1-ai-delegate.png" alt="AI에게 맡기기" width="760" />
</p>

**AI와 함께 만들기**

원하는 운동을 직접 선택하면서 필요한 단계에서 AI의 추천을 받을 수 있습니다. 자신의 운동 기록을 참고한 운동량 추천을 활용하고, 완성한 루틴의 주요 운동 부위와 예상 소요 시간을 확인합니다.

<p align="center">
  <img src="images/flow-2-ai-together.png" alt="AI와 함께 만들기" width="760" />
</p>

### 2. 상황에 맞게 루틴 변경하기

**당일 재추천**은 오늘 운동할 장소나 가능한 시간이 달라졌을 때 사용합니다. 유지 가능한 운동은 남기고 필요한 종목과 운동량을 조정합니다. 사용자는 AI의 변경안을 적용하거나 기존 루틴을 직접 수정할 수 있습니다.

<p align="center">
  <img src="images/flow-3-today-recommend.png"
       alt="당일 루틴 재추천"
       width="760" />
</p>

**주간 재생성**은 이미 수행한 기록을 보존하면서 남은 운동 일정을 다시 구성합니다. AI에게 재생성을 맡기거나 직접 구성하는 방식을 선택할 수 있어, 일정이 바뀌어도 계획 전체를 처음부터 작성할 필요가 없습니다.

<p align="center">
  <img src="images/flow-4-weekly-regenerate.png"
       alt="주간 루틴 재생성"
       width="760" />
</p>

### 3. 계획한 운동 진행하기

운동 가이드를 확인하고 계획한 순서에 따라 운동을 진행합니다. 세트 진행 상황과 운동 및 휴식 시간을 관리하며, 완료한 세트 수와 수행 시간을 기록합니다.

스마트워치 연동을 통해 운동 중 심박수와 운동 진행 상태를 확인할 수 있도록 구성합니다.

<p align="center">
  <img src="images/flow-5-workout-run.png"
       alt="운동 진행 및 가이드"
       width="500" />
</p>

**스마트워치 연동 (Wear OS)**

스마트워치를 통해 오늘의 운동을 확인하고, 휴대폰을
직접 조작하지 않아도 운동을 진행할 수 있습니다.
운동 중 중량, 반복 횟수, 세트 진행 상황 및 휴식 시간을
확인할 수 있습니다.

또한 실시간 심박수를 모니터링하고, 심박수가 지나치게
높아질 경우 경고를 제공하여 안전한 운동을 지원합니다.

운동 완료 후에는 휴대폰과 운동 기록을 동기화하며,
수집된 심박수와 운동 수행 데이터를 이후 AI 맞춤형
루틴 생성 및 운동 강도 조정에 활용합니다.

<p align="center">
  <img src="images/FE_11_Watch_Start.png" width="23%" />
  <img src="images/FE_13_Watch_Exercise.png" width="23%" />
  <img src="images/FE_12_Watch_Rest.png" width="23%" />
  <img src="images/FE_14_Watch_Complete.png" width="23%" />
</p>

<p align="center">
  운동 시작 → 운동 수행 → 세트 간 휴식 → 운동 완료
</p>

### 4. 기록과 성장 확인하기

날짜별 운동 결과와 월별 운동 횟수, 운동 시간을 조회할 수 있습니다. 신체 지표와 운동별 중량 변화, 출석률을 확인하며 자신의 운동 과정을 점검합니다.

<p align="center">
  <img src="images/flow-6-record-growth.png"
       alt="운동 기록 및 성장 분석"
       width="500" />
</p>

### 5. 운동 결과에 맞춰 운동량 조정하기

운동을 마치면 실제 수행량과 체감 난이도 등을 바탕으로 운동별 난이도를 분석합니다. AI는 너무 쉽거나 어려웠던 운동의 중량과 운동량을 어떻게 바꿀지 제안합니다.

사용자가 조정안을 선택하면, 이후 자동으로 생성하거나 재생성하는 루틴에 같은 종목이 포함될 때 반영합니다. 실제 운동 경험을 다음 계획에 활용해 자신에게 맞는 운동 강도를 찾아갈 수 있습니다.

<p align="center">
  <img src="images/flow-7-workload-adjust.png"
       alt="운동 분석 및 AI 운동량 조정"
       width="500" />
</p>

### 6. 개인 운동 프로필 및 환경 관리

사용자는 자신의 신체 정보, 운동 목표, 운동 경력, 운동 가능 시간과 부담 부위 등을 관리할 수 있습니다.

헬스장, 집, 야외 등 운동 장소별로 사용 가능한 운동기구를 등록하고, 피하고 싶은 운동을 설정하여 개인에게 적합한 루틴을 추천받을 수 있습니다.

## 🛠️ 기술 스택과 아키텍처

### 기술 스택

| 구분 | 기술 |
| --- | --- |
| 언어 | Kotlin |
| UI | Jetpack Compose, Material 3 |
| 아키텍처 | Clean Architecture, MVVM |
| 프로젝트 구조 | Multi-Module Architecture |
| 의존성 주입 | Hilt, KSP |
| 비동기 처리 | Kotlin Coroutines, Flow |
| 상태 관리 | ViewModel, StateFlow |
| 네트워크 | Retrofit, OkHttp |
| 인증 | JWT 기반 인증 |
| 화면 이동 | Navigation Compose |
| 디자인 | Figma, Compose Design System |
| 빌드 | Gradle Kotlin DSL, Gradle Wrapper |
| 협업 | Git, GitHub |

### 개발 환경

| 구분 | 환경 |
| --- | --- |
| IDE | Android Studio |
| Kotlin | 2.0.21 |
| Android Gradle Plugin | 8.13.2 |
| Minimum SDK | API 25 |
| Compile SDK | API 36 |
| Target SDK | API 36 |

의존성과 버전은 프로젝트의 Gradle 설정 및 Version Catalog에서 확인할 수 있습니다.

### 프로젝트 아키텍처

FitMate는 기능 확장과 유지보수를 고려하여 Clean Architecture와 Multi-Module 구조를 적용했습니다.

UI, 비즈니스 로직, 데이터 처리의 책임을 분리하고, 각 계층이 독립적으로 변경될 수 있도록 구성했습니다.

<p align="center">
  <img src="images/frontend-architecture.svg"
       alt="FitMate Frontend Architecture"
       width="100%" />
</p>

### 모듈 구성

| 모듈 | 역할 |
| --- | --- |
| `app` | 애플리케이션 진입점, 전체 Navigation 및 의존성 연결 |
| `domain` | 비즈니스 모델 및 Repository 인터페이스 정의 |
| `data` | API 통신, DTO 변환 및 Repository 구현 |
| `presentation:designsystem` | 공통 색상, 폰트, 아이콘 및 UI 컴포넌트 관리 |
| `presentation:feature` | 기능별 화면 및 ViewModel 관리 |

### 프로젝트 구조

```text
FitMate/
├── app/
│   └── 애플리케이션 진입점 및 Navigation
│
├── domain/
│   ├── model/
│   └── repository/
│
├── data/
│   ├── remote/
│   ├── repository/
│   └── mapper/
│
└── presentation/
    ├── designsystem/
    │   ├── component/
    │   ├── theme/
    │   └── resources/
    │
    └── feature/
        ├── auth/
        ├── home/
        ├── routine/
        ├── workout/
        ├── record/
        └── mypage/
```

### 아키텍처 선택 이유

**Clean Architecture**

화면 구현과 데이터 처리 로직을 분리하여 서버 API 또는 UI가 변경되더라도 다른 계층에 미치는 영향을 최소화하고자 적용했습니다.

**Multi-Module**

기능별 책임과 의존성을 분리하여 여러 개발자가 동시에 작업할 때 발생할 수 있는 코드 충돌을 줄이고, 기능 단위의 유지보수와 확장이 가능하도록 구성했습니다.

**MVVM**

ViewModel에서 화면에 필요한 데이터와 상태를 관리하고, Compose UI는 해당 상태를 기반으로 화면을 구성합니다.

API 요청, 로딩, 성공 및 실패 상태를 UI와 분리하여 관리함으로써 일관된 사용자 경험을 제공하도록 설계했습니다.

**Hilt**

Repository와 ViewModel 등에서 필요한 의존성을 직접 생성하지 않고 주입받도록 구성했습니다. 객체 간 결합도를 낮추고 의존성 관리를 일관되게 유지하기 위해 사용했습니다.

### 데이터 처리 및 API 연동

<p align="center">
  <img src="images/frontend-data-flow.svg"
       alt="FitMate Data Flow & API Integration"
       width="100%" />
</p>

사용자의 입력과 이벤트는 ViewModel을 통해 처리합니다.

Repository에서 서버와 통신하고 응답 데이터를 Domain Model로 변환합니다. ViewModel은 처리 결과에 따라 StateFlow를 갱신하며, Compose UI는 상태 변화를 관찰하여 화면에 반영합니다.

데이터 요청 중에는 로딩 상태를 표시하고, 요청에 실패한 경우 오류 메시지와 재시도 기능을 제공합니다.

데이터 수정 기능은 서버 요청이 성공한 이후 화면을 이동하도록 구성하여 사용자에게 실제 저장 결과를 전달합니다.

### 화면 구성 및 Navigation

FitMate는 Navigation Compose를 사용하여 화면 간 이동을 관리합니다.

하단 Navigation은 사용자가 주요 기능에 쉽게 접근할 수 있도록 다섯 개의 탭으로 구성했습니다.

<p align="center">
  <img src="images/frontend-navigation.svg"
       alt="FitMate Screen Composition & Navigation"
       width="100%" />
</p>

화면 이동 시 중복된 화면이 쌓이지 않도록 Back Stack을 관리하고, 주요 탭의 화면 상태를 유지할 수 있도록 구성했습니다.

## 🎨 UI/UX 및 디자인 시스템

FitMate는 Figma에서 설계한 UI를 기반으로 Jetpack Compose를 사용하여 화면을 구현했습니다.

기능별 화면에서 일관된 사용자 경험을 제공하기 위해 공통 디자인 요소를 Design System 모듈에서 관리합니다.

| 구분 | 구성 |
| --- | --- |
| Color | 브랜드 컬러 및 상태별 색상 |
| Typography | 공통 폰트 및 텍스트 스타일 |
| Shape | 버튼, 카드 등의 모서리 형태 |
| Spacing | 화면 여백 및 컴포넌트 간격 |
| Component | 버튼, 카드, 상단바 등 공통 UI |
| Resource | 아이콘 및 이미지 리소스 |

공통 컴포넌트와 디자인 토큰을 활용하여 중복되는 UI 코드를 줄이고, 디자인 변경 시 여러 화면에 일관되게 반영할 수 있도록 구성했습니다.

Compose Preview를 활용하여 앱 전체를 실행하지 않고도 개별 화면과 컴포넌트를 확인하며 개발했습니다.

## 🚀 실행 방법

Android Studio와 Android SDK를 준비합니다.

<details>
<summary>Android 앱 실행 방법 펼치기</summary>

### 1. 저장소 복제

```bash
git clone https://github.com/fitmate-team/frontend.git
cd frontend
```

### 2. 프로젝트 열기

Android Studio에서 복제한 프로젝트의 루트 디렉터리를 엽니다.

Gradle Sync를 실행하여 프로젝트에 필요한 의존성을 설치합니다.

### 3. Android SDK 설정

프로젝트에서 사용하는 Android SDK를 설치합니다.

- Minimum SDK: API 25
- Compile SDK: API 36
- Target SDK: API 36

Android Studio의 SDK Manager에서 필요한 SDK를 설치할 수 있습니다.

### 4. 서버 연결 설정

FitMate Backend 서버와 통신할 수 있도록 프로젝트의 API Base URL 설정을 확인합니다.

로컬 백엔드 서버를 Android Emulator에서 실행하는 경우 호스트 PC의 서버에 접근하기 위해 `10.0.2.2` 주소를 사용할 수 있습니다.

실제 기기에서 실행하는 경우 접근 가능한 서버 주소를 사용합니다.

인증 정보와 API 키 등 민감한 정보는 저장소에 커밋하지 않습니다.

### 5. 앱 실행

Android Emulator 또는 실제 Android 기기를 연결합니다.

Android Studio에서 `app` 실행 구성을 선택한 후 Run 버튼을 눌러 앱을 실행합니다.

### 6. 빌드 확인

macOS / Linux

```bash
./gradlew assembleDebug
```

Windows

```powershell
.\gradlew assembleDebug
```

빌드가 완료되면 다음 경로에서 Debug APK를 확인할 수 있습니다.

```text
app/build/outputs/apk/debug/app-debug.apk
```

</details>

## 🔗 관련 저장소

- [FitMate Backend](https://github.com/fitmate-team/backend)

## 👥 팀원

| 이름 | 담당 기능 | GitHub |
| --- | --- | --- |
| 김나영 | AI, Backend | [nayeong29](https://github.com/nayeong29) |
| 김민서 | Backend | [Linaeformin](https://github.com/Linaeformin) |
| 김도연 | Frontend | [kimdoyeon1234](https://github.com/kimdoyeon1234) |
| 김지아 | Frontend | [Lemon0610](https://github.com/Lemon0610) |
