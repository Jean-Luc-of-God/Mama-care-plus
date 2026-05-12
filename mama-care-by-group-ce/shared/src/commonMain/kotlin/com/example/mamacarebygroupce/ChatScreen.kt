package com.example.mamacarebygroupce

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Composable
fun ChatScreen(viewModel: UserViewModel, onBack: () -> Unit) {
    val user = viewModel.user
    val primaryBlue = Color(0xFF004AAD)
    val listState = rememberLazyListState()
    val uriHandler = LocalUriHandler.current
    
    var messageText by remember { mutableStateOf("") }
    
    val messages = viewModel.chatMessages

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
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
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("MamaCare AI", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = primaryBlue)
                    Text("Cloud Sync Active", 
                        fontSize = 12.sp, 
                        color = Color(0xFF00875A))
                }
                IconButton(onClick = { /* Toggle Audio */ }) {
                    Icon(Icons.Default.VolumeUp, contentDescription = "Read Aloud", tint = primaryBlue)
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
                    onSuggestionClick = { suggestion ->
                        messageText = suggestion
                    },
                    onSourceClick = { url ->
                        uriHandler.openUri(url)
                    }
                )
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
                IconButton(onClick = { /* Attachments */ }) {
                    Icon(Icons.Default.AddCircleOutline, contentDescription = "Add", tint = primaryBlue)
                }
                
                TextField(
                    value = messageText,
                    onValueChange = { messageText = it },
                    placeholder = { Text("Ask anything...") },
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
                        if (messageText.isNotBlank()) {
                            val userMsg = messageText
                            viewModel.addChatMessage(ChatMessage(userMsg, true, "10:05 AM"))
                            messageText = ""
                        }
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

@Serializable
data class Source(val name: String, val url: String)

@Serializable
data class ChatMessage(
    val text: String, 
    val isFromUser: Boolean, 
    val timestamp: String,
    val suggestions: List<String> = emptyList(),
    val sources: List<Source> = emptyList()
)

@Composable
fun ChatBubble(
    message: ChatMessage, 
    onSuggestionClick: (String) -> Unit,
    onSourceClick: (String) -> Unit
) {
    val horizontalAlignment = if (message.isFromUser) Alignment.End else Alignment.Start
    val bgColor = if (message.isFromUser) Color(0xFF004AAD) else MaterialTheme.colorScheme.surfaceVariant
    val textColor = if (message.isFromUser) Color.White else MaterialTheme.colorScheme.onSurface
    val shape = if (message.isFromUser) {
        RoundedCornerShape(16.dp, 16.dp, 2.dp, 16.dp)
    } else {
        RoundedCornerShape(16.dp, 16.dp, 16.dp, 2.dp)
    }

    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = horizontalAlignment) {
        Surface(
            color = bgColor,
            shape = shape,
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Text(
                text = message.text,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                color = textColor,
                fontSize = 14.sp
            )
        }
        
        // Sources & References
        if (message.sources.isNotEmpty()) {
            Column(
                modifier = Modifier.padding(top = 4.dp, start = 4.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text("Sources & Guides:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                message.sources.forEach { source ->
                    Row(
                        modifier = Modifier
                            .clickable { onSourceClick(source.url) }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Link, null, tint = Color(0xFF004AAD), modifier = Modifier.size(12.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = source.name,
                            color = Color(0xFF004AAD),
                            fontSize = 11.sp,
                            textDecoration = TextDecoration.Underline
                        )
                    }
                }
            }
        }
        
        // Underlined Suggestions (Auto-write to box)
        if (message.suggestions.isNotEmpty()) {
            Column(
                modifier = Modifier.padding(top = 8.dp),
                horizontalAlignment = Alignment.Start
            ) {
                message.suggestions.forEach { suggestion ->
                    Text(
                        text = suggestion,
                        color = Color(0xFF004AAD),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier
                            .clickable { onSuggestionClick(suggestion) }
                            .padding(vertical = 4.dp)
                    )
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
