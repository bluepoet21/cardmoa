package com.cardmoa.app.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.util.UUID

class CardMoaRepository private constructor(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _selectedIssuers = MutableStateFlow(loadSelectedIssuers())
    val selectedIssuers: StateFlow<Set<CardIssuer>> = _selectedIssuers.asStateFlow()

    private val _benefits = MutableStateFlow(loadBenefits())
    val benefits: StateFlow<List<CardBenefit>> = _benefits.asStateFlow()

    private val _detectedPushes = MutableStateFlow(loadPushes())
    val detectedPushes: StateFlow<List<DetectedPush>> = _detectedPushes.asStateFlow()

    private val _deadlineReminderEnabled = MutableStateFlow(
        prefs.getBoolean(KEY_REMINDER, true)
    )
    val deadlineReminderEnabled: StateFlow<Boolean> = _deadlineReminderEnabled.asStateFlow()

    fun toggleIssuer(issuer: CardIssuer) {
        val current = _selectedIssuers.value.toMutableSet()
        if (current.contains(issuer)) current.remove(issuer) else current.add(issuer)
        _selectedIssuers.value = current
        saveSelectedIssuers(current)
    }

    fun toggleApplied(benefitId: String) {
        val updated = _benefits.value.map {
            if (it.id == benefitId) it.copy(isApplied = !it.isApplied) else it
        }
        _benefits.value = updated
        saveBenefitStates(updated)
    }

    fun toggleBookmark(benefitId: String) {
        val updated = _benefits.value.map {
            if (it.id == benefitId) it.copy(isBookmarked = !it.isBookmarked) else it
        }
        _benefits.value = updated
        saveBenefitStates(updated)
    }

    fun addCustomBenefit(
        issuer: CardIssuer,
        title: String,
        summary: String,
        category: BenefitCategory,
        rewardText: String,
        rewardValueKrw: Int,
        endDate: LocalDate,
        eventUrl: String,
        source: BenefitSource = BenefitSource.USER_ADDED,
    ) {
        val newBenefit = CardBenefit(
            id = "custom_${UUID.randomUUID()}",
            issuer = issuer,
            title = title.trim(),
            summary = summary.trim().ifEmpty { "${issuer.displayName} ${category.label} 이벤트" },
            detail = summary.trim().ifEmpty { "${issuer.displayName} 앱에서 확인한 혜택입니다. 마감 전에 응모 완료 여부를 체크하세요." },
            category = category,
            rewardText = rewardText.trim().ifEmpty { "혜택 확인" },
            rewardValueKrw = rewardValueKrw.coerceAtLeast(0),
            startDate = LocalDate.now(),
            endDate = endDate,
            requiresEntry = true,
            conditions = listOf("해당 카드사 앱/이벤트 페이지에서 상세 조건 확인"),
            eventUrl = eventUrl.trim().ifEmpty { issuer.eventWebUrl },
            source = source,
        )
        val updated = listOf(newBenefit) + _benefits.value
        _benefits.value = updated
        saveCustomBenefits(updated)
        saveBenefitStates(updated)
    }

    fun deleteCustomBenefit(benefitId: String) {
        val updated = _benefits.value.filterNot { it.id == benefitId && it.source != BenefitSource.CURATED }
        _benefits.value = updated
        saveCustomBenefits(updated)
        saveBenefitStates(updated)
    }

    fun recordDetectedPush(issuer: CardIssuer, title: String, body: String) {
        val trimmedTitle = title.trim()
        val trimmedBody = body.trim()
        if (trimmedTitle.isEmpty() && trimmedBody.isEmpty()) return

        // Avoid rapid duplicates
        val exists = _detectedPushes.value.any {
            it.issuer == issuer && it.title == trimmedTitle && it.body == trimmedBody
        }
        if (exists) return

        val push = DetectedPush(
            id = "push_${UUID.randomUUID()}",
            issuer = issuer,
            title = trimmedTitle.ifEmpty { "[${issuer.displayName}] 혜택 알림" },
            body = trimmedBody.ifEmpty { "카드사 앱에서 새 이벤트 내용을 확인하세요." },
            receivedAtMillis = System.currentTimeMillis(),
            addedToBenefits = false,
        )
        val updated = listOf(push) + _detectedPushes.value.take(49)
        _detectedPushes.value = updated
        savePushes(updated)
    }

    fun convertPushToBenefit(push: DetectedPush) {
        addCustomBenefit(
            issuer = push.issuer,
            title = push.title.replace(Regex("^\\[[^]]+]\\s*"), ""),
            summary = push.body,
            category = guessCategory("${push.title} ${push.body}"),
            rewardText = "푸시 감지 혜택",
            rewardValueKrw = 5000,
            endDate = LocalDate.now().plusDays(7),
            eventUrl = push.issuer.eventWebUrl,
            source = BenefitSource.PUSH_DETECTED,
        )
        val updatedPushes = _detectedPushes.value.map {
            if (it.id == push.id) it.copy(addedToBenefits = true) else it
        }
        _detectedPushes.value = updatedPushes
        savePushes(updatedPushes)
    }

    fun simulateIncomingPush() {
        val candidates = listOf(
            Triple(CardIssuer.SAMSUNG, "[삼성카드] LINK 깜짝 혜택 도착", "이번 주말 카페·베이커리 20% 청구할인 링크하고 혜택 받아가세요."),
            Triple(CardIssuer.KB, "[KB Pay] 오늘만 응모! 3,000P 적립", "KB Pay 결제 전 응모하면 3,000 포인트리 즉시 적립 이벤트 진행 중."),
            Triple(CardIssuer.LOTTE, "[디지로카] 쿠폰 도착: 배달앱 3천원 할인", "선착순 쿠폰 다운로드 후 2만 원 이상 결제 시 할인 적용됩니다."),
            Triple(CardIssuer.HANA, "[하나페이] 이달의 캐시백 챌린지", "미션 응모 후 5회 결제하면 최대 1만 하나머니 추가 적립!"),
        )
        val pick = candidates.firstOrNull { c ->
            _detectedPushes.value.none { it.title == c.second }
        } ?: candidates.random()
        recordDetectedPush(pick.first, pick.second, pick.third)
    }

    fun setDeadlineReminderEnabled(enabled: Boolean) {
        _deadlineReminderEnabled.value = enabled
        prefs.edit().putBoolean(KEY_REMINDER, enabled).apply()
    }

    fun resetSampleData() {
        prefs.edit().clear().apply()
        _selectedIssuers.value = DEFAULT_ISSUERS
        saveSelectedIssuers(DEFAULT_ISSUERS)
        _benefits.value = SampleBenefits.create()
        _detectedPushes.value = SampleBenefits.createInitialPushes()
        savePushes(_detectedPushes.value)
        _deadlineReminderEnabled.value = true
    }

    private fun guessCategory(text: String): BenefitCategory = when {
        text.contains("캐시백") -> BenefitCategory.CASHBACK
        text.contains("포인트") || text.contains("적립") || text.contains("머니") -> BenefitCategory.POINT
        text.contains("추첨") || text.contains("럭키") || text.contains("경품") -> BenefitCategory.RAFFLE
        text.contains("항공") || text.contains("여행") || text.contains("해외") -> BenefitCategory.TRAVEL
        text.contains("구독") || text.contains("자동납부") -> BenefitCategory.SUBSCRIPTION
        else -> BenefitCategory.DISCOUNT
    }

    private fun loadSelectedIssuers(): Set<CardIssuer> {
        val raw = prefs.getStringSet(KEY_SELECTED_ISSUERS, null) ?: return DEFAULT_ISSUERS
        return raw.mapNotNull { name ->
            runCatching { CardIssuer.valueOf(name) }.getOrNull()
        }.toSet()
    }

    private fun saveSelectedIssuers(issuers: Set<CardIssuer>) {
        prefs.edit().putStringSet(KEY_SELECTED_ISSUERS, issuers.map { it.name }.toSet()).apply()
    }

    private fun loadBenefits(): List<CardBenefit> {
        val appliedIds = prefs.getStringSet(KEY_APPLIED_IDS, emptySet()).orEmpty()
        val bookmarkedIds = prefs.getStringSet(KEY_BOOKMARKED_IDS, emptySet()).orEmpty()
        val customList = loadCustomBenefits()
        val curatedList = SampleBenefits.create()
        return (customList + curatedList).map {
            it.copy(
                isApplied = appliedIds.contains(it.id),
                isBookmarked = bookmarkedIds.contains(it.id),
            )
        }
    }

    private fun saveBenefitStates(list: List<CardBenefit>) {
        val applied = list.filter { it.isApplied }.map { it.id }.toSet()
        val bookmarked = list.filter { it.isBookmarked }.map { it.id }.toSet()
        prefs.edit()
            .putStringSet(KEY_APPLIED_IDS, applied)
            .putStringSet(KEY_BOOKMARKED_IDS, bookmarked)
            .apply()
    }

    private fun loadCustomBenefits(): List<CardBenefit> {
        val raw = prefs.getString(KEY_CUSTOM_BENEFITS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.getJSONObject(i)
                val issuer = CardIssuer.valueOf(obj.getString("issuer"))
                val category = BenefitCategory.valueOf(obj.getString("category"))
                val source = runCatching { BenefitSource.valueOf(obj.getString("source")) }
                    .getOrDefault(BenefitSource.USER_ADDED)
                CardBenefit(
                    id = obj.getString("id"),
                    issuer = issuer,
                    title = obj.getString("title"),
                    summary = obj.optString("summary", ""),
                    detail = obj.optString("detail", ""),
                    category = category,
                    rewardText = obj.optString("rewardText", "혜택 확인"),
                    rewardValueKrw = obj.optInt("rewardValueKrw", 0),
                    startDate = LocalDate.parse(obj.getString("startDate")),
                    endDate = LocalDate.parse(obj.getString("endDate")),
                    requiresEntry = obj.optBoolean("requiresEntry", true),
                    conditions = listOf("해당 카드사 앱/이벤트 페이지에서 상세 조건 확인"),
                    eventUrl = obj.optString("eventUrl", issuer.eventWebUrl),
                    source = source,
                    createdAtMillis = obj.optLong("createdAtMillis", System.currentTimeMillis()),
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun saveCustomBenefits(list: List<CardBenefit>) {
        val arr = JSONArray()
        list.filter { it.source != BenefitSource.CURATED }.forEach { b ->
            arr.put(
                JSONObject().apply {
                    put("id", b.id)
                    put("issuer", b.issuer.name)
                    put("title", b.title)
                    put("summary", b.summary)
                    put("detail", b.detail)
                    put("category", b.category.name)
                    put("rewardText", b.rewardText)
                    put("rewardValueKrw", b.rewardValueKrw)
                    put("startDate", b.startDate.toString())
                    put("endDate", b.endDate.toString())
                    put("requiresEntry", b.requiresEntry)
                    put("eventUrl", b.eventUrl)
                    put("source", b.source.name)
                    put("createdAtMillis", b.createdAtMillis)
                }
            )
        }
        prefs.edit().putString(KEY_CUSTOM_BENEFITS, arr.toString()).apply()
    }

    private fun loadPushes(): List<DetectedPush> {
        val raw = prefs.getString(KEY_PUSHES, null) ?: return SampleBenefits.createInitialPushes()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.getJSONObject(i)
                DetectedPush(
                    id = obj.getString("id"),
                    issuer = CardIssuer.valueOf(obj.getString("issuer")),
                    title = obj.getString("title"),
                    body = obj.getString("body"),
                    receivedAtMillis = obj.getLong("receivedAtMillis"),
                    addedToBenefits = obj.optBoolean("addedToBenefits", false),
                )
            }
        }.getOrDefault(SampleBenefits.createInitialPushes())
    }

    private fun savePushes(list: List<DetectedPush>) {
        val arr = JSONArray()
        list.forEach { p ->
            arr.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("issuer", p.issuer.name)
                    put("title", p.title)
                    put("body", p.body)
                    put("receivedAtMillis", p.receivedAtMillis)
                    put("addedToBenefits", p.addedToBenefits)
                }
            )
        }
        prefs.edit().putString(KEY_PUSHES, arr.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "cardmoa_prefs"
        private const val KEY_SELECTED_ISSUERS = "selected_issuers"
        private const val KEY_APPLIED_IDS = "applied_ids"
        private const val KEY_BOOKMARKED_IDS = "bookmarked_ids"
        private const val KEY_CUSTOM_BENEFITS = "custom_benefits"
        private const val KEY_PUSHES = "detected_pushes"
        private const val KEY_REMINDER = "deadline_reminder"

        private val DEFAULT_ISSUERS = setOf(
            CardIssuer.SHINHAN,
            CardIssuer.HYUNDAI,
            CardIssuer.SAMSUNG,
            CardIssuer.KB,
        )

        @Volatile
        private var instance: CardMoaRepository? = null

        fun getInstance(context: Context): CardMoaRepository =
            instance ?: synchronized(this) {
                instance ?: CardMoaRepository(context.applicationContext).also { instance = it }
            }
    }
}
