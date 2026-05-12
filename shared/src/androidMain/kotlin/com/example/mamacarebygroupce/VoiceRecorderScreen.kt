package com.example.mamacarebygroupce

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.util.Locale
import android.net.Uri
import android.provider.Settings
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.platform.LocalLifecycleOwner

@OptIn(ExperimentalMaterial3Api::class)
@Composable
actual fun VoiceRecorderScreen(
    strings: com.example.mamacarebygroupce.data.AppStrings,
    onBack: () -> Unit, 
    onSendToChat: (String) -> Unit,
    speechApiKey: String
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    
    var isRecording by remember { mutableStateOf(false) }
    var transcription by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf(if(strings is com.example.mamacarebygroupce.data.AppStrings.Kinyarwanda) "Ubwenge buhangano bwiteguye kumva" else "MamaCare AI is ready to listen") }
    var volumeLevel by remember { mutableStateOf(0f) }
    
    var hasPermission by remember { 
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) 
    }

    // Refresh permission status when app is resumed
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasPermission = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Using Android's built-in FREE SpeechRecognizer
    val speechRecognizer = remember(hasPermission) { 
        if (!hasPermission) null 
        else SpeechRecognizer.createSpeechRecognizer(context)
    }
    
    val recognizerIntent = remember {
        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            
            // Set language based on app settings
            val lang = if(strings is com.example.mamacarebygroupce.data.AppStrings.Kinyarwanda) "rw-RW" else "en-US"
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, lang)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, lang)
            putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, false)
            
            // Optimize for better capture
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            
            // Increase time limits to prevent cutting off the user
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 5000L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 3000L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 3000L)
        }
    }

    // Animation for pulse effect
    val animatedScale by animateFloatAsState(
        targetValue = if (isRecording) 1f + (volumeLevel / 15f).coerceIn(0f, 0.5f) else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
    )

    DisposableEffect(speechRecognizer) {
        if (speechRecognizer == null) return@DisposableEffect onDispose {}

        val listener = object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { 
                statusMessage = if(strings is com.example.mamacarebygroupce.data.AppStrings.Kinyarwanda) "Vuga..." else "Listening..." 
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {
                volumeLevel = rmsdB
            }
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { 
                isRecording = false 
                volumeLevel = 0f
            }
            override fun onError(error: Int) {
                isRecording = false
                volumeLevel = 0f
                statusMessage = when (error) {
                    SpeechRecognizer.ERROR_AUDIO -> "❌ Audio recording error"
                    SpeechRecognizer.ERROR_CLIENT -> "❌ Google App error. Please update the Google app."
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "❌ Permission denied"
                    SpeechRecognizer.ERROR_NETWORK -> "❌ No internet connection"
                    SpeechRecognizer.ERROR_NO_MATCH -> "❌ Could not understand. Please speak louder."
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "❌ No speech detected. Please try again."
                    else -> "❌ Error code: $error"
                }
            }
            override fun onResults(results: Bundle?) {
                isRecording = false
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) {
                    transcription = matches[0]
                    statusMessage = strings.transcriptionComplete
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) {
                    transcription = matches[0]
                }
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        }
        speechRecognizer.setRecognitionListener(listener)
        onDispose { 
            speechRecognizer.destroy() 
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasPermission = isGranted
        if (!isGranted) statusMessage = "❌ Microphone access denied"
    }

    LaunchedEffect(Unit) {
        if (!hasPermission) {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
        
        // Diagnostic check for emulators or missing Google App
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            statusMessage = "❌ Speech Recognition not available on this device/emulator. Please ensure Google App is installed and you are using a 'Google Play' emulator image."
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("🎙️ ${strings.recording}") },
                navigationIcon = {
                    IconButton(onClick = { if (!isRecording) onBack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = strings.back)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(20.dp))
            
            Text(
                text = if (isRecording) "🔴 ${strings.recording}..." else statusMessage, 
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = if (isRecording) Color.Red else if (statusMessage.startsWith("❌")) Color.Red else MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )

            if (!hasPermission) {
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                        context.startActivity(intent)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Grant Permission in Settings")
                }
            }
            
            Spacer(modifier = Modifier.height(40.dp))

            // Visual feedback for recording
            Box(contentAlignment = Alignment.Center) {
                if (isRecording) {
                    Surface(
                        modifier = Modifier.size(180.dp).scale(animatedScale),
                        shape = CircleShape,
                        color = Color.Red.copy(alpha = 0.1f)
                    ) {}
                }
                
                Button(
                    modifier = Modifier.size(140.dp),
                    enabled = hasPermission,
                    onClick = {
                        if (!isRecording) {
                            transcription = ""
                            try {
                                speechRecognizer?.startListening(recognizerIntent)
                                isRecording = true
                                statusMessage = "Speak now..."
                            } catch (e: Exception) {
                                statusMessage = "❌ Error starting"
                            }
                        } else {
                            speechRecognizer?.stopListening()
                            isRecording = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isRecording) Color.Red else MaterialTheme.colorScheme.primary
                    ),
                    shape = CircleShape,
                    elevation = ButtonDefaults.buttonElevation(8.dp)
                ) {
                    Icon(
                        if (isRecording) Icons.Default.Stop else Icons.Default.Mic, 
                        null, 
                        modifier = Modifier.size(60.dp)
                    )
                }
            }

            if (!isRecording && transcription.isNotEmpty()) {
                Spacer(Modifier.height(32.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(strings.reviewTranscription, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = transcription,
                            onValueChange = { transcription = it },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp)
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = { onSendToChat(transcription) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(strings.sendToAi)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
            
            Text(
                if(strings is com.example.mamacarebygroupce.data.AppStrings.Kinyarwanda) "Koresha uburyo bw'ubuntu bwa terefone kugira ngo AI ikumve." else "Using your device's free speech recognition to listen to your query.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )
        }
    }
}
