package com.example.model

import androidx.compose.runtime.Immutable

@Immutable
data class CityLocation(
    val nameAr: String,
    val countryAr: String,
    val latitude: Double,
    val longitude: Double,
    val timezoneId: String,
    val isGps: Boolean = false
)

object PopularCities {
    val Kirkuk = CityLocation("كركوك", "العراق", 35.4681, 44.3922, "Asia/Baghdad")
    val Baghdad = CityLocation("بغداد", "العراق", 33.3152, 44.3661, "Asia/Baghdad")
    val Erbil = CityLocation("أربيل", "العراق", 36.1911, 44.0092, "Asia/Baghdad")
    val Mosul = CityLocation("الموصل", "العراق", 36.3350, 43.1189, "Asia/Baghdad")
    val Sulaymaniyah = CityLocation("السليمانية", "العراق", 35.5650, 45.4375, "Asia/Baghdad")
    val Makkah = CityLocation("مكة المكرمة", "السعودية", 21.3891, 39.8579, "Asia/Riyadh")
    val Madinah = CityLocation("المدينة المنورة", "السعودية", 24.4672, 39.6112, "Asia/Riyadh")
    val Riyadh = CityLocation("الرياض", "السعودية", 24.7136, 46.6753, "Asia/Riyadh")
    val Cairo = CityLocation("القاهرة", "مصر", 30.0444, 31.2357, "Africa/Cairo")
    val Dubai = CityLocation("دبي", "الإمارات", 25.2048, 55.2708, "Asia/Dubai")
    val Jerusalem = CityLocation("القدس", "فلسطين", 31.7683, 35.2137, "Asia/Jerusalem")
    val Amman = CityLocation("عمّان", "الأردن", 31.9539, 35.9106, "Asia/Amman")
    val Istanbul = CityLocation("إسطنبول", "تركيا", 41.0082, 28.9784, "Europe/Istanbul")
    val Casablanca = CityLocation("الدار البيضاء", "المغرب", 33.5731, -7.5898, "Africa/Casablanca")
    val Kuwait = CityLocation("الكويت", "الكويت", 29.3759, 47.9774, "Asia/Kuwait")
    val Doha = CityLocation("الدوحة", "قطر", 25.2854, 51.5310, "Asia/Qatar")

    val all = listOf(
        Kirkuk, Baghdad, Erbil, Mosul, Sulaymaniyah,
        Makkah, Madinah, Riyadh, Cairo, Dubai, Jerusalem,
        Amman, Istanbul, Casablanca, Kuwait, Doha
    )
}

enum class PrayerType(val nameAr: String, val isObligatory: Boolean) {
    FAJR("الفجر", true),
    SUNRISE("الشروق", false),
    DHUHR("الظهر", true),
    ASR("العصر", true),
    MAGHRIB("المغرب", true),
    ISHA("العشاء", true)
}

@Immutable
data class PrayerOffsets(
    val fajr: Int = 0,
    val sunrise: Int = 0,
    val dhuhr: Int = 0,
    val asr: Int = 0,
    val maghrib: Int = 0,
    val isha: Int = 0
) {
    fun forType(type: PrayerType): Int = when (type) {
        PrayerType.FAJR -> fajr
        PrayerType.SUNRISE -> sunrise
        PrayerType.DHUHR -> dhuhr
        PrayerType.ASR -> asr
        PrayerType.MAGHRIB -> maghrib
        PrayerType.ISHA -> isha
    }

    fun withType(type: PrayerType, value: Int): PrayerOffsets {
        val clamped = value.coerceIn(-30, 30)
        return when (type) {
            PrayerType.FAJR -> copy(fajr = clamped)
            PrayerType.SUNRISE -> copy(sunrise = clamped)
            PrayerType.DHUHR -> copy(dhuhr = clamped)
            PrayerType.ASR -> copy(asr = clamped)
            PrayerType.MAGHRIB -> copy(maghrib = clamped)
            PrayerType.ISHA -> copy(isha = clamped)
        }
    }

    val hasAnyOffset: Boolean
        get() = fajr != 0 || sunrise != 0 || dhuhr != 0 || asr != 0 || maghrib != 0 || isha != 0
}

@Immutable
data class PrayerTimeItem(
    val type: PrayerType,
    val minutesFromMidnight: Int,
    val isNext: Boolean = false,
    val isCurrent: Boolean = false
)

@Immutable
data class DailyPrayerSchedule(
    val dateKey: String,
    val hijriDateAr: String,
    val gregorianDateAr: String,
    val weekdayAr: String,
    val prayers: List<PrayerTimeItem>,
    val midnightMinutes: Int,
    val lastThirdMinutes: Int,
    val isLiveApi: Boolean
)

