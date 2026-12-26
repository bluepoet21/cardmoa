package com.cardmoa.app.notification

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.cardmoa.app.data.CardIssuer
import com.cardmoa.app.data.CardMoaRepository

/**
 * Listens for push notifications posted by Korean card apps and records
 * messages that look like benefit/event/entry alerts.
 */
class CardNotificationListenerService : NotificationListenerService() {

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val notification = sbn ?: return
        val pkg = notification.packageName ?: return
        val issuer = CardIssuer.fromPackageName(pkg) ?: return

        val extras = notification.notification?.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
            ?: extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()

        val combined = "$title $text"
        if (BENEFIT_KEYWORDS.any { combined.contains(it, ignoreCase = true) }) {
            CardMoaRepository.getInstance(applicationContext)
                .recordDetectedPush(issuer = issuer, title = title, body = text)
        }
    }

    companion object {
        private val BENEFIT_KEYWORDS = listOf(
            "혜택", "이벤트", "응모", "캐시백", "할인", "적립",
            "포인트", "쿠폰", "추첨", "마이샵", "마이태그", "링크", "LINK",
            "챌린지", "프로모션", "하나머니", "포인트리", "M포인트",
        )

        fun isPermissionGranted(context: Context): Boolean {
            val enabledListeners = Settings.Secure.getString(
                context.contentResolver,
                "enabled_notification_listeners"
            ) ?: return false
            val componentName = ComponentName(context, CardNotificationListenerService::class.java)
            return enabledListeners.contains(componentName.flattenToString()) ||
                enabledListeners.contains(componentName.flattenToShortString())
        }
    }
}
