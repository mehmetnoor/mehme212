package com.example.data

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// ---- Aladhan Prayer Times API ----

@JsonClass(generateAdapter = true)
data class AladhanResponse(
    val code: Int? = null,
    val data: AladhanData? = null
)

@JsonClass(generateAdapter = true)
data class AladhanData(
    val timings: AladhanTimings? = null,
    val date: AladhanDateInfo? = null
)

@JsonClass(generateAdapter = true)
data class AladhanTimings(
    @Json(name = "Fajr") val fajr: String = "",
    @Json(name = "Sunrise") val sunrise: String = "",
    @Json(name = "Dhuhr") val dhuhr: String = "",
    @Json(name = "Asr") val asr: String = "",
    @Json(name = "Maghrib") val maghrib: String = "",
    @Json(name = "Isha") val isha: String = "",
    @Json(name = "Midnight") val midnight: String? = null,
    @Json(name = "Lastthird") val lastThird: String? = null
)

@JsonClass(generateAdapter = true)
data class AladhanDateInfo(
    val hijri: AladhanHijriDate? = null,
    val gregorian: AladhanGregorianDate? = null
)

@JsonClass(generateAdapter = true)
data class AladhanHijriDate(
    val day: String = "",
    val year: String = "",
    val month: AladhanMonth? = null,
    val weekday: AladhanWeekday? = null
)

@JsonClass(generateAdapter = true)
data class AladhanGregorianDate(
    val day: String = "",
    val year: String = "",
    val month: AladhanMonth? = null
)

@JsonClass(generateAdapter = true)
data class AladhanMonth(
    val number: Int = 1,
    val ar: String? = null,
    val en: String? = null
)

@JsonClass(generateAdapter = true)
data class AladhanWeekday(
    val ar: String? = null,
    val en: String? = null
)

interface AladhanApiService {
    @GET("v1/timings/{timestamp}")
    suspend fun getTimings(
        @Path("timestamp") timestampSeconds: Long,
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("method") method: Int,
        @Query("school") school: Int,
        @Query("timezonestring") timezone: String
    ): AladhanResponse
}

// ---- Open-Meteo Weather API ----

@JsonClass(generateAdapter = true)
data class OpenMeteoResponse(
    val timezone: String? = null,
    val current: OpenMeteoCurrent? = null,
    val hourly: OpenMeteoHourly? = null,
    val daily: OpenMeteoDaily? = null
)

@JsonClass(generateAdapter = true)
data class OpenMeteoCurrent(
    val time: String? = null,
    @Json(name = "temperature_2m") val temperature2m: Double = 0.0,
    @Json(name = "relative_humidity_2m") val relativeHumidity2m: Int = 0,
    @Json(name = "apparent_temperature") val apparentTemperature: Double = 0.0,
    @Json(name = "is_day") val isDay: Int = 1,
    val precipitation: Double = 0.0,
    @Json(name = "weather_code") val weatherCode: Int = 0,
    @Json(name = "pressure_msl") val pressureMsl: Double = 1013.0,
    @Json(name = "wind_speed_10m") val windSpeed10m: Double = 0.0,
    @Json(name = "wind_direction_10m") val windDirection10m: Int = 0
)

@JsonClass(generateAdapter = true)
data class OpenMeteoHourly(
    val time: List<String> = emptyList(),
    @Json(name = "temperature_2m") val temperature2m: List<Double> = emptyList(),
    @Json(name = "precipitation_probability") val precipitationProbability: List<Int?> = emptyList(),
    @Json(name = "weather_code") val weatherCode: List<Int> = emptyList(),
    @Json(name = "is_day") val isDay: List<Int> = emptyList(),
    @Json(name = "uv_index") val uvIndex: List<Double?> = emptyList(),
    val visibility: List<Double?> = emptyList()
)

@JsonClass(generateAdapter = true)
data class OpenMeteoDaily(
    val time: List<String> = emptyList(),
    @Json(name = "weather_code") val weatherCode: List<Int> = emptyList(),
    @Json(name = "temperature_2m_max") val tempMax: List<Double> = emptyList(),
    @Json(name = "temperature_2m_min") val tempMin: List<Double> = emptyList(),
    val sunrise: List<String> = emptyList(),
    val sunset: List<String> = emptyList(),
    @Json(name = "precipitation_probability_max") val precipitationProbMax: List<Int?> = emptyList()
)

interface OpenMeteoWeatherService {
    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m,apparent_temperature,is_day,precipitation,weather_code,pressure_msl,wind_speed_10m,wind_direction_10m",
        @Query("hourly") hourly: String = "temperature_2m,precipitation_probability,weather_code,is_day,uv_index,visibility",
        @Query("daily") daily: String = "weather_code,temperature_2m_max,temperature_2m_min,sunrise,sunset,precipitation_probability_max",
        @Query("timezone") timezone: String = "auto",
        @Query("forecast_days") forecastDays: Int = 7
    ): OpenMeteoResponse
}

// ---- Open-Meteo Geocoding API ----

@JsonClass(generateAdapter = true)
data class GeocodingResponse(
    val results: List<GeocodingResult>? = null
)

@JsonClass(generateAdapter = true)
data class GeocodingResult(
    val id: Long = 0L,
    val name: String = "",
    val country: String? = null,
    val admin1: String? = null,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val timezone: String? = null
)

interface OpenMeteoGeocodingService {
    @GET("v1/search")
    suspend fun searchCity(
        @Query("name") query: String,
        @Query("count") count: Int = 10,
        @Query("language") language: String = "ar",
        @Query("format") format: String = "json"
    ): GeocodingResponse
}

object NetworkClient {
    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(12, TimeUnit.SECONDS)
            .build()
    }

    private val moshi: Moshi by lazy {
        Moshi.Builder().build()
    }

    val aladhanApi: AladhanApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.aladhan.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(AladhanApiService::class.java)
    }

    val weatherApi: OpenMeteoWeatherService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(OpenMeteoWeatherService::class.java)
    }

    val geocodingApi: OpenMeteoGeocodingService by lazy {
        Retrofit.Builder()
            .baseUrl("https://geocoding-api.open-meteo.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(OpenMeteoGeocodingService::class.java)
    }
}