@Immutable
data class PrayerProgressInfo(
    val currentPeriod: PrayerType,
    val nextPrayer: PrayerType,
    val nextPrayerMinutes: Int,
    val remainingSeconds: Long,
    val elapsedFraction: Float
)

enum class PrayerMethod(val aladhanId: Int, val nameAr: String, val fajrAngle: Double, val ishaAngle: Double, val ishaFixedMinutes: Int? = null) {
    MWL(3, "العراق / رابطة العالم الإسلامي (18° / 17°)", 18.0, 17.0, null),
    EGYPT(5, "الهيئة المصرية العامة (19.5° / 17.5°)", 19.5, 17.5, null),
    UMM_AL_QURA(4, "أم القرى (مكة المكرمة)", 18.5, 0.0, 90),
    TURKEY(13, "رئاسة الشؤون الدينية (تركيا)", 18.0, 17.0, null),
    GULF(8, "منطقة الخليج", 19.5, 0.0, 90),
    KUWAIT(9, "الكويت", 18.0, 17.5, null),
    QATAR(10, "قطر", 18.0, 0.0, 90),
    KARACHI(1, "جامعة العلوم بكراتشي", 18.0, 18.0, null),
    ISNA(2, "أمريكا الشمالية (ISNA)", 15.0, 15.0, null);

    companion object {
        fun fromId(id: Int): PrayerMethod = entries.firstOrNull { it.aladhanId == id } ?: MWL
    }
}

enum class AsrMadhab(val aladhanSchool: Int, val nameAr: String) {
    SHAFI(0, "جمهور العلماء (شافعي / مالكي / حنبلي)"),
    HANAFI(1, "المذهب الحنفي");

    companion object {
        fun fromSchool(school: Int): AsrMadhab = entries.firstOrNull { it.aladhanSchool == school } ?: SHAFI
    }
}

enum class ClockStyle {
    ANALOG,
    DIGITAL
}

enum class ThemePreference {
    DARK,
    LIGHT,
    SYSTEM
}

enum class TempUnit {
    CELSIUS,
    FAHRENHEIT
}

@Immutable
data class UserPreferences(
    val city: CityLocation = PopularCities.Kirkuk,
    val method: PrayerMethod = PrayerMethod.MWL,
    val madhab: AsrMadhab = AsrMadhab.SHAFI,
    val offsets: PrayerOffsets = PrayerOffsets(),
    val clockStyle: ClockStyle = ClockStyle.ANALOG,
    val is24Hour: Boolean = false,
    val useArabicNumerals: Boolean = false,
    val tempUnit: TempUnit = TempUnit.CELSIUS,
    val themePreference: ThemePreference = ThemePreference.DARK
)

enum class WeatherCategory {
    CLEAR,
    PARTLY_CLOUDY,
    CLOUDY,
    FOG,
    DRIZZLE,
    RAIN,
    SNOW,
    STORM
}

@Immutable
data class CurrentWeather(
    val tempCelsius: Double,
    val feelsLikeCelsius: Double,
    val humidityPercent: Int,
    val windSpeedKmh: Double,
    val windDirectionDeg: Int,
    val pressureHpa: Double,
    val uvIndex: Double,
    val visibilityKm: Double,
    val precipitationMm: Double,
    val weatherCode: Int,
    val isDay: Boolean,
    val conditionAr: String,
    val category: WeatherCategory
)

@Immutable
data class HourlyForecastItem(
    val hourLabel: String,
    val tempCelsius: Double,
    val weatherCode: Int,
    val isDay: Boolean,
    val precipitationProb: Int,
    val category: WeatherCategory
)

@Immutable
data class DailyForecastItem(
    val dayLabelAr: String,
    val minCelsius: Double,
    val maxCelsius: Double,
    val weatherCode: Int,
    val precipitationProbMax: Int,
    val sunriseMinutes: Int,
    val sunsetMinutes: Int,
    val category: WeatherCategory
)

@Immutable
data class WeatherSnapshot(
    val current: CurrentWeather,
    val hourly: List<HourlyForecastItem>,
    val daily: List<DailyForecastItem>,
    val todaySunriseMinutes: Int,
    val todaySunsetMinutes: Int,
    val updatedAtLabel: String
)

@Immutable
data class QiblaInfo(
    val bearingFromNorthDeg: Double,
    val distanceKm: Double
)

enum class SyncStatus {
    IDLE,
    LOADING,
    LIVE,
    OFFLINE_FALLBACK
}

enum class AppTab(val route: String) {
    HOME("home"),
    WEATHER("weather"),
    QIBLA("qibla"),
    SETTINGS("settings")
}
