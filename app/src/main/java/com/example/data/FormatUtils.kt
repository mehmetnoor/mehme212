package com.example.data

import android.os.Build
import com.example.model.PrayerType
import com.example.model.TempUnit
import com.example.model.WeatherCategory
import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField
import java.util.Calendar
import kotlin.math.floor
import kotlin.math.roundToInt

object FormatUtils {

    private val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

    private val hijriMonthsAr = arrayOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    private val gregorianMonthsAr = arrayOf(
        "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
        "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
    )

    private val weekdaysAr = mapOf(
        Calendar.SUNDAY to "الأحد",
        Calendar.MONDAY to "الإثنين",
        Calendar.TUESDAY to "الثلاثاء",
        Calendar.WEDNESDAY to "الأربعاء",
        Calendar.THURSDAY to "الخميس",
        Calendar.FRIDAY to "الجمعة",
        Calendar.SATURDAY to "السبت"
    )

    fun localizeDigits(input: String, useArabicDigits: Boolean): String {
        if (!useArabicDigits) return input
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(arabicDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatMinutes(
        minutesFromMidnight: Int,
        is24Hour: Boolean,
        useArabicDigits: Boolean,
        includePeriod: Boolean = true
    ): String {
        val normalized = ((minutesFromMidnight % 1440) + 1440) % 1440
        val h24 = normalized / 60
        val m = normalized % 60
        return if (is24Hour) {
            val raw = "%02d:%02d".format(h24, m)
            localizeDigits(raw, useArabicDigits)
        } else {
            val period = if (h24 < 12) "ص" else "م"
            val h12 = when {
                h24 == 0 -> 12
                h24 > 12 -> h24 - 12
                else -> h24
            }
            val raw = "%d:%02d".format(h12, m)
            val num = localizeDigits(raw, useArabicDigits)
            if (includePeriod) "$num $period" else num
        }
    }

    fun formatCountdown(totalSeconds: Long, useArabicDigits: Boolean): String {
        val safe = totalSeconds.coerceAtLeast(0L)
        val hours = safe / 3600
        val minutes = (safe % 3600) / 60
        val seconds = safe % 60
        val raw = "%02d:%02d:%02d".format(hours, minutes, seconds)
        return localizeDigits(raw, useArabicDigits)
    }

    fun formatTemp(
        celsius: Double,
        unit: TempUnit,
        useArabicDigits: Boolean,
        showUnit: Boolean = true
    ): String {
        val value = if (unit == TempUnit.FAHRENHEIT) (celsius * 9.0 / 5.0 + 32.0) else celsius
        val rounded = value.roundToInt()
        val raw = if (showUnit) "$rounded°" else "$rounded"
        return localizeDigits(raw, useArabicDigits)
    }

    fun formatWindSpeed(kmh: Double, useArabicDigits: Boolean): String {
        val raw = "${kmh.roundToInt()}"
        return "${localizeDigits(raw, useArabicDigits)} كم/س"
    }

    fun arabicWindDirection(deg: Int): String {
        val d = ((deg % 360) + 360) % 360
        return when (d) {
            in 338..360, in 0..22 -> "شمالية"
            in 23..67 -> "شمالية شرقية"
            in 68..112 -> "شرقية"
            in 113..157 -> "جنوبية شرقية"
            in 158..202 -> "جنوبية"
            in 203..247 -> "جنوبية غربية"
            in 248..292 -> "غربية"
            else -> "شمالية غربية"
        }
    }

    fun arabicWeekday(dayOfWeek: Int): String = weekdaysAr[dayOfWeek] ?: ""

    fun arabicGregorianMonth(month1To12: Int): String =
        gregorianMonthsAr.getOrElse(month1To12 - 1) { "" }

    fun arabicHijriMonth(month1To12: Int): String =
        hijriMonthsAr.getOrElse(month1To12 - 1) { "" }

    fun formatHijriDateOffline(calendar: Calendar): String {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val localDate = LocalDate.of(
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH) + 1,
                    calendar.get(Calendar.DAY_OF_MONTH)
                )
                val hijri = HijrahDate.from(localDate)
                val d = hijri.get(ChronoField.DAY_OF_MONTH)
                val m = hijri.get(ChronoField.MONTH_OF_YEAR)
                val y = hijri.get(ChronoField.YEAR_OF_ERA)
                "$d ${arabicHijriMonth(m)} $y هـ"
            } else {
                tabularHijriString(
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH) + 1,
                    calendar.get(Calendar.DAY_OF_MONTH)
                )
            }
        } catch (_: Exception) {
            tabularHijriString(
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH) + 1,
                calendar.get(Calendar.DAY_OF_MONTH)
            )
        }
    }

    private fun tabularHijriString(y: Int, m: Int, d: Int): String {
        val jd = floor((1461 * (y + 4800 + (m - 14) / 12)) / 4.0) +
            floor((367 * (m - 2 - 12 * ((m - 14) / 12))) / 12.0) -
            floor((3 * ((y + 4900 + (m - 14) / 12) / 100)) / 4.0) + d - 32075
        val l = jd.toLong() - 1948440L + 10632L
        val n = (l - 1) / 10631L
        val l2 = l - 10631L * n + 354L
        val j = ((10985L - l2) / 5316L) * ((50L * l2) / 17719L) +
            (l2 / 5670L) * ((43L * l2) / 15238L)
        val l3 = l2 - ((30L - j) / 15L) * ((17719L * j) / 50L) -
            (j / 16L) * ((15238L * j) / 43L) + 29L
        val hm = ((24L * l3) / 709L).toInt()
        val hd = (l3 - (709L * hm) / 24L).toInt()
        val hy = (30L * n + j - 30L).toInt()
        return "$hd ${arabicHijriMonth(hm)} $hy هـ"
    }

    fun wmoToArabic(code: Int, isDay: Boolean): Pair<String, WeatherCategory> {
        return when (code) {
            0 -> (if (isDay) "صافٍ ومشمس" else "سماء صافية") to WeatherCategory.CLEAR
            1 -> (if (isDay) "غالباً صافٍ" else "صافٍ جزئياً") to WeatherCategory.CLEAR
            2 -> "غائم جزئياً" to WeatherCategory.PARTLY_CLOUDY
            3 -> "غائم كلياً" to WeatherCategory.CLOUDY
            45, 48 -> "ضبابي" to WeatherCategory.FOG
            51, 53, 55 -> "رذاذ خفيف" to WeatherCategory.DRIZZLE
            56, 57 -> "رذاذ متجمد" to WeatherCategory.DRIZZLE
            61 -> "أمطار خفيفة" to WeatherCategory.RAIN
            63 -> "أمطار متوسطة" to WeatherCategory.RAIN
            65 -> "أمطار غزيرة" to WeatherCategory.RAIN
            66, 67 -> "أمطار متجمدة" to WeatherCategory.RAIN
            71, 73, 75, 77 -> "ثلوج" to WeatherCategory.SNOW
            80, 81, 82 -> "زخات مطرية" to WeatherCategory.RAIN
            85, 86 -> "زخات ثلجية" to WeatherCategory.SNOW
            95, 96, 99 -> "عاصفة رعدية" to WeatherCategory.STORM
            else -> "معتدل" to WeatherCategory.PARTLY_CLOUDY
        }
    }

    fun reflectionForPeriod(prayer: PrayerType): Pair<String, String> {
        return when (prayer) {
            PrayerType.FAJR -> "أصبحنا وأصبح الملك لله، والحمد لله لا إله إلا هو" to "أذكار الصباح"
            PrayerType.SUNRISE -> "اللهم إني أسألك علماً نافعاً ورزقاً طيباً وعملاً متقبلاً" to "دعاء الضحى"
            PrayerType.DHUHR -> "ألا بذكر الله تطمئن القلوب" to "سورة الرعد • ٢٨"
            PrayerType.ASR -> "حافظوا على الصلوات والصلاة الوسطى وقوموا لله قانتين" to "سورة البقرة • ٢٣٨"
            PrayerType.MAGHRIB -> "أمسينا وأمسى الملك لله، والحمد لله، اللهم بك أمسينا" to "أذكار المساء"
            PrayerType.ISHA -> "اللهم قني عذابك يوم تبعث عبادك، وتقبل مني صلاتي" to "هدوء الليل"
        }
    }

    fun uvLabelAr(uv: Double): String = when {
        uv < 3 -> "منخفض"
        uv < 6 -> "متوسط"
        uv < 8 -> "مرتفع"
        uv < 11 -> "مرتفع جداً"
        else -> "شديد"
    }

    fun parseApiTimeToMinutes(raw: String): Int? {
        val clean = raw.trim().substringBefore(" ")
        val parts = clean.split(":")
        if (parts.size < 2) return null
        val h = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        return ((h % 24) * 60 + (m % 60))
    }

    fun parseIsoHourToLabel(iso: String, is24Hour: Boolean, useArabicDigits: Boolean): String {
        val timePart = iso.substringAfter("T", "")
        val hour = timePart.substringBefore(":").toIntOrNull() ?: 0
        return formatMinutes(hour * 60, is24Hour, useArabicDigits, includePeriod = true)
            .replace(":00", "")
    }
}
