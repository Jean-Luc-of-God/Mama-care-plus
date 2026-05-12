package com.example.mamacarebygroupce.ui.screens

import androidx.compose.runtime.Composable

@Composable
expect fun rememberTextToSpeech(): TextToSpeechHelper

interface TextToSpeechHelper {
    fun speak(text: String, isKinyarwanda: Boolean)
    fun stop()
}
