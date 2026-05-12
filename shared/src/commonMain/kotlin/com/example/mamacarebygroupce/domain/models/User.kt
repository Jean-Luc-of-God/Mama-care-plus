package com.example.mamacarebygroupce.domain.models

import kotlinx.serialization.Serializable

@Serializable
data class DeviceInfo(
    val deviceId: String,
    val deviceName: String,
    val lastLogin: String,
    val isCurrent: Boolean = false
)

@Serializable
data class User(
    val fullName: String = "Guest",
    val email: String = "",
    val password: String = "",
    val phoneNumber: String = "",
    val location: String = "Unknown",
    val countryOfOrigin: String = "Unknown",
    val countryOfResidence: String = "Unknown",
    val dueDate: String = "Unknown",
    val bloodGroup: String = "Unknown",
    val pregnancyWeek: Int = 1,
    val riskLevel: String = "Low Risk",
    val lmpDate: String = "", // Used for dynamic calculations
    val healthScore: Int = 100,
    val nextVisit: String = "Not Scheduled",
    val avatarUrl: String? = null,
    val registeredDeviceId: String? = null,
    val loggedDevices: List<DeviceInfo> = emptyList()
) {
    /**
     * Returns the emergency number based on the country of residence.
     */
    fun getEmergencyNumber(): String {
        val res = countryOfResidence.trim().uppercase()
        return when (res) {
            "UK", "UNITED KINGDOM", "GB", "GREAT BRITAIN", "ENGLAND", "SCOTLAND", "WALES" -> "999"
            "USA", "UNITED STATES", "UNITED STATES OF AMERICA", "US" -> "911"
            "SOUTH AFRICA", "ZA" -> "112"
            "KENYA", "KE" -> "999"
            "NIGERIA", "NG" -> "112"
            "GHANA", "GH" -> "191"
            "INDIA", "IN" -> "112"
            "AUSTRALIA", "AU" -> "000"
            "CANADA", "CA" -> "911"
            "GERMANY", "DE" -> "112"
            "FRANCE", "FR" -> "15"
            "ITALY", "IT" -> "118"
            "SPAIN", "ES" -> "112"
            "PORTUGAL", "PT" -> "112"
            "NETHERLANDS", "NL" -> "112"
            "BELGIUM", "BE" -> "112"
            "SWEDEN", "SE" -> "112"
            "NORWAY", "NO" -> "113"
            "DENMARK", "DK" -> "112"
            "FINLAND", "FI" -> "112"
            "SWITZERLAND", "CH" -> "144"
            "AUSTRIA", "AT" -> "144"
            "POLAND", "PL" -> "999"
            "BRAZIL", "BR" -> "192"
            "MEXICO", "MX" -> "911"
            "ARGENTINA", "AR" -> "107"
            "CHINA", "CN" -> "120"
            "JAPAN", "JP" -> "119"
            "SOUTH KOREA", "KR" -> "119"
            "SINGAPORE", "SG" -> "995"
            "MALAYSIA", "MY" -> "999"
            "INDONESIA", "ID" -> "119"
            "PHILIPPINES", "PH" -> "911"
            "PAKISTAN", "PK" -> "115"
            "BANGLADESH", "BD" -> "999"
            "EGYPT", "EG" -> "123"
            "ETHIOPIA", "ET" -> "907"
            "TANZANIA", "TZ" -> "114"
            "UGANDA", "UG" -> "999"
            "RWANDA", "RW" -> "912"
            "CAMEROON", "CM" -> "15"
            "SENEGAL", "SN" -> "15"
            "IVORY COAST", "CÔTE D'IVOIRE", "CI" -> "185"
            "EUROPE", "EU" -> "112"
            else -> "112" // EU-wide default for unlisted countries
        }
    }

    /**
     * Returns a human-readable description of hospital search for the country of residence.
     * The map URL is a Google Maps search scoped to the current country.
     */
    fun getNearestHospitalInfo(): Pair<String, String> {
        val res = countryOfResidence.trim().ifBlank { "Unknown" }
        val searchQuery = "maternity+hospital+in+$res"
        val mapsUrl = "https://www.google.com/maps/search/$searchQuery"
        return Pair(mapsUrl, "Find nearest maternity hospital in $res")
    }
}

