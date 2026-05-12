package com.example.mamacarebygroupce.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.mamacarebygroupce.domain.models.User
import com.example.mamacarebygroupce.domain.logic.PregnancyEngine
import com.example.mamacarebygroupce.data.MamaRepository
import com.example.mamacarebygroupce.notifications.NotificationService
import com.example.mamacarebygroupce.ui.screens.ChatMessage
import com.example.mamacarebygroupce.data.GeminiContent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class UserViewModel(
    private val repository: MamaRepository? = null,
    private val notificationService: NotificationService? = null,
    val locationProvider: com.example.mamacarebygroupce.location.LocationProvider? = null
) {
    private val api = MamaApi()
    private val viewModelScope = CoroutineScope(Dispatchers.IO)

    var user by mutableStateOf(User())
        private set

    init {
        viewModelScope.launch {
            repository?.getUser()?.let {
                user = it
            }
        }
    }

    var strings by mutableStateOf<AppStrings>(AppStrings.English)
        private set

    var isDarkMode by mutableStateOf(false)
        private set

    fun toggleLanguage() {
        strings = if (strings is AppStrings.English) AppStrings.Kinyarwanda else AppStrings.English
    }

    /**
     * Updates the user's location based on the current GPS coordinates.
     */
    fun detectLocation(onResult: (String?) -> Unit) {
        locationProvider?.getCurrentCountry { country ->
            if (country != null) {
                // If country changed, we might want to prompt the user or update automatically
                onResult(country)
            } else {
                onResult(null)
            }
        }
    }

    // Security States
    var isAppLocked by mutableStateOf(false)
    var useBiometrics by mutableStateOf(true)
    var autoLockEnabled by mutableStateOf(true)
    var privacyShieldEnabled by mutableStateOf(true)
    
    // Simple in-memory storage for visit notes
    val visitNotes = mutableStateMapOf<String, String>()

    // Chat session state — persists while app is open, clears on logout
    val chatMessages = mutableStateListOf<ChatMessage>()
    val chatHistory = mutableStateListOf<GeminiContent>()

    fun isEmailAvailable(email: String): Boolean {
        return repository?.isEmailRegistered(email) == false
    }

    fun login(email: String, password: String, onResult: (Boolean) -> Unit) {
        val verifiedUser = repository?.verifyUser(email, password)
        if (verifiedUser != null) {
            user = verifiedUser
            // Schedule notifications on login to ensure they are active
            scheduleNotificationsForUser(verifiedUser)
            onResult(true)
        } else {
            onResult(false)
        }
    }

    fun updateUser(newUser: User) {
        val oldLmp = user.lmpDate
        user = newUser
        repository?.saveUser(newUser)
        
        // If LMP changed or visits are empty, recalculate and reschedule
        if (newUser.lmpDate.isNotEmpty() && (newUser.lmpDate != oldLmp || repository?.getANCVisits()?.isEmpty() == true)) {
            val visits = PregnancyEngine.calculateANCVisits(newUser.lmpDate)
            repository?.saveANCVisits(visits)
            notificationService?.scheduleANCNotifications(visits)
        }
    }

    fun scheduleNotificationsForUser(user: User) {
        if (user.lmpDate.isNotEmpty()) {
            val visits = repository?.getANCVisits() ?: PregnancyEngine.calculateANCVisits(user.lmpDate)
            if (visits.isNotEmpty()) {
                notificationService?.scheduleANCNotifications(visits)
            }
        }
    }

    fun updateRiskLevel(risk: String, isHigh: Boolean) {
        user = user.copy(riskLevel = risk)
        repository?.saveUser(user)
        if (isHigh) {
            triggerRiskFollowUp()
        }
    }

    fun triggerRiskFollowUp() {
        notificationService?.scheduleRiskFollowUp()
    }

    fun toggleDarkMode(enabled: Boolean) {
        isDarkMode = enabled
    }

    fun logout(onLogout: () -> Unit) {
        user = User()
        visitNotes.clear()
        chatMessages.clear()
        chatHistory.clear()
        isAppLocked = true
        onLogout()
    }
    
    fun saveVisitNote(visitId: String, note: String) {
        if (note.isNotBlank()) {
            visitNotes[visitId] = note
            repository?.saveVisitNote(visitId, note)
        }
    }
    
    fun getVisitNote(visitId: String): String {
        return visitNotes[visitId] ?: repository?.getVisitNote(visitId) ?: ""
    }
    
    fun lockApp() {
        if (autoLockEnabled) {
            isAppLocked = true
        }
    }
    
    fun syncWithFhir() {
        viewModelScope.launch {
            try {
                val fhirJson = api.syncUserProfile(user)
                if (fhirJson != null) {
                    println("FHIR Sync Successful: $fhirJson")
                } else {
                    println("FHIR Sync Failed")
                }
            } catch (e: Exception) {
                println("FHIR Sync Error: ${e.message}")
            }
        }
    }

    fun unlockApp() {
        isAppLocked = false
    }
}
