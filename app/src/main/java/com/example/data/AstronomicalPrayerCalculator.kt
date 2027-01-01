package com.example.data

import com.example.model.AsrMadhab
import com.example.model.CityLocation
import com.example.model.DailyPrayerSchedule
import com.example.model.PrayerMethod
import com.example.model.PrayerTimeItem
import com.example.model.PrayerType
import com.example.model.QiblaInfo
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * Pure Kotlin astronomical prayer time calculator (Jean Meeus / PrayTimes algorithm),
 * Hijri date helper, and exact Kaaba Qibla great-circle bearing & distance calculator.
 */
object AstronomicalPrayerCalculator {

    private const val KAABA_LAT = 21.422487
    private const val KAABA_LNG = 39.826206
    private const val EARTH_RADIUS_KM = 6371.0

    fun calculateSchedule(
        city: CityLocation,
        method: PrayerMethod,
        madhab: AsrMadhab,
        calendar: Calendar = Calendar.getInstance(TimeZone.getTimeZone(city.timezoneId))
    ): DailyPrayerSchedule {
        val tz = TimeZone.getTimeZone(city.timezoneId)
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val offsetHours = tz.getOffset(calendar.timeInMillis) / 3_600_000.0

        val jd = julianDate(year, month, day) - city.longitude / (15.0 * 24.0)
        val d = jd - 2451545.0
        val decl = sunDeclinationDeg(d)
        val eqt = equationOfTimeHours(d)

        val dhuhrHours = fixHour(12.0 + offsetHours - city.longitude / 15.0 - eqt)
        val sunriseAngle = 0.833
        val sunriseHours = dhuhrHours - sunAngleTimeOffset(sunriseAngle, city.latitude, decl)
        val sunsetHours = dhuhrHours + sunAngleTimeOffset(sunriseAngle, city.latitude, decl)

        val fajrHours = dhuhrHours - sunAngleTimeOffset(method.fajrAngle, city.latitude, decl)

        val asrFactor = if (madhab == AsrMadhab.HANAFI) 2.0 else 1.0
        val asrAngle = -Math.toDegrees(atan(1.0 / (asrFactor + tan(Math.toRadians(abs(city.latitude - decl))))))
        val asrHours = dhuhrHours + sunAngleTimeOffset(-asrAngle, city.latitude, decl)

        val ishaHours = if (method.ishaFixedMinutes != null) {
            sunsetHours + method.ishaFixedMinutes / 60.0
        } else {
            dhuhrHours + sunAngleTimeOffset(method.ishaAngle, city.latitude, decl)
        }

        val fajrMin = toMinutes(fajrHours)
        val sunriseMin = toMinutes(sunriseHours)
        val dhuhrMin = toMinutes(dhuhrHours + (1.0 / 60.0)) // +1 min safety buffer
        val asrMin = toMinutes(asrHours)
        val maghribMin = toMinutes(sunsetHours)
        val ishaMin = toMinutes(ishaHours)

        val nightDuration = ((fajrMin + 1440) - maghribMin) % 1440
        val midnightMin = (maghribMin + nightDuration / 2) % 1440
        val lastThirdMin = (fajrMin + 1440 - nightDuration / 3) % 1440

        val weekdayAr = FormatUtils.arabicWeekday(calendar.get(Calendar.DAY_OF_WEEK))
        val gregorianDateAr = "$day ${FormatUtils.arabicGregorianMonth(month)} $year"
        val hijriDateAr = FormatUtils.formatHijriDateOffline(calendar)
        val dateKey = "$year-$month-$day"

        val items = listOf(
            PrayerTimeItem(PrayerType.FAJR, fajrMin),
            PrayerTimeItem(PrayerType.SUNRISE, sunriseMin),
            PrayerTimeItem(PrayerType.DHUHR, dhuhrMin),
            PrayerTimeItem(PrayerType.ASR, asrMin),
            PrayerTimeItem(PrayerType.MAGHRIB, maghribMin),
            PrayerTimeItem(PrayerType.ISHA, ishaMin)
        )

        return DailyPrayerSchedule(
            dateKey = dateKey,
            hijriDateAr = hijriDateAr,
            gregorianDateAr = gregorianDateAr,
            weekdayAr = weekdayAr,
            prayers = items,
            midnightMinutes = midnightMin,
            lastThirdMinutes = lastThirdMin,
            isLiveApi = false
        )
    }

    fun calculateQibla(latitude: Double, longitude: Double): QiblaInfo {
        val phi1 = Math.toRadians(latitude)
        val phi2 = Math.toRadians(KAABA_LAT)
        val dLambda = Math.toRadians(KAABA_LNG - longitude)

        val y = sin(dLambda)
        val x = cos(phi1) * tan(phi2) - sin(phi1) * cos(dLambda)
        var bearing = Math.toDegrees(atan2(y, x))
        bearing = (bearing + 360.0) % 360.0

        val dPhi = Math.toRadians(KAABA_LAT - latitude)
        val a = sin(dPhi / 2.0) * sin(dPhi / 2.0) +
            cos(phi1) * cos(phi2) * sin(dLambda / 2.0) * sin(dLambda / 2.0)
        val c = 2.0 * atan2(sqrt(a), sqrt(1.0 - a))
        val distanceKm = EARTH_RADIUS_KM * c

        return QiblaInfo(bearingFromNorthDeg = bearing, distanceKm = distanceKm)
    }

    private fun toMinutes(hours: Double): Int {
        if (hours.isNaN() || hours.isInfinite()) return 0
        val normalized = ((hours % 24.0) + 24.0) % 24.0
        return (normalized * 60.0).roundToInt() % 1440
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunDeclinationDeg(d: Double): Double {
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))
        val e = 23.439 - 0.00000036 * d
        return Math.toDegrees(asin(sinDeg(e) * sinDeg(l)))
    }

    private fun equationOfTimeHours(d: Double): Double {
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = Math.toDegrees(atan2(cosDeg(e) * sinDeg(l), cosDeg(l))) / 15.0
        return q / 15.0 - fixHour(ra)
    }

    private fun sunAngleTimeOffset(angleDeg: Double, latitudeDeg: Double, declDeg: Double): Double {
        val cosVal = (-sinDeg(angleDeg) - sinDeg(latitudeDeg) * sinDeg(declDeg)) /
            (cosDeg(latitudeDeg) * cosDeg(declDeg))
        val clamped = cosVal.coerceIn(-1.0, 1.0)
        return Math.toDegrees(acos(clamped)) / 15.0
    }

    private fun sinDeg(deg: Double) = sin(deg * PI / 180.0)
    private fun cosDeg(deg: Double) = cos(deg * PI / 180.0)
    private fun fixAngle(a: Double): Double = ((a % 360.0) + 360.0) % 360.0
    private fun fixHour(a: Double): Double = ((a % 24.0) + 24.0) % 24.0
}
