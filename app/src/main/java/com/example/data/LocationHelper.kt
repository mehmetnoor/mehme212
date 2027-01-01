package com.example.data

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.os.Build
import com.example.model.CityLocation
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.TimeZone
import kotlin.coroutines.resume

object LocationHelper {

    @SuppressLint("MissingPermission")
    suspend fun detectCurrentCity(context: Context): Result<CityLocation> = runCatching {
        val location = fetchCurrentLocation(context)
            ?: error("Unable to determine device location")

        val geocoded = reverseGeocodeArabic(context, location.latitude, location.longitude)
        CityLocation(
            nameAr = geocoded.first ?: "موقعي الحالي",
            countryAr = geocoded.second ?: "",
            latitude = location.latitude,
            longitude = location.longitude,
            timezoneId = TimeZone.getDefault().id,
            isGps = true
        )
    }

    @SuppressLint("MissingPermission")
    private suspend fun fetchCurrentLocation(context: Context): Location? {
        return withContext(Dispatchers.Main) {
            val client = LocationServices.getFusedLocationProviderClient(context)
            val cts = CancellationTokenSource()
            suspendCancellableCoroutine { cont ->
                cont.invokeOnCancellation { cts.cancel() }
                client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
                    .addOnSuccessListener { fresh ->
                        if (fresh != null) {
                            cont.resume(fresh)
                        } else {
                            client.lastLocation
                                .addOnSuccessListener { last -> cont.resume(last) }
                                .addOnFailureListener { cont.resume(null) }
                        }
                    }
                    .addOnFailureListener {
                        client.lastLocation
                            .addOnSuccessListener { last -> cont.resume(last) }
                            .addOnFailureListener { cont.resume(null) }
                    }
            }
        }
    }

    @Suppress("DEPRECATION")
    private suspend fun reverseGeocodeArabic(
        context: Context,
        lat: Double,
        lng: Double
    ): Pair<String?, String?> = withContext(Dispatchers.IO) {
        if (!Geocoder.isPresent()) return@withContext null to null
        runCatching {
            val geocoder = Geocoder(context, Locale("ar"))
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine { cont ->
                    geocoder.getFromLocation(lat, lng, 1) { addresses ->
                        val addr = addresses.firstOrNull()
                        val city = addr?.locality ?: addr?.subAdminArea ?: addr?.adminArea
                        val country = addr?.countryName
                        cont.resume(city to country)
                    }
                }
            } else {
                val addr = geocoder.getFromLocation(lat, lng, 1)?.firstOrNull()
                val city = addr?.locality ?: addr?.subAdminArea ?: addr?.adminArea
                val country = addr?.countryName
                city to country
            }
        }.getOrDefault(null to null)
    }
}
