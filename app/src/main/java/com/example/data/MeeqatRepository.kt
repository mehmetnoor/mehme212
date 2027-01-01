package com.example.data

import com.example.model.AsrMadhab
import com.example.model.CityLocation
import com.example.model.CurrentWeather
import com.example.model.DailyForecastItem
import com.example.model.DailyPrayerSchedule
import com.example.model.HourlyForecastItem
import com.example.model.PrayerMethod
import com.example.model.PrayerTimeItem
import com.example.model.PrayerType
import com.example.model.WeatherSnapshot
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

class MeeqatRepository(
    val preferencesStore: PreferencesStore
) {

    suspend fun fetchPrayerSchedule(
        city: CityLocation,
        method: PrayerMethod,
        madhab: AsrMadhab
    ): Result<DailyPrayerSchedule> = runCatching {
        val tz = TimeZone.getTimeZone(city.timezoneId)
        val cal = Calendar.getInstance(tz)
        val timestampSec = cal.timeInMillis / 1000L

        val response = NetworkClient.aladhanApi.getTimings(
            timestampSeconds = timestampSec,
            latitude = city.latitude,
            longitude = city.longitude,
            method = method.aladhanId,
            school = madhab.aladhanSchool,
            timezone = city.timezoneId
        )

        val data = response.data ?: error("Empty Aladhan response")
        val t = data.timings ?: error("Missing timings")

        val fajr = FormatUtils.parseApiTimeToMinutes(t.fajr) ?: error("Bad Fajr")
        val sunrise = FormatUtils.parseApiTimeToMinutes(t.sunrise) ?: error("Bad Sunrise")
        val dhuhr = FormatUtils.parseApiTimeToMinutes(t.dhuhr) ?: error("Bad Dhuhr")
        val asr = FormatUtils.parseApiTimeToMinutes(t.asr) ?: error("Bad Asr")
        val maghrib = FormatUtils.parseApiTimeToMinutes(t.maghrib) ?: error("Bad Maghrib")
        val isha = FormatUtils.parseApiTimeToMinutes(t.isha) ?: error("Bad Isha")

        val nightDuration = ((fajr + 1440) - maghrib) % 1440
        val midnight = t.midnight?.let { FormatUtils.parseApiTimeToMinutes(it) }
            ?: ((maghrib + nightDuration / 2) % 1440)
        val lastThird = t.lastThird?.let { FormatUtils.parseApiTimeToMinutes(it) }
            ?: ((fajr + 1440 - nightDuration / 3) % 1440)

        val hijri = data.date?.hijri
        val hijriMonthAr = hijri?.month?.ar
            ?: hijri?.month?.number?.let { FormatUtils.arabicHijriMonth(it) }
            ?: ""
        val hijriDateAr = if (hijri != null && hijri.day.isNotBlank() && hijri.year.isNotBlank()) {
            "${hijri.day} $hijriMonthAr ${hijri.year} هـ"
        } else {
            FormatUtils.formatHijriDateOffline(cal)
        }

        val greg = data.date?.gregorian
        val gregorianDateAr = if (greg != null && greg.day.isNotBlank()) {
            val mAr = FormatUtils.arabicGregorianMonth(greg.month?.number ?: (cal.get(Calendar.MONTH) + 1))
            "${greg.day.toIntOrNull() ?: greg.day} $mAr ${greg.year}"
        } else {
            "${cal.get(Calendar.DAY_OF_MONTH)} ${FormatUtils.arabicGregorianMonth(cal.get(Calendar.MONTH) + 1)} ${cal.get(Calendar.YEAR)}"
        }

        val weekdayAr = hijri?.weekday?.ar?.takeIf { it.isNotBlank() }
            ?: FormatUtils.arabicWeekday(cal.get(Calendar.DAY_OF_WEEK))

        val dateKey = "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.MONTH) + 1}-${cal.get(Calendar.DAY_OF_MONTH)}"

        DailyPrayerSchedule(
            dateKey = dateKey,
            hijriDateAr = hijriDateAr,
            gregorianDateAr = gregorianDateAr,
            weekdayAr = weekdayAr,
            prayers = listOf(
                PrayerTimeItem(PrayerType.FAJR, fajr),
                PrayerTimeItem(PrayerType.SUNRISE, sunrise),
                PrayerTimeItem(PrayerType.DHUHR, dhuhr),
                PrayerTimeItem(PrayerType.ASR, asr),
                PrayerTimeItem(PrayerType.MAGHRIB, maghrib),
                PrayerTimeItem(PrayerType.ISHA, isha)
            ),
            midnightMinutes = midnight,
            lastThirdMinutes = lastThird,
            isLiveApi = true
        )
    }

    suspend fun fetchWeather(
        city: CityLocation,
        is24Hour: Boolean,
        useArabicDigits: Boolean
    ): Result<WeatherSnapshot> = runCatching {
        val response = NetworkClient.weatherApi.getForecast(
            latitude = city.latitude,
            longitude = city.longitude,
            timezone = city.timezoneId.ifBlank { "auto" }
        )

        val currentDto = response.current ?: error("Missing current weather")
        val isDay = currentDto.isDay == 1
        val (conditionAr, category) = FormatUtils.wmoToArabic(currentDto.weatherCode, isDay)

        val hourlyDto = response.hourly
        val currentHourPrefix = currentDto.time?.substringBefore(":")?.plus(":")
        val startIndex = hourlyDto?.time?.indexOfFirst {
            currentHourPrefix != null && it.startsWith(currentHourPrefix)
        }?.takeIf { it >= 0 } ?: 0

        val uvNow = hourlyDto?.uvIndex?.getOrNull(startIndex) ?: 0.0
        val visibilityKm = ((hourlyDto?.visibility?.getOrNull(startIndex) ?: 10000.0) / 1000.0)

        val hourlyList = if (hourlyDto != null) {
            val end = (startIndex + 24).coerceAtMost(hourlyDto.time.size)
            (startIndex until end).mapIndexed { offset, idx ->
                val timeIso = hourlyDto.time[idx]
                val hCode = hourlyDto.weatherCode.getOrElse(idx) { 0 }
                val hIsDay = hourlyDto.isDay.getOrElse(idx) { 1 } == 1
                val (_, hCat) = FormatUtils.wmoToArabic(hCode, hIsDay)
                val label = if (offset == 0) {
                    "الآن"
                } else {
                    FormatUtils.parseIsoHourToLabel(timeIso, is24Hour, useArabicDigits)
                }
                HourlyForecastItem(
                    hourLabel = label,
                    tempCelsius = hourlyDto.temperature2m.getOrElse(idx) { currentDto.temperature2m },
                    weatherCode = hCode,
                    isDay = hIsDay,
                    precipitationProb = hourlyDto.precipitationProbability.getOrNull(idx) ?: 0,
                    category = hCat
                )
            }
        } else {
            emptyList()
        }

        val dailyDto = response.daily
        val tz = TimeZone.getTimeZone(response.timezone ?: city.timezoneId)
        val isoDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = tz }

        val dailyList = if (dailyDto != null) {
            dailyDto.time.indices.map { i ->
                val dIso = dailyDto.time[i]
                val cal = Calendar.getInstance(tz)
                runCatching {
                    isoDateFormat.parse(dIso)?.let { cal.time = it }
                }
                val dayLabel = if (i == 0) "اليوم" else FormatUtils.arabicWeekday(cal.get(Calendar.DAY_OF_WEEK))
                val dCode = dailyDto.weatherCode.getOrElse(i) { 0 }
                val (_, dCat) = FormatUtils.wmoToArabic(dCode, true)
                val srMin = dailyDto.sunrise.getOrNull(i)?.substringAfter("T")
                    ?.let { FormatUtils.parseApiTimeToMinutes(it) } ?: 360
                val ssMin = dailyDto.sunset.getOrNull(i)?.substringAfter("T")
                    ?.let { FormatUtils.parseApiTimeToMinutes(it) } ?: 1080
                DailyForecastItem(
                    dayLabelAr = dayLabel,
                    minCelsius = dailyDto.tempMin.getOrElse(i) { currentDto.temperature2m },
                    maxCelsius = dailyDto.tempMax.getOrElse(i) { currentDto.temperature2m },
                    weatherCode = dCode,
                    precipitationProbMax = dailyDto.precipitationProbMax.getOrNull(i) ?: 0,
                    sunriseMinutes = srMin,
                    sunsetMinutes = ssMin,
                    category = dCat
                )
            }
        } else {
            emptyList()
        }

        val todaySunrise = dailyList.firstOrNull()?.sunriseMinutes ?: 360
        val todaySunset = dailyList.firstOrNull()?.sunsetMinutes ?: 1080

        val nowCal = Calendar.getInstance(tz)
        val updatedLabel = FormatUtils.formatMinutes(
            nowCal.get(Calendar.HOUR_OF_DAY) * 60 + nowCal.get(Calendar.MINUTE),
            is24Hour,
            useArabicDigits
        )

        WeatherSnapshot(
            current = CurrentWeather(
                tempCelsius = currentDto.temperature2m,
                feelsLikeCelsius = currentDto.apparentTemperature,
                humidityPercent = currentDto.relativeHumidity2m,
                windSpeedKmh = currentDto.windSpeed10m,
                windDirectionDeg = currentDto.windDirection10m,
                pressureHpa = currentDto.pressureMsl,
                uvIndex = uvNow,
                visibilityKm = visibilityKm,
                precipitationMm = currentDto.precipitation,
                weatherCode = currentDto.weatherCode,
                isDay = isDay,
                conditionAr = conditionAr,
                category = category
            ),
            hourly = hourlyList,
            daily = dailyList,
            todaySunriseMinutes = todaySunrise,
            todaySunsetMinutes = todaySunset,
            updatedAtLabel = updatedLabel
        )
    }

    suspend fun searchCities(query: String): Result<List<CityLocation>> = runCatching {
        if (query.trim().length < 2) return@runCatching emptyList()
        val response = NetworkClient.geocodingApi.searchCity(query = query.trim())
        response.results.orEmpty().map { r ->
            val countryParts = listOfNotNull(r.admin1?.takeIf { it != r.name }, r.country).joinToString(" • ")
            CityLocation(
                nameAr = r.name,
                countryAr = countryParts,
                latitude = r.latitude,
                longitude = r.longitude,
                timezoneId = r.timezone ?: TimeZone.getDefault().id,
                isGps = false
            )
        }
    }
}
