package com.example.mamacarebygroupce

import androidx.compose.runtime.*
import com.russhwolf.settings.Settings
import com.russhwolf.settings.ExperimentalSettingsApi
import com.russhwolf.settings.serialization.decodeValue
import com.russhwolf.settings.serialization.encodeValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.builtins.ListSerializer

class UserViewModel {
    private val settings: Settings = Settings()
    private val apiService = ApiService()
    private val viewModelScope = CoroutineScope(Dispatchers.Main)
    
    private val KEY_USER = "user_data"
    private val KEY_PASSWORD = "user_password" 
    private val KEY_DARK_MODE = "dark_mode"
    private val KEY_VISIT_NOTES = "visit_notes"
    private val KEY_USE_BIOMETRICS = "use_biometrics"
    private val KEY_AUTO_LOCK = "auto_lock"
    private val KEY_PRIVACY_SHIELD = "privacy_shield"
    private val KEY_CHAT_MESSAGES = "chat_messages"
    private val KEY_ARCHIVED_DATA = "archived_data_for_ai"

    var user by mutableStateOf(loadUser())
        private set

    var isDarkMode by mutableStateOf(settings.getBoolean(KEY_DARK_MODE, false))
        private set

    // Security States
    var isAppLocked by mutableStateOf(false)
    
    var useBiometrics by mutableStateOf(settings.getBoolean(KEY_USE_BIOMETRICS, true))
        private set

    fun updateUseBiometrics(value: Boolean) {
        useBiometrics = value
        settings.putBoolean(KEY_USE_BIOMETRICS, value)
    }
        
    var autoLockEnabled by mutableStateOf(settings.getBoolean(KEY_AUTO_LOCK, true))
        private set

    fun updateAutoLockEnabled(value: Boolean) {
        autoLockEnabled = value
        settings.putBoolean(KEY_AUTO_LOCK, value)
    }
        
    var privacyShieldEnabled by mutableStateOf(settings.getBoolean(KEY_PRIVACY_SHIELD, true))
        private set

    fun updatePrivacyShieldEnabled(value: Boolean) {
        privacyShieldEnabled = value
        settings.putBoolean(KEY_PRIVACY_SHIELD, value)
    }
    
    // visit notes
    val visitNotes = mutableStateMapOf<String, String>().apply {
        putAll(loadVisitNotes())
    }

    // Chat History
    private val _chatMessages = mutableStateListOf<ChatMessage>().apply {
        addAll(loadChatMessages())
    }
    val chatMessages: List<ChatMessage> get() = _chatMessages

    @OptIn(ExperimentalSerializationApi::class, ExperimentalSettingsApi::class)
    private fun loadUser(): User {
        return try {
            settings.decodeValue(User.serializer(), KEY_USER, User())
        } catch (e: Exception) {
            User()
        }
    }

    @OptIn(ExperimentalSerializationApi::class, ExperimentalSettingsApi::class)
    fun updateUser(newUser: User) {
        archiveData("USER_UPDATE", "Old: $user, New: $newUser")
        user = newUser
        settings.encodeValue(User.serializer(), KEY_USER, newUser)
        syncWithBackend()
    }

    private fun syncWithBackend() {
        viewModelScope.launch {
            apiService.syncUserData(user)
        }
    }

    // Simple authentication logic
    @OptIn(ExperimentalSerializationApi::class, ExperimentalSettingsApi::class)
    fun signup(newUser: User, pass: String) {
        archiveData("SIGNUP", "User signed up: ${newUser.email}")
        settings.putString(KEY_PASSWORD, pass)
        updateUser(newUser)
    }

    fun login(email: String, pass: String): Boolean {
        val storedPassword = settings.getString(KEY_PASSWORD, "")
        val storedEmail = user.email
        
        return if (email == storedEmail && pass == storedPassword) {
            archiveData("LOGIN", "User logged in: $email")
            syncWithBackend() // Sync on login
            true
        } else {
            archiveData("LOGIN_FAILED", "Failed login attempt for: $email")
            false
        }
    }

    fun toggleDarkMode(enabled: Boolean) {
        isDarkMode = enabled
        settings.putBoolean(KEY_DARK_MODE, enabled)
    }

