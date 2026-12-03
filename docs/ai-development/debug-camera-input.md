# CameraX Debug 입력 구현 및 검증

- 기준은 개인 저장소 `main`의 `8c9a7d7f`다. 작업 트리와 원격 URL을 확인하고 fetch 및 fast-forward 확인 후 `feat/pose-camera`에서 작업했다.
- 개발자가 작업 범위와 기술 선택 조건, 검증 항목을 승인했다. Codex는 기존 코드·공식 자료 조사, 독립 Debug Activity와 CameraX 세션 구현, 테스트 작성, Gradle 및 병합 결과 확인을 담당했다. Pixel 8에서 개발자가 직접 확인할 항목은 [실기기 절차](../experiments/pixel8-camera-input.md)에 남겼다.
- 홈 진입안과의 비교 및 리소스 설계는 [의사결정 기록](../decisions/0001-debug-camera-input.md)을 참고한다.

## 실행 결과

| 명령 또는 검증 | 실제 결과 |
| --- | --- |
| `:presentation:workout:testDebugUnitTest` | 통과. 기존 예제 1개와 신규 프레임 통계 테스트 2개, 실패·오류·건너뜀 0개 |
| `:app:assembleDebug` | 성공. `app-debug.apk` 확인 |
| `:wear:assembleDebug` | 성공. 최초 빌드에서 실행했고 최종 빌드는 최신 상태를 재사용. `wear-debug.apk` 확인 |
| `:app:processReleaseMainManifest` 및 Debug 병합 결과 검토 | 성공. Debug에는 카메라 권한, 선택 하드웨어, 테스트 런처 Activity와 CameraX 구성 서비스가 있었다. Release에는 모두 없었다. Activity 소스도 `src/debug`에만 있다. |
| 앱 `debugRuntimeClasspath`, `releaseRuntimeClasspath` 비교 및 `dependencyInsight` | 해석 실패 없음. CameraX는 Debug에서만 해석됐다. |
| Git | `git diff --check` 통과. 운동 모듈 Debug 소스와 테스트, 의존성 추가, 문서 범위로 변경을 제한했다. |

최종 Gradle 실행은 종료 코드 0, 25초였다. 초기 빌드에는 환경 검증 때와 같은 SDK XML 3/4 경고가 표시됐다.

직접 추가한 CameraX는 `camera-camera2`, `camera-core`, `camera-lifecycle`, `camera-view` 1.6.2다. 기존 카탈로그의 Activity Compose와 Lifecycle Compose를 운동 모듈 Debug에 재사용했다. Debug에는 간접적으로 Camera2 Pipe, `camera-video`, feature combination query, Viewfinder Core 1.5.1, Media3 Common·Container·Muxer 1.9.0, Guava 등이 해석된다. 영상 촬영 유스케이스는 활성화하지 않는다.

Debug의 Dagger 런타임은 CameraX 전이 경로로 2.59가 선택됐고 Release는 2.57.1이다. Hilt와 KSP 선언 및 기존 빌드 도구 버전은 유지했다. Debug/Release의 Compose Foundation 차이에는 기존 Debug UI Tooling 경로도 관여하므로 변형 차이 전체를 CameraX 영향으로 해석하지 않는다. 휴대폰 기존 화면의 실제 실행은 별도 회귀 검증이 필요하다.

## 실기기 후속 검증과 런처 태스크 수정

사용자가 수정 전 카메라 권한·렌즈·회전·종료 및 기존 운동 기능을 실기기에서 확인했다. 두 런처 아이콘이 기존 FitMate 태스크를 재사용하는 문제를 보고했다. 기기·OS 미확인 상태와 후면 카메라 측정값, 재현·재검증 절차는 [실기기 기록](../experiments/pixel8-camera-input.md)에 남겼다.

Codex는 수정 전 병합 매니페스트를 확인하고 Debug 카메라 Activity에만 고유 affinity를 지정했다. `:app:assembleDebug :app:processReleaseMainManifest`는 성공했다(21초). 병합 결과 Debug 카메라 Activity의 affinity는 `com.fitmate.app.cameraTest`이고, MainActivity에는 affinity·launchMode 재정의가 없다. Release에는 카메라 테스트 Activity·권한·affinity가 없다.

### 트러블슈팅 · 카메라 런처가 기존 FitMate 화면을 표시

1. **발견 · 개발자** — FitMate를 실행한 채 홈에서 카메라 아이콘을 누르면 기존 화면이 나타났다. 최근 앱에서 FitMate를 제거하면 카메라 화면이 열렸다.
2. **원인 분석 · Codex** — Debug 병합 매니페스트에서 두 런처 Activity에 별도 affinity나 실행 모드 지정이 없었다. 두 Activity가 앱 기본 affinity와 `standard`를 공유했으므로 런처가 기존 태스크를 전면에 가져오는 동작과 일치했다.
3. **수정 및 정적 검증 · Codex** — 카메라 Activity에만 `${applicationId}.cameraTest`를 부여했다. 기존 Activity·내비게이션과 실행 모드를 유지했다. Debug 재빌드와 양쪽 병합 매니페스트에서 적용 범위를 확인했다.
4. **수정 후 검증 · 개발자** — FitMate 실행 상태에서 카메라 진입, 두 아이콘과 최근 앱 목록의 독립 전환, 기존 화면 보존을 확인했다. 프리뷰·프레임 수신, 홈 이동·복귀, 종료·재실행도 정상으로 보고했다. [실기기 결과](../experiments/pixel8-camera-input.md)

**미실행** · 워치 연동 실기기 테스트, 계측 테스트, Release APK 전체 빌드 및 실행.
