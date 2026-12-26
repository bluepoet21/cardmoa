package com.cardmoa.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cardmoa.app.data.BenefitCategory
import com.cardmoa.app.data.CardIssuer
import com.cardmoa.app.ui.theme.PrimaryBlue
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddBenefitDialog(
    onDismiss: () -> Unit,
    onAdd: (
        issuer: CardIssuer,
        title: String,
        summary: String,
        category: BenefitCategory,
        rewardText: String,
        rewardValueKrw: Int,
        endDate: LocalDate,
        eventUrl: String,
    ) -> Unit,
) {
    var selectedIssuer by remember { mutableStateOf(CardIssuer.SHINHAN) }
    var selectedCategory by remember { mutableStateOf(BenefitCategory.CASHBACK) }
    var title by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    var rewardText by remember { mutableStateOf("") }
    var daysUntilEnd by remember { mutableStateOf("7") }
    var eventUrl by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(text = "새 혜택 직접 추가", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(text = "카드사", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    CardIssuer.entries.forEach { issuer ->
                        FilterChip(
                            selected = selectedIssuer == issuer,
                            onClick = { selectedIssuer = issuer },
                            label = { Text(issuer.shortName, fontSize = 12.sp) },
                        )
                    }
                }

                Text(text = "카테고리", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    BenefitCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.label, fontSize = 12.sp) },
                        )
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("혜택 제목 *") },
                    placeholder = { Text("예: 편의점 3천 원 캐시백") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = rewardText,
                    onValueChange = { rewardText = it },
                    label = { Text("혜택 금액/내용") },
                    placeholder = { Text("예: 최대 5,000원 캐시백") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it },
                    label = { Text("요약 메모") },
                    placeholder = { Text("조건이나 결제처를 적어두세요") },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = daysUntilEnd,
                    onValueChange = { daysUntilEnd = it.filter { ch -> ch.isDigit() } },
                    label = { Text("남은 일수 (D-N)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = eventUrl,
                    onValueChange = { eventUrl = it },
                    label = { Text("이벤트 링크 (선택)") },
                    placeholder = { Text("https://...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(2.dp))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("취소")
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val days = daysUntilEnd.toLongOrNull()?.coerceIn(0, 365) ?: 7L
                    val digits = rewardText.replace(",", "").filter { it.isDigit() }.toIntOrNull() ?: 0
                    onAdd(
                        selectedIssuer,
                        title,
                        summary,
                        selectedCategory,
                        rewardText,
                        digits,
                        LocalDate.now().plusDays(days),
                        eventUrl,
                    )
                },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
            ) {
                Text("추가")
            }
        },
    )
}
