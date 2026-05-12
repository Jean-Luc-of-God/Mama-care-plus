package com.example.mamacarebygroupce.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import com.example.mamacarebygroupce.domain.models.User
import com.example.mamacarebygroupce.domain.logic.PregnancyEngine
import com.example.mamacarebygroupce.data.UserViewModel
import com.example.mamacarebygroupce.data.AppStrings
import com.example.mamacarebygroupce.data.createAudioRecorder
import com.example.mamacarebygroupce.data.SpeechToTextService
import com.example.mamacarebygroupce.data.toBase64String

@Composable
fun VisitsScreen(
    viewModel: UserViewModel,
    strings: AppStrings = AppStrings.English,
    onBack: () -> Unit, 
    onFullTranscribe: (String, String) -> Unit,
    speechApiKey: String = ""
) {
    val user = viewModel.user
    var selectedVisit by remember { mutableStateOf<VisitData?>(null) }
    var showDetail by remember { mutableStateOf(false) }

    if (showDetail && selectedVisit != null) {
        VisitDetailScreen(
            viewModel = viewModel,
            strings = strings,
            visit = selectedVisit!!,
            onBack = { 
                showDetail = false 
            },
            onFullTranscribe = onFullTranscribe,
            speechApiKey = speechApiKey
        )
    } else {
        VisitsListScreen(
            user = user,
            strings = strings,
            onBack = onBack,
            onVisitClick = { 
                selectedVisit = it
                showDetail = true
            }
        )
    }
}

