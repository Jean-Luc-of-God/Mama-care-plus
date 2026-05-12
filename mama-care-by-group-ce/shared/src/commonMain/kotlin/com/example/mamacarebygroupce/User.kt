package com.example.mamacarebygroupce

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val fullName: String = "Sarah Johnson",
    val email: String = "sarah.j@example.com",
    val phoneNumber: String = "+1 234 567 890",
    val pregnancyWeek: Int = 24,
    val dueDate: String = "Feb 12, 2025",
    val healthScore: Int = 100,
    val nextVisit: String = "Oct 25, 2024",
    val riskLevel: String = "Low Risk",
    val bloodGroup: String = "O+",
    val height: String = "165 cm",
    val currentWeight: String = "68 kg",
    val lmp: String = "May 08, 2024",
    val country: String = "United States",
    val location: String = "New York, USA",
    val hospital: String = "City General Hospital",
    val emergencyNumber: String = "911"
)
