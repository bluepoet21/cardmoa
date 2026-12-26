package com.cardmoa.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import com.cardmoa.app.data.BenefitSource
import com.cardmoa.app.data.CardBenefit
import com.cardmoa.app.ui.theme.AppliedGreen
import com.cardmoa.app.ui.theme.AppliedGreenSoft
import com.cardmoa.app.ui.theme.DividerSubtle
import com.cardmoa.app.ui.theme.PrimaryBlue
import com.cardmoa.app.ui.theme.PrimaryBlueSoft
import com.cardmoa.app.ui.theme.TextPrimary
import com.cardmoa.app.ui.theme.TextSecondary
import com.cardmoa.app.ui.theme.UrgentRed
import com.cardmoa.app.ui.theme.UrgentRedSoft

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BenefitDetailSheet(
    benefit: CardBenefit,
    onDismiss: () -> Unit,
    onToggleApplied: () -> Unit,
    onToggleBookmark: () -> Unit,
    onOpenCardApp: () -> Unit,
    onOpenWebPage: () -> Unit,
    onShare: () -> Unit,
    onDeleteCustom: (() -> Unit)? = null,
) {
    val issuerColor = Color(benefit.issuer.brandColorHex)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(benefit.issuer.softBgHex),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(issuerColor)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = benefit.issuer.displayName,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (issuerColor == Color(0xFFFFB300)) Color(0xFF9C6D00) else issuerColor,
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (benefit.isUrgent()) UrgentRedSoft else PrimaryBlueSoft,
                ) {
                    Text(
                        text = benefit.dDayLabel(),
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        color = if (benefit.isUrgent()) UrgentRed else PrimaryBlue,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = onShare) {
                    Icon(Icons.Rounded.Share, contentDescription = "공유", tint = TextSecondary)
                }
                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        imageVector = if (benefit.isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "북마크",
                        tint = if (benefit.isBookmarked) PrimaryBlue else TextSecondary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = benefit.title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                lineHeight = 26.sp,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = PrimaryBlueSoft,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(text = "예상 혜택", fontSize = 11.sp, color = TextSecondary)
                        Text(
                            text = benefit.rewardText,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PrimaryBlue,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = "기간", fontSize = 11.sp, color = TextSecondary)
                        Text(
                            text = "${benefit.startDate} ~ ${benefit.endDate}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = benefit.detail,
                fontSize = 14.sp,
                lineHeight = 21.sp,
                color = TextPrimary,
            )

            if (benefit.conditions.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = DividerSubtle)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "참여 조건 및 유의사항",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                )
                Spacer(modifier = Modifier.height(8.dp))
                benefit.conditions.forEach { cond ->
                    Row(modifier = Modifier.padding(vertical = 3.dp)) {
                        Text(text = "• ", color = PrimaryBlue, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(text = cond, color = TextSecondary, fontSize = 13.sp, lineHeight = 18.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onOpenCardApp,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
            ) {
                Text(
                    text = "${benefit.issuer.appName}에서 응모하기",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onToggleApplied,
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        1.dp,
                        if (benefit.isApplied) AppliedGreen else Color(0xFFD9DFE6)
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (benefit.isApplied) AppliedGreenSoft else Color.Transparent,
                        contentColor = if (benefit.isApplied) AppliedGreen else TextPrimary,
                    ),
                ) {
                    Icon(
                        imageVector = if (benefit.isApplied) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (benefit.isApplied) "응모 완료됨" else "응모 완료 체크",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                OutlinedButton(
                    onClick = onOpenWebPage,
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text(text = "웹 이벤트 페이지", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            if (benefit.source != BenefitSource.CURATED && onDeleteCustom != null) {
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                    onClick = onDeleteCustom,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                ) {
                    Icon(
                        Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        tint = UrgentRed,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "직접 추가한 혜택 삭제", color = UrgentRed, fontSize = 13.sp)
                }
            }
        }
    }
}