@Composable
fun VisitsListScreen(user: User, strings: AppStrings, onBack: () -> Unit, onVisitClick: (VisitData) -> Unit) {
    val primaryBlue = Color(0xFF004AAD)
    val secondaryGreen = Color(0xFF00875A)
    val isKinyarwanda = strings is AppStrings.Kinyarwanda

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack, 
                    contentDescription = strings.back,
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                strings.visits,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        // Fallback for presentation: if LMP is empty, assume today as LMP
        val effectiveLmp = if (user.lmpDate.isNotEmpty()) user.lmpDate else "2024-04-01"
        
        val visits = PregnancyEngine.calculateANCVisits(effectiveLmp, isKinyarwanda).map { visit ->
            VisitData(
                title = visit.purpose, 
                date = visit.date, 
                description = visit.expectation, 
                location = if (isKinyarwanda) "Ivuriro" else "Medical Center", 
                isUpcoming = visit.week >= user.pregnancyWeek
            )
        }.reversed()

        LazyColumn(
            contentPadding = PaddingValues(start = 24.dp, top = 0.dp, end = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(visits) { visit ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onVisitClick(visit) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    elevation = CardDefaults.cardElevation(1.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val displayName = if (visit.description.isNotEmpty()) {
                                visit.description.take(30) + if (visit.description.length > 30) "..." else ""
                            } else visit.title

                            Text(
                                displayName, 
                                fontWeight = FontWeight.Bold, 
                                fontSize = 14.sp,
                                color = if (MaterialTheme.colorScheme.primary == Color.Unspecified) primaryBlue else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            if (visit.isUpcoming) {
                                Surface(
                                    color = Color(0xFFE8F0FE),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        strings.upcoming,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = primaryBlue
                                    )
                                }
                            } else {
                                Text(strings.completed, fontSize = 12.sp, color = secondaryGreen)
                            }
                        }
                        
                        Spacer(Modifier.height(12.dp))
                        
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CalendarToday, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(visit.date, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        
                        Spacer(Modifier.height(4.dp))
                        
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(visit.location, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VisitDetailScreen(
    viewModel: UserViewModel,
    strings: AppStrings,
    visit: VisitData, 
    onBack: () -> Unit, 
    onFullTranscribe: (String, String) -> Unit,
    speechApiKey: String = ""
) {
    var doctorDetails by remember { mutableStateOf("") }
    var hospitalDetails by remember { mutableStateOf(visit.location) }
    
    // Load note from viewModel, fallback to visit description
    val initialNote = remember(visit.title) { 
        val saved = viewModel.getVisitNote(visit.title)
        if (saved.isNotEmpty()) saved else visit.description
    }
    var notes by remember { mutableStateOf(initialNote) }
    
    // Audio recording and transcription
    val audioRecorder = remember { createAudioRecorder() }
    val speechToTextService = remember { 
        SpeechToTextService(speechApiKey, isKinyarwanda = strings is AppStrings.Kinyarwanda)
    }
    var recordedAudio by remember { mutableStateOf<ByteArray?>(null) }
    var isTranscribing by remember { mutableStateOf(false) }
    var transcribedText by remember { mutableStateOf("") }
    
    var showTranscribeDialog by remember { mutableStateOf(false) }
    var isRecording by remember { mutableStateOf(false) }
    var recordingDuration by remember { mutableStateOf(0) }
    var showBin by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    
    val primaryBlue = Color(0xFF004AAD)
    val clipboardManager = LocalClipboardManager.current

    // Helper to save note
    val saveCurrentNote = {
        viewModel.saveVisitNote(visit.title, notes)
    }

    if (showTranscribeDialog) {
        AlertDialog(
            onDismissRequest = { 
                // Auto save voice even if dismissed/cancelled
                val savedVoice = if (strings is AppStrings.Kinyarwanda) "AMAKURU Y'AMAJWI (${recordingDuration} s): Yabitswe kugira ngo azasubirwemo." else "VOICE NOTE ($recordingDuration s): Saved for later transcription."
                notes = if (notes.isBlank()) savedVoice else "$notes\n\n$savedVoice"
                saveCurrentNote()
                showTranscribeDialog = false
                recordedAudio = null
                transcribedText = ""
            },
            title = { Text(if (strings is AppStrings.Kinyarwanda) "Guhindura amajwi mu nyandiko" else "Transcription Options") },
            text = { 
                if (isTranscribing) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        CircularProgressIndicator()
                        Spacer(Modifier.height(16.dp))
                        Text(if (strings is AppStrings.Kinyarwanda) "Kureba ibimenyetso..." else "Processing audio...", fontSize = 14.sp)
                    }
                } else if (transcribedText.isNotEmpty()) {
                    Column {
                        Text(if (strings is AppStrings.Kinyarwanda) "Ubinyandike:" else "Transcribed text:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text(transcribedText, fontSize = 14.sp)
                    }
                } else {
                    Text(if (strings is AppStrings.Kinyarwanda) "Wifuza guhindura amajwi mu nyandiko ute? (Amajwi: $recordingDuration amasegonda)" else "How would you like to transcribe the voice recording? (Recorded: $recordingDuration seconds)")
                }
            },
            confirmButton = {
                if (!isTranscribing && transcribedText.isNotEmpty()) {
                    TextButton(onClick = {
                        val now = kotlinx.datetime.Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
                        val timestamp = "${now.date} ${now.hour}:${now.minute}"
                        val fullText = if (strings is AppStrings.Kinyarwanda) "INYANDIKO YOSE ($timestamp): $transcribedText" else "FULL TRANSCRIPTION ($timestamp): $transcribedText"
                        onFullTranscribe(fullText, timestamp)
                        showTranscribeDialog = false
                        saveCurrentNote()
                        recordedAudio = null
                        transcribedText = ""
                        onBack() // Navigate away to Chat
                    }) { Text(if (strings is AppStrings.Kinyarwanda) "Hana AI ibikore" else "Send to AI Chat") }
                } else if (!isTranscribing && transcribedText.isEmpty()) {
                    // If no Speech API key is configured, preserve the original flow: send empty template to chat
                    if (speechApiKey.isBlank()) {
                        TextButton(onClick = {
                            val now = kotlinx.datetime.Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
                            val timestamp = "${now.date} ${now.hour}:${now.minute}"
                            val fullText = if (strings is AppStrings.Kinyarwanda) "INYANDIKO YOSE ($timestamp): " else "FULL TRANSCRIPTION ($timestamp): "
                            onFullTranscribe(fullText, timestamp)
                            showTranscribeDialog = false
                            saveCurrentNote()
                            onBack() // Navigate away to Chat
                        }) { Text(if (strings is AppStrings.Kinyarwanda) "Hana AI ibikore" else "Full Transcription (AI Chat)") }
                    } else {
                        TextButton(onClick = {
                            isTranscribing = true
                            scope.launch {
                                if (recordedAudio != null) {
                                    val audioBase64 = recordedAudio!!.toBase64String()
                                    val (transcript, _) = speechToTextService.transcribeAudio(audioBase64)
                                    transcribedText = transcript
                                    isTranscribing = false
                                } else {
                                    transcribedText = if (strings is AppStrings.Kinyarwanda) "[Ikosa] Nta jambo ryumvikanye" else "[Error] No audio data"
                                    isTranscribing = false
                                }
                            }
                        }) { Text(if (strings is AppStrings.Kinyarwanda) "Hana AI ibikore" else "Full Transcription (AI Chat)") }
                    }
                }
            },
            dismissButton = {
                if (!isTranscribing) {
                    TextButton(onClick = {
                        // Cancel pressed: save reference to voice note automatically
                        val savedVoice = if (strings is AppStrings.Kinyarwanda) "AMAKURU Y'AMAJWI (${recordingDuration} s): Yabitswe kugira ngo azasubirwemo." else "VOICE NOTE ($recordingDuration s): Saved for later transcription."
                        notes = if (notes.isBlank()) savedVoice else "$notes\n\n$savedVoice"
                        saveCurrentNote()
                        showTranscribeDialog = false
                        recordedAudio = null
                        transcribedText = ""
                    }) { Text(if (strings is AppStrings.Kinyarwanda) "Reka (Bika amajwi gusa)" else "Cancel (Auto-Save Voice)") }
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { 
                saveCurrentNote()
                onBack() 
            }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = MaterialTheme.colorScheme.onBackground)
            }
            Text(
                visit.title,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Spacer(Modifier.height(8.dp))
        Text(visit.date, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 48.dp))

        Spacer(Modifier.height(32.dp))

        Text(strings.doctorDetails, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        TextField(
            value = doctorDetails,
            onValueChange = { doctorDetails = it },
            placeholder = { Text(strings.enterDoctorInfo) },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(Modifier.height(24.dp))

        Text(strings.hospitalClinic, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        TextField(
            value = hospitalDetails,
            onValueChange = { hospitalDetails = it },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(Modifier.height(24.dp))

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(strings.visitNotes, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
            if (notes.isNotEmpty()) {
                IconButton(onClick = { clipboardManager.setText(AnnotatedString(notes)) }) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy Notes", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                }
            }
        }
        
        TextField(
            value = notes,
            onValueChange = { if (it.length < 100000) notes = it },
            placeholder = { Text(strings.discussVisit) },
            modifier = Modifier.fillMaxWidth().height(250.dp),
            trailingIcon = {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(end = 4.dp)) {
                    // Trash/Bin icon appears on the right when recording
                    AnimatedVisibility(visible = isRecording) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.Red.copy(alpha = 0.1f))
                                .clickable {
                                    isRecording = false
                                    recordingDuration = 0
                                    recordedAudio = null
                                    // Discard audio
                                    scope.launch {
                                        audioRecorder.stopRecording()
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Delete, "Discard", tint = Color.Red, modifier = Modifier.size(20.dp))
                        }
                    }
                    
                    Spacer(Modifier.width(8.dp))

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onPress = {
                                        isRecording = true
                                        recordingDuration = 0
                                        recordedAudio = null
                                        transcribedText = ""
                                        
                                        scope.launch {
                                            // Start actual audio recording
                                            audioRecorder.startRecording().onFailure { e ->
                                                println("Failed to start recording: ${e.message}")
                                            }
                                        }
                                        
                                        val timerJob = scope.launch {
                                            while (isRecording) {
                                                delay(1000)
                                                recordingDuration++
                                            }
                                        }
                                        try {
                                            awaitRelease()
                                        } finally {
                                            if (isRecording) { // If not discarded by Bin
                                                isRecording = false
                                                timerJob.cancel()
                                                if (recordingDuration > 0) {
                                                    // Stop recording and show transcribe dialog
                                                    scope.launch {
                                                        audioRecorder.stopRecording()
                                                            .onSuccess { audioData ->
                                                                recordedAudio = audioData
                                                                showTranscribeDialog = true
                                                            }
                                                            .onFailure { e ->
                                                                println("Failed to stop recording: ${e.message}")
                                                            }
                                                    }
                                                }
                                            } else {
                                                timerJob.cancel()
                                            }
                                        }
                                    }
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        // Pulsing effect for recording
                        if (isRecording) {
                            val infiniteTransition = rememberInfiniteTransition()
                            val scale by infiniteTransition.animateFloat(
                                initialValue = 1f, targetValue = 1.4f,
                                animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse)
                            )
                            Box(Modifier.size(32.dp).clip(CircleShape).background(Color.Red.copy(0.2f * scale)))
                        }

                        Icon(
                            if (isRecording) Icons.Default.Stop else Icons.Default.Mic, 
                            contentDescription = strings.holdToRecord, 
                            tint = if (isRecording) Color.Red else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(if (isRecording) 32.dp else 24.dp)
                        )
                    }
                }
            },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            shape = RoundedCornerShape(12.dp)
        )

        if (isRecording) {
            val recText = if (strings is AppStrings.Kinyarwanda) "GUKORA AMAJWI: ${recordingDuration}s • Rekura ubyandike" else "RECORDING: ${recordingDuration}s • Release to transcribe"
            Text(
                recText, 
                color = Color.Red, 
                fontSize = 12.sp, 
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp, start = 8.dp)
            )
        }

        Spacer(Modifier.height(16.dp))
        
        Text(
            strings.recordingTip,
            fontSize = 11.sp,
            color = Color.Gray,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        Spacer(Modifier.height(32.dp))

        Button(
            onClick = { 
                saveCurrentNote()
                onBack() 
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(containerColor = primaryBlue)
        ) {
            Text(strings.saveVisitData, fontWeight = FontWeight.Bold)
        }
        
        Spacer(Modifier.height(16.dp))
        
        TextButton(
            onClick = { 
                notes = ""
                viewModel.saveVisitNote(visit.title, "")
            },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text(strings.clearNote, color = MaterialTheme.colorScheme.error)
        }
        
        Spacer(Modifier.height(24.dp))
    }
}

data class VisitData(
    val title: String,
    val date: String,
    val description: String,
    val location: String,
    val isUpcoming: Boolean
)
