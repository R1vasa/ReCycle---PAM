package com.example.recycle.core.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import androidx.annotation.RequiresPermission
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

private const val LOCATION_TIMEOUT_MILLIS = 20_000L
private const val EARTH_RADIUS_KM = 6371.0088

@SuppressLint("MissingPermission")
@RequiresPermission(anyOf = [Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION])
suspend fun getCurrentLocation(context: Context): Location? = withTimeoutOrNull(LOCATION_TIMEOUT_MILLIS) {
    val client = LocationServices.getFusedLocationProviderClient(context.applicationContext)

    suspendCancellableCoroutine { continuation ->
        val cancellationTokenSource = CancellationTokenSource()
        continuation.invokeOnCancellation { cancellationTokenSource.cancel() }

        client.getCurrentLocation(
            Priority.PRIORITY_BALANCED_POWER_ACCURACY,
            cancellationTokenSource.token
        ).addOnSuccessListener { location ->
            if (continuation.isActive) continuation.resume(location)
        }.addOnFailureListener { error ->
            if (continuation.isActive) continuation.resumeWithException(error)
        }
    }
}

fun distanceInKilometers(
    startLatitude: Double,
    startLongitude: Double,
    endLatitude: Double,
    endLongitude: Double
): Double {
    val latitudeDelta = Math.toRadians(endLatitude - startLatitude)
    val longitudeDelta = Math.toRadians(endLongitude - startLongitude)
    val startLatitudeRadians = Math.toRadians(startLatitude)
    val endLatitudeRadians = Math.toRadians(endLatitude)

    val haversine = kotlin.math.sin(latitudeDelta / 2).let { it * it } +
        kotlin.math.cos(startLatitudeRadians) * kotlin.math.cos(endLatitudeRadians) *
        kotlin.math.sin(longitudeDelta / 2).let { it * it }

    return 2 * EARTH_RADIUS_KM * kotlin.math.asin(kotlin.math.sqrt(haversine.coerceIn(0.0, 1.0)))
}
