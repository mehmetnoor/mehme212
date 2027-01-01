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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Compress
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.FormatUtils
import com.example.model.DailyForecastItem
import com.example.model.HourlyForecastItem
import com.example.model.SyncStatus
import com.example.model.TempUnit
import com.example.ui.MeeqatUiState
import com.example.ui.components.SunTrajectoryArc
import com.example.ui.components.WeatherIconBadge
import com.example.ui.theme.MeeqatTheme
import com.example.ui.theme.OutfitFontFamily
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.roundToInt

@Composable
fun WeatherScreen(
    uiState: MeeqatUiState,
    onRefresh: () -> Unit,
    onOpenLocationPicker: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val colors = MeeqatTheme.colors
    val prefs = uiState.preferences
    val weather = uiState.weather

    val cal = Calendar.getInstance(TimeZone.getTimeZone(prefs.city.timezoneId)).apply {
        timeInMillis = uiState.nowEpochMillis
    }
    val currentMinutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.nav_weather),
                        style = MaterialTheme.typography.headlineLarge,
                        color = colors.textPrimary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = colors.gold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = prefs.city.nameAr,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                        if (weather != null) {
                            Text(
                                text = "• تحديث ${weather.updatedAtLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.teal
                            )
                        }
                    }
                }
                Row {
                    IconButton(onClick = onOpenLocationPicker) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = stringResource(R.string.location_picker_title),
                            tint = colors.gold
                        )
                    }
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier.testTag("weather_refresh_button")
                    ) {
                        if (uiState.syncStatus == SyncStatus.LOADING) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = colors.gold
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = stringResource(R.string.weather_refresh_cd),
                                tint = colors.textPrimary
                            )
                        }
                    }
                }
            }
        }

        if (weather == null) {
            item {
                Surface(
                    color = colors.cardGlass,
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, colors.hairline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (uiState.weatherError != null) {
                            Text(
                                text = uiState.weatherError,
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.textSecondary
                            )
                            Button(
                                onClick = onRefresh,
                                colors = ButtonDefaults.buttonColors(containerColor = colors.gold)
                            ) {
                                Text(stringResource(R.string.retry))
                            }
                        } else {
                            CircularProgressIndicator(color = colors.gold)
                            Text(
                                text = stringResource(R.string.status_updating),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            }
        } else {
            val cur = weather.current

            // Hero Current Temperature Card
            item {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    border = BorderStroke(1.dp, colors.goldSubtleBorder),
                    color = Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = if (colors.isDark) {
                                        listOf(Color(0xFF143642), Color(0xFF0C2029))
                                    } else {
                                        listOf(Color(0xFFFFFFFF), Color(0xFFEAF3F1))
                                    }
                                )
                            )
                            .padding(22.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = cur.conditionAr,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = colors.gold
                                )
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    Text(
                                        text = FormatUtils.formatTemp(
                                            cur.tempCelsius,
                                            prefs.tempUnit,
                                            prefs.useArabicNumerals
                                        ),
                                        style = MaterialTheme.typography.displayLarge.copy(
                                            fontFamily = OutfitFontFamily,
                                            fontSize = 68.sp,
                                            fontWeight = FontWeight.Light
                                        ),
                                        color = colors.textPrimary
                                    )
                                }
                                weather.daily.firstOrNull()?.let { today ->
                                    Text(
                                        text = "العظمى ${
                                            FormatUtils.formatTemp(today.maxCelsius, prefs.tempUnit, prefs.useArabicNumerals)
                                        }  •  الصغرى ${
                                            FormatUtils.formatTemp(today.minCelsius, prefs.tempUnit, prefs.useArabicNumerals)
                                        }",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.textSecondary
                                    )
                                }
                            }
                            WeatherIconBadge(
                                category = cur.category,
                                isDay = cur.isDay,
                                contentDescription = cur.conditionAr,
                                size = 84.dp,
                                iconSize = 46.dp
                            )
                        }
                    }
                }
            }

            // Metrics Grid (3x2)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        WeatherMetricTile(
                            icon = Icons.Rounded.Thermostat,
                            label = stringResource(R.string.weather_feels_like),
                            value = FormatUtils.formatTemp(cur.feelsLikeCelsius, prefs.tempUnit, prefs.useArabicNumerals),
                            tint = colors.sunriseAccent,
                            modifier = Modifier.weight(1f)
                        )
                        WeatherMetricTile(
                            icon = Icons.Rounded.WaterDrop,
                            label = stringResource(R.string.weather_humidity),
                            value = FormatUtils.localizeDigits("${cur.humidityPercent}%", prefs.useArabicNumerals),
                            tint = colors.rainAccent,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        WeatherMetricTile(
                            icon = Icons.Rounded.Air,
                            label = stringResource(R.string.weather_wind),
                            value = FormatUtils.formatWindSpeed(cur.windSpeedKmh, prefs.useArabicNumerals),
                            subtitle = FormatUtils.arabicWindDirection(cur.windDirectionDeg),
                            tint = colors.teal,
                            modifier = Modifier.weight(1f)
                        )
                        WeatherMetricTile(
                            icon = Icons.Rounded.WbSunny,
                            label = stringResource(R.string.weather_uv),
                            value = FormatUtils.localizeDigits("%.1f".format(cur.uvIndex), prefs.useArabicNumerals),
                            subtitle = FormatUtils.uvLabelAr(cur.uvIndex),
                            tint = colors.gold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        WeatherMetricTile(
                            icon = Icons.Rounded.Compress,
                            label = stringResource(R.string.weather_pressure),
                            value = FormatUtils.localizeDigits("${cur.pressureHpa.roundToInt()} hPa", prefs.useArabicNumerals),
                            tint = colors.textSecondary,
                            modifier = Modifier.weight(1f)
                        )
                        WeatherMetricTile(
                            icon = Icons.Rounded.Visibility,
                            label = stringResource(R.string.weather_visibility),
                            value = FormatUtils.localizeDigits("${cur.visibilityKm.roundToInt()} كم", prefs.useArabicNumerals),
                            tint = colors.teal,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Sunrise-Sunset Trajectory Arc Card
            item {
                Surface(
                    color = colors.cardGlass,
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, colors.hairline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = stringResource(R.string.weather_sun_arc_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        SunTrajectoryArc(
                            sunriseMinutes = weather.todaySunriseMinutes,
                            sunsetMinutes = weather.todaySunsetMinutes,
                            currentMinutes = currentMinutes,
                            is24Hour = prefs.is24Hour,
                            useArabicNumerals = prefs.useArabicNumerals
                        )
                    }
                }
            }

            // Hourly Forecast Strip
            if (weather.hourly.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.weather_hourly_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.textPrimary
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(weather.hourly) { item ->
                                HourlyForecastCard(
                                    item = item,
                                    tempUnit = prefs.tempUnit,
                                    useArabicNumerals = prefs.useArabicNumerals
                                )
                            }
                        }
                    }
                }
            }

            // 7-Day Daily Forecast
            if (weather.daily.isNotEmpty()) {
                val weekMin = weather.daily.minOf { it.minCelsius }
                val weekMax = weather.daily.maxOf { it.maxCelsius }

                item {
                    Surface(
                        color = colors.cardGlass,
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, colors.hairline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.weather_daily_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.textPrimary
                            )
                            weather.daily.forEach { day ->
                                DailyForecastRow(
                                    item = day,
                                    weekMin = weekMin,
                                    weekMax = weekMax,
                                    tempUnit = prefs.tempUnit,
                                    useArabicNumerals = prefs.useArabicNumerals
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherMetricTile(
    icon: ImageVector,
    label: String,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    val colors = MeeqatTheme.colors
    Surface(
        color = colors.cardGlass,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, colors.hairline),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = colors.textPrimary
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.teal
                )
            }
        }
    }
}

