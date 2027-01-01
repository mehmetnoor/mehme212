package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppTab
import com.example.model.ThemePreference
import com.example.ui.MeeqatViewModel
import com.example.ui.components.LocationPickerSheet
import com.example.ui.screens.AmbientClockScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.QiblaScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WeatherScreen
import com.example.ui.theme.MeeqatAppTheme
import com.example.ui.theme.MeeqatTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MeeqatRootApp()
        }
    }
}

private data class NavTabMeta(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val navTabs = listOf(
    NavTabMeta(AppTab.HOME, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home_tab"),
    NavTabMeta(AppTab.WEATHER, R.string.nav_weather, Icons.Rounded.Cloud, Icons.Outlined.Cloud, "nav_weather_tab"),
    NavTabMeta(AppTab.QIBLA, R.string.nav_qibla, Icons.Rounded.Explore, Icons.Outlined.Explore, "nav_qibla_tab"),
    NavTabMeta(AppTab.SETTINGS, R.string.nav_settings, Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings_tab")
)

@Composable
fun MeeqatRootApp(viewModel: MeeqatViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val systemDark = isSystemInDarkTheme()
    val useDark = when (uiState.preferences.themePreference) {
        ThemePreference.DARK -> true
        ThemePreference.LIGHT -> false
        ThemePreference.SYSTEM -> systemDark
    }

    MeeqatAppTheme(darkTheme = useDark) {
        val colors = MeeqatTheme.colors

        if (uiState.selectedTab != AppTab.HOME && !uiState.isAmbientClockOpen) {
            BackHandler {
                viewModel.selectTab(AppTab.HOME)
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 840.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (!useNavRail) {
                        NavigationBar(
                            containerColor = colors.cardGlass,
                            tonalElevation = 4.dp,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            navTabs.forEach { meta ->
                                val selected = uiState.selectedTab == meta.tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(meta.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) meta.selectedIcon else meta.unselectedIcon,
                                            contentDescription = stringResource(meta.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(meta.labelRes),
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = colors.gold,
                                        selectedTextColor = colors.gold,
                                        indicatorColor = colors.gold.copy(alpha = 0.16f),
                                        unselectedIconColor = colors.textSecondary,
                                        unselectedTextColor = colors.textSecondary
                                    ),
                                    modifier = Modifier.testTag(meta.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(modifier = Modifier.fillMaxSize()) {
                    if (useNavRail) {
                        NavigationRail(
                            containerColor = colors.cardGlass,
                            modifier = Modifier.padding(top = 12.dp)
                        ) {
                            navTabs.forEach { meta ->
                                val selected = uiState.selectedTab == meta.tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(meta.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) meta.selectedIcon else meta.unselectedIcon,
                                            contentDescription = stringResource(meta.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(meta.labelRes),
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = colors.gold,
                                        selectedTextColor = colors.gold,
                                        indicatorColor = colors.gold.copy(alpha = 0.16f),
                                        unselectedIconColor = colors.textSecondary,
                                        unselectedTextColor = colors.textSecondary
                                    ),
                                    modifier = Modifier.testTag(meta.testTag)
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        AnimatedContent(
                            targetState = uiState.selectedTab,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "main_tab_transition"
                        ) { tab ->
                            when (tab) {
                                AppTab.HOME -> HomeScreen(
                                    uiState = uiState,
                                    onOpenLocationPicker = { viewModel.openLocationSheet(true) },
                                    onRefresh = viewModel::refreshData,
                                    onToggleClockStyle = viewModel::setClockStyle,
                                    onOpenAmbientClock = { viewModel.openAmbientClock(true) },
                                    onOpenWeatherTab = { viewModel.selectTab(AppTab.WEATHER) },
                                    contentPadding = innerPadding
                                )
                                AppTab.WEATHER -> WeatherScreen(
                                    uiState = uiState,
                                    onRefresh = viewModel::refreshData,
                                    onOpenLocationPicker = { viewModel.openLocationSheet(true) },
                                    contentPadding = innerPadding
                                )
                                AppTab.QIBLA -> QiblaScreen(
                                    uiState = uiState,
                                    contentPadding = innerPadding
                                )
                                AppTab.SETTINGS -> SettingsScreen(
                                    uiState = uiState,
                                    onOpenLocationPicker = { viewModel.openLocationSheet(true) },
                                    onSelectMethod = viewModel::setMethod,
                                    onSelectMadhab = viewModel::setMadhab,
                                    onAdjustPrayerOffset = viewModel::adjustPrayerOffset,
                                    onResetPrayerOffsets = viewModel::resetPrayerOffsets,
                                    onSelectClockStyle = viewModel::setClockStyle,
                                    onToggle24Hour = viewModel::set24Hour,
                                    onToggleArabicNumerals = viewModel::setArabicNumerals,
                                    onSelectTempUnit = viewModel::setTempUnit,
                                    onSelectTheme = viewModel::setThemePreference,
                                    contentPadding = innerPadding
                                )
                            }
                        }
                    }
                }
            }

            // Full-Screen Ambient Bedside Clock Overlay
            AnimatedVisibility(
                visible = uiState.isAmbientClockOpen,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                AmbientClockScreen(
                    uiState = uiState,
                    onToggleClockStyle = viewModel::setClockStyle,
                    onClose = { viewModel.openAmbientClock(false) }
                )
            }

            // City Picker & GPS Modal Bottom Sheet
            if (uiState.isLocationSheetOpen) {
                LocationPickerSheet(
                    currentCity = uiState.preferences.city,
                    searchQuery = uiState.citySearchQuery,
                    searchResults = uiState.citySearchResults,
                    isSearching = uiState.isSearchingCities,
                    isDetectingGps = uiState.isDetectingGps,
                    locationMessage = uiState.locationMessage,
                    onSearchChange = viewModel::updateCitySearch,
                    onSelectCity = viewModel::selectCity,
                    onDetectGps = viewModel::detectGpsCity,
                    onPermissionDenied = viewModel::showLocationMessage,
                    onDismiss = { viewModel.openLocationSheet(false) }
                )
            }
        }
    }
}
