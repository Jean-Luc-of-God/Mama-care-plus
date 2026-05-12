package com.example.mamacarebygroupce

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun AdminScreen(viewModel: UserViewModel, onBack: () -> Unit) {
    val archiveData = viewModel.getPlatformArchive()
    val scrollState = rememberScrollState()
    var showGodModeMessage by remember { mutableStateOf(false) }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0A0A)) // Deeper Black for God Mode
    ) {
        // Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color(0xFF161616),
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                }
                Spacer(Modifier.width(8.dp))
                Icon(Icons.Default.Bolt, null, tint = Color(0xFFFFD700)) // Gold Bolt for God Mode
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("GOD MODE: PLATFORM OVERLORD", color = Color(0xFFFFD700), fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    Text("TOTAL DATA CONTROL & SYSTEM OVERRIDE", color = Color.Gray, fontSize = 10.sp)
                }
            }
        }

        Column(modifier = Modifier.padding(16.dp)) {
            // Stats Row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AdminStatCard("LOG ENTRIES", archiveData.split("---").size.toString(), Modifier.weight(1f), Color(0xFFFFD700))
                AdminStatCard("SYSTEM STATUS", "OMNIPOTENT", Modifier.weight(1f), Color(0xFF00FF41))
            }

            Spacer(Modifier.height(16.dp))

            // God Mode Tools
            Text("GOD MODE TOOLS", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { showGodModeMessage = true },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDAA520)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Psychology, null, modifier = Modifier.size(16.dp), tint = Color.Black)
                    Spacer(Modifier.width(8.dp))
                    Text("Force AI Train", fontSize = 11.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { viewModel.unlockApp() },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF004AAD)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.LockOpen, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Global Unlock", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { /* Implement Global Notification */ },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF333333)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Campaign, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Broadcast Message", fontSize = 11.sp)
                }
                Button(
                    onClick = { /* Reset All */ },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B0000)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Dangerous, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("System Purge", fontSize = 11.sp)
                }
            }

            if (showGodModeMessage) {
                Text(
                    "AI Re-training sequence initiated using all archived logs (including deleted data)...",
                    color = Color(0xFF00FF41),
                    fontSize = 11.sp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                LaunchedEffect(Unit) {
                    delay(3000)
                    showGodModeMessage = false
                }
            }

            Spacer(Modifier.height(16.dp))

            Text("RAW ARCHIVE (THE BOOK OF LIFE)", color = Color(0xFFFFD700), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            
            Spacer(Modifier.height(8.dp))

            // Log View
            Card(
                modifier = Modifier.fillMaxWidth().weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color.Black),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFFDAA520))
            ) {
                Box(modifier = Modifier.padding(12.dp).verticalScroll(scrollState)) {
                    Text(
                        text = archiveData,
                        color = Color(0xFF00FF41), // Matrix Green
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }
            }
            
            Spacer(Modifier.height(8.dp))
            Text("PLATFORM OVERLORD ACCESS GRANTED \u2022 NO DATA IS HIDDEN", modifier = Modifier.align(Alignment.CenterHorizontally), color = Color(0xFF444444), fontSize = 10.sp)
        }
    }
}

@Composable
fun AdminStatCard(label: String, value: String, modifier: Modifier = Modifier, color: Color = Color(0xFF004AAD)) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color(0xFF161616)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(label, color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text(value, color = color, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}
