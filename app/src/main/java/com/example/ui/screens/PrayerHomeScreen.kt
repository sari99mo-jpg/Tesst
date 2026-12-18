package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.IslamicCatalog
import com.example.domain.AstronomicalCalculator
import com.example.domain.MosquePlace
import com.example.domain.PrayerType
import com.example.ui.MeeqatUiState
import com.example.ui.components.AudioWaveform
import com.example.ui.components.CircularGoldProgressRing
import com.example.ui.components.GoldActionButton
import com.example.ui.components.IslamicGeometricBackground
import com.example.ui.components.LocationPillChip
import com.example.ui.components.MeeqatCard
import com.example.ui.components.OutlinedGoldButton
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CardSurface
import com.example.ui.theme.ElevatedCardSurface
import com.example.ui.theme.GoldActiveRowBg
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
fun PrayerHomeScreen(
    state: MeeqatUiState,
    onOpenCitySearch: () -> Unit,
    onRefreshGps: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenQuranHub: () -> Unit,
    onOpenNearbyMosques: () -> Unit,
    onToggleAudio: () -> Unit,
    onLogKhatmahToday: () -> Unit,
    onSelectMosque: (String) -> Unit,
    onOpenMosqueMaps: (MosquePlace) -> Unit,
    modifier: Modifier = Modifier
) {
    val isArabic = state.settings.isArabic
    val schedule = state.schedule
    val currentSurah = IslamicCatalog.surahs.find { it.number == state.settings.lastReadSurahNumber }
        ?: IslamicCatalog.surahs.first()

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) onRefreshGps() else onOpenCitySearch()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(NavyPrimaryBg),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Top Header Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (isArabic) "القرآن الكريم والمواقيت" else "Quran & Prayer Times",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenCitySearch,
                        modifier = Modifier.testTag("home_city_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "بحث عن مدينة",
                            tint = GoldPrimary
                        )
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("home_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = "الإعدادات",
                            tint = TextSecondary
                        )
                    }
                }
            }
        }

        // 2. Centered Location Pill Chip
        item {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                LocationPillChip(
                    cityLabel = schedule.city.displayLabel(isArabic),
                    onClick = {
                        locationLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_COARSE_LOCATION,
                                Manifest.permission.ACCESS_FINE_LOCATION
                            )
                        )
                    }
                )
            }
        }

        // 3. Hero Prayer Countdown Card
        item {
            HeroPrayerCountdownCard(
                nextPrayerName = if (isArabic) schedule.nextPrayer.nameAr else schedule.nextPrayer.nameEn,
                nextPrayerTime = schedule.nextPrayer.formattedTime,
                countdownText = AstronomicalCalculator.formatCountdown(schedule.countdownSeconds),
                progressFraction = schedule.progressFraction,
                hijriDateText = schedule.hijriDate.formatFull(isArabic),
                gregorianDateText = schedule.gregorianDateText,
                isNightPrayer = schedule.nextPrayer.type in listOf(PrayerType.FAJR, PrayerType.MAGHRIB, PrayerType.ISHA),
                isArabic = isArabic,
                iqamahMinutes = state.settings.iqamahOffsetMinutes
            )
        }

        // 4. Vertical List of Daily Prayer Rows
        item {
            DailyPrayersListCard(
                entries = schedule.entries,
                isArabic = isArabic
            )
        }

        // 5. Quran Section (Reading & Audio + Mini Player)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    title = if (isArabic) "القرآن الكريم (قراءة واستماع)" else "Holy Quran (Read & Listen)",
                    actionLabel = if (isArabic) "فتح المكتبة" else "Open Hub",
                    onActionClick = onOpenQuranHub
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Mushaf Reading Card
                    MeeqatCard(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_mushaf_card"),
                        onClick = onOpenQuranHub
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = GoldSoftTint,
                                    border = BorderStroke(1.dp, GoldBorder)
                                ) {
                                    Box(
                                        modifier = Modifier.size(38.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.MenuBook,
                                            contentDescription = "المصحف",
                                            tint = GoldPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = if (isArabic) "القراءة والمصحف" else "Mushaf Reading",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${currentSurah.nameAr} • آية ${state.settings.lastReadAyahNumber}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            GoldActionButton(
                                text = if (isArabic) "متابعة القراءة" else "Continue Reading",
                                onClick = onOpenQuranHub,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "continue_reading_button"
                            )
                        }
                    }

                    // Audio Recitation Card
                    MeeqatCard(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_audio_card"),
                        onClick = onOpenQuranHub
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = GoldSoftTint,
                                    border = BorderStroke(1.dp, GoldBorder)
                                ) {
                                    Box(
                                        modifier = Modifier.size(38.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Headphones,
                                            contentDescription = "الاستماع الصوتي",
                                            tint = GoldPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isArabic) "الاستماع الصوتي" else "Audio Recitation",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    AudioWaveform(
                                        isPlaying = state.audioState.isPlaying,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 4.dp),
                                        barCount = 12
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = state.audioState.activeReciter.nameAr.take(18),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = GoldPrimary
                                ) {
                                    IconButton(
                                        onClick = onToggleAudio,
                                        modifier = Modifier.testTag("audio_quick_play_button")
                                    ) {
                                        Icon(
                                            imageVector = if (state.audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                            contentDescription = "تشغيل التلاوة",
                                            tint = NavyPrimaryBg,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Compact Mini Player Bar
                MeeqatCard(
                    elevated = true,
                    goldHighlighted = state.audioState.isPlaying
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = GoldPrimary
                            ) {
                                IconButton(
                                    onClick = onToggleAudio,
                                    modifier = Modifier.testTag("mini_player_toggle_button")
                                ) {
                                    Icon(
                                        imageVector = if (state.audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                        contentDescription = "إيقاف أو تشغيل",
                                        tint = NavyPrimaryBg,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "${state.audioState.activeSurahNameAr} - آية ${state.audioState.activeAyahNumber} • ${state.audioState.activeReciter.nameAr}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                state.audioState.statusMessage?.let { msg ->
                                    Text(
                                        text = msg,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldPrimary
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        AudioWaveform(
                            isPlaying = state.audioState.isPlaying,
                            modifier = Modifier.width(72.dp),
                            barCount = 12
                        )
                    }
                }
            }
        }

        // 6. Khatmah Plan Section
        item {
            val s = state.settings
            val pct = ((s.khatmahCurrentJuz.toFloat() / s.khatmahTotalJuz.toFloat()) * 100f)
                .toInt()
                .coerceIn(0, 100)

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    title = if (isArabic) "الختمة القرآنية" else "Quran Khatmah Plan"
                )

                MeeqatCard(goldHighlighted = true) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                CircularGoldProgressRing(
                                    progress = s.khatmahCurrentJuz.toFloat() / s.khatmahTotalJuz.toFloat(),
                                    size = 76.dp,
                                    strokeWidth = 6.dp
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "$pct%",
                                            style = TabularNumberStyle.copy(fontSize = 18.sp),
                                            color = GoldPrimary
                                        )
                                        Text(
                                            text = "الجزء ${s.khatmahCurrentJuz} / ${s.khatmahTotalJuz}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary
                                        )
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = if (isArabic) "ختمتي الحالية" else "Current Khatmah",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "باقي ${s.khatmahRemainingDays} يوم • الورد: ${s.khatmahDailyPages} صفحات",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GoldActionButton(
                                text = if (s.khatmahLoggedToday) "تم تسجيل اليوم ✓" else "تسجيل قراءة اليوم",
                                onClick = onLogKhatmahToday,
                                modifier = Modifier.weight(1f),
                                testTag = "log_khatmah_button"
                            )
                            OutlinedGoldButton(
                                text = if (isArabic) "تعديل خطة الخاتمة" else "Edit Plan",
                                onClick = onOpenQuranHub,
                                modifier = Modifier.weight(1f),
                                testTag = "edit_khatmah_button"
                            )
                        }

                        HorizontalDivider(color = SubtleBorder)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val filledDots = s.khatmahStreakDays.coerceIn(0, 7)
                                repeat(7) { idx ->
                                    Box(
                                        modifier = Modifier
                                            .size(9.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (idx < filledDots) GoldPrimary else ElevatedCardSurface
                                            )
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.LocalFireDepartment,
                                    contentDescription = "سلسلة الأيام",
                                    tint = GoldPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${s.khatmahStreakDays} أيام متواصلة",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GoldPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        // 7. Nearby Mosques (Google Maps) Section
        item {
            val selectedMosque = state.nearbyMosques.find { it.id == state.selectedMosqueId }
                ?: state.nearbyMosques.firstOrNull()

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    title = if (isArabic) "المساجد القريبة (خرائط Google)" else "Nearby Mosques",
                    actionLabel = if (isArabic) "عرض الكل" else "View All",
                    onActionClick = onOpenNearbyMosques
                )

                if (selectedMosque != null) {
                    NearbyMosquesPreviewCard(
                        mosques = state.nearbyMosques,
                        selectedMosque = selectedMosque,
                        onSelectMosque = onSelectMosque,
                        onOpenGoogleMaps = { onOpenMosqueMaps(selectedMosque) },
                        isArabic = isArabic
                    )
                }

                MeeqatCard {
                    Column {
                        state.nearbyMosques.take(3).forEachIndexed { index, mosque ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 52.dp)
                                    .clickable { onOpenMosqueMaps(mosque) }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (isArabic) mosque.nameAr else mosque.nameEn,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${mosque.distanceMeters} م (${mosque.walkMinutes} د)",
                                        style = TabularNumberStyle.copy(fontSize = 13.sp),
                                        color = TextSecondary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = "فتح الاتجاهات",
                                        tint = GoldPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            if (index < 2 && index < state.nearbyMosques.lastIndex) {
                                HorizontalDivider(color = SubtleBorder, modifier = Modifier.padding(horizontal = 16.dp))
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun HeroPrayerCountdownCard(
    nextPrayerName: String,
    nextPrayerTime: String,
    countdownText: String,
    progressFraction: Float,
    hijriDateText: String,
    gregorianDateText: String,
    isNightPrayer: Boolean,
    isArabic: Boolean,
    iqamahMinutes: Int
) {
    MeeqatCard(
        goldHighlighted = true,
        cornerRadius = 20.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ElevatedCardSurface.copy(alpha = 0.72f),
                            CardSurface
                        )
                    )
                )
        ) {
            IslamicGeometricBackground(
                modifier = Modifier.matchParentSize(),
                tint = GoldPrimary.copy(alpha = 0.055f)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    CircularGoldProgressRing(
                        progress = progressFraction,
                        size = 92.dp,
                        strokeWidth = 7.dp
                    ) {
                        Icon(
                            imageVector = if (isNightPrayer) Icons.Outlined.NightsStay else Icons.Outlined.WbSunny,
                            contentDescription = nextPrayerName,
                            tint = GoldPrimary,
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (isArabic) "بقي على $nextPrayerName" else "Next: $nextPrayerName",
                            style = MaterialTheme.typography.titleLarge,
                            color = GoldPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = countdownText,
                            style = TabularDisplayStyle.copy(fontSize = 36.sp),
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = GoldSoftTint,
                            border = BorderStroke(1.dp, GoldBorder)
                        ) {
                            Text(
                                text = if (isArabic) {
                                    "الأذان $nextPrayerTime • الإقامة +$iqamahMinutes د"
                                } else {
                                    "Adhan $nextPrayerTime • Iqamah +${iqamahMinutes}m"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Hijri & Gregorian Date Divider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(1.dp)
                            .background(GoldBorder)
                    )
                    Text(
                        text = "$hijriDateText  •  $gregorianDateText",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        modifier = Modifier.padding(horizontal = 10.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(1.dp)
                            .background(GoldBorder)
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyPrayersListCard(
    entries: List<com.example.domain.PrayerTimeEntry>,
    isArabic: Boolean
) {
    MeeqatCard {
        Column(modifier = Modifier.fillMaxWidth()) {
            entries.forEachIndexed { index, entry ->
                val bg = if (entry.isNext) GoldActiveRowBg else Color.Transparent
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(bg)
                        .padding(vertical = 13.dp, horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (entry.isNext) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(20.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(GoldPrimary)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                        Text(
                            text = if (isArabic) entry.nameAr else entry.nameEn,
                            style = MaterialTheme.typography.titleMedium,
                            color = when {
                                entry.isNext -> GoldPrimary
                                entry.isNightOrVoluntary -> TextSecondary
                                else -> TextPrimary
                            },
                            fontWeight = if (entry.isNext) FontWeight.Bold else FontWeight.Medium
                        )
                    }

                    Text(
                        text = entry.formattedTime,
                        style = TabularNumberStyle.copy(fontSize = 15.sp),
                        color = when {
                            entry.isNext -> TextPrimary
                            entry.isNightOrVoluntary -> TextSecondary
                            else -> TextPrimary
                        },
                        fontWeight = if (entry.isNext) FontWeight.Bold else FontWeight.Medium
                    )
                }
                if (index < entries.lastIndex) {
                    HorizontalDivider(
                        color = SubtleBorder,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun NearbyMosquesPreviewCard(
    mosques: List<MosquePlace>,
    selectedMosque: MosquePlace,
    onSelectMosque: (String) -> Unit,
    onOpenGoogleMaps: () -> Unit,
    isArabic: Boolean,
    modifier: Modifier = Modifier
) {
    MeeqatCard(modifier = modifier, cornerRadius = 18.dp) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(175.dp)
                .background(Color(0xFF141B29))
        ) {
            // Styled Dark Vector City Map Canvas
            Canvas(modifier = Modifier.matchParentSize()) {
                val roadColor = Color(0xFF232E44)
                val highwayColor = Color(0xFF2F3D57)
                val blockColor = Color(0xFF192234)
                val waterColor = Color(0xFF0E1828)

                // Coastal bay strip
                val waterPath = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(size.width * 0.25f, 0f)
                    quadraticBezierTo(size.width * 0.18f, size.height * 0.55f, size.width * 0.08f, size.height)
                    lineTo(0f, size.height)
                    close()
                }
                drawPath(waterPath, waterColor)

                // Urban blocks
                drawRect(blockColor, Offset(size.width * 0.30f, size.height * 0.14f), androidx.compose.ui.geometry.Size(size.width * 0.22f, size.height * 0.24f))
                drawRect(blockColor, Offset(size.width * 0.58f, size.height * 0.20f), androidx.compose.ui.geometry.Size(size.width * 0.26f, size.height * 0.30f))
                drawRect(blockColor, Offset(size.width * 0.34f, size.height * 0.55f), androidx.compose.ui.geometry.Size(size.width * 0.28f, size.height * 0.26f))

                // Grid & arterial roads
                for (i in 1..4) {
                    val y = size.height * (i * 0.2f)
                    drawLine(roadColor, Offset(0f, y), Offset(size.width, y - 12f), strokeWidth = 2.dp.toPx())
                }
                for (i in 1..5) {
                    val x = size.width * (i * 0.18f)
                    drawLine(roadColor, Offset(x, 0f), Offset(x + 16f, size.height), strokeWidth = 2.dp.toPx())
                }
                // Main highway curve
                val highway = Path().apply {
                    moveTo(0f, size.height * 0.78f)
                    cubicTo(
                        size.width * 0.35f, size.height * 0.35f,
                        size.width * 0.65f, size.height * 0.85f,
                        size.width, size.height * 0.28f
                    )
                }
                drawPath(highway, highwayColor, style = Stroke(width = 4.dp.toPx()))
            }

            // Pins overlay
            mosques.forEach { mosque ->
                val isSelected = mosque.id == selectedMosque.id
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = 18.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .align(
                                when (mosque.id) {
                                    "m1" -> Alignment.Center
                                    "m2" -> Alignment.CenterStart
                                    "m3" -> Alignment.TopEnd
                                    else -> Alignment.BottomEnd
                                }
                            )
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .clickable { onSelectMosque(mosque.id) },
                        color = Color.Transparent
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Box(
                                modifier = Modifier
                                    .size(if (isSelected) 36.dp else 28.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) GoldPrimary.copy(alpha = 0.26f)
                                        else ElevatedCardSurface.copy(alpha = 0.75f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocationOn,
                                    contentDescription = mosque.nameAr,
                                    tint = if (isSelected) GoldPrimary else GoldPrimary.copy(alpha = 0.75f),
                                    modifier = Modifier.size(if (isSelected) 24.dp else 18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Selected Mosque Info + Google Maps CTA Overlay
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, NavyPrimaryBg.copy(alpha = 0.88f))
                        )
                    )
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.align(Alignment.TopStart),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = GoldPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = if (isArabic) selectedMosque.nameAr else selectedMosque.nameEn,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${selectedMosque.distanceMeters} متر • ${selectedMosque.walkMinutes} د سيراً",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .clickable(onClick = onOpenGoogleMaps)
                        .testTag("open_google_maps_button"),
                    shape = RoundedCornerShape(24.dp),
                    color = GoldPrimary
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = "خرائط جوجل",
                            tint = NavyPrimaryBg,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isArabic) "افتح في خرائط جوجل" else "Open in Google Maps",
                            style = MaterialTheme.typography.labelLarge,
                            color = NavyPrimaryBg,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