    fun logout(onLogout: () -> Unit) {
        archiveData("LOGOUT", "User logged out. Session ended.")
        // Clear sensitive data
        visitNotes.clear()
        settings.remove(KEY_VISIT_NOTES)
        _chatMessages.clear()
        settings.remove(KEY_CHAT_MESSAGES)
        
        isAppLocked = true
        onLogout()
    }
    
    fun saveVisitNote(visitId: String, note: String) {
        if (note.isNotBlank()) {
            visitNotes[visitId] = note
            saveVisitNotes()
            archiveData("VISIT_NOTE_SAVE", "VisitId: $visitId, Note: $note")
        }
    }

    fun clearVisitNote(visitId: String) {
        val oldNote = visitNotes[visitId]
        if (oldNote != null) {
            archiveData("VISIT_NOTE_DELETE", "VisitId: $visitId, DeletedNote: $oldNote")
            visitNotes.remove(visitId)
            saveVisitNotes()
        }
    }
    
    private fun loadVisitNotes(): Map<String, String> {
        val raw = settings.getString(KEY_VISIT_NOTES, "")
        if (raw.isBlank()) return emptyMap()
        return raw.split("|||").associate {
            val parts = it.split(":::")
            if (parts.size == 2) parts[0] to parts[1] else "" to ""
        }.filter { it.key.isNotBlank() }
    }

    private fun saveVisitNotes() {
        val serialized = visitNotes.entries.joinToString("|||") { "${it.key}:::${it.value}" }
        settings.putString(KEY_VISIT_NOTES, serialized)
    }

    fun getVisitNote(visitId: String): String {
        return visitNotes[visitId] ?: ""
    }

    @OptIn(ExperimentalSerializationApi::class, ExperimentalSettingsApi::class)
    private fun loadChatMessages(): List<ChatMessage> {
        return try {
            settings.decodeValue(ListSerializer(ChatMessage.serializer()), KEY_CHAT_MESSAGES, emptyList())
        } catch (e: Exception) {
            listOf(
                ChatMessage(
                    "Hello ${user.fullName.split(" ")[0]}! I'm your MamaCare AI. How can I assist you today?", 
                    false, 
                    "10:00 AM",
                    suggestions = listOf("Summarize my progress", "What should I eat today?", "Check my risk level")
                )
            )
        }
    }

    @OptIn(ExperimentalSerializationApi::class, ExperimentalSettingsApi::class)
    fun addChatMessage(message: ChatMessage) {
        _chatMessages.add(message)
        settings.encodeValue(ListSerializer(ChatMessage.serializer()), KEY_CHAT_MESSAGES, _chatMessages.toList())
        archiveData("CHAT_MESSAGE", "FromUser: ${message.isFromUser}, Text: ${message.text}")
        
        if (message.isFromUser) {
            fetchAiResponse(message.text)
        }
    }

    private fun fetchAiResponse(userMessage: String) {
        viewModelScope.launch {
            val context = "User: ${user.fullName}, Week: ${user.pregnancyWeek}, Risk: ${user.riskLevel}"
            val reply = apiService.getAiReply(userMessage, context)
            addChatMessage(ChatMessage(reply, false, "Now"))
        }
    }
    
    fun lockApp() {
        if (autoLockEnabled) {
            isAppLocked = true
        }
    }
    
    fun unlockApp() {
        isAppLocked = false
    }

    private fun archiveData(type: String, data: String) {
        val timestamp = kotlinx.datetime.Clock.System.now().toString()
        val archiveEntry = "[$timestamp] TYPE: $type | DATA: $data"
        
        val currentArchive = settings.getString(KEY_ARCHIVED_DATA, "")
        val updatedArchive = if (currentArchive.isEmpty()) archiveEntry else "$currentArchive\n---\n$archiveEntry"
        
        settings.putString(KEY_ARCHIVED_DATA, updatedArchive)
        
        // Sync archive to backend
        viewModelScope.launch {
            apiService.syncUserData(user) // Or a specific archive endpoint
        }
    }

    fun getPlatformArchive(): String {
        return settings.getString(KEY_ARCHIVED_DATA, "No data archived yet.")
    }
}
