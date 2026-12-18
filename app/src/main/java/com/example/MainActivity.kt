package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.MeeqatViewModel
import com.example.ui.screens.AthkarScreen
import com.example.ui.screens.CitySearchScreen
import com.example.ui.screens.MoreScreen
import com.example.ui.screens.NearbyMosquesScreen
import com.example.ui.screens.PrayerHomeScreen
import com.example.ui.screens.QiblaScreen
import com.example.ui.screens.QuranHubScreen
import com.example.ui.screens.RamadanOccasionsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SupportScreen
import com.example.ui.screens.TasbihScreen
import com.example.ui.theme.BottomBarSurface
import com.example.ui.theme.CardSurface
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSoftTint
import com.example.ui.theme.MeeqatTheme
import com.example.ui.theme.NavyPrimaryBg
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

object AppRoutes {
    const val PRAYER_TIMES = "prayer_times"
    const val ATHKAR = "athkar"
    const val QIBLA = "qibla"
    const val RAMADAN = "ramadan"
    const val MORE = "more"
    const val QURAN_HUB = "quran_hub"
    const val NEARBY_MOSQUES = "nearby_mosques"
    const val TASBIH = "tasbih"
    const val CITY_SEARCH = "city_search"
    const val SETTINGS = "settings"
    const val SUPPORT = "support"
}

