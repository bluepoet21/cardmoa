package com.cardmoa.app.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import com.cardmoa.app.data.CardBenefit
import com.cardmoa.app.data.CardIssuer

object CardAppLauncher {

    /**
     * Tries to open the card issuer's Android app first; falls back to the
     * official event web page in the browser if the app isn't installed.
     */
    fun openCardAppOrWeb(context: Context, issuer: CardIssuer, eventUrl: String = issuer.eventWebUrl) {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(issuer.packageName)
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching {
                context.startActivity(launchIntent)
                Toast.makeText(context, "${issuer.appName} 앱을 실행합니다", Toast.LENGTH_SHORT).show()
                return
            }
        }
        openWebUrl(context, eventUrl, issuer.displayName)
    }

    fun openWebUrl(context: Context, url: String, fallbackLabel: String = "이벤트 페이지") {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(context, "$fallbackLabel 링크를 열 수 없습니다", Toast.LENGTH_SHORT).show()
        }
    }

    fun shareBenefit(context: Context, benefit: CardBenefit) {
        val text = buildString {
            appendLine("[${benefit.issuer.displayName}] ${benefit.title}")
            appendLine("혜택: ${benefit.rewardText}")
            appendLine("마감: ${benefit.endDate} (${benefit.dDayLabel()})")
            appendLine(benefit.summary)
            append(benefit.eventUrl)
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "혜택 공유하기"))
    }

    fun openNotificationListenerSettings(context: Context) {
        runCatching {
            val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(context, "알림 접근 설정 화면을 열 수 없습니다", Toast.LENGTH_SHORT).show()
        }
    }
}
