// Finalized and Refactored by Nishimwe Diane

package com.example.mamacarebygroupce.models

import kotlinx.serialization.Serializable

@Serializable
data class HospitalLocation(
    val id: String,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val phoneNumber: String,
    val isEmergencyCenter: Boolean = true
)
