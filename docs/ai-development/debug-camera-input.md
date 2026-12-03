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

**미실행** · Pixel 8 카메라 및 수동 운동 검증, 워치 실기기 동기화, 계측 테스트, Release APK 전체 빌드 및 실행.
