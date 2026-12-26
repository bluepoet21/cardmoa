package com.cardmoa.app.ui

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.cardmoa.app.data.CardMoaRepository
import com.cardmoa.app.notification.CardNotificationListenerService
import com.cardmoa.app.ui.components.AddBenefitDialog
import com.cardmoa.app.ui.components.BenefitDetailSheet
import com.cardmoa.app.ui.screens.HomeFeedScreen
import com.cardmoa.app.ui.screens.InboxScreen
import com.cardmoa.app.ui.screens.MyCardsScreen
import com.cardmoa.app.ui.theme.CardWhite
import com.cardmoa.app.ui.theme.PrimaryBlue
import com.cardmoa.app.ui.theme.PrimaryBlueSoft
import com.cardmoa.app.ui.theme.SurfaceBg
import com.cardmoa.app.ui.theme.TextSecondary
import com.cardmoa.app.util.CardAppLauncher

@Composable
fun CardMoaApp(repository: CardMoaRepository) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val benefits by repository.benefits.collectAsState()
    val selectedIssuers by repository.selectedIssuers.collectAsState()
    val detectedPushes by repository.detectedPushes.collectAsState()
    val reminderEnabled by repository.deadlineReminderEnabled.collectAsState()

    var currentTab by remember { mutableIntStateOf(0) }
    var selectedBenefitId by remember { mutableStateOf<String?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var listenerGranted by remember {
        mutableStateOf(CardNotificationListenerService.isPermissionGranted(context))
    }

    // Re-check notification listener permission whenever the user returns from Settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                listenerGranted = CardNotificationListenerService.isPermissionGranted(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val unreadPushCount = detectedPushes.count { !it.addedToBenefits }
    val selectedBenefit = selectedBenefitId?.let { id -> benefits.firstOrNull { it.id == id } }

    Scaffold(
        containerColor = SurfaceBg,
        bottomBar = {
            NavigationBar(containerColor = CardWhite) {
                NavigationBarItem(
                    selected = currentTab == 0,
                    onClick = { currentTab = 0 },
                    icon = { Icon(Icons.Rounded.Home, contentDescription = "혜택 홈") },
                    label = {
                        Text(
                            "혜택 홈",
                            fontSize = 11.sp,
                            fontWeight = if (currentTab == 0) FontWeight.Bold else FontWeight.Medium,
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryBlue,
                        selectedTextColor = PrimaryBlue,
                        indicatorColor = PrimaryBlueSoft,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary,
                    ),
                )
                NavigationBarItem(
                    selected = currentTab == 1,
                    onClick = { currentTab = 1 },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (unreadPushCount > 0) {
                                    Badge { Text("$unreadPushCount") }
                                }
                            }
                        ) {
                            Icon(Icons.Rounded.Inbox, contentDescription = "응모함")
                        }
                    },
                    label = {
                        Text(
                            "응모함·알림",
                            fontSize = 11.sp,
                            fontWeight = if (currentTab == 1) FontWeight.Bold else FontWeight.Medium,
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryBlue,
                        selectedTextColor = PrimaryBlue,
                        indicatorColor = PrimaryBlueSoft,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary,
                    ),
                )
                NavigationBarItem(
                    selected = currentTab == 2,
                    onClick = { currentTab = 2 },
                    icon = { Icon(Icons.Rounded.CreditCard, contentDescription = "내 카드") },
                    label = {
                        Text(
                            "내 카드·설정",
                            fontSize = 11.sp,
                            fontWeight = if (currentTab == 2) FontWeight.Bold else FontWeight.Medium,
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryBlue,
                        selectedTextColor = PrimaryBlue,
                        indicatorColor = PrimaryBlueSoft,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary,
                    ),
                )
            }
        },
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (currentTab) {
                0 -> HomeFeedScreen(
                    benefits = benefits,
                    selectedIssuers = selectedIssuers,
                    onBenefitClick = { selectedBenefitId = it.id },
                    onToggleApplied = { id -> repository.toggleApplied(id) },
                    onToggleBookmark = { id -> repository.toggleBookmark(id) },
                    onOpenCardApp = { benefit ->
                        CardAppLauncher.openCardAppOrWeb(context, benefit.issuer, benefit.eventUrl)
                    },
                    onOpenAddDialog = { showAddDialog = true },
                )

                1 -> InboxScreen(
                    benefits = benefits,
                    detectedPushes = detectedPushes,
                    onBenefitClick = { selectedBenefitId = it.id },
                    onToggleApplied = { id -> repository.toggleApplied(id) },
                    onToggleBookmark = { id -> repository.toggleBookmark(id) },
                    onOpenCardApp = { benefit ->
                        CardAppLauncher.openCardAppOrWeb(context, benefit.issuer, benefit.eventUrl)
                    },
                    onConvertPush = { push ->
                        repository.convertPushToBenefit(push)
                        Toast.makeText(context, "혜택 피드에 추가되었습니다", Toast.LENGTH_SHORT).show()
                    },
                    onSimulatePush = {
                        repository.simulateIncomingPush()
                        Toast.makeText(context, "테스트 카드사 푸시가 감지되었습니다", Toast.LENGTH_SHORT).show()
                    },
                )

                2 -> MyCardsScreen(
                    selectedIssuers = selectedIssuers,
                    listenerPermissionGranted = listenerGranted,
                    reminderEnabled = reminderEnabled,
                    onToggleIssuer = { repository.toggleIssuer(it) },
                    onOpenListenerSettings = { CardAppLauncher.openNotificationListenerSettings(context) },
                    onSimulatePush = {
                        repository.simulateIncomingPush()
                        Toast.makeText(context, "푸시 감지함에 테스트 알림이 추가되었습니다", Toast.LENGTH_SHORT).show()
                    },
                    onToggleReminder = { repository.setDeadlineReminderEnabled(it) },
                    onResetData = {
                        repository.resetSampleData()
                        Toast.makeText(context, "샘플 데이터가 초기화되었습니다", Toast.LENGTH_SHORT).show()
                    },
                )
            }
        }
    }

    if (selectedBenefit != null) {
        BenefitDetailSheet(
            benefit = selectedBenefit,
            onDismiss = { selectedBenefitId = null },
            onToggleApplied = { repository.toggleApplied(selectedBenefit.id) },
            onToggleBookmark = { repository.toggleBookmark(selectedBenefit.id) },
            onOpenCardApp = {
                CardAppLauncher.openCardAppOrWeb(context, selectedBenefit.issuer, selectedBenefit.eventUrl)
            },
            onOpenWebPage = {
                CardAppLauncher.openWebUrl(context, selectedBenefit.eventUrl, selectedBenefit.issuer.displayName)
            },
            onShare = { CardAppLauncher.shareBenefit(context, selectedBenefit) },
            onDeleteCustom = {
                repository.deleteCustomBenefit(selectedBenefit.id)
                selectedBenefitId = null
                Toast.makeText(context, "혜택이 삭제되었습니다", Toast.LENGTH_SHORT).show()
            },
        )
    }

    if (showAddDialog) {
        AddBenefitDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { issuer, title, summary, category, rewardText, rewardValueKrw, endDate, eventUrl ->
                repository.addCustomBenefit(
                    issuer = issuer,
                    title = title,
                    summary = summary,
                    category = category,
                    rewardText = rewardText,
                    rewardValueKrw = rewardValueKrw,
                    endDate = endDate,
                    eventUrl = eventUrl,
                )
                showAddDialog = false
                Toast.makeText(context, "새 혜택이 추가되었습니다", Toast.LENGTH_SHORT).show()
            },
        )
    }
}
