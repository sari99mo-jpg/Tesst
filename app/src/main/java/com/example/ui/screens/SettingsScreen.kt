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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.AdhanAlertMode
import com.example.domain.AsrMadhhab
import com.example.domain.CalculationMethod
import com.example.domain.NightDivisionMethod
import com.example.ui.MeeqatUiState
import com.example.ui.components.MeeqatCard
import com.example.ui.components.MeeqatTopBar
import com.example.ui.components.SectionHeader
import com.example.ui.components.StepCounterControls
import com.example.ui.theme.CardSurface
import com.example.ui.theme.ElevatedCardSurface
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.NavyPrimaryBg
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: MeeqatUiState,
    onBack: () -> Unit,
    onOpenSupport: () -> Unit,
    onUpdateSettings: (
        method: CalculationMethod?,
        madhhab: AsrMadhhab?,
        nightDivision: NightDivisionMethod?,
        adhanMode: AdhanAlertMode?,
        adhanOffset: Int?,
        iqamahOffset: Int?,
        fajrAlert: Boolean?,
        dhuhrAlert: Boolean?,
        asrAlert: Boolean?,
        maghribAlert: Boolean?,
        ishaAlert: Boolean?,
        use24Hour: Boolean?,
        isArabic: Boolean?
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = state.settings
    val isArabic = s.isArabic
    var showMethodSheet by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NavyPrimaryBg)
    ) {
        MeeqatTopBar(
            title = if (isArabic) "الإعدادات والتنبيهات" else "Settings & Alerts",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Section 1: Adhan & Sound Segmented Control + Offsets
            item {
                SectionHeader(title = if (isArabic) "تنبيهات الأذان والإقامة" else "Adhan & Iqamah Alerts")
                Spacer(modifier = Modifier.height(10.dp))

                MeeqatCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = if (isArabic) "نمط التنبيه الصوتي" else "Alert Sound Mode",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AdhanAlertMode.entries.forEach { mode ->
                                val selected = s.adhanAlertMode == mode
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            onUpdateSettings(null, null, null, mode, null, null, null, null, null, null, null, null, null)
                                        },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) GoldPrimary else ElevatedCardSurface,
                                    border = BorderStroke(1.dp, if (selected) GoldPrimary else SubtleBorder)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 6.dp)
                                    ) {
                                        Text(
                                            text = if (isArabic) mode.nameAr else mode.nameEn,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) NavyPrimaryBg else TextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = SubtleBorder)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("تعديل وقت الأذان (دقيقة)", style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                                Text("تقديم أو تأخير عام", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            StepCounterControls(
                                valueText = "${if (s.adhanOffsetMinutes > 0) "+" else ""}${s.adhanOffsetMinutes} د",
                                onDecrement = {
                                    onUpdateSettings(null, null, null, null, s.adhanOffsetMinutes - 1, null, null, null, null, null, null, null, null)
                                },
                                onIncrement = {
                                    onUpdateSettings(null, null, null, null, s.adhanOffsetMinutes + 1, null, null, null, null, null, null, null, null)
                                }
                            )
                        }

                        HorizontalDivider(color = SubtleBorder)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("فاصل الإقامة (دقيقة)", style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                                Text("المدة بين الأذان والإقامة", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            StepCounterControls(
                                valueText = "${s.iqamahOffsetMinutes} د",
                                onDecrement = {
                                    onUpdateSettings(null, null, null, null, null, s.iqamahOffsetMinutes - 1, null, null, null, null, null, null, null)
                                },
                                onIncrement = {
                                    onUpdateSettings(null, null, null, null, null, s.iqamahOffsetMinutes + 1, null, null, null, null, null, null, null)
                                }
                            )
                        }
                    }
                }
            }

            // Section 2: Per-prayer switches
            item {
                SectionHeader(title = if (isArabic) "تفعيل تنبيه كل صلاة" else "Per-Prayer Alerts")
                Spacer(modifier = Modifier.height(10.dp))

                MeeqatCard {
                    Column {
                        PrayerSwitchRow("الفجر", s.fajrAlertEnabled) {
                            onUpdateSettings(null, null, null, null, null, null, it, null, null, null, null, null, null)
                        }
                        HorizontalDivider(color = SubtleBorder, modifier = Modifier.padding(horizontal = 16.dp))
                        PrayerSwitchRow("الظهر / الجمعة", s.dhuhrAlertEnabled) {
                            onUpdateSettings(null, null, null, null, null, null, null, it, null, null, null, null, null)
                        }
                        HorizontalDivider(color = SubtleBorder, modifier = Modifier.padding(horizontal = 16.dp))
                        PrayerSwitchRow("العصر", s.asrAlertEnabled) {
                            onUpdateSettings(null, null, null, null, null, null, null, null, it, null, null, null, null)
                        }
                        HorizontalDivider(color = SubtleBorder, modifier = Modifier.padding(horizontal = 16.dp))
                        PrayerSwitchRow("المغرب", s.maghribAlertEnabled) {
                            onUpdateSettings(null, null, null, null, null, null, null, null, null, it, null, null, null)
                        }
                        HorizontalDivider(color = SubtleBorder, modifier = Modifier.padding(horizontal = 16.dp))
                        PrayerSwitchRow("العشاء", s.ishaAlertEnabled) {
                            onUpdateSettings(null, null, null, null, null, null, null, null, null, null, it, null, null)
                        }
                    }
                }
            }

            // Section 3: Calculation Method, Madhhab, Night Division
            item {
                SectionHeader(title = if (isArabic) "الحساب الفلكي والمذهب" else "Calculation & Madhhab")
                Spacer(modifier = Modifier.height(10.dp))

                MeeqatCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showMethodSheet = true }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("طريقة الحساب", style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
                                Text(
                                    text = if (isArabic) s.calculationMethod.nameAr else s.calculationMethod.nameEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GoldPrimary
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "تغيير طريقة الحساب",
                                tint = GoldPrimary
                            )
                        }

                        HorizontalDivider(color = SubtleBorder)

                        Text("مذهب صلاة العصر", style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AsrMadhhab.entries.forEach { madhhab ->
                                val selected = s.asrMadhhab == madhhab
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            onUpdateSettings(null, madhhab, null, null, null, null, null, null, null, null, null, null, null)
                                        },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) GoldPrimary else ElevatedCardSurface,
                                    border = BorderStroke(1.dp, if (selected) GoldPrimary else SubtleBorder)
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                                        Text(
                                            text = if (madhhab == AsrMadhhab.SHAFI) "الجمهور" else "الحنفي",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) NavyPrimaryBg else TextPrimary
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = SubtleBorder)

                        Text("حساب قيام الليل", style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            NightDivisionMethod.entries.forEach { night ->
                                val selected = s.nightDivision == night
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            onUpdateSettings(null, null, night, null, null, null, null, null, null, null, null, null, null)
                                        },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) GoldPrimary else ElevatedCardSurface,
                                    border = BorderStroke(1.dp, if (selected) GoldPrimary else SubtleBorder)
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                                        Text(
                                            text = if (isArabic) night.nameAr else night.nameEn,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) NavyPrimaryBg else TextPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Section 4: Language, 24h Format, Support
            item {
                SectionHeader(title = if (isArabic) "اللغة والتنسيق" else "Language & Format")
                Spacer(modifier = Modifier.height(10.dp))

                MeeqatCard {
                    Column {
                        PrayerSwitchRow("استخدام نظام 24 ساعة", s.use24Hour) {
                            onUpdateSettings(null, null, null, null, null, null, null, null, null, null, null, it, null)
                        }
                        HorizontalDivider(color = SubtleBorder, modifier = Modifier.padding(horizontal = 16.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("لغة التطبيق", style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(true to "العربية", false to "English").forEach { (arab, label) ->
                                    val selected = s.isArabic == arab
                                    Surface(
                                        modifier = Modifier
                                            .defaultMinSize(minWidth = 72.dp, minHeight = 48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable {
                                                onUpdateSettings(null, null, null, null, null, null, null, null, null, null, null, null, arab)
                                            },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) GoldPrimary else ElevatedCardSurface,
                                        border = BorderStroke(1.dp, if (selected) GoldPrimary else SubtleBorder)
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (selected) NavyPrimaryBg else TextPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        HorizontalDivider(color = SubtleBorder, modifier = Modifier.padding(horizontal = 16.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 52.dp)
                                .clickable(onClick = onOpenSupport)
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("الدعم الفني والمساعدة", style = MaterialTheme.typography.bodyLarge, color = GoldPrimary, fontWeight = FontWeight.SemiBold)
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "الدعم الفني",
                                tint = GoldPrimary
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showMethodSheet) {
        ModalBottomSheet(
            onDismissRequest = { showMethodSheet = false },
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
                    text = "اختر طريقة الحساب الفلكية",
                    style = MaterialTheme.typography.headlineSmall,
                    color = GoldPrimary,
                    fontWeight = FontWeight.Bold
                )
                CalculationMethod.entries.forEach { method ->
                    val selected = s.calculationMethod == method
                    MeeqatCard(
                        elevated = selected,
                        goldHighlighted = selected,
                        onClick = {
                            onUpdateSettings(method, null, null, null, null, null, null, null, null, null, null, null, null)
                            showMethodSheet = false
                        }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(method.nameAr, style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "زاوية الفجر ${method.fajrAngle}° • العشاء ${method.ishaMinutesAfterMaghrib?.let { "+$it د" } ?: "${method.ishaAngle}°"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            if (selected) {
                                Icon(Icons.Filled.Check, contentDescription = null, tint = GoldPrimary)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }
}

@Composable
private fun PrayerSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = NavyPrimaryBg,
                checkedTrackColor = GoldPrimary,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = ElevatedCardSurface
            )
        )
    }
}
