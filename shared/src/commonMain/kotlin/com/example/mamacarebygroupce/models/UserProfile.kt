package com.example.mamacarebygroupce.models

import kotlinx.serialization.Serializable

@Serializable
data class UserProfile(
    val uid: String,
    val fullName: String,
    val email: String,
    val lmpDate: String,
    val country: String,
    val healthConditions: List<String> = emptyList()
)
