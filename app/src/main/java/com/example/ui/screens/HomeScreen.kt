package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Brightness5
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.FormatUtils
import com.example.model.ClockStyle
import com.example.model.PrayerTimeItem
import com.example.model.PrayerType
import com.example.model.SyncStatus
import com.example.ui.MeeqatUiState
import com.example.ui.components.AnalogAstrolabeClock
import com.example.ui.components.DigitalLuxuryClock
import com.example.ui.components.WeatherIconBadge
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AsrBottom
import com.example.ui.theme.AsrTop
import com.example.ui.theme.DhuhrBottom
import com.example.ui.theme.DhuhrTop
import com.example.ui.theme.FajrBottom
import com.example.ui.theme.FajrTop
import com.example.ui.theme.IshaBottom
import com.example.ui.theme.IshaTop
import com.example.ui.theme.MaghribBottom
import com.example.ui.theme.MaghribTop
import com.example.ui.theme.MeeqatTheme
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.SunriseBottom
import com.example.ui.theme.SunriseTop

@Composable
fun HomeScreen(
    uiState: MeeqatUiState,
    onOpenLocationPicker: () -> Unit,
    onRefresh: () -> Unit,
    onToggleClockStyle: (ClockStyle) -> Unit,
    onOpenAmbientClock: () -> Unit,
    onOpenWeatherTab: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val colors = MeeqatTheme.colors
    val prefs = uiState.preferences
    val schedule = uiState.prayerSchedule
    val progress = uiState.prayerProgress
    val weather = uiState.weather

    val currentPeriod = progress?.currentPeriod ?: PrayerType.ISHA
    val skyColors = when (currentPeriod) {
        PrayerType.FAJR -> FajrTop to FajrBottom
        PrayerType.SUNRISE -> SunriseTop to SunriseBottom
        PrayerType.DHUHR -> DhuhrTop to DhuhrBottom
        PrayerType.ASR -> AsrTop to AsrBottom
        PrayerType.MAGHRIB -> MaghribTop to MaghribBottom
        PrayerType.ISHA -> IshaTop to IshaBottom
    }

    val heroPreviewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_prayer_sky_hero)
    } else null

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Subtle atmospheric hero sky pinned at top
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .align(Alignment.TopCenter)
        ) {
            AsyncImage(
                model = R.drawable.img_prayer_sky_hero,
                contentDescription = null,
                placeholder = heroPreviewPainter,
                error = heroPreviewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(if (colors.isDark) 0.50f else 0.18f)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                skyColors.first.copy(alpha = if (colors.isDark) 0.55f else 0.12f),
                                skyColors.second.copy(alpha = if (colors.isDark) 0.42f else 0.08f),
                                MaterialTheme.colorScheme.background
                            )
                        )
                    )
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(
                top = contentPadding.calculateTopPadding() + 8.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Header: City Pill + Refresh
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = colors.cardGlass,
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, colors.goldSubtleBorder),
                        modifier = Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .clickable(onClick = onOpenLocationPicker)
                            .testTag("location_picker_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = colors.gold,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = prefs.city.nameAr,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (prefs.city.countryAr.isNotBlank()) {
                                Text(
                                    text = "• ${prefs.city.countryAr}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onRefresh,
                            modifier = Modifier.testTag("refresh_button")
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
                        IconButton(
                            onClick = onOpenAmbientClock,
                            modifier = Modifier.testTag("ambient_clock_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Fullscreen,
                                contentDescription = stringResource(R.string.ambient_clock_cd),
                                tint = colors.gold
                            )
                        }
                    }
                }
            }

            // Hero Beautiful Clock Card
            item {
                Surface(
                    color = colors.cardGlass,
                    shape = RoundedCornerShape(30.dp),
                    border = BorderStroke(1.dp, colors.goldSubtleBorder),
                    tonalElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Brand + Clock Style Switcher Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.headlineLarge.copy(
                                        fontFamily = AmiriFontFamily,
                                        lineHeight = 30.sp
                                    ),
                                    color = colors.gold
                                )
                                Text(
                                    text = if (schedule?.isLiveApi == true) {
                                        stringResource(R.string.status_live_synced)
                                    } else {
                                        stringResource(R.string.status_offline_calc)
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.teal
                                )
                            }

                            // Analog / Digital segmented toggle
                            Surface(
                                color = colors.cardElevated.copy(alpha = 0.7f),
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.dp, colors.hairline)
                            ) {
                                Row(modifier = Modifier.padding(4.dp)) {
                                    ClockStyleChip(
                                        label = stringResource(R.string.clock_mode_analog),
                                        selected = prefs.clockStyle == ClockStyle.ANALOG,
                                        onClick = { onToggleClockStyle(ClockStyle.ANALOG) },
                                        testTag = "clock_analog_chip"
                                    )
                                    ClockStyleChip(
                                        label = stringResource(R.string.clock_mode_digital),
                                        selected = prefs.clockStyle == ClockStyle.DIGITAL,
                                        onClick = { onToggleClockStyle(ClockStyle.DIGITAL) },
                                        testTag = "clock_digital_chip"
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Clock visual with smooth transition
                        AnimatedContent(
                            targetState = prefs.clockStyle,
                            transitionSpec = {
                                (fadeIn(spring()) + scaleIn(initialScale = 0.92f, animationSpec = spring()))
                                    .togetherWith(fadeOut(spring()))
                            },
                            label = "clock_style_switch"
                        ) { style ->
                            when (style) {
                                ClockStyle.ANALOG -> AnalogAstrolabeClock(
                                    epochMillis = uiState.nowEpochMillis,
                                    timezoneId = prefs.city.timezoneId,
                                    prayerProgress = progress?.elapsedFraction ?: 0.2f,
                                    useArabicNumerals = prefs.useArabicNumerals,
                                    is24Hour = prefs.is24Hour,
                                    dialSize = 232.dp
                                )
                                ClockStyle.DIGITAL -> Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(210.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    DigitalLuxuryClock(
                                        epochMillis = uiState.nowEpochMillis,
                                        timezoneId = prefs.city.timezoneId,
                                        is24Hour = prefs.is24Hour,
                                        useArabicNumerals = prefs.useArabicNumerals,
                                        timeFontSize = 68.sp,
                                        secondsFontSize = 24.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Hijri & Gregorian Dates
                        if (schedule != null) {
                            Text(
                                text = FormatUtils.localizeDigits(
                                    schedule.hijriDateAr,
                                    prefs.useArabicNumerals
                                ),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 21.sp
                                ),
                                color = colors.textPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${schedule.weekdayAr} • ${
                                    FormatUtils.localizeDigits(
                                        schedule.gregorianDateAr,
                                        prefs.useArabicNumerals
                                    )
                                }",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Next Prayer Countdown Banner
                        if (progress != null) {
                            Surface(
                                color = colors.gold.copy(alpha = 0.13f),
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, colors.gold.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Schedule,
                                                contentDescription = null,
                                                tint = colors.gold,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = "${stringResource(R.string.next_prayer_prefix)} ${progress.nextPrayer.nameAr}",
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = colors.textPrimary
                                            )
                                        }
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                            Text(
                                                text = FormatUtils.formatCountdown(
                                                    progress.remainingSeconds,
                                                    prefs.useArabicNumerals
                                                ),
                                                style = MaterialTheme.typography.titleLarge.copy(
                                                    fontFamily = OutfitFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontFeatureSettings = "tnum"
                                                ),
                                                color = colors.gold
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    LinearProgressIndicator(
                                        progress = { progress.elapsedFraction },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(CircleShape),
                                        color = colors.gold,
                                        trackColor = colors.gold.copy(alpha = 0.20f),
                                        strokeCap = StrokeCap.Round
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Live Weather Summary Card
            item {
                Surface(
                    color = colors.cardGlass,
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, colors.hairline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .clickable(onClick = onOpenWeatherTab)
                        .testTag("home_weather_summary_card")
                ) {
                    if (weather != null) {
                        val cur = weather.current
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                WeatherIconBadge(
                                    category = cur.category,
                                    isDay = cur.isDay,
                                    contentDescription = cur.conditionAr,
                                    size = 50.dp,
                                    iconSize = 26.dp
                                )
                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                            Text(
                                                text = FormatUtils.formatTemp(
                                                    cur.tempCelsius,
                                                    prefs.tempUnit,
                                                    prefs.useArabicNumerals
                                                ),
                                                style = MaterialTheme.typography.headlineMedium.copy(
                                                    fontFamily = OutfitFontFamily,
                                                    fontSize = 28.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                ),
                                                color = colors.textPrimary
                                            )
                                        }
                                        Text(
                                            text = cur.conditionAr,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = colors.gold
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        MiniMetricChip(
                                            icon = Icons.Rounded.WaterDrop,
                                            text = FormatUtils.localizeDigits(
                                                "${cur.humidityPercent}%",
                                                prefs.useArabicNumerals
                                            ),
                                            tint = colors.rainAccent
                                        )
                                        MiniMetricChip(
                                            icon = Icons.Rounded.Air,
                                            text = FormatUtils.formatWindSpeed(
                                                cur.windSpeedKmh,
                                                prefs.useArabicNumerals
                                            ),
                                            tint = colors.teal
                                        )
                                    }
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = stringResource(R.string.nav_weather),
                                tint = colors.textSecondary
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = colors.teal
                            )
                            Text(
                                text = uiState.weatherError ?: "جاري جلب حالة الطقس المباشرة...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            }

            // Daily Prayer Schedule Section
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.prayer_schedule_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.textPrimary
                        )
                        Text(
                            text = prefs.method.nameAr,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    schedule?.prayers?.forEach { item ->
                        PrayerScheduleRow(
                            item = item,
                            is24Hour = prefs.is24Hour,
                            useArabicNumerals = prefs.useArabicNumerals
                        )
                    }
                }
            }

            // Blessed Night Times Card
            if (schedule != null) {
                item {
                    Surface(
                        color = colors.cardGlass,
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.dp, colors.hairline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NightsStay,
                                    contentDescription = null,
                                    tint = colors.teal,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = stringResource(R.string.night_times_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.textPrimary
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                NightTimeMiniCard(
                                    label = stringResource(R.string.prayer_midnight),
                                    time = FormatUtils.formatMinutes(
                                        schedule.midnightMinutes,
                                        prefs.is24Hour,
                                        prefs.useArabicNumerals
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                NightTimeMiniCard(
                                    label = stringResource(R.string.prayer_last_third),
                                    time = FormatUtils.formatMinutes(
                                        schedule.lastThirdMinutes,
                                        prefs.is24Hour,
                                        prefs.useArabicNumerals
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Spiritual Reflection Card for Current Period
            item {
                val (quote, source) = FormatUtils.reflectionForPeriod(currentPeriod)
                Surface(
                    color = colors.gold.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, colors.gold.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "« $quote »",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = AmiriFontFamily,
                                fontSize = 20.sp,
                                lineHeight = 32.sp
                            ),
                            color = colors.textPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = source,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.gold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ClockStyleChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val colors = MeeqatTheme.colors
    Surface(
        color = if (selected) colors.gold else Color.Transparent,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) MaterialTheme.colorScheme.onPrimary else colors.textSecondary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun PrayerScheduleRow(
    item: PrayerTimeItem,
    is24Hour: Boolean,
    useArabicNumerals: Boolean
) {
    val colors = MeeqatTheme.colors
    val icon: ImageVector = when (item.type) {
        PrayerType.FAJR -> Icons.Rounded.WbTwilight
        PrayerType.SUNRISE -> Icons.Rounded.Brightness5
        PrayerType.DHUHR -> Icons.Rounded.WbSunny
        PrayerType.ASR -> Icons.Rounded.WbTwilight
        PrayerType.MAGHRIB -> Icons.Rounded.Bedtime
        PrayerType.ISHA -> Icons.Rounded.DarkMode
    }
    val iconTint = when {
        item.isNext -> colors.gold
        item.type == PrayerType.SUNRISE -> colors.sunriseAccent
        item.type == PrayerType.MAGHRIB -> colors.sunsetAccent
        item.type == PrayerType.ISHA || item.type == PrayerType.FAJR -> colors.teal
        else -> colors.textSecondary
    }

    Surface(
        color = when {
            item.isNext -> colors.gold.copy(alpha = 0.14f)
            item.isCurrent -> colors.teal.copy(alpha = 0.08f)
            else -> colors.cardGlass
        },
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            width = if (item.isNext) 1.4.dp else 1.dp,
            color = when {
                item.isNext -> colors.gold
                item.isCurrent -> colors.teal.copy(alpha = 0.35f)
                else -> colors.hairline
            }
        ),
        modifier = Modifier.fillMaxWidth()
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
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(iconTint.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = item.type.nameAr,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = if (item.isNext) FontWeight.Bold else FontWeight.SemiBold,
                        fontSize = 16.sp
                    ),
                    color = if (item.isNext) colors.goldSoft else colors.textPrimary
                )
                if (item.isNext) {
                    Surface(
                        color = colors.gold,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "القادمة",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                } else if (item.isCurrent) {
                    Surface(
                        color = colors.teal.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "الآن",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = colors.teal,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Text(
                text = FormatUtils.formatMinutes(
                    item.minutesFromMidnight,
                    is24Hour,
                    useArabicNumerals
                ),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = OutfitFontFamily,
                    fontWeight = if (item.isNext) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 17.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = if (item.isNext) colors.gold else colors.textPrimary
            )
        }
    }
}

@Composable
private fun NightTimeMiniCard(
    label: String,
    time: String,
    modifier: Modifier = Modifier
) {
    val colors = MeeqatTheme.colors
    Surface(
        color = colors.cardElevated.copy(alpha = 0.7f),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = colors.textSecondary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = time,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = colors.teal
            )
        }
    }
}

@Composable
private fun MiniMetricChip(
    icon: ImageVector,
    text: String,
    tint: Color
) {
    val colors = MeeqatTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = colors.textSecondary
        )
    }
}
