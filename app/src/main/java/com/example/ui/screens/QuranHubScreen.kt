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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.IslamicCatalog
import com.example.domain.ReciterInfo
import com.example.domain.SurahInfo
import com.example.ui.MeeqatUiState
import com.example.ui.components.AudioWaveform
import com.example.ui.components.CircularGoldProgressRing
import com.example.ui.components.GoldActionButton
import com.example.ui.components.MeeqatCard
import com.example.ui.components.MeeqatSearchBar
import com.example.ui.components.MeeqatTopBar
import com.example.ui.components.OutlinedGoldButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StepCounterControls
import com.example.ui.theme.AmiriQuranFamily
import com.example.ui.theme.CardSurface
import com.example.ui.theme.ElevatedCardSurface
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
fun QuranHubScreen(
    state: MeeqatUiState,
    onBack: () -> Unit,
    onToggleAudio: () -> Unit,
    onSelectReciter: (ReciterInfo) -> Unit,
    onBookmarkAyah: (SurahInfo, Int) -> Unit,
    onLogKhatmahToday: () -> Unit,
    onSaveKhatmahPlan: (Int, Int, Int) -> Unit,
    onOpenAthkar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isArabic = state.settings.isArabic
    var searchQuery by remember { mutableStateOf("") }
    var readingSurah by remember { mutableStateOf<SurahInfo?>(null) }
    var showEditKhatmahSheet by remember { mutableStateOf(false) }

    val bookmarkedSurah = IslamicCatalog.surahs.find { it.number == state.settings.lastReadSurahNumber }
        ?: IslamicCatalog.surahs.first()

    val filteredSurahs = remember(searchQuery) {
        if (searchQuery.isBlank()) IslamicCatalog.surahs
        else IslamicCatalog.surahs.filter {
            it.nameAr.contains(searchQuery, ignoreCase = true) ||
                it.nameEn.contains(searchQuery, ignoreCase = true) ||
                it.sampleAyahs.any { a -> a.arabicText.contains(searchQuery, ignoreCase = true) }
        }
    }

    val filteredReciters = remember(searchQuery) {
        if (searchQuery.isBlank()) IslamicCatalog.reciters
        else IslamicCatalog.reciters.filter {
            it.nameAr.contains(searchQuery, ignoreCase = true) ||
                it.nameEn.contains(searchQuery, ignoreCase = true)
        }
    }

    val matchingAthkar = remember(searchQuery) {
        if (searchQuery.isBlank()) emptyList()
        else IslamicCatalog.dhikrItems.filter {
            it.titleAr.contains(searchQuery, ignoreCase = true) ||
                it.arabicText.contains(searchQuery, ignoreCase = true)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NavyPrimaryBg)
    ) {
        MeeqatTopBar(
            title = if (isArabic) "القرآن الكريم والختمة" else "Quran & Khatmah Hub",
            onBack = onBack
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
                    placeholder = if (isArabic) "ابحث في السور، الآيات، القراء، والأذكار..." else "Search surahs, ayahs, reciters, athkar...",
                    testTag = "quran_hub_search"
                )
            }

            // Two balanced cards: Mushaf Reading + Audio Recitation
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MeeqatCard(
                        modifier = Modifier.weight(1f),
                        goldHighlighted = true,
                        onClick = { readingSurah = bookmarkedSurah }
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MenuBook,
                                    contentDescription = "المصحف",
                                    tint = GoldPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = if (isArabic) "القراءة والمصحف" else "Mushaf",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "${bookmarkedSurah.nameAr} • آية ${state.settings.lastReadAyahNumber}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            GoldActionButton(
                                text = if (isArabic) "متابعة القراءة" else "Continue",
                                onClick = { readingSurah = bookmarkedSurah },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "hub_continue_reading_button"
                            )
                        }
                    }

                    MeeqatCard(
                        modifier = Modifier.weight(1f),
                        onClick = onToggleAudio
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Headphones,
                                    contentDescription = "الاستماع",
                                    tint = GoldPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = if (isArabic) "الاستماع الصوتي" else "Audio",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = state.audioState.activeReciter.nameAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            OutlinedGoldButton(
                                text = if (state.audioState.isPlaying) "إيقاف مؤقت" else "استمع الآن",
                                onClick = onToggleAudio,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "hub_listen_now_button"
                            )
                        }
                    }
                }
            }

            // Mini Audio Player Bar
            item {
                MeeqatCard(elevated = true, goldHighlighted = state.audioState.isPlaying) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(shape = CircleShape, color = GoldPrimary) {
                                IconButton(onClick = onToggleAudio) {
                                    Icon(
                                        imageVector = if (state.audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                        contentDescription = "تشغيل",
                                        tint = NavyPrimaryBg
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "${state.audioState.activeSurahNameAr} • آية ${state.audioState.activeAyahNumber}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = state.audioState.statusMessage ?: state.audioState.activeReciter.nameAr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (state.audioState.statusMessage != null) GoldPrimary else TextSecondary
                                )
                            }
                        }
                        AudioWaveform(
                            isPlaying = state.audioState.isPlaying,
                            modifier = Modifier.width(76.dp),
                            barCount = 14
                        )
                    }
                }
            }

            // Khatmah Plan Section
            item {
                val s = state.settings
                val pct = ((s.khatmahCurrentJuz.toFloat() / s.khatmahTotalJuz.toFloat()) * 100f)
                    .toInt().coerceIn(0, 100)

                SectionHeader(title = if (isArabic) "خطة الختمة القرآنية" else "Khatmah Plan")
                Spacer(modifier = Modifier.height(10.dp))

                MeeqatCard(goldHighlighted = true) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            CircularGoldProgressRing(
                                progress = s.khatmahCurrentJuz.toFloat() / s.khatmahTotalJuz.toFloat(),
                                size = 80.dp,
                                strokeWidth = 6.dp
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "$pct%",
                                        style = TabularNumberStyle.copy(fontSize = 18.sp),
                                        color = GoldPrimary
                                    )
                                    Text(
                                        text = "${s.khatmahCurrentJuz}/${s.khatmahTotalJuz}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "ختمتي الحالية (${s.khatmahTargetDays} يوماً)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "باقي ${s.khatmahRemainingDays} يوم • الورد اليومي: ${s.khatmahDailyPages} صفحات",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.LocalFireDepartment,
                                        contentDescription = null,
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

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            GoldActionButton(
                                text = if (s.khatmahLoggedToday) "تم تسجيل اليوم ✓" else "تسجيل قراءة اليوم",
                                onClick = onLogKhatmahToday,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedGoldButton(
                                text = "تعديل خطة الخاتمة",
                                onClick = { showEditKhatmahSheet = true },
                                modifier = Modifier.weight(1f),
                                testTag = "open_edit_khatmah_sheet"
                            )
                        }
                    }
                }
            }

            // Reciters List
            item {
                SectionHeader(title = if (isArabic) "نخبة القراء" else "Featured Reciters")
            }

            items(filteredReciters, key = { it.id }) { reciter ->
                val isSelected = reciter.id == state.audioState.activeReciter.id
                MeeqatCard(
                    elevated = isSelected,
                    goldHighlighted = isSelected,
                    onClick = { onSelectReciter(reciter) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = reciter.nameAr,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isSelected) GoldPrimary else TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = reciter.styleAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        AudioWaveform(
                            isPlaying = isSelected && state.audioState.isPlaying,
                            modifier = Modifier.width(56.dp),
                            barCount = 9
                        )
                    }
                }
            }

            // Surahs List
            item {
                SectionHeader(title = if (isArabic) "سور المصحف الشريف" else "Surahs")
            }

            items(filteredSurahs, key = { it.number }) { surah ->
                val isBookmarked = surah.number == state.settings.lastReadSurahNumber
                MeeqatCard(
                    elevated = isBookmarked,
                    goldHighlighted = isBookmarked,
                    onClick = { readingSurah = surah }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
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
                                    modifier = Modifier.size(36.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${surah.number}",
                                        style = TabularNumberStyle.copy(fontSize = 13.sp),
                                        color = GoldPrimary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = surah.nameAr,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${surah.revelationTypeAr} • ${surah.ayahCount} آية • ص ${surah.startPage}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        if (isBookmarked) {
                            Icon(
                                imageVector = Icons.Filled.Bookmark,
                                contentDescription = "علامة القراءة",
                                tint = GoldPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            if (matchingAthkar.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "نتائج من الأذكار",
                        actionLabel = "عرض الأذكار",
                        onActionClick = onOpenAthkar
                    )
                }
                items(matchingAthkar.take(3), key = { it.id }) { dhikr ->
                    MeeqatCard(onClick = onOpenAthkar) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(dhikr.titleAr, style = MaterialTheme.typography.titleSmall, color = GoldPrimary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(dhikr.arabicText, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    // Mushaf Surah Reader Bottom Sheet
    readingSurah?.let { surah ->
        ModalBottomSheet(
            onDismissRequest = { readingSurah = null },
            containerColor = CardSurface,
            contentColor = TextPrimary
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = surah.nameAr,
                            style = MaterialTheme.typography.headlineMedium,
                            color = GoldPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${surah.revelationTypeAr} • الجزء ${surah.juzNumber} • ${surah.ayahCount} آية",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                            style = MaterialTheme.typography.titleLarge.copy(fontFamily = AmiriQuranFamily),
                            color = GoldPrimary,
                            textAlign = TextAlign.Center
                        )
                        HorizontalDivider(color = GoldBorder, modifier = Modifier.padding(top = 10.dp))
                    }
                }

                items(surah.sampleAyahs, key = { it.numberInSurah }) { ayah ->
                    MeeqatCard(elevated = true) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${ayah.arabicText} ﴿${ayah.numberInSurah}﴾",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = AmiriQuranFamily,
                                    fontSize = 21.sp,
                                    lineHeight = 36.sp
                                ),
                                color = TextPrimary
                            )
                            Text(
                                text = ayah.tafsirHintAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Surface(
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            onBookmarkAyah(surah, ayah.numberInSurah)
                                        },
                                    shape = RoundedCornerShape(12.dp),
                                    color = GoldSoftTint,
                                    border = BorderStroke(1.dp, GoldBorder)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Bookmark,
                                            contentDescription = "حفظ العلامة",
                                            tint = GoldPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "حفظ علامة القراءة",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = GoldPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }

    // Edit Khatmah Plan Bottom Sheet
    if (showEditKhatmahSheet) {
        var editDays by remember { mutableIntStateOf(state.settings.khatmahTargetDays) }
        var editJuz by remember { mutableIntStateOf(state.settings.khatmahCurrentJuz) }
        var editPages by remember { mutableIntStateOf(state.settings.khatmahDailyPages) }

        ModalBottomSheet(
            onDismissRequest = { showEditKhatmahSheet = false },
            containerColor = CardSurface,
            contentColor = TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "تعديل خطة الختمة القرآنية",
                    style = MaterialTheme.typography.headlineSmall,
                    color = GoldPrimary,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("المدة المستهدفة (يوماً)", style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                    StepCounterControls(
                        valueText = "$editDays",
                        onDecrement = { editDays = (editDays - 5).coerceAtLeast(10) },
                        onIncrement = { editDays = (editDays + 5).coerceAtMost(120) }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("الجزء الحالي", style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                    StepCounterControls(
                        valueText = "$editJuz / 30",
                        onDecrement = { editJuz = (editJuz - 1).coerceAtLeast(1) },
                        onIncrement = { editJuz = (editJuz + 1).coerceAtMost(30) }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("الورد اليومي (صفحات)", style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                    StepCounterControls(
                        valueText = "$editPages",
                        onDecrement = { editPages = (editPages - 1).coerceAtLeast(1) },
                        onIncrement = { editPages = (editPages + 1).coerceAtMost(40) }
                    )
                }

                GoldActionButton(
                    text = "حفظ الخطة",
                    onClick = {
                        onSaveKhatmahPlan(editDays, editJuz, editPages)
                        showEditKhatmahSheet = false
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}
