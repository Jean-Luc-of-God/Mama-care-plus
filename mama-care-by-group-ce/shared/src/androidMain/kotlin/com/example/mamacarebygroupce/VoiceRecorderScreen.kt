package com.example.mamacarebygroupce

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.os.Environment
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
actual fun VoiceRecorderScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var isRecording by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    var statusMessage by remember { mutableStateOf("Ready to record") }
    var recordings by remember { mutableStateOf(listOf<File>()) }
    var playingFile by remember { mutableStateOf("") }
    
    var hasPermission by remember { 
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) 
    }

    val refreshRecordings = {
        try {
            val folder = context.getExternalFilesDir(Environment.DIRECTORY_MUSIC)
            recordings = folder?.listFiles()
                ?.filter { it.extension == "mp3" || it.extension == "3gp" }
                ?.sortedByDescending { it.lastModified() }
                ?: emptyList()
        } catch (e: Exception) {
            statusMessage = "Error loading files"
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasPermission = isGranted
        statusMessage = if (isGranted) "✅ Permission granted" else "❌ Microphone permission denied"
    }

    LaunchedEffect(Unit) {
        if (!hasPermission) {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
        refreshRecordings()
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                recorder?.apply {
                    try { stop() } catch(e: Exception) {}
                    release()
                }
                player?.release()
            } catch (t: Throwable) {}
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("🎙️ Voice Recorder") },
                navigationIcon = {
                    IconButton(onClick = { 
                        // Defensive: only go back if NOT recording
                        if (!isRecording) onBack() 
                        else statusMessage = "⚠️ Stop recording before going back"
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!hasPermission) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                ) {
                    Text(
                        "Microphone access is required to record voice notes.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            Text(
                text = statusMessage, 
                style = MaterialTheme.typography.bodyMedium, 
                color = if (statusMessage.startsWith("❌")) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary
            )
            
            Spacer(modifier = Modifier.height(24.dp))

            Button(
                modifier = Modifier.fillMaxWidth().height(56.dp),
                enabled = hasPermission || isRecording,
                onClick = {
                    if (!isRecording) {
                        try {
                            val folder = context.getExternalFilesDir(Environment.DIRECTORY_MUSIC) ?: return@Button
                            if (!folder.exists()) folder.mkdirs()
                            val file = File(folder, "note_${System.currentTimeMillis()}.3gp")
                            
                            val newRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                MediaRecorder(context)
                            } else {
                                @Suppress("DEPRECATION")
                                MediaRecorder()
                            }

                            // Catching Throwable specifically here prevents the "Directly closing" behavior
                            try {
                                // Using DEFAULT source as it's more compatible on some emulators
                                newRecorder.setAudioSource(MediaRecorder.AudioSource.DEFAULT)
                                newRecorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
                                newRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
                                newRecorder.setOutputFile(file.absolutePath)
                                newRecorder.prepare()
                                newRecorder.start()
                                
                                recorder = newRecorder
                                isRecording = true
                                statusMessage = "🔴 Recording... Speak now"
                            } catch (t: Throwable) {
                                statusMessage = "❌ Recorder Error: ${t.localizedMessage}. Check if mic is enabled in Emulator settings."
                                try { newRecorder.release() } catch(e: Exception) {}
                            }
                        } catch (t: Throwable) {
                            statusMessage = "❌ System Error: ${t.localizedMessage}"
                        }
                    } else {
                        try {
                            recorder?.apply {
                                stop()
                                release()
                            }
                        } catch (t: Throwable) {
                        } finally {
                            recorder = null
                        }
                        isRecording = false
                        statusMessage = "✅ Recording saved successfully"
                        refreshRecordings()
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isRecording) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(if (isRecording) Icons.Default.Stop else Icons.Default.Mic, null)
                Spacer(Modifier.width(8.dp))
                Text(if (isRecording) "Stop Recording" else "Start Recording")
            }

            Spacer(modifier = Modifier.height(32.dp))
            Text("Recent Recordings", style = MaterialTheme.typography.titleMedium, modifier = Modifier.align(Alignment.Start))
            
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(recordings) { file ->
                    Card(modifier = Modifier.padding(vertical = 4.dp).fillMaxWidth()) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(file.name, style = MaterialTheme.typography.bodySmall)
                                Text("${file.length() / 1024} KB", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = {
                                try {
                                    if (isPlaying && playingFile == file.absolutePath) {
                                        player?.stop()
                                        isPlaying = false
                                    } else {
                                        player?.release()
                                        player = MediaPlayer().apply {
                                            setDataSource(file.absolutePath)
                                            prepare()
                                            start()
                                            setOnCompletionListener { 
                                                isPlaying = false 
                                                statusMessage = "Ready to record"
                                            }
                                        }
                                        isPlaying = true
                                        playingFile = file.absolutePath
                                        statusMessage = "▶️ Playing recording..."
                                    }
                                } catch(t: Throwable) { statusMessage = "❌ Playback failed" }
                            }) {
                                Text(if (isPlaying && playingFile == file.absolutePath) "⏹" else "▶️")
                            }
                            IconButton(onClick = { 
                                file.delete()
                                refreshRecordings()
                                statusMessage = "🗑 Recording deleted"
                            }) {
                                Text("🗑")
                            }
                        }
                    }
                }
            }
        }
    }
}
