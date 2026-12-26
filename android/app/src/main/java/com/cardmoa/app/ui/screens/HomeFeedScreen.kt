package com.cardmoa.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cardmoa.app.data.BenefitCategory
import com.cardmoa.app.data.CardBenefit
import com.cardmoa.app.data.CardIssuer
import com.cardmoa.app.data.SortOption
import com.cardmoa.app.ui.components.BenefitCard
import com.cardmoa.app.ui.theme.CardWhite
import com.cardmoa.app.ui.theme.PrimaryBlue
import com.cardmoa.app.ui.theme.PrimaryBlueSoft
import com.cardmoa.app.ui.theme.SurfaceBg
import com.cardmoa.app.ui.theme.TextPrimary
import com.cardmoa.app.ui.theme.TextSecondary
import com.cardmoa.app.ui.theme.UrgentRed

@Composable
fun HomeFeedScreen(
    benefits: List<CardBenefit>,
    selectedIssuers: Set<CardIssuer>,
    onBenefitClick: (CardBenefit) -> Unit,
    onToggleApplied: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOpenCardApp: (CardBenefit) -> Unit,
    onOpenAddDialog: () -> Unit,
) {
    var searchQuery by remember { mutableStateOf("") }
    var onlyMyCards by remember { mutableStateOf(true) }
    var activeIssuerFilter by remember { mutableStateOf<CardIssuer?>(null) }
    var activeCategory by remember { mutableStateOf<BenefitCategory?>(null) }
    var sortOption by remember { mutableStateOf(SortOption.DEADLINE) }
    var showSortMenu by remember { mutableStateOf(false) }

    val myCardBenefits = remember(benefits, selectedIssuers) {
        if (selectedIssuers.isEmpty()) benefits else benefits.filter { it.issuer in selectedIssuers }
    }
    val unappliedCount = remember(myCardBenefits) { myCardBenefits.count { !it.isApplied } }
    val urgentCount = remember(myCardBenefits) { myCardBenefits.count { it.isUrgent() } }
    val totalPotentialKrw = remember(myCardBenefits) {
        myCardBenefits.filter { !it.isApplied }.sumOf { it.rewardValueKrw }
    }

    val filtered = remember(
        benefits, selectedIssuers, searchQuery, onlyMyCards,
        activeIssuerFilter, activeCategory, sortOption
    ) {
        benefits
            .filter { b ->
                if (activeIssuerFilter != null) b.issuer == activeIssuerFilter
                else if (onlyMyCards && selectedIssuers.isNotEmpty()) b.issuer in selectedIssuers
                else true
            }
            .filter { b -> activeCategory == null || b.category == activeCategory }
            .filter { b ->
                if (searchQuery.isBlank()) true
                else listOf(b.title, b.summary, b.issuer.displayName, b.category.label)
                    .any { it.contains(searchQuery.trim(), ignoreCase = true) }
            }
            .let { list ->
                when (sortOption) {
                    SortOption.DEADLINE -> list.sortedWith(
                        compareBy<CardBenefit> { it.isApplied }.thenBy { it.daysRemaining() }
                    )
                    SortOption.REWARD -> list.sortedWith(
                        compareBy<CardBenefit> { it.isApplied }.thenByDescending { it.rewardValueKrw }
                    )
                    SortOption.UNAPPLIED_FIRST -> list.sortedWith(
                        compareBy<CardBenefit> { it.isApplied }.thenBy { it.endDate }
                    )
                    SortOption.NEWEST -> list.sortedByDescending { it.createdAtMillis }
                }
            }
    }

    Scaffold(
        containerColor = SurfaceBg,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onOpenAddDialog,
                containerColor = PrimaryBlue,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "혜택 추가")
            }
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 96.dp),
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(top = 16.dp, bottom = 8.dp),
                ) {
                    Text(
                        text = "카드모아",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary,
                    )
                    Text(
                        text = "카드사별 혜택을 한곳에서 확인하고 바로 응모하세요",
                        fontSize = 13.sp,
                        color = TextSecondary,
                    )
                }
            }

            // Summary Hero Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF1B64DA), Color(0xFF3A82F7))
                            ),
                            shape = RoundedCornerShape(20.dp),
                        )
                        .padding(18.dp),
                ) {
                    Column {
                        Text(
                            text = if (selectedIssuers.isEmpty()) "전체 카드 혜택 현황" else "내 카드 ${selectedIssuers.size}곳 혜택 현황",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "미응모 혜택 최대 ${String.format("%,d", totalPotentialKrw)}원",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            SummaryPill(
                                label = "진행중",
                                value = "${myCardBenefits.size}건",
                                modifier = Modifier.weight(1f),
                            )
                            SummaryPill(
                                label = "미응모",
                                value = "${unappliedCount}건",
                                modifier = Modifier.weight(1f),
                            )
                            SummaryPill(
                                label = "마감 임박",
                                value = "${urgentCount}건",
                                highlight = urgentCount > 0,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            // Search bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("카드사, 가맹점, 혜택 검색", fontSize = 14.sp, color = TextSecondary) },
                    leadingIcon = {
                        Icon(Icons.Rounded.Search, contentDescription = null, tint = TextSecondary)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "지우기", tint = TextSecondary)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CardWhite,
                        unfocusedContainerColor = CardWhite,
                        focusedBorderColor = PrimaryBlue,
                        unfocusedBorderColor = Color(0xFFE5E8EC),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                )
            }

            // Issuer filter chips
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    item {
                        FilterChip(
                            selected = activeIssuerFilter == null && onlyMyCards,
                            onClick = {
                                activeIssuerFilter = null
                                onlyMyCards = true
                            },
                            label = { Text("내 카드만", fontSize = 13.sp, fontWeight = FontWeight.SemiBold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryBlueSoft,
                                selectedLabelColor = PrimaryBlue,
                            ),
                        )
                    }
                    item {
                        FilterChip(
                            selected = activeIssuerFilter == null && !onlyMyCards,
                            onClick = {
                                activeIssuerFilter = null
                                onlyMyCards = false
                            },
                            label = { Text("전체", fontSize = 13.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryBlueSoft,
                                selectedLabelColor = PrimaryBlue,
                            ),
                        )
                    }
                    items(CardIssuer.entries) { issuer ->
                        FilterChip(
                            selected = activeIssuerFilter == issuer,
                            onClick = {
                                activeIssuerFilter = if (activeIssuerFilter == issuer) null else issuer
                            },
                            label = { Text(issuer.shortName, fontSize = 13.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(issuer.softBgHex),
                                selectedLabelColor = if (issuer == CardIssuer.KB) Color(0xFF9C6D00) else Color(issuer.brandColorHex),
                            ),
                        )
                    }
                }
            }

            // Category filter chips + sort row
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(BenefitCategory.entries) { cat ->
                        FilterChip(
                            selected = activeCategory == cat,
                            onClick = { activeCategory = if (activeCategory == cat) null else cat },
                            label = { Text(cat.label, fontSize = 12.sp) },
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "총 ${filtered.size}건의 혜택",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary,
                    )

                    Box {
                        Row(
                            modifier = Modifier
                                .clickable { showSortMenu = true }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Rounded.FilterList,
                                contentDescription = "정렬",
                                tint = TextPrimary,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = sortOption.label,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary,
                            )
                        }
                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false },
                        ) {
                            SortOption.entries.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option.label) },
                                    onClick = {
                                        sortOption = option
                                        showSortMenu = false
                                    },
                                )
                            }
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp, horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "조건에 맞는 혜택이 없어요",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "필터를 해제하거나 '내 카드' 탭에서 카드사를 추가해 보세요.",
                            fontSize = 13.sp,
                            color = TextSecondary,
                        )
                    }
                }
            } else {
                items(filtered, key = { it.id }) { benefit ->
                    BenefitCard(
                        benefit = benefit,
                        onClick = { onBenefitClick(benefit) },
                        onToggleApplied = { onToggleApplied(benefit.id) },
                        onToggleBookmark = { onToggleBookmark(benefit.id) },
                        onOpenCardApp = { onOpenCardApp(benefit) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryPill(
    label: String,
    value: String,
    highlight: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = if (highlight) UrgentRed.copy(alpha = 0.92f) else Color.White.copy(alpha = 0.16f),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 9.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = label,
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 11.sp,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
