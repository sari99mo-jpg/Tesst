package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.IslamicCatalog
import com.example.domain.AstronomicalCalculator
import com.example.domain.CityLocation
import com.example.domain.DailyPrayerSchedule
import com.example.ui.MeeqatUiState
import com.example.ui.components.GoldActionButton
import com.example.ui.components.MeeqatCard
import com.example.ui.components.MeeqatSearchBar
import com.example.ui.components.MeeqatTopBar
import com.example.ui.components.OutlinedGoldButton
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSoftTint
import com.example.ui.theme.NavyPrimaryBg
import com.example.ui.theme.TabularNumberStyle
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun CitySearchScreen(
    state: MeeqatUiState,
    computeScheduleForCity: (CityLocation) -> DailyPrayerSchedule,
    onSelectCity: (String) -> Unit,
    onRefreshGps: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isArabic = state.settings.isArabic
    var query by remember { mutableStateOf("") }
    var pendingCityId by remember(state.settings.selectedCityId) {
        mutableStateOf(state.settings.selectedCityId)
    }

    val gpsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            onRefreshGps()
            onBack()
        }
    }

    val filteredCities = remember(query) {
        if (query.isBlank()) IslamicCatalog.cities
        else IslamicCatalog.cities.filter {
            it.nameAr.contains(query, ignoreCase = true) ||
                it.regionAr.contains(query, ignoreCase = true) ||
                it.nameEn.contains(query, ignoreCase = true) ||
                it.regionEn.contains(query, ignoreCase = true)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NavyPrimaryBg)
    ) {
        MeeqatTopBar(
            title = if (isArabic) "البحث عن مواقيت المدن" else "City Prayer Times",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MeeqatSearchBar(
                query = query,
                onQueryChange = { query = it },
                placeholder = if (isArabic) "ابحث باسم المدينة أو الدولة..." else "Search city or country...",
                testTag = "city_search_input"
            )

            OutlinedGoldButton(
                text = if (isArabic) "تحديد موقعي التلقائي (GPS)" else "Use Current GPS Location",
                onClick = {
                    gpsLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_COARSE_LOCATION,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredCities, key = { it.id }) { city ->
                    val isSelected = city.id == pendingCityId
                    val citySchedule = remember(city.id, state.settings.calculationMethod, state.settings.asrMadhhab) {
                        computeScheduleForCity(city)
                    }
                    MeeqatCard(
                        elevated = isSelected,
                        goldHighlighted = isSelected,
                        onClick = { pendingCityId = city.id },
                        modifier = Modifier.testTag("city_item_${city.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "محدد",
                                        tint = GoldPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.MyLocation,
                                        contentDescription = null,
                                        tint = TextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                Column {
                                    Text(
                                        text = if (isArabic) city.nameAr else city.nameEn,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isSelected) GoldPrimary else TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (isArabic) city.regionAr else city.regionEn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }

                            // Split City / Next-Prayer Result
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = GoldSoftTint,
                                border = BorderStroke(1.dp, GoldBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    horizontalAlignment = Alignment.End
                                ) {
                                    Text(
                                        text = if (isArabic) {
                                            "القادمة: ${citySchedule.nextPrayer.nameAr}"
                                        } else {
                                            "Next: ${citySchedule.nextPrayer.nameEn}"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldPrimary
                                    )
                                    Text(
                                        text = "${citySchedule.nextPrayer.formattedTime} • ${AstronomicalCalculator.formatCountdown(citySchedule.countdownSeconds)}",
                                        style = TabularNumberStyle.copy(fontSize = 12.sp),
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom CTA
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = NavyPrimaryBg
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                GoldActionButton(
                    text = if (isArabic) "اعتماد المدينة المحددة" else "Confirm Selected City",
                    onClick = {
                        onSelectCity(pendingCityId)
                        onBack()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "confirm_city_button"
                )
            }
        }
    }
}
