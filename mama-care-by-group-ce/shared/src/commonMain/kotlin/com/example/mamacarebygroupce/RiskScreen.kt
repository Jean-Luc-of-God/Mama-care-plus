package com.example.mamacarebygroupce

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class RiskLevel(val label: String, val color: Color, val description: String) {
    LOW("Low Risk", Color(0xFF00875A), "General advice & self-care tips. Continue your healthy routine."),
    MEDIUM("Medium Risk", Color(0xFFFFB300), "Monitor closely. We recommend scheduling a visit with your doctor soon."),
    HIGH("High Risk", Color(0xFFD32F2F), "IMMEDIATE ACTION REQUIRED. Please contact your emergency services or hospital now.")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RiskScreen(user: User, onBack: () -> Unit = {}, onRiskDetected: (String) -> Unit = {}) {
    val bgLight = Color(0xFFF8FBFF)
    val primaryBlue = Color(0xFF004AAD)
    val uriHandler = LocalUriHandler.current
    
    var selectedSymptoms by remember { mutableStateOf(setOf<String>()) }
    var currentRiskLevel by remember { mutableStateOf(RiskLevel.LOW) }
    var showResults by remember { mutableStateOf(false) }

    val symptoms = listOf(
        "Severe Headache", "Swelling in Hands/Face", "Vision Changes", 
        "Abdominal Pain", "Reduced Baby Movement", "Vaginal Bleeding",
        "Persistent Nausea", "Dizziness", "High Fever"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(bgLight)
                .verticalScroll(rememberScrollState())
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.Gray)
                    }
                    Text(
                        "AI Risk Checker",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryBlue
                    )
                }
                Icon(Icons.Default.Info, null, tint = Color.Gray)
            }

            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                Text(
                    "How are you feeling today?",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF003366)
                )
                Text(
                    "Select any symptoms you are experiencing for an AI-powered safety check.",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
                )

                // Symptom Grid
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    symptoms.forEach { symptom ->
                        val isSelected = selectedSymptoms.contains(symptom)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedSymptoms = if (isSelected) {
                                    selectedSymptoms - symptom
                                } else {
                                    selectedSymptoms + symptom
                                }
                            },
                            label = { Text(symptom) },
                            shape = RoundedCornerShape(12.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = primaryBlue.copy(0.1f),
                                selectedLabelColor = primaryBlue
                            )
                        )
                    }
                }

                Spacer(Modifier.height(32.dp))

                Button(
                    onClick = {
                        currentRiskLevel = when {
                            selectedSymptoms.any { it in listOf("Vaginal Bleeding", "Reduced Baby Movement", "Severe Headache") } -> RiskLevel.HIGH
                            selectedSymptoms.isNotEmpty() -> RiskLevel.MEDIUM
                            else -> RiskLevel.LOW
                        }
                        showResults = true
                        if (currentRiskLevel != RiskLevel.LOW) {
                            onRiskDetected(currentRiskLevel.name)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryBlue)
                ) {
                    Text("Analyze Symptoms", fontWeight = FontWeight.Bold)
                }

                if (showResults) {
                    Spacer(Modifier.height(32.dp))
                    RiskResultCard(currentRiskLevel)
                    
                    if (currentRiskLevel == RiskLevel.HIGH || currentRiskLevel == RiskLevel.MEDIUM) {
                        Spacer(Modifier.height(16.dp))
                        EmergencyActions(
                            onCall = { uriHandler.openUri("tel:${user.emergencyNumber}") },
                            onMap = { 
                                val query = if (currentRiskLevel == RiskLevel.HIGH) "emergency hospital" else "hospital"
                                uriHandler.openUri("geo:0,0?q=$query") 
                            }
                        )
                    }
                }
                
                Spacer(Modifier.height(100.dp))
            }
        }

        // Persistent Emergency SOS FAB
        SmallFloatingActionButton(
            onClick = { uriHandler.openUri("tel:${user.emergencyNumber}") },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 16.dp, end = 16.dp),
            containerColor = Color(0xFFD32F2F),
            contentColor = Color.White,
            shape = CircleShape
        ) {
            Icon(Icons.Default.Phone, contentDescription = "Emergency SOS")
        }
    }
}

@Composable
fun RiskResultCard(level: RiskLevel) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(level.color.copy(0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Warning, null, tint = level.color, modifier = Modifier.size(40.dp))
            }
            Spacer(Modifier.height(16.dp))
            Text(
                level.label,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = level.color
            )
            Spacer(Modifier.height(8.dp))
            Text(
                level.description,
                fontSize = 14.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
fun EmergencyActions(onCall: () -> Unit, onMap: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(
            onClick = onCall,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Phone, null)
            Spacer(Modifier.width(8.dp))
            Text("Call Emergency Services")
        }
        OutlinedButton(
            onClick = onMap,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Color(0xFFD32F2F))
        ) {
            Icon(Icons.Default.Place, null, tint = Color(0xFFD32F2F))
            Spacer(Modifier.width(8.dp))
            Text("Route to Nearest Hospital", color = Color(0xFFD32F2F))
        }
    }
}
