package com.example.mamacarebygroupce

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
actual fun VoiceRecorderScreen(
    strings: com.example.mamacarebygroupce.data.AppStrings,
    onBack: () -> Unit, 
    onSendToChat: (String) -> Unit,
    speechApiKey: String
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Voice Recorder not yet implemented for iOS")
    }
}
