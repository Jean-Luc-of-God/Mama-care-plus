package com.example.mamacarebygroupce.models

import kotlinx.serialization.Serializable
// Finalized and Refactored by Daniel Bwala
@Serializable
data class SymptomLog(
    val id: String,
    val timestamp: Long,
    val symptoms: List<String>,
    val userDescription: String,
    val riskLevel: String // GREEN, YELLOW, RED
)
