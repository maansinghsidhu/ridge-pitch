# RidgePitch — 지붕 경사, 싱글 번들 및 NFA 용마루 환기 견적기

**RidgePitch**(`com.northfield.ridgepitch`)는 Jetpack Compose, Material 3, Room, CameraX, Jetpack Glance, Google Play Billing v8 및 Firebase AI Logic(`gemini-2.5-flash`)으로 제작된 오프라인 우선 상업용 안드로이드 지붕 견적 도구입니다.

## 핵심 기능
- **대화형 지붕 경사 각도기 및 면 폴리곤 Canvas (`2/12`–`18/12`):** 실시간 경사 승수 $\sqrt{1 + (\text{rise}/12)^2}$, 하프 피치 햅틱 디텐트, 박스/힙/갬브렐/밸리/셰드 기하학 및 빠른 지붕 프리셋.
- **CameraX 차도 광학 경사 레티クル 및 빠른 설정 타일:** CameraX와 기기 가속도계 틸트를 융합하여 차도에서 직접 박스 지붕 경사 측정 (`SightPitchTileService`).
- **완벽한 자재 물량 산출 (100% 무료 & 오프라인):** 지붕 스퀘어, 아키텍처럴/3탭/디자이너 싱글 번들, 힙 & 릿지 캡 번들, 아이스 앤 워터 쉴드 롤, 합성 언더레이먼트 롤, 10피트 드립 에지 스틱, W-밸리 후레싱, 스타터 스트립, 코일 네일.
- **IRC R806.2 1:150 / 1:300 NFA 환기 밸런스:** 실시간 용마루 환기 배기 대 소핏 흡기 밸런스 체크.
- **디스트리뷰터 주문 내보내기:** 즉시 텍스트 픽업 시트 및 포맷 안전 CSV 내보내기.
- **Pro 도구 (Play Billing v8):** Gemini 2.5 Flash 항공 지붕 및 싱글 포장 사진 파서, 지역별 철거/노임 가격, 굿/베터/베스트 브랜드 PDF 제안서, 경사 대 마진 분석, 선택적 멀티 테넌트 Cloud Firestore 동기화.

## 빌드 및 검증
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest --no-daemon
./gradlew assembleRelease --no-daemon
```
