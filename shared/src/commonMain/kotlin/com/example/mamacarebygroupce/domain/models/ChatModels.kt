package com.example.mamacarebygroupce.domain.models

import kotlinx.serialization.Serializable

@Serializable
data class ChatRequest(val message: String, val context: String? = null)

@Serializable
data class ChatResponse(val reply: String)

@Serializable
data class UserSyncDto(
    val fullName: String,
    val email: String,
    val phoneNumber: String,
    val location: String,
    val dueDate: String,
    val bloodGroup: String,
    val pregnancyWeek: Int,
    val riskLevel: String
)