@Composable
private fun HourlyForecastCard(
    item: HourlyForecastItem,
    tempUnit: TempUnit,
    useArabicNumerals: Boolean
) {
    val colors = MeeqatTheme.colors
    val isNow = item.hourLabel == "الآن"
    Surface(
        color = if (isNow) colors.gold.copy(alpha = 0.16f) else colors.cardGlass,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, if (isNow) colors.gold else colors.hairline)
    ) {
        Column(
            modifier = Modifier
                .width(72.dp)
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = item.hourLabel,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (isNow) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (isNow) colors.gold else colors.textSecondary
            )
            WeatherIconBadge(
                category = item.category,
                isDay = item.isDay,
                contentDescription = "",
                size = 36.dp,
                iconSize = 20.dp
            )
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = FormatUtils.formatTemp(item.tempCelsius, tempUnit, useArabicNumerals),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = colors.textPrimary
                )
            }
            if (item.precipitationProb > 0) {
                Text(
                    text = FormatUtils.localizeDigits("${item.precipitationProb}%", useArabicNumerals),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.rainAccent
                )
            }
        }
    }
}

@Composable
private fun DailyForecastRow(
    item: DailyForecastItem,
    weekMin: Double,
    weekMax: Double,
    tempUnit: TempUnit,
    useArabicNumerals: Boolean
) {
    val colors = MeeqatTheme.colors
    val span = (weekMax - weekMin).coerceAtLeast(1.0)
    val startFrac = ((item.minCelsius - weekMin) / span).toFloat().coerceIn(0f, 1f)
    val endFrac = ((item.maxCelsius - weekMin) / span).toFloat().coerceIn(startFrac + 0.08f, 1f)

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = item.dayLabelAr,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = if (item.dayLabelAr == "اليوم") FontWeight.Bold else FontWeight.Medium
            ),
            color = if (item.dayLabelAr == "اليوم") colors.gold else colors.textPrimary,
            modifier = Modifier.width(66.dp)
        )
        WeatherIconBadge(
            category = item.category,
            isDay = true,
            contentDescription = "",
            size = 32.dp,
            iconSize = 18.dp
        )
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
                text = FormatUtils.formatTemp(item.minCelsius, tempUnit, useArabicNumerals),
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = OutfitFontFamily),
                color = colors.textSecondary,
                modifier = Modifier.width(34.dp)
            )
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .height(6.dp)
                .clip(CircleShape)
                .background(colors.hairline)
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                if (startFrac > 0f) {
                    Spacer(modifier = Modifier.weight(startFrac))
                }
                Box(
                    modifier = Modifier
                        .weight((endFrac - startFrac).coerceAtLeast(0.05f))
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(colors.teal, colors.gold, colors.sunriseAccent)
                            )
                        )
                )
                val rem = 1f - endFrac
                if (rem > 0f) {
                    Spacer(modifier = Modifier.weight(rem))
                }
            }
        }
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
                text = FormatUtils.formatTemp(item.maxCelsius, tempUnit, useArabicNumerals),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = colors.textPrimary,
                modifier = Modifier.width(34.dp)
            )
        }
    }
}
