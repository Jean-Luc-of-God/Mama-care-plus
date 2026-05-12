package com.example.mamacarebygroupce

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

@Composable
fun VisitsScreen(
    viewModel: UserViewModel,
    onBack: () -> Unit,
    onFullTranscribe: (String, String) -> Unit,
    onVisitScheduled: (Int, Long, String, String) -> Unit = { _, _, _, _ -> }
) {
    var selectedVisit by remember { mutableStateOf<VisitData?>(null) }
    var showDetail by remember { mutableStateOf(false) }

    if (showDetail && selectedVisit != null) {
        VisitDetailScreen(
            viewModel = viewModel,
            visit = selectedVisit!!,
            onBack = { 
                showDetail = false 
            },
            onFullTranscribe = onFullTranscribe
        )
    } else {
        VisitsListScreen(
            onBack = onBack,
            onVisitClick = { 
                selectedVisit = it
                showDetail = true
            },
            onVisitScheduled = onVisitScheduled
        )
    }
}

@Composable
fun VisitsListScreen(
    onBack: () -> Unit,
    onVisitClick: (VisitData) -> Unit,
    onVisitScheduled: (Int, Long, String, String) -> Unit = { _, _, _, _ -> }
) {
    val primaryBlue = Color(0xFF004AAD)
    val secondaryGreen = Color(0xFF00875A)

    // Schedule notifications for upcoming visits on first load
    val visits = remember {
        listOf(
            VisitData("Visit #4", "Oct 25, 2024, 10:30 AM", "General Checkup", "City Hospital, Room 302", true),
            VisitData("Visit #3", "July 12, 2024, 09:00 AM", "Ultrasound", "City Hospital, Room 105", false),
            VisitData("Visit #2", "June 10, 2024, 11:15 AM", "Blood Test", "Diagnostic Center", false),
            VisitData("Visit #1", "May 05, 2024, 08:30 AM", "Initial Booking", "City Hospital", false)
        )
    }

    LaunchedEffect(Unit) {
        visits.forEachIndexed { index, visit ->
            if (visit.isUpcoming) {
                val oneDayFromNow = System.currentTimeMillis() + (24 * 60 * 60 * 1000L)
                onVisitScheduled(index + 100, oneDayFromNow, visit.description, visit.location)
            }
        }
    }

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
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                "ANC Visits",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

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
                                visit.description.take(20) + if (visit.description.length > 20) "..." else ""
                            } else visit.title

                            Text(
                                displayName, 
                                fontWeight = FontWeight.Bold, 
                                color = if (MaterialTheme.colorScheme.primary == Color.Unspecified) primaryBlue else MaterialTheme.colorScheme.primary
                            )
                            if (visit.isUpcoming) {
                                Surface(
                                    color = Color(0xFFE8F0FE),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        "UPCOMING",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = primaryBlue
                                    )
                                }
                            } else {
                                Text("Completed", fontSize = 12.sp, color = secondaryGreen)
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
    visit: VisitData, 
    onBack: () -> Unit, 
    onFullTranscribe: (String, String) -> Unit
) {
    var doctorDetails by remember { mutableStateOf("") }
    var hospitalDetails by remember { mutableStateOf(visit.location) }
    
    // Load note from viewModel, fallback to visit description
    val initialNote = remember(visit.title) { 
        val saved = viewModel.getVisitNote(visit.title)
        if (saved.isNotEmpty()) saved else visit.description
    }
    var notes by remember { mutableStateOf(initialNote) }
    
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
                val savedVoice = "VOICE NOTE ($recordingDuration s): Saved for later transcription."
                notes = if (notes.isBlank()) savedVoice else "$notes\n\n$savedVoice"
                saveCurrentNote()
                showTranscribeDialog = false 
            },
            title = { Text("Transcription Options") },
            text = { Text("How would you like to transcribe the voice recording? (Recorded: $recordingDuration seconds)") },
            confirmButton = {
                TextButton(onClick = {
                    val now = kotlinx.datetime.Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
                    val timestamp = "${now.date} ${now.hour}:${now.minute}"
                    val fullText = "FULL TRANSCRIPTION ($timestamp): [Detailed text from voice recording of $recordingDuration seconds...]"
                    onFullTranscribe(fullText, timestamp)
                    showTranscribeDialog = false
                    saveCurrentNote()
                    onBack() // Navigate away to Chat
                }) { Text("Full Transcription (AI Chat)") }
            },
            dismissButton = {
                TextButton(onClick = {
                    // Cancel pressed: save reference to voice note automatically
                    val savedVoice = "VOICE NOTE ($recordingDuration s): Saved for later transcription."
                    notes = if (notes.isBlank()) savedVoice else "$notes\n\n$savedVoice"
                    saveCurrentNote()
                    showTranscribeDialog = false
                }) { Text("Cancel (Auto-Save Voice)") }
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
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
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

        Text("DOCTOR DETAILS", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        TextField(
            value = doctorDetails,
            onValueChange = { doctorDetails = it },
            placeholder = { Text("Enter doctor's name and specialty") },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(Modifier.height(24.dp))

        Text("HOSPITAL / CLINIC", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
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
            Text("VISIT NOTES", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
            if (notes.isNotEmpty()) {
                IconButton(onClick = { clipboardManager.setText(AnnotatedString(notes)) }) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy Notes", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                }
            }
        }
        
        TextField(
            value = notes,
            onValueChange = { if (it.length < 100000) notes = it },
            placeholder = { Text("What was discussed during this visit?") },
            modifier = Modifier.fillMaxWidth().height(250.dp),
            trailingIcon = {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(end = 4.dp)) {
                    // Trash/Bin Bin icon appears on the left when recording
                    AnimatedVisibility(visible = isRecording) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.Red.copy(alpha = 0.1f))
                                .clickable {
                                    isRecording = false
                                    recordingDuration = 0
                                    // Voice thrown away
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
                                                    showTranscribeDialog = true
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
                            contentDescription = "Hold to record", 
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
            Text(
                "RECORDING: ${recordingDuration}s • Release to transcribe", 
                color = Color.Red, 
                fontSize = 12.sp, 
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp, start = 8.dp)
            )
        }

        Spacer(Modifier.height(16.dp))
        
        Text(
            "Tip: Hold the Mic icon to record your conversation with the doctor.",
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
            Text("Save Visit Data", fontWeight = FontWeight.Bold)
        }
        
        Spacer(Modifier.height(16.dp))
        
        TextButton(
            onClick = { 
                viewModel.clearVisitNote(visit.title)
                notes = ""
            },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Clear Note", color = MaterialTheme.colorScheme.error)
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
