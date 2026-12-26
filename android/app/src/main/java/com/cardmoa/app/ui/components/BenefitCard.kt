package com.cardmoa.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cardmoa.app.data.BenefitSource
import com.cardmoa.app.data.CardBenefit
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

@Composable
fun BenefitCard(
    benefit: CardBenefit,
    onClick: () -> Unit,
    onToggleApplied: () -> Unit,
    onToggleBookmark: () -> Unit,
    onOpenCardApp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val issuerColor = Color(benefit.issuer.brandColorHex)
    val issuerSoftBg = Color(benefit.issuer.softBgHex)
    val isUrgent = benefit.isUrgent()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(
            width = if (isUrgent) 1.dp else 0.5.dp,
            color = if (isUrgent) UrgentRed.copy(alpha = 0.45f) else DividerSubtle,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Issuer Badge
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = issuerSoftBg,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(issuerColor)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = benefit.issuer.shortName,
                            color = if (issuerColor == Color(0xFFFFB300)) Color(0xFF9C6D00) else issuerColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                // D-Day Badge
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = when {
                        benefit.isApplied -> AppliedGreenSoft
                        isUrgent -> UrgentRedSoft
                        else -> Color(0xFFF1F3F6)
                    },
                ) {
                    Text(
                        text = if (benefit.isApplied) "응모 완료" else benefit.dDayLabel(),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        color = when {
                            benefit.isApplied -> AppliedGreen
                            isUrgent -> UrgentRed
                            else -> TextSecondary
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                if (benefit.source != BenefitSource.CURATED) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = PrimaryBlueSoft,
                    ) {
                        Text(
                            text = benefit.source.label,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                            color = PrimaryBlue,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.size(32.dp),
                ) {
                    Icon(
                        imageVector = if (benefit.isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "북마크",
                        tint = if (benefit.isBookmarked) PrimaryBlue else TextSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = benefit.title,
                color = if (benefit.isApplied) TextSecondary else TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = benefit.summary,
                color = TextSecondary,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = benefit.rewardText,
                    color = PrimaryBlue,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = "·",
                    color = TextSecondary,
                    fontSize = 13.sp,
                )
                Text(
                    text = benefit.category.label,
                    color = TextSecondary,
                    fontSize = 12.sp,
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "~${benefit.endDate.monthValue}/${benefit.endDate.dayOfMonth}",
                    color = TextSecondary,
                    fontSize = 12.sp,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onToggleApplied,
                    modifier = Modifier.weight(1f).height(40.dp),
                    shape = RoundedCornerShape(10.dp),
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
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (benefit.isApplied) "응모 완료" else "응모 체크",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                Button(
                    onClick = onOpenCardApp,
                    modifier = Modifier.weight(1f).height(40.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryBlue,
                        contentColor = Color.White,
                    ),
                ) {
                    Text(
                        text = "앱에서 응모",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                    )
                }
            }
        }
    }
}
