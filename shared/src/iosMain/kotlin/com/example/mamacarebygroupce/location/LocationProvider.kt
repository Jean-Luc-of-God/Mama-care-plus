package com.example.mamacarebygroupce.location

/**
 * iOS stub — country detection via CoreLocation/CLGeocoder can be wired up here later.
 * For now returns null (no-op) so iOS builds don't break.
 */
actual class LocationProvider {
    actual fun getCurrentCountry(onResult: (String?) -> Unit) {
        onResult(null)
    }
}