private data class BottomTabItem(
    val route: String,
    val labelAr: String,
    val labelEn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(NavyPrimaryBg.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(BottomBarSurface.toArgb())
        )
        setContent {
            val viewModel: MeeqatViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            MeeqatTheme(isArabic = state.settings.isArabic) {
                MeeqatAppShell(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun MeeqatAppShell(viewModel: MeeqatViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: AppRoutes.PRAYER_TIMES
    val snackbarHostState = remember { SnackbarHostState() }
    val isArabic = state.settings.isArabic

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val bottomTabs = remember {
        listOf(
            BottomTabItem(AppRoutes.PRAYER_TIMES, "المواقيت", "Prayers", Icons.Filled.Mosque, Icons.Outlined.Mosque),
            BottomTabItem(AppRoutes.ATHKAR, "الأذكار", "Athkar", Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
            BottomTabItem(AppRoutes.QIBLA, "القبلة", "Qibla", Icons.Filled.Explore, Icons.Outlined.Explore),
            BottomTabItem(AppRoutes.RAMADAN, "رمضان", "Ramadan", Icons.Filled.NightsStay, Icons.Outlined.NightsStay),
            BottomTabItem(AppRoutes.MORE, "المزيد", "More", Icons.Filled.GridView, Icons.Outlined.GridView)
        )
    }

    val primaryRoutes = remember { bottomTabs.map { it.route }.toSet() }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = NavyPrimaryBg,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = CardSurface,
                    contentColor = TextPrimary,
                    actionColor = GoldPrimary
                )
            }
        },
        bottomBar = {
            if (currentRoute in primaryRoutes) {
                Box {
                    NavigationBar(
                        containerColor = BottomBarSurface,
                        contentColor = TextSecondary,
                        tonalElevation = 0.dp
                    ) {
                        bottomTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = if (isArabic) tab.labelAr else tab.labelEn,
                                        modifier = Modifier.size(22.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = if (isArabic) tab.labelAr else tab.labelEn,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = GoldPrimary,
                                    selectedTextColor = GoldPrimary,
                                    indicatorColor = GoldSoftTint,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                modifier = Modifier.testTag("bottom_tab_${tab.route}")
                            )
                        }
                    }
                    HorizontalDivider(color = SubtleBorder)
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = AppRoutes.PRAYER_TIMES
            ) {
                composable(AppRoutes.PRAYER_TIMES) {
                    PrayerHomeScreen(
                        state = state,
                        onOpenCitySearch = { navController.navigate(AppRoutes.CITY_SEARCH) },
                        onRefreshGps = { viewModel.refreshGpsLocation() },
                        onOpenSettings = { navController.navigate(AppRoutes.SETTINGS) },
                        onOpenQuranHub = { navController.navigate(AppRoutes.QURAN_HUB) },
                        onOpenNearbyMosques = { navController.navigate(AppRoutes.NEARBY_MOSQUES) },
                        onToggleAudio = { viewModel.toggleAudioPlayback() },
                        onLogKhatmahToday = { viewModel.logKhatmahToday() },
                        onSelectMosque = { viewModel.selectMosque(it) },
                        onOpenMosqueMaps = { viewModel.openMosqueInGoogleMaps(it) }
                    )
                }

                composable(AppRoutes.ATHKAR) {
                    AthkarScreen(
                        state = state,
                        onDecrementDhikr = { viewModel.decrementDhikr(it) },
                        onResetDhikr = { id, target -> viewModel.resetDhikr(id, target) },
                        onOpenTasbih = { navController.navigate(AppRoutes.TASBIH) }
                    )
                }

                composable(AppRoutes.QIBLA) {
                    QiblaScreen(
                        state = state,
                        onOpenCitySearch = { navController.navigate(AppRoutes.CITY_SEARCH) }
                    )
                }

                composable(AppRoutes.RAMADAN) {
                    RamadanOccasionsScreen(
                        state = state,
                        onUpdateAlerts = { f, i, s, e -> viewModel.updateRamadanAlerts(f, i, s, e) },
                        onAdjustMakeupFasting = { rem, comp -> viewModel.adjustMakeupFasting(rem, comp) }
                    )
                }

                composable(AppRoutes.MORE) {
                    MoreScreen(
                        state = state,
                        onOpenQuranHub = { navController.navigate(AppRoutes.QURAN_HUB) },
                        onOpenNearbyMosques = { navController.navigate(AppRoutes.NEARBY_MOSQUES) },
                        onOpenTasbih = { navController.navigate(AppRoutes.TASBIH) },
                        onOpenCitySearch = { navController.navigate(AppRoutes.CITY_SEARCH) },
                        onOpenSettings = { navController.navigate(AppRoutes.SETTINGS) },
                        onOpenSupport = { navController.navigate(AppRoutes.SUPPORT) }
                    )
                }

                composable(AppRoutes.QURAN_HUB) {
                    QuranHubScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onToggleAudio = { viewModel.toggleAudioPlayback() },
                        onSelectReciter = { viewModel.selectReciter(it, autoPlay = true) },
                        onBookmarkAyah = { surah, ayah -> viewModel.updateBookmark(surah, ayah) },
                        onLogKhatmahToday = { viewModel.logKhatmahToday() },
                        onSaveKhatmahPlan = { days, juz, pages -> viewModel.updateKhatmahPlan(days, juz, pages) },
                        onOpenAthkar = { navController.navigate(AppRoutes.ATHKAR) }
                    )
                }

                composable(AppRoutes.NEARBY_MOSQUES) {
                    NearbyMosquesScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onSelectMosque = { viewModel.selectMosque(it) },
                        onOpenMosqueMaps = { viewModel.openMosqueInGoogleMaps(it) }
                    )
                }

                composable(AppRoutes.TASBIH) {
                    TasbihScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onIncrement = { viewModel.incrementTasbih() },
                        onReset = { viewModel.resetTasbih() },
                        onSelectPhrase = { viewModel.setTasbihPhrase(it) },
                        onSelectCycle = { viewModel.setTasbihCycle(it) }
                    )
                }

                composable(AppRoutes.CITY_SEARCH) {
                    CitySearchScreen(
                        state = state,
                        computeScheduleForCity = { viewModel.computeScheduleForCity(it) },
                        onSelectCity = { viewModel.selectCity(it) },
                        onRefreshGps = { viewModel.refreshGpsLocation() },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(AppRoutes.SETTINGS) {
                    SettingsScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onOpenSupport = { navController.navigate(AppRoutes.SUPPORT) },
                        onUpdateSettings = { method, madhhab, night, adhanMode, adhanOff, iqamahOff, fajr, dhuhr, asr, maghrib, isha, use24, arabic ->
                            viewModel.updatePrayerSettings(
                                method, madhhab, night, adhanMode, adhanOff, iqamahOff,
                                fajr, dhuhr, asr, maghrib, isha, use24, arabic
                            )
                        }
                    )
                }

                composable(AppRoutes.SUPPORT) {
                    SupportScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onNotify = { viewModel.showMessage(it) }
                    )
                }
            }
        }
    }
}
