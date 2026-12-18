package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.IslamicCatalog
import com.example.domain.DhikrItem
import com.example.ui.MeeqatUiState
import com.example.ui.components.GoldActionButton
import com.example.ui.components.MeeqatCard
import com.example.ui.components.MeeqatSearchBar
import com.example.ui.components.MeeqatTopBar
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AmiriQuranFamily
import com.example.ui.theme.CardSurface
import com.example.ui.theme.ElevatedCardSurface
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSoftTint
import com.example.ui.theme.NavyPrimaryBg
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TabularNumberStyle
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AthkarScreen(
    state: MeeqatUiState,
    onDecrementDhikr: (String) -> Unit,
    onResetDhikr: (String, Int) -> Unit,
    onOpenTasbih: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isArabic = state.settings.isArabic
    val haptic = LocalHapticFeedback.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf("morning") }
    var activeDhikr by remember { mutableStateOf<DhikrItem?>(null) }

    val filteredItems = remember(searchQuery, selectedCategoryId) {
        if (searchQuery.isNotBlank()) {
            IslamicCatalog.dhikrItems.filter {
                it.titleAr.contains(searchQuery, ignoreCase = true) ||
                    it.arabicText.contains(searchQuery, ignoreCase = true)
            }
        } else {
            IslamicCatalog.dhikrItems.filter { it.categoryId == selectedCategoryId }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NavyPrimaryBg)
    ) {
        MeeqatTopBar(
            title = if (isArabic) "حصن المسلم والأذكار" else "Hisn Al-Muslim & Athkar",
            trailingAction = {
                Surface(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clickable(onClick = onOpenTasbih)
                        .testTag("open_tasbih_chip"),
                    shape = RoundedCornerShape(14.dp),
                    color = GoldSoftTint,
                    border = BorderStroke(1.dp, GoldBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.TouchApp,
                            contentDescription = "المسبحة",
                            tint = GoldPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isArabic) "المسبحة" else "Tasbih",
                            style = MaterialTheme.typography.labelLarge,
                            color = GoldPrimary
                        )
                    }
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                MeeqatSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = if (isArabic) "ابحث في الأذكار والأدعية..." else "Search athkar & du'a...",
                    testTag = "athkar_search_input"
                )
            }

            // 3x2 Category Grid
            item {
                val categories = IslamicCatalog.athkarCategories
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (rowIndex in 0 until 2) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            for (colIndex in 0 until 3) {
                                val cat = categories[rowIndex * 3 + colIndex]
                                val isSelected = cat.id == selectedCategoryId && searchQuery.isBlank()
                                MeeqatCard(
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("athkar_cat_${cat.id}"),
                                    elevated = isSelected,
                                    goldHighlighted = isSelected,
                                    onClick = {
                                        searchQuery = ""
                                        selectedCategoryId = cat.id
                                    }
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 14.dp, horizontal = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = if (isSelected) GoldPrimary.copy(alpha = 0.2f) else GoldSoftTint
                                        ) {
                                            Box(
                                                modifier = Modifier.size(38.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = categoryIcon(cat.id),
                                                    contentDescription = cat.titleAr,
                                                    tint = GoldPrimary,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = if (isArabic) cat.titleAr else cat.titleEn,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (isSelected) GoldPrimary else TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${cat.itemCount} أذكار",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                val activeCatTitle = IslamicCatalog.athkarCategories
                    .find { it.id == selectedCategoryId }?.titleAr ?: "الأذكار"
                SectionHeader(
                    title = if (searchQuery.isNotBlank()) "نتائج البحث (${filteredItems.size})" else activeCatTitle,
                    actionLabel = if (isArabic) "المسبحة الإلكترونية" else "Digital Tasbih",
                    onActionClick = onOpenTasbih
                )
            }

            itemsIndexed(filteredItems, key = { _, item -> item.id }) { index, item ->
                val remaining = state.dhikrRemainingCounts[item.id] ?: item.targetCount
                val isDone = remaining == 0

                MeeqatCard(
                    elevated = !isDone,
                    goldHighlighted = isDone,
                    onClick = { activeDhikr = item }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (isDone) EmeraldSoft else GoldSoftTint,
                                border = BorderStroke(1.dp, if (isDone) EmeraldAccent.copy(alpha = 0.4f) else GoldBorder)
                            ) {
                                Box(
                                    modifier = Modifier.size(34.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isDone) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = "مكتمل",
                                            tint = EmeraldAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        Text(
                                            text = "${index + 1}",
                                            style = TabularNumberStyle.copy(fontSize = 13.sp),
                                            color = GoldPrimary
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.titleAr,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = item.arabicText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        if (isDone) onResetDhikr(item.id, item.targetCount)
                                        else onDecrementDhikr(item.id)
                                    },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isDone) EmeraldSoft else ElevatedCardSurface,
                                border = BorderStroke(1.dp, if (isDone) EmeraldAccent.copy(alpha = 0.4f) else GoldBorder)
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (isDone) "تم ✓" else "$remaining",
                                        style = TabularNumberStyle.copy(fontSize = 13.sp),
                                        color = if (isDone) EmeraldAccent else GoldPrimary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "عرض الذكر",
                                tint = TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }

    activeDhikr?.let { dhikr ->
        val remaining = state.dhikrRemainingCounts[dhikr.id] ?: dhikr.targetCount
        ModalBottomSheet(
            onDismissRequest = { activeDhikr = null },
            containerColor = CardSurface,
            contentColor = TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = dhikr.titleAr,
                        style = MaterialTheme.typography.headlineSmall,
                        color = GoldPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = { onResetDhikr(dhikr.id, dhikr.targetCount) }) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "إعادة العداد",
                            tint = TextSecondary
                        )
                    }
                }

                Text(
                    text = dhikr.arabicText,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = AmiriQuranFamily,
                        fontSize = 21.sp,
                        lineHeight = 36.sp
                    ),
                    color = TextPrimary
                )

                HorizontalDivider(color = SubtleBorder)

                Text(
                    text = dhikr.referenceAr,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                GoldActionButton(
                    text = if (remaining > 0) "تسبيح ($remaining متبقي)" else "اكتمل الذكر ✓ (اضغط للإعادة)",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        if (remaining > 0) onDecrementDhikr(dhikr.id)
                        else onResetDhikr(dhikr.id, dhikr.targetCount)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }
}

private fun categoryIcon(id: String): ImageVector = when (id) {
    "morning" -> Icons.Filled.WbSunny
    "evening" -> Icons.Filled.NightsStay
    "sleep" -> Icons.Filled.Bedtime
    "prayer" -> Icons.Filled.Mosque
    "tawaf" -> Icons.Filled.Explore
    else -> Icons.Filled.FlightTakeoff
}
