package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.IslamicCatalog
import com.example.ui.MeeqatUiState
import com.example.ui.components.CircularGoldProgressRing
import com.example.ui.components.MeeqatCard
import com.example.ui.components.MeeqatTopBar
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AmiriQuranFamily
import com.example.ui.theme.CardSurface
import com.example.ui.theme.ElevatedCardSurface
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSoftTint
import com.example.ui.theme.NavyPrimaryBg
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TabularDisplayStyle
import com.example.ui.theme.TabularNumberStyle
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasbihScreen(
    state: MeeqatUiState,
    onBack: () -> Unit,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
    onSelectPhrase: (String) -> Unit,
    onSelectCycle: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isArabic = state.settings.isArabic
    val haptic = LocalHapticFeedback.current
    var showPhraseSheet by remember { mutableStateOf(false) }

    val selectedPhrase = IslamicCatalog.tasbihPhrases.find {
        it.id == state.settings.tasbihSelectedPhraseId
    } ?: IslamicCatalog.tasbihPhrases.first()

    val targetCycle = state.settings.tasbihTargetCycle
    val count = state.settings.tasbihCurrentCount
    val rawProgress = if (targetCycle > 0) count.toFloat() / targetCycle.toFloat() else (count % 33) / 33f
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress.coerceIn(0f, 1f),
        animationSpec = spring(),
        label = "tasbihProgress"
    )

    val cyclePresets = listOf(33 to "33", 100 to "100", 1000 to "1000", 0 to "∞")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NavyPrimaryBg)
    ) {
        MeeqatTopBar(
            title = if (isArabic) "المسبحة الإلكترونية" else "Digital Tasbih",
            onBack = onBack,
            trailingAction = {
                IconButton(
                    onClick = onReset,
                    modifier = Modifier.testTag("tasbih_reset_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "تصفير العداد",
                        tint = GoldPrimary
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Phrase Selector Dropdown Trigger
            item {
                MeeqatCard(
                    elevated = true,
                    goldHighlighted = true,
                    onClick = { showPhraseSheet = true },
                    modifier = Modifier.testTag("tasbih_phrase_selector")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedPhrase.arabicText,
                                style = MaterialTheme.typography.titleLarge.copy(fontFamily = AmiriQuranFamily),
                                color = GoldPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = selectedPhrase.virtueAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.ArrowDropDown,
                            contentDescription = "تغيير الذكر",
                            tint = GoldPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            // Cycle Target Presets
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    cyclePresets.forEach { (presetVal, label) ->
                        val active = targetCycle == presetVal
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectCycle(presetVal) }
                                .testTag("tasbih_preset_$presetVal"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) GoldPrimary else CardSurface,
                            border = BorderStroke(1.dp, if (active) GoldPrimary else SubtleBorder)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    style = TabularNumberStyle.copy(fontSize = 15.sp),
                                    color = if (active) NavyPrimaryBg else TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Large Centered Tappable Counter Display
            item {
                MeeqatCard(cornerRadius = 22.dp, goldHighlighted = true) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onIncrement()
                            }
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(ElevatedCardSurface.copy(alpha = 0.7f), CardSurface)
                                )
                            )
                            .padding(vertical = 28.dp)
                            .testTag("tasbih_tap_area"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularGoldProgressRing(
                                progress = animatedProgress,
                                size = 196.dp,
                                strokeWidth = 10.dp
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "$count",
                                        style = TabularDisplayStyle.copy(fontSize = 52.sp),
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = if (targetCycle > 0) "من $targetCycle" else "مفتوح ∞",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = GoldPrimary
                                    )
                                }
                            }
                            Text(
                                text = "اضغط في أي مكان للتسبيح",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Daily Streak & Total Card
            item {
                MeeqatCard(elevated = true) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = GoldSoftTint,
                                border = BorderStroke(1.dp, GoldBorder)
                            ) {
                                Box(
                                    modifier = Modifier.size(42.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocalFireDepartment,
                                        contentDescription = "سلسلة التسبيح",
                                        tint = GoldPrimary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "سلسلة التسبيح اليومية",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${state.settings.tasbihStreakDays} يوماً متواصلاً",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GoldPrimary
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${state.settings.tasbihTotalToday}",
                                style = TabularDisplayStyle.copy(fontSize = 22.sp),
                                color = GoldPrimary
                            )
                            Text(
                                text = "مجموع اليوم",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            // Smooth Dhikr Selection Cards
            item {
                SectionHeader(title = "أذكار التسبيح المختارة")
            }

            items(IslamicCatalog.tasbihPhrases, key = { it.id }) { phrase ->
                val isSelected = phrase.id == selectedPhrase.id
                MeeqatCard(
                    elevated = isSelected,
                    goldHighlighted = isSelected,
                    onClick = { onSelectPhrase(phrase.id) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = phrase.arabicText,
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = AmiriQuranFamily),
                                color = if (isSelected) GoldPrimary else TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = phrase.virtueAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        if (isSelected) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = GoldSoftTint,
                                border = BorderStroke(1.dp, GoldBorder)
                            ) {
                                Text(
                                    text = "نشط",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }

    if (showPhraseSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPhraseSheet = false },
            containerColor = CardSurface,
            contentColor = TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "اختر صيغة الذكر",
                    style = MaterialTheme.typography.headlineSmall,
                    color = GoldPrimary,
                    fontWeight = FontWeight.Bold
                )
                IslamicCatalog.tasbihPhrases.forEach { phrase ->
                    MeeqatCard(
                        elevated = phrase.id == selectedPhrase.id,
                        goldHighlighted = phrase.id == selectedPhrase.id,
                        onClick = {
                            onSelectPhrase(phrase.id)
                            showPhraseSheet = false
                        }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = phrase.arabicText,
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = AmiriQuranFamily),
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = phrase.virtueAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
