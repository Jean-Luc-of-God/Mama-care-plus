package com.example.mamacarebygroupce.ui.screens

import android.speech.tts.TextToSpeech
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import java.util.*

@Composable
actual fun rememberTextToSpeech(): TextToSpeechHelper {
    val context = LocalContext.current
    val tts = remember {
        var textToSpeech: TextToSpeech? = null
        textToSpeech = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                // Initialized
            }
        }
        textToSpeech
    }

    DisposableEffect(Unit) {
        onDispose {
            tts?.stop()
            tts?.shutdown()
        }
    }

    return remember(tts) {
        object : TextToSpeechHelper {
            override fun speak(text: String, isKinyarwanda: Boolean) {
                tts?.let {
                    if (isKinyarwanda) {
                        // Kinyarwanda is often not supported natively, 
                        // but we'll try setting the locale or falling back to English
                        val locale = Locale("rw", "RW")
                        val result = it.setLanguage(locale)
                        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                            it.language = Locale.UK
                        }
                    } else {
                        it.language = Locale.UK
                    }
                    it.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
                }
            }

            override fun stop() {
                tts?.stop()
            }
        }
    }
}
