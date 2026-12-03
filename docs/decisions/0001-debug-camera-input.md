# 0001. 카메라 영상 입력 검증을 Debug 앱에 격리

## 결정

`:presentation:workout`의 Debug 소스 세트에 독립 런처 Activity와 카메라 권한을 두고, CameraX 1.6.2를 Version Catalog를 통해 `debugImplementation`으로 추가한다. 1.6.2는 이 작업에서 우선 검증하기로 승인한 버전이다. 휴대폰 Debug 변형의 운동 라이브러리 매니페스트가 이 선언을 병합한다.

## 대안과 영향

| 대안 | 장점 | 비용 |
| --- | --- | --- |
| 홈에 Debug 목적지 추가 | 앱의 실제 UI 문맥에서 확인 가능 | 초기 로그인·세션 흐름과 NavHost에 의존 |
| 독립 Debug Activity | 앱 아이콘에서 로그인이나 운동 시작 API 없이 진입 | Debug 런처에 테스트 아이콘 하나 추가 |
| 신규 모듈 | 장기적으로 배포·빌드 경계 분리 가능 | 현재 한 기능 때문에 12개 모듈의 구조를 바꿔야 함 |

`LifecycleCameraController`와 `PreviewView`로 프리뷰와 ImageAnalysis만 켠다. 프레임은 처리 즉시 닫고 원본을 보관하거나 전송하지 않는다. 화면은 분석 콜백 속도와 세션 누적 수를 약 0.5초마다 갱신한다. 전면 프리뷰 미러링과 프레임 회전 메타데이터는 다른 정보다.

세션은 포그라운드에서 활성화된 화면의 수명에 묶인다. 화면이 사라지면 analyzer를 해제하고 바인딩을 풀며, 이미 제출된 프레임 콜백이 버퍼를 해제한 뒤 실행기가 종료된다. 렌즈 전환이나 재진입은 새 세션을 시작한다.

[CameraX 릴리스](https://developer.android.com/jetpack/androidx/releases/camera) · [CameraX 아키텍처](https://developer.android.com/media/camera/camerax/architecture) · [Pixel 8 검증 절차](../experiments/pixel8-camera-input.md)
