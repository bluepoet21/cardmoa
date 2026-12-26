#!/usr/bin/env python3
"""
CardMoa public event aggregator.
Uses verified real deep-link event pages where available, clearly labels
list-only issuer pages with linkType="list" (never fake-specific titles),
and extracts real <a href="..."> deep links when crawling live HTML.
"""
from __future__ import annotations

import datetime as dt
import html
import json
import os
import re
import urllib.error
import urllib.parse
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
    "SAMSUNG": "https://www.samsungcard.com/personal/event/ing/UHPPBE1401M0.jsp?click=gnb_benefit_event",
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


def verified_events(today: dt.date) -> list[dict[str, Any]]:
    def end_in(days: int) -> str:
        return (today + dt.timedelta(days=days)).isoformat()

    return [
        {
            "id": "shinhan_2014408",
            "issuer": "SHINHAN",
            "title": "포인트 자동 투자하고 최대 10,000P 받기",
            "summary": "포인트 자동투자 가입 시 3,000P + 매수 체결 시 7,000P 추가 적립",
            "detail": "신한은행·신한투자증권 제휴계좌 보유고객 대상 이벤트입니다. 포인트 자동투자 가입 시 3,000P, 매수 체결 시 7,000P를 추가 적립해 최대 10,000P를 받을 수 있습니다.",
            "category": "POINT",
            "rewardText": "최대 10,000P 적립",
            "rewardValueKrw": 10000,
            "endDate": "2026-12-31",
            "conditions": [
                "행사기간: 2026.11.16 ~ 2026.12.31",
                "신한은행, 신한투자증권 제휴계좌 보유고객 (1인 1회)",
                "상세 페이지 내 [3,000 포인트 받기] 버튼 클릭 필수",
            ],
            "source": "공식 직링크",
            "linkType": "direct",
            "eventUrl": "https://www.shinhancard.com/pconts/html/benefit/event/2014408_2239.html",
        },
        {
            "id": "shinhan_1234618",
            "issuer": "SHINHAN",
            "title": "외항사·해외 숙박·현지 오프라인 외화 결제 이벤트",
            "summary": "에어비앤비·부킹닷컴·트립닷컴 및 해외 현지 오프라인 외화 결제",
            "detail": "외항사 공식 홈페이지 항공권, 에어비앤비/부킹닷컴/트립닷컴 숙박 플랫폼, 또는 미국·일본·베트남·싱가포르·홍콩·대만·태국 등 현지 오프라인 외화 결제 대상 이벤트입니다.",
            "category": "TRAVEL",
            "rewardText": "해외 외화결제 혜택",
            "rewardValueKrw": 10000,
            "endDate": end_in(14),
            "conditions": [
                "외항사 공식홈페이지 외화 결제 또는 대상 숙박 플랫폼 외화 결제",
                "상세 조건·기간은 연결된 공식 이벤트 페이지에서 확인",
            ],
            "source": "공식 직링크",
            "linkType": "direct",
            "eventUrl": "https://www.shinhancard.com/pconts/html/benefit/event/1234618_2239.html",
        },
        {
            "id": "kb_1002515",
            "issuer": "KB",
            "title": "돌아온 해외이용수수료 최대 100만 포인트백!",
            "summary": "응모 후 해외 승인 원화청구금액의 1.1% 포인트리 지급",
            "detail": "KB국민카드 해외 승인 건에 대해 총 원화 결제 금액의 1.1%(최대 100만 포인트리)를 포인트백합니다. 응모는 필수이며 응모와 이용 순서는 관계없습니다.",
            "category": "TRAVEL",
            "rewardText": "최대 1,000,000P",
            "rewardValueKrw": 1000000,
            "endDate": "2027-01-29",
            "conditions": [
                "응모 필수 (응모와 이용 순서 무관)",
                "2027.1.29(금) 이내 매입된 해외 승인 원화청구금액 기준",
                "카카오페이 등록 이용 등 국내 이용금액 제외",
            ],
            "source": "공식 직링크",
            "linkType": "direct",
            "eventUrl": "https://card.kbcard.com/BON/DVIEW/HBBMCXCRVNEC0001?mainCC=a&eventNum=1002515",
        },
        {
            "id": "woori_30006317",
            "issuer": "WOORI",
            "title": "카드의정석2 SUPER 이용하면 HoteLux Elite 등급 무료",
            "summary": "카드의정석2 SUPER 고객 대상 HoteLux Elite 등급 혜택",
            "detail": "우리카드 카드의정석2 SUPER 이용 고객에게 글로벌 럭셔리 호텔 멤버십 HoteLux Elite 등급 혜택을 제공합니다.",
            "category": "TRAVEL",
            "rewardText": "HoteLux Elite 무료",
            "rewardValueKrw": 50000,
            "endDate": "2027-09-16",
            "conditions": [
                "카드의정석2 SUPER 카드 이용 고객 대상",
                "여신금융협회 심의필 기간: 2026.09.17 ~ 2027.09.16",
            ],
            "source": "공식 직링크",
            "linkType": "direct",
            "eventUrl": "https://pc.wooricard.com/dcpc/yh1/bnf/bnf02/prgevnt/movePrgEvntDtl.do?evntSrno=30006317",
        },
        {
            "id": "woori_30006533",
            "issuer": "WOORI",
            "title": "우리카드 업종별 무이자·부분무이자 할부 종합 안내",
            "summary": "백화점·병원·항공/여행 2~5개월, 온라인 2~4개월 무이자 할부",
            "detail": "건당 5만 원 이상 결제 시 업종별 무이자 및 부분무이자 할부 혜택을 제공합니다. (백화점/손해보험/병원/항공 2~5개월, 온라인 2~4개월, 세금/대형마트/학원 2~3개월 등)",
            "category": "DISCOUNT",
            "rewardText": "최대 5개월 무이자",
            "rewardValueKrw": 0,
            "endDate": end_in(30),
            "conditions": [
                "건당 5만 원 이상 결제 건 적용",
                "할부개월수 변경 및 분할납부 전환 시 무이자 제외",
            ],
            "source": "공식 직링크",
            "linkType": "direct",
            "eventUrl": "https://pc.wooricard.com/dcpc/yh1/bnf/bnf02/prgevnt/H1BNF202S01.do?evntSrno=30006533",
        },
        {
            "id": "hyundai_cashback_list",
            "issuer": "HYUNDAI",
            "title": "현대카드 진행 중 캐시백 이벤트 모아보기",
            "summary": "현대카드 공식 이벤트 페이지에서 '캐시백' 필터로 바로 확인",
            "detail": "현대카드는 개별 이벤트 URL이 동적으로 생성되어 공식 검색 필터(캐시백) 결과 페이지로 바로 연결합니다.",
            "category": "CASHBACK",
            "rewardText": "카드사 필터 확인",
            "rewardValueKrw": 0,
            "endDate": end_in(30),
            "conditions": [
                "현대카드 공식 사이트 '캐시백' 검색 결과 페이지로 이동합니다",
            ],
            "source": "목록 페이지",
            "linkType": "list",
            "eventUrl": "https://www.hyundaicard.com/cpb/ev/CPBEV0101_01.hc?searchWord=%EC%BA%90%EC%8B%9C%EB%B0%B1",
        },
        {
            "id": "hyundai_point_list",
            "issuer": "HYUNDAI",
            "title": "현대카드 M포인트 사용·적립 이벤트 모아보기",
            "summary": "현대카드 공식 이벤트 페이지에서 '포인트' 필터로 바로 확인",
            "detail": "뚜레쥬르·투썸플레이스·노브랜드 버거 등 M포인트 사용/적립 혜택을 현대카드 공식 검색 결과 페이지에서 바로 확인하세요.",
            "category": "POINT",
            "rewardText": "M포인트 혜택 확인",
            "rewardValueKrw": 0,
            "endDate": end_in(30),
            "conditions": [
                "현대카드 공식 사이트 '포인트' 검색 결과 페이지로 이동합니다",
            ],
            "source": "목록 페이지",
            "linkType": "list",
            "eventUrl": "https://www.hyundaicard.com/cpb/ev/CPBEV0101_01.hc?searchWord=%ED%8F%AC%EC%9D%B8%ED%8A%B8",
        },
        {
            "id": "samsung_list",
            "issuer": "SAMSUNG",
            "title": "삼성카드 진행 중인 이벤트 전체 보기",
            "summary": "삼성카드 공식 이벤트 목록 페이지로 바로 이동",
            "detail": "삼성카드는 로그인/앱 환경에 따라 개인화 LINK 혜택을 제공하므로 공식 이벤트 목록 페이지로 연결됩니다.",
            "category": "DISCOUNT",
            "rewardText": "공식 목록 확인",
            "rewardValueKrw": 0,
            "endDate": end_in(30),
            "conditions": [
                "삼성카드 앱 LINK 또는 공식 이벤트 목록에서 개별 응모",
            ],
            "source": "목록 페이지",
            "linkType": "list",
            "eventUrl": ISSUER_URLS["SAMSUNG"],
        },
        {
            "id": "lotte_list",
            "issuer": "LOTTE",
            "title": "롯데카드(디지로카) 진행 중인 이벤트 보기",
            "summary": "롯데카드 공식 이벤트 목록 페이지로 바로 이동",
            "detail": "디지로카 터치/쿠폰 및 공식 이벤트 목록 페이지로 연결됩니다.",
            "category": "DISCOUNT",
            "rewardText": "공식 목록 확인",
            "rewardValueKrw": 0,
            "endDate": end_in(30),
            "conditions": [
                "디지로카 앱 또는 공식 웹 이벤트 페이지에서 개별 확인",
            ],
            "source": "목록 페이지",
            "linkType": "list",
            "eventUrl": ISSUER_URLS["LOTTE"],
        },
        {
            "id": "hana_list",
            "issuer": "HANA",
            "title": "하나카드(하나페이) 진행 중인 이벤트 보기",
            "summary": "하나카드 공식 이벤트/혜택 페이지로 바로 이동",
            "detail": "하나페이 공식 이벤트 목록에서 트래블/캐시백 이벤트를 확인할 수 있습니다.",
            "category": "TRAVEL",
            "rewardText": "공식 목록 확인",
            "rewardValueKrw": 0,
            "endDate": end_in(30),
            "conditions": [
                "하나페이 앱 또는 공식 웹 페이지에서 개별 확인",
            ],
            "source": "목록 페이지",
            "linkType": "list",
            "eventUrl": ISSUER_URLS["HANA"],
        },
        {
            "id": "nh_list",
            "issuer": "NH",
            "title": "NH농협카드 진행 중인 이벤트 보기",
            "summary": "NH농협카드 공식 이벤트 목록 페이지로 바로 이동",
            "detail": "NH pay 마이캐치 및 공식 이벤트 목록 페이지로 연결됩니다.",
            "category": "DISCOUNT",
            "rewardText": "공식 목록 확인",
            "rewardValueKrw": 0,
            "endDate": end_in(30),
            "conditions": [
                "NH pay 앱 또는 공식 웹 페이지에서 개별 확인",
            ],
            "source": "목록 페이지",
            "linkType": "list",
            "eventUrl": ISSUER_URLS["NH"],
        },
        {
            "id": "bc_list",
            "issuer": "BC",
            "title": "BC카드(페이북) 진행 중인 이벤트 보기",
            "summary": "BC카드 공식 이벤트 목록 페이지로 바로 이동",
            "detail": "페이북 마이태그 및 BC카드 공식 이벤트 목록 페이지로 연결됩니다.",
            "category": "RAFFLE",
            "rewardText": "공식 목록 확인",
            "rewardValueKrw": 0,
            "endDate": end_in(30),
            "conditions": [
                "페이북 앱 마이태그 또는 공식 웹 페이지에서 개별 확인",
            ],
            "source": "목록 페이지",
            "linkType": "list",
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
    """Extract both real <a href> deep links and clean event titles."""
    req = urllib.request.Request(
        url,
        headers={"User-Agent": USER_AGENT, "Accept-Language": "ko-KR,ko;q=0.9"},
    )
    try:
        with urllib.request.urlopen(req, timeout=8) as resp:
            raw = resp.read(300_000)
            charset = resp.headers.get_content_charset() or "utf-8"
            page = raw.decode(charset, errors="ignore")
    except (urllib.error.URLError, TimeoutError, OSError) as exc:
        return [], f"fallback ({type(exc).__name__})"

    # Capture href and inner HTML together so every crawled item links to its exact page
    matches = re.findall(
        r'<a[^>]+href=["\']([^"\']+)["\'][^>]*>(.*?)</a>',
        page,
        flags=re.IGNORECASE | re.DOTALL,
    )
    found: list[dict[str, Any]] = []
    seen_urls: set[str] = set()
    for href, inner in matches:
        href = href.strip()
        if not href or href.startswith(("#", "javascript:", "mailto:", "tel:")):
            continue
        abs_url = urllib.parse.urljoin(url, href)
        if abs_url == url or abs_url in seen_urls:
            continue

        clean = re.sub(r"<[^>]+>", " ", inner)
        clean = html.unescape(re.sub(r"\s+", " ", clean)).strip()
        if not (8 <= len(clean) <= 55):
            continue
        if not any(k in clean for k in KEYWORDS):
            continue
        if clean.startswith(("이벤트", "전체 이벤트", "진행중 이벤트", "지난 이벤트")):
            continue

        seen_urls.add(abs_url)
        found.append(
            {
                "id": f"auto_{issuer.lower()}_{len(found)+1}",
                "issuer": issuer,
                "title": clean,
                "summary": f"{issuer} 공식 페이지에서 자동 수집된 개별 이벤트 링크입니다.",
                "detail": "정확한 응모 조건·기간은 연결된 공식 이벤트 상세 페이지에서 확인하세요.",
                "category": guess_category(clean),
                "rewardText": "상세 확인",
                "rewardValueKrw": 0,
                "endDate": (today + dt.timedelta(days=14)).isoformat(),
                "conditions": ["카드사 공식 상세 페이지에서 조건 및 마감일 확인"],
                "source": "자동 직링크",
                "linkType": "direct",
                "eventUrl": abs_url,
            }
        )
        if len(found) >= 3:
            break

    if found:
        return found, f"live ({len(found)} direct links)"
    return [], "fallback (no static HTML event links)"


def main() -> None:
    today = today_kst()
    events = verified_events(today)
    existing_urls = {e["eventUrl"] for e in events}
    sources: dict[str, str] = {}

    skip_network = os.environ.get("SKIP_NETWORK") == "1"
    for issuer, url in ISSUER_URLS.items():
        if skip_network:
            sources[issuer] = "verified_baseline"
            continue
        live_items, status = try_fetch_issuer(issuer, url, today)
        sources[issuer] = status
        for item in live_items:
            if item["eventUrl"] not in existing_urls:
                existing_urls.add(item["eventUrl"])
                events.append(item)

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
