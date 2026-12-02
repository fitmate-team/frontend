# Phase 0 개발 환경 검증

- Git의 `origin` fetch·push 대상이 개인 저장소 `kimdoyeon1234/FitMate-Extended`인 것을 로컬 설정에서 확인했다.
- Android Studio Gradle JDK 설정값은 `21`이었다. 프로젝트 로컬 설정에는 Android Studio JBR 경로가 있었다. 터미널의 `JAVA_HOME`은 Oracle JDK 경로였으며, `gradlew.bat --version`으로 Gradle 8.13과 Launcher·Daemon의 JDK 21.0.2 계열 설정을 확인했다. 터미널 빌드는 이 Java 홈을 사용했다.
- Windows에서 `./gradlew.bat assembleDebug --console=plain --warning-mode=all`을 실행했다. 결과는 종료 코드 0, 3분 59초, 작업 355개 중 142개 실행·213개 최신 상태였다.
- `app/build/outputs/apk/debug/app-debug.apk`와 `wear/build/outputs/apk/debug/wear-debug.apk`의 존재를 확인했다.
- SDK 처리 도구가 XML 버전 3까지 이해하지만 버전 4 메타데이터를 만났다는 경고가 있었다. 정확한 원인 도구는 확인하지 않았다.
- **미실행** · 클린·Release 빌드, Lint, 단위·계측·Compose UI 테스트, 실기기 설치·실행, 워치 동기화 확인.
