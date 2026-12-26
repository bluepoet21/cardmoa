package com.cardmoa.app.data

import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class CardIssuer(
    val displayName: String,
    val shortName: String,
    val appName: String,
    val packageName: String,
    val eventWebUrl: String,
    val brandColorHex: Long,
    val softBgHex: Long,
) {
    SHINHAN(
        displayName = "신한카드",
        shortName = "신한",
        appName = "신한 SOL페이",
        packageName = "com.shcard.smartpay",
        eventWebUrl = "https://www.shinhancard.com/pconts/html/benefit/event/main.html",
        brandColorHex = 0xFF0046FF,
        softBgHex = 0xFFEBF1FF,
    ),
    HYUNDAI(
        displayName = "현대카드",
        shortName = "현대",
        appName = "현대카드",
        packageName = "com.hyundaicard.appcard",
        eventWebUrl = "https://www.hyundaicard.com/cpb/ev/CPBEV0101_01.hc",
        brandColorHex = 0xFF1A1A1A,
        softBgHex = 0xFFF0F0F2,
    ),
    SAMSUNG(
        displayName = "삼성카드",
        shortName = "삼성",
        appName = "삼성카드",
        packageName = "kr.co.samsungcard.mpocket",
        eventWebUrl = "https://www.samsungcard.com/personal/event/ing/UHPPBE1401M0.jsp",
        brandColorHex = 0xFF1428A0,
        softBgHex = 0xFFECEDF9,
    ),
    KB(
        displayName = "KB국민카드",
        shortName = "KB국민",
        appName = "KB Pay",
        packageName = "com.kbcard.cxh.appcard",
        eventWebUrl = "https://card.kbcard.com/BON/DVIEW/HBBMCXCRVNEC0001",
        brandColorHex = 0xFFFFB300,
        softBgHex = 0xFFFFF8E1,
    ),
    LOTTE(
        displayName = "롯데카드",
        shortName = "롯데",
        appName = "디지로카",
        packageName = "com.lcacApp",
        eventWebUrl = "https://www.lottecard.co.kr/app/LPBNFGA_V100.lc",
        brandColorHex = 0xFFD9261C,
        softBgHex = 0xFFFCECEC,
    ),
    HANA(
        displayName = "하나카드",
        shortName = "하나",
        appName = "하나페이",
        packageName = "com.hanaskcard.paycla",
        eventWebUrl = "https://www.hanacard.co.kr/OPI41000000D.web",
        brandColorHex = 0xFF008485,
        softBgHex = 0xFFE6F4F4,
    ),
    WOORI(
        displayName = "우리카드",
        shortName = "우리",
        appName = "우리WON카드",
        packageName = "com.wooricard.smartapp",
        eventWebUrl = "https://pc.wooricard.com/dcpc/yh1/bnf/bnf02/prgevnt/H1BNF202S00.do",
        brandColorHex = 0xFF0067AC,
        softBgHex = 0xFFE8F2FA,
    ),
    NH(
        displayName = "NH농협카드",
        shortName = "NH농협",
        appName = "NH pay",
        packageName = "nh.smart.nhallonepay",
        eventWebUrl = "https://card.nonghyup.com/IpCc0101R.act",
        brandColorHex = 0xFF00A651,
        softBgHex = 0xFFE8F7EF,
    ),
    BC(
        displayName = "BC카드",
        shortName = "BC",
        appName = "페이북",
        packageName = "kvp.jjy.MispAndroid320",
        eventWebUrl = "https://www.bccard.com/app/card/evntPgrsActn.do",
        brandColorHex = 0xFFE53935,
        softBgHex = 0xFFFDECEC,
    );

    companion object {
        fun fromPackageName(pkg: String): CardIssuer? =
            entries.firstOrNull { it.packageName == pkg }
    }
}

enum class BenefitCategory(val label: String) {
    CASHBACK("캐시백"),
    DISCOUNT("할인"),
    POINT("포인트"),
    RAFFLE("추첨"),
    SUBSCRIPTION("생활/구독"),
    TRAVEL("여행/항공"),
}

enum class BenefitSource(val label: String) {
    CURATED("공식 이벤트"),
    PUSH_DETECTED("푸시 감지"),
    USER_ADDED("직접 추가"),
}

enum class SortOption(val label: String) {
    DEADLINE("마감 임박순"),
    REWARD("혜택 큰순"),
    UNAPPLIED_FIRST("미응모 우선"),
    NEWEST("최신순"),
}

data class CardBenefit(
    val id: String,
    val issuer: CardIssuer,
    val title: String,
    val summary: String,
    val detail: String,
    val category: BenefitCategory,
    val rewardText: String,
    val rewardValueKrw: Int,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val requiresEntry: Boolean = true,
    val conditions: List<String> = emptyList(),
    val eventUrl: String = issuer.eventWebUrl,
    val source: BenefitSource = BenefitSource.CURATED,
    val isApplied: Boolean = false,
    val isBookmarked: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
) {
    fun daysRemaining(today: LocalDate = LocalDate.now()): Long =
        ChronoUnit.DAYS.between(today, endDate)

    fun dDayLabel(today: LocalDate = LocalDate.now()): String {
        val days = daysRemaining(today)
        return when {
            days < 0 -> "마감"
            days == 0L -> "D-DAY"
            else -> "D-$days"
        }
    }

    fun isUrgent(today: LocalDate = LocalDate.now()): Boolean {
        val days = daysRemaining(today)
        return days in 0..3 && !isApplied
    }
}

data class DetectedPush(
    val id: String,
    val issuer: CardIssuer,
    val title: String,
    val body: String,
    val receivedAtMillis: Long,
    val addedToBenefits: Boolean = false,
)
