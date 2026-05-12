package com.example.mamacarebygroupce.models

import kotlinx.serialization.Serializable

@Serializable
data class AppNotification(
    val id: String,
    val type: String,         // APPOINTMENT, RISK_ALERT, WEEKLY_UPDATE
    val title: String,
    val message: String,
    val sentTime: Long,
    val scheduledTime: Long = 0L,   // when to trigger the notification
    val isRead: Boolean = false,    // track if user has seen it
    val priority: String = "NORMAL" // NORMAL, HIGH, URGENT
)
