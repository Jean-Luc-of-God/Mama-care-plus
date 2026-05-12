package com.example.mamacarebygroupce.location

/**
 * Provides device-level location data (country name) in a cross-platform way.
 * Android uses FusedLocationProvider + Geocoder.
 * iOS uses CoreLocation + CLGeocoder.
 */
expect class LocationProvider {
    /**
     * Asynchronously resolves the country name from the device's current GPS/network location.
     * Invokes [onResult] with the country name string, or null if unavailable / permission denied.
     */
    fun getCurrentCountry(onResult: (String?) -> Unit)
}
