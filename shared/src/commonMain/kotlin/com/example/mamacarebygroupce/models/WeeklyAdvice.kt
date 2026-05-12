package com.example.mamacarebygroupce.models

import kotlinx.serialization.Serializable

@Serializable
data class WeeklyAdvice(
    val week: Int,
    val babySize: String,
    val physicalChanges: String,
    val nutritionTip: String,
    val warningSigns: List<String>
)
