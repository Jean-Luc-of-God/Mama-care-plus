package com.example.mamacarebygroupce.location

actual class LocationProvider {
    actual fun getCurrentCountry(onResult: (String?) -> Unit) {
        onResult(null)
    }
}
