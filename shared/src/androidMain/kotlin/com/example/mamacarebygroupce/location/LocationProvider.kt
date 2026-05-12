package com.example.mamacarebygroupce.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Build
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import java.util.Locale
import android.annotation.SuppressLint

actual class LocationProvider(private val context: Context) {
    @SuppressLint("MissingPermission")
    actual fun getCurrentCountry(onResult: (String?) -> Unit) {
        val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED

        if (!hasCoarse && !hasFine) {
            onResult(null)
            return
        }

        val client = LocationServices.getFusedLocationProviderClient(context)
        val cts = CancellationTokenSource()

        client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
            .addOnSuccessListener { location ->
                if (location == null) {
                    onResult(null)
                    return@addOnSuccessListener
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    Geocoder(context, Locale.getDefault()).getFromLocation(
                        location.latitude, location.longitude, 1
                    ) { addresses ->
                        onResult(addresses.firstOrNull()?.countryName)
                    }
                } else {
                    // Using Kotlin's idiomatic thread creation
                    kotlin.concurrent.thread {
                        try {
                            @Suppress("DEPRECATION")
                            val addresses = Geocoder(context, Locale.getDefault())
                                .getFromLocation(location.latitude, location.longitude, 1)
                            onResult(addresses?.firstOrNull()?.countryName)
                        } catch (e: Exception) {
                            onResult(null)
                        }
                    }
                }
            }
            .addOnFailureListener { onResult(null) }
    }
}
