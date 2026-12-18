package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MeeqatUiState
import com.example.ui.components.IslamicGeometricBackground
import com.example.ui.components.MeeqatCard
import com.example.ui.components.MeeqatTopBar
import com.example.ui.components.SectionHeader
import com.example.ui.components.StepCounterControls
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

@Composable
fun RamadanOccasionsScreen(
    state: MeeqatUiState,
    onUpdateAlerts: (Boolean?, Boolean?, Boolean?, Boolean?) -> Unit,
    onAdjustMakeupFasting: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isArabic = state.settings.isArabic
    val schedule = state.schedule
    val ramadanOccasion = state.occasions.find { it.id == "ramadan" } ?: state.occasions.firstOrNull()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NavyPrimaryBg)
    ) {
        MeeqatTopBar(
            title = if (isArabic) "رمضان والمناسبات الهجرية" else "Ramadan & Occasions"
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hijri Year & Ramadan Hero Countdown Card
            item {
                MeeqatCard(goldHighlighted = true, cornerRadius = 20.dp) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(ElevatedCardSurface.copy(alpha = 0.75f), CardSurface)
                                )
                            )
                    ) {
                        IslamicGeometricBackground(modifier = Modifier.matchParentSize())

                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = schedule.hijriDate.formatFull(isArabic),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = GoldPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = schedule.city.displayLabel(isArabic),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                if (ramadanOccasion != null) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = GoldSoftTint,
                                        border = BorderStroke(1.dp, GoldBorder)
                                    ) {
                                        Text(
                                            text = if (ramadanOccasion.remainingDays == 0) "اليوم"
                                            else "متبقي ${ramadanOccasion.remainingDays} يوماً",
                                            style = TabularNumberStyle.copy(fontSize = 13.sp),
                                            color = GoldPrimary,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(color = GoldBorder)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                MeeqatCard(modifier = Modifier.weight(1f), elevated = true) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.NightsStay,
                                            contentDescription = "السحور",
                                            tint = GoldPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text("الإمساك", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                            Text(
                                                schedule.suhoorEndsFormatted,
                                                style = TabularNumberStyle.copy(fontSize = 16.sp),
                                                color = TextPrimary
                                            )
                                        }
                                    }
                                }
                                MeeqatCard(modifier = Modifier.weight(1f), elevated = true) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.WbTwilight,
                                            contentDescription = "الإفطار",
                                            tint = GoldPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text("الإفطار", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                            Text(
                                                schedule.iftarFormatted,
                                                style = TabularNumberStyle.copy(fontSize = 16.sp),
                                                color = GoldPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Horizontal Portrait Cards Carousel for Occasions
            item {
                SectionHeader(title = if (isArabic) "أبرز المناسبات القادمة" else "Upcoming Occasions")
                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.occasions, key = { it.id }) { occasion ->
                        MeeqatCard(
                            modifier = Modifier
                                .width(172.dp)
                                .height(190.dp),
                            elevated = occasion.remainingDays < 60,
                            goldHighlighted = occasion.id == "ramadan"
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = GoldSoftTint,
                                        border = BorderStroke(1.dp, GoldBorder)
                                    ) {
                                        Text(
                                            text = occasion.badgeTag,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GoldPrimary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Text(
                                        text = "${occasion.remainingDays} ي",
                                        style = TabularNumberStyle.copy(fontSize = 13.sp),
                                        color = GoldPrimary
                                    )
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = if (isArabic) occasion.titleAr else occasion.titleEn,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = occasion.hijriLabelAr,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = GoldPrimary
                                    )
                                }

                                Text(
                                    text = occasion.descriptionAr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Makeup Fasting Counter (قضاء الصيام)
            item {
                SectionHeader(title = "عداد قضاء الصيام")
                Spacer(modifier = Modifier.height(10.dp))

                MeeqatCard(goldHighlighted = true) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "الأيام المتبقية للقضاء",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "تم قضاء ${state.settings.makeupFastingCompleted} أيام",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            StepCounterControls(
                                valueText = "${state.settings.makeupFastingRemaining} يوم",
                                onDecrement = {
                                    if (state.settings.makeupFastingRemaining > 0) {
                                        onAdjustMakeupFasting(-1, +1)
                                    }
                                },
                                onIncrement = {
                                    onAdjustMakeupFasting(+1, 0)
                                }
                            )
                        }
                    }
                }
            }

            // Fasting / Iftar / Suhoor / Eid Alert Toggles
            item {
                SectionHeader(title = "تنبيهات الصيام والمناسبات")
                Spacer(modifier = Modifier.height(10.dp))

                MeeqatCard {
                    Column {
                        AlertToggleRow(
                            title = "تنبيه صيام الإثنين والخميس والأيام البيض",
                            checked = state.settings.fastingAlertEnabled,
                            onCheckedChange = { onUpdateAlerts(it, null, null, null) }
                        )
                        HorizontalDivider(color = SubtleBorder, modifier = Modifier.padding(horizontal = 16.dp))
                        AlertToggleRow(
                            title = "تنبيه وقت الإفطار",
                            checked = state.settings.iftarAlertEnabled,
                            onCheckedChange = { onUpdateAlerts(null, it, null, null) }
                        )
                        HorizontalDivider(color = SubtleBorder, modifier = Modifier.padding(horizontal = 16.dp))
                        AlertToggleRow(
                            title = "تنبيه السحور قبل الفجر",
                            checked = state.settings.suhoorAlertEnabled,
                            onCheckedChange = { onUpdateAlerts(null, null, it, null) }
                        )
                        HorizontalDivider(color = SubtleBorder, modifier = Modifier.padding(horizontal = 16.dp))
                        AlertToggleRow(
                            title = "تذكير المناسبات والأعياد",
                            checked = state.settings.eidAlertEnabled,
                            onCheckedChange = { onUpdateAlerts(null, null, null, it) }
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}

@Composable
private fun AlertToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = Icons.Filled.NotificationsActive,
                contentDescription = null,
                tint = if (checked) GoldPrimary else TextSecondary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )
        }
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
