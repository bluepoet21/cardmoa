package com.cardmoa.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cardmoa.app.data.CardIssuer
import com.cardmoa.app.ui.theme.AppliedGreen
import com.cardmoa.app.ui.theme.AppliedGreenSoft
import com.cardmoa.app.ui.theme.CardWhite
import com.cardmoa.app.ui.theme.DividerSubtle
import com.cardmoa.app.ui.theme.PrimaryBlue
import com.cardmoa.app.ui.theme.PrimaryBlueSoft
import com.cardmoa.app.ui.theme.TextPrimary
import com.cardmoa.app.ui.theme.TextSecondary
import com.cardmoa.app.ui.theme.UrgentRed
import com.cardmoa.app.ui.theme.UrgentRedSoft

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MyCardsScreen(
    selectedIssuers: Set<CardIssuer>,
    listenerPermissionGranted: Boolean,
    reminderEnabled: Boolean,
    onToggleIssuer: (CardIssuer) -> Unit,
    onOpenListenerSettings: () -> Unit,
    onSimulatePush: () -> Unit,
    onToggleReminder: (Boolean) -> Unit,
    onResetData: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text(
                    text = "내 카드 · 설정",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary,
                )
                Text(
                    text = "보유 중인 카드사를 선택하면 해당 혜택만 모아 보여드려요",
                    fontSize = 13.sp,
                    color = TextSecondary,
                )
            }
        }

        // Card issuer selection grid
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                border = BorderStroke(0.5.dp, DividerSubtle),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "내 보유 카드사",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                        )
                        Text(
                            text = "${selectedIssuers.size}개 선택됨",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PrimaryBlue,
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CardIssuer.entries.forEach { issuer ->
                            val selected = issuer in selectedIssuers
                            val brandColor = Color(issuer.brandColorHex)
                            Surface(
                                modifier = Modifier
                                    .clickable { onToggleIssuer(issuer) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) Color(issuer.softBgHex) else Color(0xFFF6F7F9),
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 0.5.dp,
                                    color = if (selected) brandColor else DividerSubtle,
                                ),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(brandColor)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = issuer.displayName,
                                        fontSize = 13.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected && issuer == CardIssuer.KB) Color(0xFF9C6D00)
                                        else if (selected) brandColor
                                        else TextPrimary,
                                    )
                                    if (selected) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = if (issuer == CardIssuer.KB) Color(0xFF9C6D00) else brandColor,
                                            modifier = Modifier.size(15.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // NotificationListenerService setting card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                border = BorderStroke(0.5.dp, DividerSubtle),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = PrimaryBlue,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "카드사 푸시 자동 수집",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (listenerPermissionGranted) AppliedGreenSoft else UrgentRedSoft,
                        ) {
                            Text(
                                text = if (listenerPermissionGranted) "연동됨" else "권한 필요",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (listenerPermissionGranted) AppliedGreen else UrgentRed,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "카드사 앱(신한 SOL페이, 현대카드, 삼성카드, KB Pay 등)에서 오는 캐시백·할인·응모 푸시를 자동으로 감지해 '푸시 감지함'에 모아줍니다.",
                        fontSize = 13.sp,
                        color = TextSecondary,
                        lineHeight = 19.sp,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = onOpenListenerSettings,
                            modifier = Modifier.weight(1f).height(42.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        ) {
                            Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (listenerPermissionGranted) "알림 권한 설정" else "권한 허용하러 가기",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        OutlinedButton(
                            onClick = onSimulatePush,
                            modifier = Modifier.height(42.dp),
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text("테스트", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Reminder & Data card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                border = BorderStroke(0.5.dp, DividerSubtle),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "마감 임박 강조 및 알림",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                            )
                            Text(
                                text = "D-3 이내 미응모 혜택을 상단에 강조 표시합니다",
                                fontSize = 12.sp,
                                color = TextSecondary,
                            )
                        }
                        Switch(
                            checked = reminderEnabled,
                            onCheckedChange = onToggleReminder,
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = DividerSubtle)
                    Spacer(modifier = Modifier.height(8.dp))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = PrimaryBlueSoft,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "안내: 국내 카드사는 외부 앱 자동 응모 API를 제공하지 않아, 혜택 확인과 응모 체크 후 '앱에서 응모' 버튼으로 원탭 이동하는 방식을 사용합니다.",
                            modifier = Modifier.padding(12.dp),
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = PrimaryBlue,
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    TextButton(
                        onClick = onResetData,
                        modifier = Modifier.align(Alignment.End),
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("샘플 데이터 초기화", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
