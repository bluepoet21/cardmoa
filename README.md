# 카드모아 (CardMoa) — Phase 1

국내 주요 카드사(신한·현대·삼성·KB국민·롯데·하나·우리·NH농협·BC)의 혜택과 이벤트를 한곳에서 모아보고, **응모 완료 여부 체크 · 마감 임박(D-3) 강조 · 카드사 앱 원탭 이동 · 푸시 알림 자동 감지**를 지원하는 안드로이드 앱 및 웹앱(PWA)입니다.

## 바로 사용하기

### 1. 웹앱 (PWA — APK 설치 없이 즉시 사용)
회사 보안 정책 등으로 APK 설치가 차단된 경우 아래 주소로 접속하세요.
- **웹앱 URL**: https://bluepoet21.github.io/cardmoa/
- **앱처럼 설치**: 모바일 Chrome/Safari 메뉴 → **홈 화면에 추가**
- 선택한 카드사, 응모 체크, 북마크, 직접 추가한 혜택은 브라우저 `localStorage`에 자동 저장됩니다.

### 2. 안드로이드 APK (Phase 1)
- [Releases 페이지](https://github.com/bluepoet21/cardmoa/releases/latest)에서 `CardMoa-phase1-debug.apk`를 내려받아 설치할 수 있습니다.
- 설치 후 **내 카드·설정 → 카드사 푸시 자동 수집 → 권한 허용하러 가기**를 켜면 실제 카드사 앱 혜택 푸시가 자동 수집됩니다.

## 프로젝트 구조
- `android/` — Kotlin + Jetpack Compose 안드로이드 앱 (`com.cardmoa.app`)
- `docs/` — GitHub Pages로 배포되는 모바일 웹앱(PWA) (`index.html`, `manifest.json`, `sw.js`, `icon.svg`)
