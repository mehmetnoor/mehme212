package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FormatUtils
import com.example.model.AsrMadhab
import com.example.model.ClockStyle
import com.example.model.PrayerMethod
import com.example.model.PrayerType
import com.example.model.TempUnit
import com.example.model.ThemePreference
import com.example.ui.MeeqatUiState
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.MeeqatTheme
import com.example.ui.theme.OutfitFontFamily

@Composable
fun SettingsScreen(
    uiState: MeeqatUiState,
    onOpenLocationPicker: () -> Unit,
    onSelectMethod: (PrayerMethod) -> Unit,
    onSelectMadhab: (AsrMadhab) -> Unit,
    onAdjustPrayerOffset: (PrayerType, Int) -> Unit,
    onResetPrayerOffsets: () -> Unit,
    onSelectClockStyle: (ClockStyle) -> Unit,
    onToggle24Hour: (Boolean) -> Unit,
    onToggleArabicNumerals: (Boolean) -> Unit,
    onSelectTempUnit: (TempUnit) -> Unit,
    onSelectTheme: (ThemePreference) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val colors = MeeqatTheme.colors
    val prefs = uiState.preferences

    var showMethodDialog by remember { mutableStateOf(false) }
    var showMadhabDialog by remember { mutableStateOf(false) }
    var showOffsetsDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 28.dp
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
            ) {
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineLarge.copy(fontFamily = AmiriFontFamily),
                    color = colors.textPrimary
                )
            }
        }

        // Location & Prayer Settings
        item {
            SettingsSectionCard(
                title = stringResource(R.string.settings_section_prayer),
                icon = Icons.Rounded.LocationOn
            ) {
                SettingsClickRow(
                    title = stringResource(R.string.location_picker_title),
                    subtitle = "${prefs.city.nameAr} ${if (prefs.city.countryAr.isNotBlank()) "• ${prefs.city.countryAr}" else ""}",
                    onClick = onOpenLocationPicker,
                    testTag = "settings_location_row"
                )
                HorizontalDivider(color = colors.hairline)
                SettingsClickRow(
                    title = stringResource(R.string.settings_calc_method),
                    subtitle = prefs.method.nameAr,
                    onClick = { showMethodDialog = true },
                    testTag = "settings_method_row"
                )
                HorizontalDivider(color = colors.hairline)
                SettingsClickRow(
                    title = stringResource(R.string.settings_madhab),
                    subtitle = prefs.madhab.nameAr,
                    onClick = { showMadhabDialog = true },
                    testTag = "settings_madhab_row"
                )
                HorizontalDivider(color = colors.hairline)
                SettingsClickRow(
                    title = "معايرة الدقائق لكل صلاة",
                    subtitle = if (prefs.offsets.hasAnyOffset) "تعديل مخصص مُفعّل" else "مطابق للحساب المباشر (0 دقيقة)",
                    onClick = { showOffsetsDialog = true },
                    testTag = "settings_offsets_row"
                )
            }
        }

        // Clock & Appearance Settings
        item {
            SettingsSectionCard(
                title = stringResource(R.string.settings_section_clock),
                icon = Icons.Rounded.Schedule
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Text(
                        text = stringResource(R.string.settings_default_clock),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SegmentedOptionPill(
                            label = "ساعة عقارب فلكية",
                            selected = prefs.clockStyle == ClockStyle.ANALOG,
                            onClick = { onSelectClockStyle(ClockStyle.ANALOG) },
                            modifier = Modifier.weight(1f)
                        )
                        SegmentedOptionPill(
                            label = "ساعة رقمية فاخرة",
                            selected = prefs.clockStyle == ClockStyle.DIGITAL,
                            onClick = { onSelectClockStyle(ClockStyle.DIGITAL) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                HorizontalDivider(color = colors.hairline)
                SettingsSwitchRow(
                    title = stringResource(R.string.settings_24h_format),
                    checked = prefs.is24Hour,
                    onCheckedChange = onToggle24Hour,
                    testTag = "settings_24h_switch"
                )
                HorizontalDivider(color = colors.hairline)
                SettingsSwitchRow(
                    title = stringResource(R.string.settings_arabic_numerals),
                    checked = prefs.useArabicNumerals,
                    onCheckedChange = onToggleArabicNumerals,
                    testTag = "settings_arabic_digits_switch"
                )
            }
        }

        // Weather & Theme Settings
        item {
            SettingsSectionCard(
                title = stringResource(R.string.settings_section_weather),
                icon = Icons.Rounded.Thermostat
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Text(
                        text = stringResource(R.string.settings_temp_unit),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SegmentedOptionPill(
                            label = "مئوية (°C)",
                            selected = prefs.tempUnit == TempUnit.CELSIUS,
                            onClick = { onSelectTempUnit(TempUnit.CELSIUS) },
                            modifier = Modifier.weight(1f)
                        )
                        SegmentedOptionPill(
                            label = "فهرنهايت (°F)",
                            selected = prefs.tempUnit == TempUnit.FAHRENHEIT,
                            onClick = { onSelectTempUnit(TempUnit.FAHRENHEIT) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                HorizontalDivider(color = colors.hairline)
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DarkMode,
                            contentDescription = null,
                            tint = colors.gold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.settings_theme),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SegmentedOptionPill(
                            label = stringResource(R.string.settings_theme_dark),
                            selected = prefs.themePreference == ThemePreference.DARK,
                            onClick = { onSelectTheme(ThemePreference.DARK) },
                            modifier = Modifier.weight(1f)
                        )
                        SegmentedOptionPill(
                            label = stringResource(R.string.settings_theme_light),
                            selected = prefs.themePreference == ThemePreference.LIGHT,
                            onClick = { onSelectTheme(ThemePreference.LIGHT) },
                            modifier = Modifier.weight(1f)
                        )
                        SegmentedOptionPill(
                            label = stringResource(R.string.settings_theme_system),
                            selected = prefs.themePreference == ThemePreference.SYSTEM,
                            onClick = { onSelectTheme(ThemePreference.SYSTEM) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }

    if (showMethodDialog) {
        AlertDialog(
            onDismissRequest = { showMethodDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = stringResource(R.string.settings_calc_method),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )
            },
            text = {
                Column {
                    PrayerMethod.entries.forEach { method ->
                        val selected = method == prefs.method
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onSelectMethod(method)
                                    showMethodDialog = false
                                }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = {
                                    onSelectMethod(method)
                                    showMethodDialog = false
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = colors.gold)
                            )
                            Text(
                                text = method.nameAr,
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.textPrimary
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMethodDialog = false }) {
                    Text(stringResource(R.string.close), color = colors.gold)
                }
            }
        )
    }

    if (showMadhabDialog) {
        AlertDialog(
            onDismissRequest = { showMadhabDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = stringResource(R.string.settings_madhab),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )
            },
            text = {
                Column {
                    AsrMadhab.entries.forEach { madhab ->
                        val selected = madhab == prefs.madhab
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onSelectMadhab(madhab)
                                    showMadhabDialog = false
                                }
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = {
                                    onSelectMadhab(madhab)
                                    showMadhabDialog = false
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = colors.gold)
                            )
                            Text(
                                text = madhab.nameAr,
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.textPrimary
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMadhabDialog = false }) {
                    Text(stringResource(R.string.close), color = colors.gold)
                }
            }
        )
    }

    if (showOffsetsDialog) {
        AlertDialog(
            onDismissRequest = { showOffsetsDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "معايرة الدقائق لكل صلاة",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "اضبط كل وقت (± دقيقة) لمطابقة إمساكية المسجد المحلي في مدينتك بدقة.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    PrayerType.entries.forEach { type ->
                        val offset = prefs.offsets.forType(type)
                        val liveTime = uiState.prayerSchedule?.prayers
                            ?.firstOrNull { it.type == type }
                            ?.let { FormatUtils.formatMinutes(it.minutesFromMidnight, prefs.is24Hour, prefs.useArabicNumerals) }
                            ?: ""
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = type.nameAr,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.textPrimary
                                )
                                if (liveTime.isNotEmpty()) {
                                    Text(
                                        text = liveTime,
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = OutfitFontFamily),
                                        color = colors.teal
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                IconButton(
                                    onClick = { onAdjustPrayerOffset(type, -1) },
                                    modifier = Modifier.testTag("offset_minus_${type.name.lowercase()}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Remove,
                                        contentDescription = "إنقاص دقيقة",
                                        tint = colors.textPrimary
                                    )
                                }
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    Text(
                                        text = FormatUtils.localizeDigits(
                                            if (offset > 0) "+$offset" else "$offset",
                                            prefs.useArabicNumerals
                                        ),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = OutfitFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (offset == 0) colors.textSecondary else colors.gold
                                    )
                                }
                                IconButton(
                                    onClick = { onAdjustPrayerOffset(type, 1) },
                                    modifier = Modifier.testTag("offset_plus_${type.name.lowercase()}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "زيادة دقيقة",
                                        tint = colors.gold
                                    )
                                }
                            }
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onResetPrayerOffsets,
                    enabled = prefs.offsets.hasAnyOffset
                ) {
                    Text(
                        text = "إعادة تعيين",
                        color = if (prefs.offsets.hasAnyOffset) colors.teal else colors.textSecondary
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showOffsetsDialog = false }) {
                    Text(stringResource(R.string.close), color = colors.gold)
                }
            }
        )
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    val colors = MeeqatTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.gold,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.gold
            )
        }
        Surface(
            color = colors.cardGlass,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, colors.hairline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }
    }
}

@Composable
private fun SettingsClickRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    val colors = MeeqatTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
            contentDescription = null,
            tint = colors.textSecondary
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val colors = MeeqatTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = colors.textPrimary
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = colors.gold
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun SegmentedOptionPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MeeqatTheme.colors
    Surface(
        color = if (selected) colors.gold.copy(alpha = 0.18f) else colors.cardElevated.copy(alpha = 0.6f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (selected) 1.2.dp else 1.dp,
            color = if (selected) colors.gold else Color.Transparent
        ),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = colors.gold,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.size(4.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) colors.gold else colors.textSecondary
            )
        }
    }
}
