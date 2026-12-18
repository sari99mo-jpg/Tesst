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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.MeeqatUiState
import com.example.ui.components.MeeqatCard
import com.example.ui.components.MeeqatTopBar
import com.example.ui.components.SectionHeader
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSoftTint
import com.example.ui.theme.NavyPrimaryBg
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MoreScreen(
    state: MeeqatUiState,
    onOpenQuranHub: () -> Unit,
    onOpenNearbyMosques: () -> Unit,
    onOpenTasbih: () -> Unit,
    onOpenCitySearch: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSupport: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isArabic = state.settings.isArabic

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NavyPrimaryBg)
    ) {
        MeeqatTopBar(
            title = if (isArabic) "المزيد والأدوات" else "More & Tools"
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SectionHeader(title = if (isArabic) "العبادات والخدمات" else "Worship & Services")
                Spacer(modifier = Modifier.height(10.dp))

                MeeqatCard {
                    Column {
                        MoreMenuRow(
                            icon = Icons.Filled.MenuBook,
                            title = if (isArabic) "القرآن الكريم والختمة" else "Quran & Khatmah Hub",
                            subtitle = "المصحف، التلاوات الصوتية، ومتابعة الورد اليومي",
                            onClick = onOpenQuranHub,
                            testTag = "more_quran_hub"
                        )
                        HorizontalDivider(color = SubtleBorder, modifier = Modifier.padding(horizontal = 16.dp))
                        MoreMenuRow(
                            icon = Icons.Filled.TouchApp,
                            title = if (isArabic) "المسبحة الإلكترونية" else "Digital Tasbih",
                            subtitle = "عداد التسبيح، السلسلة اليومية، والأذكار المختارة",
                            onClick = onOpenTasbih,
                            testTag = "more_tasbih"
                        )
                        HorizontalDivider(color = SubtleBorder, modifier = Modifier.padding(horizontal = 16.dp))
                        MoreMenuRow(
                            icon = Icons.Filled.Mosque,
                            title = if (isArabic) "المساجد القريبة" else "Nearby Mosques",
                            subtitle = "عرض الخريطة والاتجاهات عبر خرائط جوجل",
                            onClick = onOpenNearbyMosques,
                            testTag = "more_mosques"
                        )
                    }
                }
            }

            item {
                SectionHeader(title = if (isArabic) "الموقع والتخصيص" else "Location & Preferences")
                Spacer(modifier = Modifier.height(10.dp))

                MeeqatCard {
                    Column {
                        MoreMenuRow(
                            icon = Icons.Filled.LocationCity,
                            title = if (isArabic) "البحث عن مواقيت المدن" else "City Prayer Search",
                            subtitle = "المدينة الحالية: ${state.schedule.city.displayLabel(isArabic)}",
                            onClick = onOpenCitySearch,
                            testTag = "more_city_search"
                        )
                        HorizontalDivider(color = SubtleBorder, modifier = Modifier.padding(horizontal = 16.dp))
                        MoreMenuRow(
                            icon = Icons.Filled.Settings,
                            title = if (isArabic) "الإعدادات والتنبيهات" else "Settings & Alerts",
                            subtitle = "${state.settings.calculationMethod.nameAr} • ${state.settings.adhanAlertMode.nameAr}",
                            onClick = onOpenSettings,
                            testTag = "more_settings"
                        )
                        HorizontalDivider(color = SubtleBorder, modifier = Modifier.padding(horizontal = 16.dp))
                        MoreMenuRow(
                            icon = Icons.Filled.HeadsetMic,
                            title = if (isArabic) "الدعم الفني والمساعدة" else "Technical Support",
                            subtitle = "الأسئلة الشائعة والتواصل مع فريق الدعم",
                            onClick = onOpenSupport,
                            testTag = "more_support"
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}

@Composable
private fun MoreMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    MeeqatCard(
        cornerRadius = 0.dp,
        onClick = onClick,
        modifier = Modifier.testTag(testTag)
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
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = GoldSoftTint,
                    border = BorderStroke(1.dp, GoldBorder)
                ) {
                    Box(
                        modifier = Modifier.size(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = GoldPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
