# 개인정보 처리방침 — RidgePitch

**시행일:** 2026년 12월 27일  
**개발자:** Northfield Software LTD (Maani Singh)  
**등록 주소:** 89 Queens Head Road, Birmingham, UK  
**문의 이메일:** maanindersinghsidhu@gmail.com  
**개인정보 URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ridge-pitch

## 1. 오프라인 우선 아키텍처 및 로컬 데이터
RidgePitch는 Android Room 및 DataStore를 사용하여 지붕 검사, 면 치수, 싱글 프리셋, 지역별 노임을 기기에 로컬로 저장합니다. 핵심 지붕 경사, 싱글 번들, 환기 계산은 계정 등록 없이 완전히 오프라인으로 작동합니다.

## 2. 카메라 권한
선택적 `CAMERA` 권한은 차도에서 지붕 경사를 측정할 때의 CameraX 광학 경사 각도기를 위해 기기 내에서 엄격하게 사용됩니다. 카메라 프레임은 절대 녹화, 저장 또는 전송되지 않습니다.

## 3. 선택적 Pro 클라우드 기능
- **Google 로그인 및 Cloud Firestore 동기화 (선택 사항):** 기기 간에 견적을 백업하기 위해 Google 로그인을 선택하면, 견적과 설정은 테넌트 범위의 사용자 ID(`Users/{uid}`) 아래 Cloud Firestore(`fleet-03-maani` / `ridge-pitch`)에 저장됩니다.
- **Firebase AI Logic (선택적 Pro 기능):** AI 지붕 및 싱글 파서에서 사진을 선택하면, 지붕 경사 및 싱글 포장 사양을 추출하기 위해 해당 이미지가 암호화된 HTTPS를 통해 Firebase AI Logic을 거쳐 Gemini 2.5 Flash로 전송됩니다.
- **Google Play Billing:** 구독 및 평생 구매는 Google Play에서 직접 처리됩니다. Northfield Software LTD는 결제 카드 세부 정보를 수집하거나 저장하지 않습니다.

## 4. 데이터보관 및 삭제
앱 내에서 저장된 검사를 삭제하거나 언제든지 로그아웃할 수 있으며, `maanindersinghsidhu@gmail.com`으로 이메일을 보내어 전체 클라우드 계정 삭제를 요청할 수 있습니다.
