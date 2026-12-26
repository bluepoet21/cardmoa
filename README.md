# 카드모아 (CardMoa)

국내 주요 카드사(신한·현대·삼성·KB국민·롯데·하나·우리·NH농협·BC)의 혜택과 이벤트를 한곳에서 모아보고, **내 카드 실적 관리 · 계정 동기화 · 응모 완료 체크 · 마감 임박(D-3) 강조 · 카드사 앱 원탭 이동**을 지원하는 안드로이드 앱 및 웹앱(PWA)입니다.

## 바로 사용하기

### 1. 웹앱 (PWA — APK 차단 환경용)
- **URL**: https://bluepoet21.github.io/cardmoa/
- **설치**: 모바일 Chrome/Safari 메뉴 → **홈 화면에 추가**
- **자동 업데이트**: GitHub Actions(`.github/workflows/update-events.yml`)가 매일 오전 9시(KST)에 `docs/data/events.json`을 갱신합니다. (오프라인/차단 시 기본 샘플로 자동 대체)

### 2. 안드로이드 APK (Phase 1)
- [Releases 페이지](https://github.com/bluepoet21/cardmoa/releases/tag/v1.0.0)에서 APK 링크(Google Drive)로 내려받아 설치할 수 있습니다.

## 내 카드 정보 저장 (보안 원칙)
- **전체 16자리 카드번호, CVV/CVC, 비밀번호는 절대 저장하지 않습니다.**
- 카드사, 카드 별칭, 식별용 끝 4자리(선택), 결제일, 전월 실적 목표/사용액, 연회비, 주력 업종 메모만 안전하게 저장합니다.

## 무료 DB (Supabase) 계정·동기화 설정 방법
기본적으로 모든 데이터는 브라우저 `localStorage`에 저장되며 **JSON 백업 저장/불러오기**가 가능합니다. 여러 기기에서 클라우드 동기화를 쓰고 싶다면 무료 Supabase 프로젝트를 연결하세요:

1. [Supabase](https://supabase.com)에서 무료 프로젝트를 생성합니다.
2. **SQL Editor**에서 이 저장소의 [`supabase/schema.sql`](supabase/schema.sql) 내용을 붙여넣고 실행합니다. (RLS 보안 정책 자동 적용)
3. **Project Settings → API**에서 `Project URL`과 `anon public` 키를 복사합니다.
4. 카드모아 웹앱 → **내 카드·계정 → 무료 DB(Supabase) 연결 · 로그인**에 입력한 뒤 회원가입/로그인하면 **클라우드 저장 / 불러오기**를 바로 사용할 수 있습니다.

## 프로젝트 구조
- `android/` — Kotlin + Jetpack Compose 안드로이드 앱 (`com.cardmoa.app`)
- `docs/` — GitHub Pages로 배포되는 모바일 웹앱(PWA) 및 `docs/data/events.json`
- `scripts/crawl_events.py` — 공개 이벤트 페이지 자동 수집 스크립트
- `.github/workflows/update-events.yml` — 일간 자동 크롤링 워크플로
- `supabase/schema.sql` — 무료 PostgreSQL + RLS 동기화 스키마
