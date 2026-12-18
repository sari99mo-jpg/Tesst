package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.MosquePlace
import com.example.ui.MeeqatUiState
import com.example.ui.components.MeeqatCard
import com.example.ui.components.MeeqatTopBar
import com.example.ui.components.SectionHeader
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.NavyPrimaryBg
import com.example.ui.theme.TabularNumberStyle
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun NearbyMosquesScreen(
    state: MeeqatUiState,
    onBack: () -> Unit,
    onSelectMosque: (String) -> Unit,
    onOpenMosqueMaps: (MosquePlace) -> Unit,
    modifier: Modifier = Modifier
) {
    val isArabic = state.settings.isArabic
    val selectedMosque = state.nearbyMosques.find { it.id == state.selectedMosqueId }
        ?: state.nearbyMosques.firstOrNull()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NavyPrimaryBg)
    ) {
        MeeqatTopBar(
            title = if (isArabic) "المساجد القريبة" else "Nearby Mosques",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "المساجد المحيطة بـ ${state.schedule.city.displayLabel(isArabic)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

            if (selectedMosque != null) {
                item {
                    NearbyMosquesPreviewCard(
                        mosques = state.nearbyMosques,
                        selectedMosque = selectedMosque,
                        onSelectMosque = onSelectMosque,
                        onOpenGoogleMaps = { onOpenMosqueMaps(selectedMosque) },
                        isArabic = isArabic
                    )
                }
            }

            item {
                SectionHeader(title = if (isArabic) "قائمة المساجد" else "Mosques List")
            }

            items(state.nearbyMosques, key = { it.id }) { mosque ->
                val isSelected = mosque.id == state.selectedMosqueId
                MeeqatCard(
                    elevated = isSelected,
                    goldHighlighted = isSelected,
                    onClick = { onSelectMosque(mosque.id) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = GoldPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (isArabic) mosque.nameAr else mosque.nameEn,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isSelected) GoldPrimary else TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.DirectionsWalk,
                                        contentDescription = null,
                                        tint = TextSecondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${mosque.distanceMeters} متر • ${mosque.walkMinutes} د سيراً • ${mosque.driveMinutes} د بالسيارة",
                                        style = TabularNumberStyle.copy(fontSize = 12.sp),
                                        color = TextSecondary
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .clickable { onOpenMosqueMaps(mosque) }
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "الاتجاه",
                                style = MaterialTheme.typography.labelMedium,
                                color = GoldPrimary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "فتح الاتجاه في خرائط جوجل",
                                tint = GoldPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
