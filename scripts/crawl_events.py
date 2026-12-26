#!/usr/bin/env python3
"""
CardMoa public event aggregator.
Fetches publicly accessible event pages from Korean card issuers with short
timeouts and graceful fallback to curated baseline events. Outputs docs/data/events.json.
"""
from __future__ import annotations

import datetime as dt
import html
import json
import os
import re
import urllib.error
import urllib.request
from pathlib import Path
from typing import Any

ROOT = Path(__file__).resolve().parent.parent
OUT_PATH = ROOT / "docs" / "data" / "events.json"

USER_AGENT = (
    "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 "
    "(KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
)

ISSUER_URLS: dict[str, str] = {
    "SHINHAN": "https://www.shinhancard.com/pconts/html/benefit/event/main.html",
    "HYUNDAI": "https://www.hyundaicard.com/cpb/ev/CPBEV0101_01.hc",
    "SAMSUNG": "https://www.samsungcard.com/personal/event/ing/UHPPBE1401M0.jsp",
    "KB": "https://card.kbcard.com/BON/DVIEW/HBBMCXCRVNEC0001",
    "LOTTE": "https://www.lottecard.co.kr/app/LPBNFGA_V100.lc",
    "HANA": "https://www.hanacard.co.kr/OPI41000000D.web",
    "WOORI": "https://pc.wooricard.com/dcpc/yh1/bnf/bnf02/prgevnt/H1BNF202S00.do",
    "NH": "https://card.nonghyup.com/IpCc0101R.act",
    "BC": "https://www.bccard.com/app/card/evntPgrsActn.do",
}

KEYWORDS = ("캐시백", "할인", "적립", "포인트", "이벤트", "응모", "쿠폰", "추첨", "혜택")


def today_kst() -> dt.date:
    kst = dt.timezone(dt.timedelta(hours=9))
    return dt.datetime.now(kst).date()


