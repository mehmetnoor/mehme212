package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AsrMadhab
import com.example.model.CityLocation
import com.example.model.ClockStyle
import com.example.model.PopularCities
import com.example.model.PrayerMethod
import com.example.model.PrayerOffsets
import com.example.model.TempUnit
import com.example.model.ThemePreference
import com.example.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.meeqatDataStore: DataStore<Preferences> by preferencesDataStore(name = "meeqat_prefs")

class PreferencesStore(private val context: Context) {

    private object Keys {
        val CITY_NAME = stringPreferencesKey("city_name")
        val CITY_COUNTRY = stringPreferencesKey("city_country")
        val CITY_LAT = doublePreferencesKey("city_lat")
        val CITY_LNG = doublePreferencesKey("city_lng")
        val CITY_TZ = stringPreferencesKey("city_tz")
        val CITY_IS_GPS = booleanPreferencesKey("city_is_gps")
        val METHOD_ID = intPreferencesKey("method_id")
        val MADHAB_SCHOOL = intPreferencesKey("madhab_school")
        val OFFSET_FAJR = intPreferencesKey("offset_fajr")
        val OFFSET_SUNRISE = intPreferencesKey("offset_sunrise")
        val OFFSET_DHUHR = intPreferencesKey("offset_dhuhr")
        val OFFSET_ASR = intPreferencesKey("offset_asr")
        val OFFSET_MAGHRIB = intPreferencesKey("offset_maghrib")
        val OFFSET_ISHA = intPreferencesKey("offset_isha")
        val CLOCK_STYLE = stringPreferencesKey("clock_style")
        val IS_24_HOUR = booleanPreferencesKey("is_24_hour")
        val ARABIC_NUMERALS = booleanPreferencesKey("arabic_numerals")
        val TEMP_UNIT = stringPreferencesKey("temp_unit")
        val THEME_PREF = stringPreferencesKey("theme_pref")
    }

    val preferencesFlow: Flow<UserPreferences> = context.meeqatDataStore.data
        .catch { e ->
            if (e is IOException) emit(androidx.datastore.preferences.core.emptyPreferences())
            else throw e
        }
        .map { prefs ->
            val defaultCity = PopularCities.Kirkuk
            val city = CityLocation(
                nameAr = prefs[Keys.CITY_NAME] ?: defaultCity.nameAr,
                countryAr = prefs[Keys.CITY_COUNTRY] ?: defaultCity.countryAr,
                latitude = prefs[Keys.CITY_LAT] ?: defaultCity.latitude,
                longitude = prefs[Keys.CITY_LNG] ?: defaultCity.longitude,
                timezoneId = prefs[Keys.CITY_TZ] ?: defaultCity.timezoneId,
                isGps = prefs[Keys.CITY_IS_GPS] ?: false
            )
            val offsets = PrayerOffsets(
                fajr = prefs[Keys.OFFSET_FAJR] ?: 0,
                sunrise = prefs[Keys.OFFSET_SUNRISE] ?: 0,
                dhuhr = prefs[Keys.OFFSET_DHUHR] ?: 0,
                asr = prefs[Keys.OFFSET_ASR] ?: 0,
                maghrib = prefs[Keys.OFFSET_MAGHRIB] ?: 0,
                isha = prefs[Keys.OFFSET_ISHA] ?: 0
            )
            UserPreferences(
                city = city,
                method = PrayerMethod.fromId(prefs[Keys.METHOD_ID] ?: PrayerMethod.MWL.aladhanId),
                madhab = AsrMadhab.fromSchool(prefs[Keys.MADHAB_SCHOOL] ?: AsrMadhab.SHAFI.aladhanSchool),
                offsets = offsets,
                clockStyle = runCatching {
                    ClockStyle.valueOf(prefs[Keys.CLOCK_STYLE] ?: ClockStyle.ANALOG.name)
                }.getOrDefault(ClockStyle.ANALOG),
                is24Hour = prefs[Keys.IS_24_HOUR] ?: false,
                useArabicNumerals = prefs[Keys.ARABIC_NUMERALS] ?: false,
                tempUnit = runCatching {
                    TempUnit.valueOf(prefs[Keys.TEMP_UNIT] ?: TempUnit.CELSIUS.name)
                }.getOrDefault(TempUnit.CELSIUS),
                themePreference = runCatching {
                    ThemePreference.valueOf(prefs[Keys.THEME_PREF] ?: ThemePreference.DARK.name)
                }.getOrDefault(ThemePreference.DARK)
            )
        }

    suspend fun saveCity(city: CityLocation) {
        context.meeqatDataStore.edit { prefs ->
            prefs[Keys.CITY_NAME] = city.nameAr
            prefs[Keys.CITY_COUNTRY] = city.countryAr
            prefs[Keys.CITY_LAT] = city.latitude
            prefs[Keys.CITY_LNG] = city.longitude
            prefs[Keys.CITY_TZ] = city.timezoneId
            prefs[Keys.CITY_IS_GPS] = city.isGps
        }
    }

    suspend fun saveMethod(method: PrayerMethod) {
        context.meeqatDataStore.edit { it[Keys.METHOD_ID] = method.aladhanId }
    }

    suspend fun saveMadhab(madhab: AsrMadhab) {
        context.meeqatDataStore.edit { it[Keys.MADHAB_SCHOOL] = madhab.aladhanSchool }
    }

    suspend fun saveOffsets(offsets: PrayerOffsets) {
        context.meeqatDataStore.edit { prefs ->
            prefs[Keys.OFFSET_FAJR] = offsets.fajr
            prefs[Keys.OFFSET_SUNRISE] = offsets.sunrise
            prefs[Keys.OFFSET_DHUHR] = offsets.dhuhr
            prefs[Keys.OFFSET_ASR] = offsets.asr
            prefs[Keys.OFFSET_MAGHRIB] = offsets.maghrib
            prefs[Keys.OFFSET_ISHA] = offsets.isha
        }
    }

    suspend fun saveClockStyle(style: ClockStyle) {
        context.meeqatDataStore.edit { it[Keys.CLOCK_STYLE] = style.name }
    }

    suspend fun save24Hour(enabled: Boolean) {
        context.meeqatDataStore.edit { it[Keys.IS_24_HOUR] = enabled }
    }

    suspend fun saveArabicNumerals(enabled: Boolean) {
        context.meeqatDataStore.edit { it[Keys.ARABIC_NUMERALS] = enabled }
    }

    suspend fun saveTempUnit(unit: TempUnit) {
        context.meeqatDataStore.edit { it[Keys.TEMP_UNIT] = unit.name }
    }

    suspend fun saveTheme(theme: ThemePreference) {
        context.meeqatDataStore.edit { it[Keys.THEME_PREF] = theme.name }
    }
}
