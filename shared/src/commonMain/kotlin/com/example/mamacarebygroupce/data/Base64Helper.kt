package com.example.mamacarebygroupce.data

import io.ktor.util.*

// Extension function to encode ByteArray to Base64 string
fun ByteArray.toBase64String(): String = this.encodeBase64()


