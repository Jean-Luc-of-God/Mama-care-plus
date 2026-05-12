package com.example.mamacarebygroupce

import androidx.compose.runtime.Composable

@Composable
expect fun VoiceRecorderScreen(
    strings: com.example.mamacarebygroupce.data.AppStrings = com.example.mamacarebygroupce.data.AppStrings.English,
    onBack: () -> Unit, 
    onSendToChat: (String) -> Unit,
    speechApiKey: String = ""
)
