package com.example.mamacarebygroupce.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.mamacarebygroupce.domain.models.User
import com.example.mamacarebygroupce.data.AppStrings
import com.example.mamacarebygroupce.data.GeminiContent
import com.example.mamacarebygroupce.data.GeminiPart
import com.example.mamacarebygroupce.data.GeminiService
import com.example.mamacarebygroupce.data.UserViewModel
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@Composable
fun ChatScreen(
    user: User?, 
    strings: AppStrings = AppStrings.English,
    onBack: () -> Unit, 
    geminiApiKey: String = "", 
    viewModel: UserViewModel,
    initialMessage: String? = null
) {
    val primaryBlue = Color(0xFF004AAD)
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val uriHandler = LocalUriHandler.current

    val geminiService = remember(geminiApiKey) { 
        GeminiService(geminiApiKey.trim().removeSurrounding("\"").removeSurrounding("'")) 
    }

    val ttsHelper = rememberTextToSpeech()
    var isSpeaking by remember { mutableStateOf(false) }

    // Use viewModel state so chat persists across navigation
    val messages = viewModel.chatMessages
    val conversationHistory = viewModel.chatHistory

    var messageText by remember { mutableStateOf("") }
    var isTyping by remember { mutableStateOf(false) }

    fun currentTime(): String {
        val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        val h = now.hour
        val m = now.minute.toString().padStart(2, '0')
        val ampm = if (h < 12) "AM" else "PM"
        val hour = if (h % 12 == 0) 12 else h % 12
        return "$hour:$m $ampm"
    }

    fun sendMessage(userMessage: String) {
        if (userMessage.isBlank()) return
        if (messages.any { it.text == userMessage && it.isFromUser }) return
        
        messages.add(ChatMessage(userMessage, true, currentTime(), null))
        conversationHistory.add(GeminiContent("user", listOf(GeminiPart(userMessage))))

        scope.launch {
            isTyping = true
            val (responseText, riskTag) = geminiService.sendMessage(
                user = user ?: User(),
                conversationHistory = conversationHistory.toList()
            )
            conversationHistory.add(GeminiContent("model", listOf(GeminiPart(responseText))))
            messages.add(ChatMessage(responseText, false, currentTime(), riskTag))
            isTyping = false
        }
    }

    // Logic to handle "system resending answer" for voice reports or initial messages
    LaunchedEffect(initialMessage) {
        if (initialMessage != null && messages.none { it.text == initialMessage }) {
            sendMessage(initialMessage)
        } else if (messages.isEmpty()) {
            val greeting = if (user != null) {
                if (strings is AppStrings.Kinyarwanda) 
                    "Muraho ${user.fullName}! 💙 Ndi muganga wawe wo muri MamaCare. Uri mu cyumweru cya ${user.pregnancyWeek} cy'isama — umeze ute uyu munsi?"
                else 
                    "Hello ${user.fullName}! 💙 I'm your MamaCare clinical assistant. You're ${user.pregnancyWeek} weeks along — how are you feeling today?"
            } else {
                if (strings is AppStrings.Kinyarwanda)
                    "Muraho! 💙 Ndi muganga wawe wo muri MamaCare. Umeze ute uyu munsi?"
                else
                    "Hello! 💙 I'm your MamaCare AI clinical assistant. How are you feeling today?"
            }
            messages.add(ChatMessage(greeting, false, currentTime(), null))
        }
    }

    LaunchedEffect(messages.size, isTyping) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1 + (if (isTyping) 1 else 0))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("MamaCare AI", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = primaryBlue)    
                    Text(
                        if (isTyping) strings.typing else strings.onlinePoweredBy,
                        fontSize = 12.sp,
                        color = if (isTyping) primaryBlue else Color(0xFF00875A)
                    )
                }
                IconButton(onClick = { 
                    if (isSpeaking) {
                        ttsHelper.stop()
                        isSpeaking = false
                    } else {
                        val lastAiMessage = messages.lastOrNull { !it.isFromUser }?.text
                        if (lastAiMessage != null) {
                            ttsHelper.speak(lastAiMessage, strings is AppStrings.Kinyarwanda)
                            isSpeaking = true
                        }
                    }
                }) {
                    Icon(
                        if (isSpeaking) Icons.Default.VolumeOff else Icons.Default.VolumeUp, 
                        contentDescription = "Read Aloud", 
                        tint = primaryBlue
                    )
                }
            }
        }

        // Chat Messages
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages) { message ->
                ChatBubble(
                    message = message,
                    strings = strings,
                    onCallEmergency = { uriHandler.openUri("tel:${user?.getEmergencyNumber() ?: "911"}") },     
                    onOpenMap = { uriHandler.openUri("geo:0,0?q=emergency+hospital") }
                )
            }
            if (isTyping) {
                item { TypingIndicator(strings) }
            }
        }

        // Input Area
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .imePadding(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = messageText,
                    onValueChange = { messageText = it },
                    placeholder = { Text(strings.askAnything) },
                    modifier = Modifier.weight(1f),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    shape = RoundedCornerShape(24.dp)
                )
                Spacer(Modifier.width(8.dp))
                FloatingActionButton(
                    onClick = {
                        val text = messageText.trim()
                        messageText = ""
                        sendMessage(text)
                    },
                    containerColor = primaryBlue,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

data class ChatMessage(
    val text: String,
    val isFromUser: Boolean,
    val timestamp: String,
    val riskTag: String? = null
)

@Composable
fun TypingIndicator(strings: AppStrings) {
    Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(16.dp, 16.dp, 16.dp, 2.dp)
        ) {
            Text(
                strings.aiThinking,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    }
}

@Composable
fun ChatBubble(
    message: ChatMessage,
    strings: AppStrings,
    onCallEmergency: () -> Unit,
    onOpenMap: () -> Unit
) {
    val primaryBlue = Color(0xFF004AAD)
    val isUser = message.isFromUser
    val horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    val bgColor = if (isUser) primaryBlue else MaterialTheme.colorScheme.surfaceVariant
    val textColor = if (isUser) Color.White else MaterialTheme.colorScheme.onSurface
    val shape = if (isUser)
        RoundedCornerShape(16.dp, 16.dp, 2.dp, 16.dp)
    else
        RoundedCornerShape(16.dp, 16.dp, 16.dp, 2.dp)

    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = horizontalAlignment) {
        // Risk badge (AI messages only)
        if (!isUser && message.riskTag != null) {
            val badgeInfo: Triple<Color, String, String> = when (message.riskTag) {
                "HIGH"   -> Triple(Color(0xFFD32F2F), strings.highRisk, "🔴")
                "MEDIUM" -> Triple(Color(0xFFFFB300), strings.mediumRisk, "🟠")
                else     -> Triple(Color(0xFF00875A), strings.lowRisk, "🟢")
            }
            val badgeColor = badgeInfo.first
            val badgeLabel = badgeInfo.second
            val badgeEmoji = badgeInfo.third
            
            Surface(
                color = badgeColor.copy(alpha = 0.12f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.padding(bottom = 4.dp)
            ) {
                Text(
                    "$badgeEmoji $badgeLabel",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = badgeColor
                )
            }
        }

        // Message bubble — border only for HIGH risk
        Surface(
            color = bgColor,
            shape = shape,
            modifier = Modifier
                .widthIn(max = 280.dp)
                .then(
                    if (message.riskTag == "HIGH" && !isUser)
                        Modifier.border(2.dp, Color(0xFFD32F2F), shape)
                    else Modifier
                )
        ) {
            Text(
                text = message.text,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                color = textColor,
                fontSize = 14.sp
            )
        }

        // Emergency actions for HIGH risk AI messages
        if (!isUser && message.riskTag == "HIGH") {
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onCallEmergency,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Phone, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.callEmergency, fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = onOpenMap,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD32F2F))
                ) {
                    Icon(Icons.Default.Place, null, tint = Color(0xFFD32F2F), modifier = Modifier.size(16.dp))  
                    Spacer(Modifier.width(4.dp))
                    Text(strings.searchHospital, fontSize = 12.sp, color = Color(0xFFD32F2F))
                }
            }
        }

        Text(
            text = message.timestamp,
            fontSize = 10.sp,
            color = Color.Gray,
            modifier = Modifier.padding(top = 4.dp, start = 4.dp, end = 4.dp)
        )
    }
}
