package com.example.ui.screens

import android.app.Activity
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.FormatUtils
import com.example.model.ClockStyle
import com.example.ui.MeeqatUiState
import com.example.ui.components.AnalogAstrolabeClock
import com.example.ui.components.DigitalLuxuryClock
import com.example.ui.components.WeatherIconBadge
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.MeeqatTheme
import com.example.ui.theme.MidnightVoid
import com.example.ui.theme.OutfitFontFamily

@Composable
fun AmbientClockScreen(
    uiState: MeeqatUiState,
    onToggleClockStyle: (ClockStyle) -> Unit,
    onClose: () -> Unit
) {
    val colors = MeeqatTheme.colors
    val prefs = uiState.preferences
    val schedule = uiState.prayerSchedule
    val progress = uiState.prayerProgress
    val weather = uiState.weather
    val context = LocalContext.current

    BackHandler(onBack = onClose)

    // Keep screen awake while full-screen bedside clock is open
    DisposableEffect(Unit) {
        val window = (context as? Activity)?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    val bgPreviewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_prayer_sky_hero)
    } else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightVoid)
    ) {
        AsyncImage(
            model = R.drawable.img_prayer_sky_hero,
            contentDescription = null,
            placeholder = bgPreviewPainter,
            error = bgPreviewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.28f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xCC061116),
                            Color(0x990A1E26),
                            Color(0xEE061116)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color(0x40102730),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, colors.gold.copy(alpha = 0.25f))
                ) {
                    Row(modifier = Modifier.padding(4.dp)) {
                        listOf(
                            ClockStyle.ANALOG to stringResource(R.string.clock_mode_analog),
                            ClockStyle.DIGITAL to stringResource(R.string.clock_mode_digital)
                        ).forEach { (style, label) ->
                            val selected = prefs.clockStyle == style
                            Surface(
                                color = if (selected) colors.gold else Color.Transparent,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onToggleClockStyle(style) }
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) MidnightVoid else Color(0xFFD5E1E3),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }

                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("close_ambient_clock_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.exit_ambient_cd),
                        tint = Color(0xFFF4EFE4)
                    )
                }
            }

            // Center giant clock
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (prefs.clockStyle == ClockStyle.ANALOG) {
                    AnalogAstrolabeClock(
                        epochMillis = uiState.nowEpochMillis,
                        timezoneId = prefs.city.timezoneId,
                        prayerProgress = progress?.elapsedFraction ?: 0.25f,
                        useArabicNumerals = prefs.useArabicNumerals,
                        is24Hour = prefs.is24Hour,
                        dialSize = 300.dp
                    )
                } else {
                    DigitalLuxuryClock(
                        epochMillis = uiState.nowEpochMillis,
                        timezoneId = prefs.city.timezoneId,
                        is24Hour = prefs.is24Hour,
                        useArabicNumerals = prefs.useArabicNumerals,
                        timeFontSize = 96.sp,
                        secondsFontSize = 32.sp
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                if (schedule != null) {
                    Text(
                        text = FormatUtils.localizeDigits(schedule.hijriDateAr, prefs.useArabicNumerals),
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontFamily = AmiriFontFamily
                        ),
                        color = Color(0xFFF4EFE4)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${prefs.city.nameAr} • ${schedule.weekdayAr} ${
                            FormatUtils.localizeDigits(schedule.gregorianDateAr, prefs.useArabicNumerals)
                        }",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFFA7BCC0)
                    )
                }
            }

            // Bottom next prayer + weather strip
            Surface(
                color = Color(0x8810262E),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, colors.gold.copy(alpha = 0.28f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (progress != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = colors.gold
                            )
                            Column {
                                Text(
                                    text = "${stringResource(R.string.next_prayer_prefix)} ${progress.nextPrayer.nameAr}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFA7BCC0)
                                )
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
                        }
                    }

                    if (weather != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            WeatherIconBadge(
                                category = weather.current.category,
                                isDay = weather.current.isDay,
                                contentDescription = weather.current.conditionAr,
                                size = 40.dp,
                                iconSize = 22.dp
                            )
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = FormatUtils.formatTemp(
                                        weather.current.tempCelsius,
                                        prefs.tempUnit,
                                        prefs.useArabicNumerals
                                    ),
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontFamily = OutfitFontFamily
                                    ),
                                    color = Color(0xFFF4EFE4)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
