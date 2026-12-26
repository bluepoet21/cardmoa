package com.cardmoa.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cardmoa.app.data.CardBenefit
import com.cardmoa.app.data.DetectedPush
import com.cardmoa.app.ui.components.BenefitCard
import com.cardmoa.app.ui.theme.AppliedGreen
import com.cardmoa.app.ui.theme.AppliedGreenSoft
import com.cardmoa.app.ui.theme.CardWhite
import com.cardmoa.app.ui.theme.DividerSubtle
import com.cardmoa.app.ui.theme.PrimaryBlue
import com.cardmoa.app.ui.theme.SurfaceBg
import com.cardmoa.app.ui.theme.TextPrimary
import com.cardmoa.app.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun InboxScreen(
    benefits: List<CardBenefit>,
    detectedPushes: List<DetectedPush>,
    onBenefitClick: (CardBenefit) -> Unit,
    onToggleApplied: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOpenCardApp: (CardBenefit) -> Unit,
    onConvertPush: (DetectedPush) -> Unit,
    onSimulatePush: () -> Unit,
) {
    var tabIndex by remember { mutableIntStateOf(0) }
    val savedUnapplied = remember(benefits) { benefits.filter { it.isBookmarked && !it.isApplied } }
    val appliedList = remember(benefits) { benefits.filter { it.isApplied } }
    val tabs = listOf(
        "찜한 혜택 (${savedUnapplied.size})",
        "응모 완료 (${appliedList.size})",
        "푸시 감지 (${detectedPushes.count { !it.addedToBenefits }})",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 12.dp),
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
            Text(
                text = "응모함 · 알림",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary,
            )
            Text(
                text = "찜해둔 혜택과 카드사 푸시 알림으로 자동 수집된 이벤트예요",
                fontSize = 13.sp,
                color = TextSecondary,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        TabRow(
            selectedTabIndex = tabIndex,
            containerColor = CardWhite,
            contentColor = PrimaryBlue,
        ) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = tabIndex == idx,
                    onClick = { tabIndex = idx },
                    text = {
                        Text(
                            text = title,
                            fontSize = 12.sp,
                            fontWeight = if (tabIndex == idx) FontWeight.Bold else FontWeight.Medium,
                        )
                    },
                )
            }
        }

        when (tabIndex) {
            0 -> BenefitListTab(
                list = savedUnapplied,
                emptyTitle = "찜해둔 미응모 혜택이 없어요",
                emptyDesc = "혜택 카드의 북마크 아이콘을 눌러 마감 전에 챙겨보세요.",
                onBenefitClick = onBenefitClick,
                onToggleApplied = onToggleApplied,
                onToggleBookmark = onToggleBookmark,
                onOpenCardApp = onOpenCardApp,
            )
            1 -> BenefitListTab(
                list = appliedList,
                emptyTitle = "아직 응모 완료한 혜택이 없어요",
                emptyDesc = "카드사 앱에서 응모 후 '응모 체크'를 누르면 여기에 모입니다.",
                onBenefitClick = onBenefitClick,
                onToggleApplied = onToggleApplied,
                onToggleBookmark = onToggleBookmark,
                onOpenCardApp = onOpenCardApp,
            )
            2 -> PushInboxTab(
                pushes = detectedPushes,
                onConvertPush = onConvertPush,
                onSimulatePush = onSimulatePush,
            )
        }
    }
}

@Composable
private fun BenefitListTab(
    list: List<CardBenefit>,
    emptyTitle: String,
    emptyDesc: String,
    onBenefitClick: (CardBenefit) -> Unit,
    onToggleApplied: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOpenCardApp: (CardBenefit) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (list.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 64.dp, horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(emptyTitle, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(emptyDesc, fontSize = 13.sp, color = TextSecondary)
                }
            }
        } else {
            items(list, key = { it.id }) { benefit ->
                BenefitCard(
                    benefit = benefit,
                    onClick = { onBenefitClick(benefit) },
                    onToggleApplied = { onToggleApplied(benefit.id) },
                    onToggleBookmark = { onToggleBookmark(benefit.id) },
                    onOpenCardApp = { onOpenCardApp(benefit) },
                )
            }
        }
    }
}

@Composable
private fun PushInboxTab(
    pushes: List<DetectedPush>,
    onConvertPush: (DetectedPush) -> Unit,
    onSimulatePush: () -> Unit,
) {
    val timeFormatter = remember { SimpleDateFormat("MM/dd HH:mm", Locale.KOREA) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                border = BorderStroke(0.5.dp, DividerSubtle),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = PrimaryBlue,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "카드사 푸시 자동 감지함",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "알림 접근 권한을 켜면 카드사 혜택 푸시가 여기에 자동으로 쌓입니다.",
                            fontSize = 12.sp,
                            color = TextSecondary,
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    OutlinedButton(
                        onClick = onSimulatePush,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text("테스트", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        items(pushes, key = { it.id }) { push ->
            val issuerColor = Color(push.issuer.brandColorHex)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                border = BorderStroke(0.5.dp, DividerSubtle),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(7.dp),
                            color = Color(push.issuer.softBgHex),
                        ) {
                            Text(
                                text = push.issuer.shortName,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (issuerColor == Color(0xFFFFB300)) Color(0xFF9C6D00) else issuerColor,
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = timeFormatter.format(Date(push.receivedAtMillis)),
                            fontSize = 11.sp,
                            color = TextSecondary,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = push.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = push.body,
                        fontSize = 13.sp,
                        color = TextSecondary,
                        lineHeight = 18.sp,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    if (push.addedToBenefits) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = AppliedGreenSoft,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = AppliedGreen,
                                    modifier = Modifier.size(15.dp),
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "혜택 피드에 등록됨",
                                    color = AppliedGreen,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    } else {
                        Button(
                            onClick = { onConvertPush(push) },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                            modifier = Modifier.height(38.dp),
                        ) {
                            Icon(
                                Icons.Rounded.AddCircleOutline,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("내 혜택 피드에 추가", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}
