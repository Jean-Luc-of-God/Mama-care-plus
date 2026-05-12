package com.example.mamacarebygroupce.ui.screens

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
import com.example.mamacarebygroupce.domain.models.User
import com.example.mamacarebygroupce.data.AppStrings
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class RiskLevel(val label: (AppStrings) -> String, val color: Color, val description: (AppStrings) -> String) {
    LOW({ it.lowRisk }, Color(0xFF00875A), { it.lowRiskDesc }),
    MEDIUM({ it.mediumRisk }, Color(0xFFFFB300), { it.mediumRiskDesc }),
    HIGH({ it.highRisk }, Color(0xFFD32F2F), { it.highRiskDesc })
}

@Composable
fun RiskScreen(
    user: User, 
    strings: AppStrings = AppStrings.English, 
    onBack: () -> Unit = {},
    onRiskLevelSelected: (RiskLevel) -> Unit = {}
) {
    val bgLight = Color(0xFFF8FBFF)
    val primaryBlue = Color(0xFF004AAD)
    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()

    var selectedSymptoms by remember { mutableStateOf(setOf<String>()) }
    var currentRiskLevel by remember { mutableStateOf(RiskLevel.LOW) }
    var showResults by remember { mutableStateOf(false) }
    var isAnalyzing by remember { mutableStateOf(false) }

    val symptoms = listOf(
        strings.severeHeadache, strings.swelling, strings.visionChanges,
        strings.abdominalPain, strings.reducedMovement, strings.vaginalBleeding,
        strings.persistentNausea, strings.dizziness, strings.highFever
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
                        Icon(Icons.Default.ArrowBack, contentDescription = strings.back, tint = Color.Gray)     
                    }
                    Text(
                        strings.aiRiskChecker,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryBlue
                    )
                }
                Icon(Icons.Default.Info, null, tint = Color.Gray)
            }

            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                Text(
                    strings.howFeelingToday,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF003366)
                )
                Text(
                    strings.selectSymptoms,
                    fontSize = 14.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
                )

                // Symptom List (Replacing FlowRow with simple Chips in a Column)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    symptoms.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            pair.forEach { symptom ->
                                val isSelected = selectedSymptoms.contains(symptom)
                                FilterChip(
                                    modifier = Modifier.weight(1f),
                                    selected = isSelected,
                                    onClick = {
                                        selectedSymptoms = if (isSelected) {
                                            selectedSymptoms - symptom
                                        } else {
                                            selectedSymptoms + symptom
                                        }
                                    },
                                    label = { Text(symptom, fontSize = 12.sp, maxLines = 1) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = primaryBlue.copy(0.1f),
                                        selectedLabelColor = primaryBlue
                                    )
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }

                Spacer(Modifier.height(32.dp))

                Button(
                    enabled = !isAnalyzing,
                    onClick = {
                        isAnalyzing = true
                        scope.launch {
                            delay(1500) // Simulate thinking
                            
                            val highRiskSymptoms = listOf(strings.vaginalBleeding, strings.reducedMovement, strings.severeHeadache, strings.visionChanges, strings.abdominalPain)
                            val mediumRiskSymptoms = listOf(strings.swelling, strings.highFever, strings.persistentNausea, strings.dizziness)

                            currentRiskLevel = when {
                                selectedSymptoms.any { it in highRiskSymptoms } -> RiskLevel.HIGH
                                selectedSymptoms.size >= 3 || selectedSymptoms.any { it in mediumRiskSymptoms } -> RiskLevel.MEDIUM
                                selectedSymptoms.isNotEmpty() -> RiskLevel.LOW
                                else -> RiskLevel.LOW
                            }
                            
                            showResults = true
                            isAnalyzing = false
                            onRiskLevelSelected(currentRiskLevel)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryBlue)
                ) {
                    if (isAnalyzing) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text(strings.analyzeSymptoms, fontWeight = FontWeight.Bold)
                    }
                }

                if (showResults && !isAnalyzing) {
                    Spacer(Modifier.height(32.dp))
                    RiskResultCard(currentRiskLevel, strings)

                    if (currentRiskLevel == RiskLevel.HIGH || currentRiskLevel == RiskLevel.MEDIUM) {
                        Spacer(Modifier.height(16.dp))
                        EmergencyActions(
                            strings = strings,
                            onCall = { uriHandler.openUri("tel:${user.getEmergencyNumber()}") },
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
            onClick = { uriHandler.openUri("tel:${user.getEmergencyNumber()}") },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 16.dp, end = 16.dp),
            containerColor = Color(0xFFD32F2F),
            contentColor = Color.White,
            shape = CircleShape
        ) {
            Icon(Icons.Default.Phone, contentDescription = strings.emergencySOS)
        }
    }
}

@Composable
fun RiskResultCard(level: RiskLevel, strings: AppStrings) {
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
                level.label(strings),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = level.color
            )
            Spacer(Modifier.height(8.dp))
            Text(
                level.description(strings),
                fontSize = 14.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
fun EmergencyActions(strings: AppStrings, onCall: () -> Unit, onMap: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(
            onClick = onCall,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Phone, null)
            Spacer(Modifier.width(8.dp))
            Text(strings.callEmergencyServices)
        }
        OutlinedButton(
            onClick = onMap,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Color(0xFFD32F2F))
        ) {
            Icon(Icons.Default.Place, null, tint = Color(0xFFD32F2F))
            Spacer(Modifier.width(8.dp))
            Text(strings.routeToNearestHospital, color = Color(0xFFD32F2F))
        }
    }
}