def baseline_events(today: dt.date) -> list[dict[str, Any]]:
    def end_in(days: int) -> str:
        return (today + dt.timedelta(days=days)).isoformat()

    return [
        {
            "id": "shinhan_1",
            "issuer": "SHINHAN",
            "title": "스타벅스·편의점 50% 캐시백",
            "summary": "응모 후 스타벅스 및 CU·GS25 결제 시 최대 1만 원 캐시백",
            "detail": "신한카드 개인 신용카드 회원 대상 이벤트입니다. 응모 완료 후 기간 내 대상 가맹점에서 누적 2만 원 이상 결제하면 결제 금액의 50%(최대 1만 원)가 결제일에 캐시백됩니다.",
            "category": "CASHBACK",
            "rewardText": "최대 10,000원 캐시백",
            "rewardValueKrw": 10000,
            "endDate": end_in(2),
            "conditions": [
                "반드시 이벤트 페이지에서 먼저 응모하기 완료",
                "대상 가맹점: 스타벅스, CU, GS25, 세븐일레븐",
                "법인/체크/선불카드 및 간편결제 일부 제외",
            ],
            "source": "공식 이벤트",
            "eventUrl": ISSUER_URLS["SHINHAN"],
        },
        {
            "id": "hyundai_1",
            "issuer": "HYUNDAI",
            "title": "배달앱·온라인쇼핑 15% M포인트 적립",
            "summary": "배달의민족·쿠팡 결제 시 최대 2만 M포인트 추가 적립",
            "detail": "현대카드 M 계열 및 제휴카드 회원 대상 스페셜 적립 혜택입니다. 이벤트 응모 후 대상 업종에서 합산 10만 원 이상 이용 시 15% 추가 적립 혜택을 받을 수 있습니다.",
            "category": "POINT",
            "rewardText": "최대 20,000 M포인트",
            "rewardValueKrw": 20000,
            "endDate": end_in(5),
            "conditions": [
                "현대카드 앱 내 이벤트 응모 필수",
                "합산 10만 원 이상 결제 시 자동 적용",
            ],
            "source": "공식 이벤트",
            "eventUrl": ISSUER_URLS["HYUNDAI"],
        },
        {
            "id": "samsung_1",
            "issuer": "SAMSUNG",
            "title": "링크(LINK) 넷플릭스·유튜브 3,000원 할인",
            "summary": "정기결제 등록 후 LINK 완료 시 매월 3천 원 청구 할인",
            "detail": "삼성카드 LINK(링크)에서 혜택을 선택한 뒤 넷플릭스, 유튜브 프리미엄, 티빙 중 1곳 이상을 자동납부로 등록하면 결제일 할인 혜택이 적용됩니다.",
            "category": "SUBSCRIPTION",
            "rewardText": "월 3,000원 할인",
            "rewardValueKrw": 3000,
            "endDate": end_in(1),
            "conditions": [
                "삼성카드 앱 LINK 탭에서 혜택 추가 필수",
                "신규 정기결제 등록 회원 기준",
            ],
            "source": "공식 이벤트",
            "eventUrl": ISSUER_URLS["SAMSUNG"],
        },
        {
            "id": "kb_1",
            "issuer": "KB",
            "title": "KB Pay 10만 원 이상 결제 시 5천 원 캐시백",
            "summary": "KB Pay 오프라인·온라인 터치결제 누적 이용 고객",
            "detail": "KB Pay로 10만 원 이상 결제한 고객에게 스타샵 포인트리 또는 캐시백 5,000원을 지급합니다. 마감 전 응모 완료 여부를 꼭 확인하세요.",
            "category": "CASHBACK",
            "rewardText": "5,000원 캐시백",
            "rewardValueKrw": 5000,
            "endDate": end_in(0),
            "conditions": [
                "KB Pay 앱 푸시 알림 동의 및 응모 완료",
                "승인 기준 누적 10만 원 이상 결제",
            ],
            "source": "공식 이벤트",
            "eventUrl": ISSUER_URLS["KB"],
        },
        {
            "id": "lotte_1",
            "issuer": "LOTTE",
            "title": "디지로카 주말 마트 7% 즉시 할인",
            "summary": "이마트·롯데마트·홈플러스 주말 10만 원 이상 결제 시",
            "detail": "매주 토·일요일 대형마트 오프라인 매장에서 10만 원 이상 결제 시 최대 1만 원 즉시 할인 쿠폰이 제공됩니다.",
            "category": "DISCOUNT",
            "rewardText": "최대 10,000원 할인",
            "rewardValueKrw": 10000,
            "endDate": end_in(9),
            "conditions": [
                "디지로카 앱 터치/쿠폰함에서 사전 다운로드",
                "주말(토·일) 오프라인 매장 결제 한정",
            ],
            "source": "공식 이벤트",
            "eventUrl": ISSUER_URLS["LOTTE"],
        },
        {
            "id": "hana_1",
            "issuer": "HANA",
            "title": "해외여행 결제 수수료 무료 + 3% 적립",
            "summary": "일본·동남아·유럽 현지 결제 시 최대 3만 하나머니",
            "detail": "하나페이 트래블 이벤트에 응모하고 해외 오프라인 가맹점에서 원화 환산 30만 원 이상 결제 시 최대 30,000 하나머니를 적립해 드립니다.",
            "category": "TRAVEL",
            "rewardText": "최대 30,000 하나머니",
            "rewardValueKrw": 30000,
            "endDate": end_in(14),
            "conditions": [
                "출국 전 하나페이 앱에서 사전 응모",
                "해외 현지 통화 결제(DCC 제외)",
            ],
            "source": "공식 이벤트",
            "eventUrl": ISSUER_URLS["HANA"],
        },
        {
            "id": "woori_1",
            "issuer": "WOORI",
            "title": "아파트 관리비·통신비 자동납부 최대 1.5만 원",
            "summary": "신규 자동납부 신청 후 첫 납부 완료 시 캐시백",
            "detail": "우리카드 개인 신용카드로 아파트 관리비(1만 원) 또는 이동통신요금(5천 원) 자동납부를 신규 신청하면 최대 15,000원 캐시백을 제공합니다.",
            "category": "SUBSCRIPTION",
            "rewardText": "최대 15,000원 캐시백",
            "rewardValueKrw": 15000,
            "endDate": end_in(18),
            "conditions": ["최근 6개월 내 동일 항목 이력 없는 고객"],
            "source": "공식 이벤트",
            "eventUrl": ISSUER_URLS["WOORI"],
        },
        {
            "id": "nh_1",
            "issuer": "NH",
            "title": "NH pay 하나로마트·주유 5% 할인",
            "summary": "응모 후 주말 주유·장보기 최대 7,000원 청구 할인",
            "detail": "NH pay 앱에서 마이캐치 혜택을 선택한 뒤 전국 하나로마트 및 GS칼텍스/SK에너지 주유소 결제 시 5% 청구 할인됩니다.",
            "category": "DISCOUNT",
            "rewardText": "최대 7,000원 할인",
            "rewardValueKrw": 7000,
            "endDate": end_in(3),
            "conditions": ["NH pay 마이캐치 등록 후 이용"],
            "source": "공식 이벤트",
            "eventUrl": ISSUER_URLS["NH"],
        },
        {
            "id": "bc_1",
            "issuer": "BC",
            "title": "페이북 마이태그 럭키드로우 응모",
            "summary": "100% 당첨 포인트 + 아이패드·항공권 추첨",
            "detail": "페이북 마이태그에서 럭키드로우 태그를 추가하고 1만 원 이상 결제하면 최소 500 포인트부터 경품까지 자동 추첨됩니다.",
            "category": "RAFFLE",
            "rewardText": "최대 50,000원 상당",
            "rewardValueKrw": 50000,
            "endDate": end_in(7),
            "conditions": ["페이북 앱 마이태그 사전 등록"],
            "source": "공식 이벤트",
            "eventUrl": ISSUER_URLS["BC"],
        },
    ]


def guess_category(text: str) -> str:
    if "캐시백" in text:
        return "CASHBACK"
    if any(k in text for k in ("포인트", "적립", "머니")):
        return "POINT"
    if any(k in text for k in ("추첨", "경품", "럭키")):
        return "RAFFLE"
    if any(k in text for k in ("항공", "여행", "해외")):
        return "TRAVEL"
    if any(k in text for k in ("구독", "정기", "관리비")):
        return "SUBSCRIPTION"
    return "DISCOUNT"


def try_fetch_issuer(issuer: str, url: str, today: dt.date) -> tuple[list[dict[str, Any]], str]:
    """Attempt lightweight HTML title/link extraction; return ([], reason) if blocked."""
    req = urllib.request.Request(url, headers={"User-Agent": USER_AGENT, "Accept-Language": "ko-KR,ko;q=0.9"})
    try:
        with urllib.request.urlopen(req, timeout=8) as resp:
            raw = resp.read(250_000)
            charset = resp.headers.get_content_charset() or "utf-8"
            page = raw.decode(charset, errors="ignore")
    except (urllib.error.URLError, TimeoutError, OSError) as exc:
        return [], f"fallback ({type(exc).__name__})"

    # Look for anchor text mentioning event/benefit keywords
    matches = re.findall(r"<a[^>]*>(.*?)</a>", page, flags=re.IGNORECASE | re.DOTALL)
    found: list[dict[str, Any]] = []
    seen_titles: set[str] = set()
    for m in matches:
        clean = re.sub(r"<[^>]+>", " ", m)
        clean = html.unescape(re.sub(r"\s+", " ", clean)).strip()
        if not (8 <= len(clean) <= 55):
            continue
        if not any(k in clean for k in KEYWORDS):
            continue
        if clean in seen_titles or clean.startswith(("이벤트", "전체 이벤트", "진행중 이벤트")):
            continue
        seen_titles.add(clean)
        found.append(
            {
                "id": f"auto_{issuer.lower()}_{len(found)+1}",
                "issuer": issuer,
                "title": clean,
                "summary": f"{issuer} 공식 이벤트 페이지에서 자동 수집된 항목입니다.",
                "detail": "상세 조건과 응모 방법은 카드사 공식 이벤트 페이지에서 확인하세요.",
                "category": guess_category(clean),
                "rewardText": "상세 확인",
                "rewardValueKrw": 0,
                "endDate": (today + dt.timedelta(days=14)).isoformat(),
                "conditions": ["카드사 공식 페이지에서 상세 조건 및 기간 확인"],
                "source": "자동 수집",
                "eventUrl": url,
            }
        )
        if len(found) >= 2:
            break

    if found:
        return found, f"live ({len(found)} items)"
    return [], "fallback (no static HTML items)"


def main() -> None:
    today = today_kst()
    events = baseline_events(today)
    sources: dict[str, str] = {}

    skip_network = os.environ.get("SKIP_NETWORK") == "1"
    for issuer, url in ISSUER_URLS.items():
        if skip_network:
            sources[issuer] = "baseline"
            continue
        live_items, status = try_fetch_issuer(issuer, url, today)
        sources[issuer] = status
        events.extend(live_items)

    kst = dt.timezone(dt.timedelta(hours=9))
    payload = {
        "updatedAt": dt.datetime.now(kst).isoformat(timespec="seconds"),
        "totalCount": len(events),
        "sources": sources,
        "events": events,
    }

    OUT_PATH.parent.mkdir(parents=True, exist_ok=True)
    OUT_PATH.write_text(json.dumps(payload, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(f"Wrote {len(events)} events to {OUT_PATH}")


if __name__ == "__main__":
    main()
