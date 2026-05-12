package com.example.mamacarebygroupce.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import com.example.mamacarebygroupce.domain.models.User
import com.example.mamacarebygroupce.domain.logic.PregnancyEngine
import com.example.mamacarebygroupce.data.AppStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignUpStep3(
    user: User = User(), 
    strings: AppStrings,
    onBack: () -> Unit, 
    onFinish: (User) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    
    // Pregnancy States
    var lmpDate by remember { mutableStateOf("") } 
    var calculatedWeek by remember { mutableStateOf(user.pregnancyWeek) }
    var calculatedDueDate by remember { mutableStateOf(user.dueDate) }
    
    // Date Picker State
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()
    
    // Health States
    var selectedConditions by remember { mutableStateOf(setOf<String>()) }
    var previousPregnancy by remember { mutableStateOf<Boolean?>(null) }

    // Update calculations when date changes
    LaunchedEffect(lmpDate) {
        if (lmpDate.length >= 10) {
            calculatedWeek = PregnancyEngine.calculateCurrentWeek(lmpDate)
            calculatedDueDate = PregnancyEngine.calculateDueDate(lmpDate)
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val date = Instant.fromEpochMilliseconds(millis)
                            .toLocalDateTime(TimeZone.UTC).date
                        lmpDate = date.toString() // Formats as YYYY-MM-DD
                    }
                    showDatePicker = false
                }) { Text(strings.confirm) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(strings.cancel) }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        // Step Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.step3of3,
                color = colorScheme.secondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            
            Row {
                Box(Modifier.size(width = 40.dp, height = 4.dp).background(colorScheme.primary, RoundedCornerShape(2.dp)))
                Spacer(Modifier.width(4.dp))
                Box(Modifier.size(width = 40.dp, height = 4.dp).background(colorScheme.primary, RoundedCornerShape(2.dp)))
                Spacer(Modifier.width(4.dp))
                Box(Modifier.size(width = 40.dp, height = 4.dp).background(colorScheme.secondary, RoundedCornerShape(2.dp)))
            }
        }
        Spacer(Modifier.height(24.dp))
        Text(strings.yourPregnancy, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = colorScheme.primary)
        
        Spacer(Modifier.height(16.dp))
        
        // LMP Input (Now Read-Only and clickable)
        Text(strings.lmpLabel, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = colorScheme.primary)
        OutlinedCard(
            onClick = { showDatePicker = true },
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.outlinedCardColors(
                containerColor = colorScheme.primaryContainer.copy(alpha = 0.1f)
            ),
            border = BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.2f))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (lmpDate.isEmpty()) strings.selectLmp else lmpDate,
                    color = if (lmpDate.isEmpty()) colorScheme.onSurfaceVariant else colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Text("📅", fontSize = 18.sp)
            }
        }
        
        Spacer(Modifier.height(12.dp))
        
        // Real-time calculation preview
        Surface(
            color = colorScheme.secondaryContainer,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("✨", fontSize = 20.sp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("${strings.calculatedWeek} $calculatedWeek", fontWeight = FontWeight.Bold, color = colorScheme.secondary)
                    Text("${strings.estimatedDueDate}: $calculatedDueDate", fontSize = 12.sp, color = colorScheme.onSurfaceVariant)
                }
            }
        }

        Spacer(Modifier.height(32.dp))
        Text(strings.healthConditions, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = colorScheme.primary)
        Text(strings.selectAllApply, fontSize = 14.sp, color = colorScheme.onSurfaceVariant)

        Spacer(Modifier.height(16.dp))
        val conditions = listOf(
            strings.hypertension to colorScheme.primaryContainer,
            strings.diabetes to colorScheme.secondaryContainer,
            strings.asthma to colorScheme.surfaceVariant,
            strings.noneAbove to colorScheme.surface
        )

        conditions.forEach { (label, color) ->
            ConditionItem(
                label = label,
                iconBg = color,
                isSelected = selectedConditions.contains(label),
                onToggle = {
                    selectedConditions = if (label == strings.noneAbove) {
                        if (selectedConditions.contains(label)) emptySet() else setOf(label)
                    } else {
                        val newSet = selectedConditions.toMutableSet()
                        newSet.remove(strings.noneAbove)
                        if (newSet.contains(label)) newSet.remove(label) else newSet.add(label)
                        newSet
                    }
                }
            )
        }

        Spacer(Modifier.height(32.dp))
        Text(strings.previousPregnancies, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = colorScheme.primary)
        
        Row(Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(
                onClick = { previousPregnancy = true },
                modifier = Modifier.weight(1f).height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (previousPregnancy == true) colorScheme.primary else colorScheme.surface
                ),
                shape = RoundedCornerShape(16.dp),
                border = if (previousPregnancy == true) null else BorderStroke(1.dp, colorScheme.outline)
            ) {
                Text(strings.yes, color = if (previousPregnancy == true) colorScheme.onPrimary else colorScheme.onSurface)
            }
            Button(
                onClick = { previousPregnancy = false },
                modifier = Modifier.weight(1f).height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (previousPregnancy == false) colorScheme.primary else colorScheme.surface
                ),
                shape = RoundedCornerShape(16.dp),
                border = if (previousPregnancy == false) null else BorderStroke(1.dp, colorScheme.outline)
            ) {
                Text(strings.no, color = if (previousPregnancy == false) colorScheme.onPrimary else colorScheme.onSurface)
            }
        }

        Spacer(Modifier.height(32.dp))
        
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(
                onClick = onBack,
                modifier = Modifier.weight(0.4f).height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colorScheme.outlineVariant),
                shape = RoundedCornerShape(28.dp)
            ) {
                Text(strings.back, color = colorScheme.onSurface)
            }
            Button(
                onClick = {
                    val visits = if (lmpDate.length >= 10) PregnancyEngine.calculateANCVisits(lmpDate) else emptyList()
                    val nextVisitDate = visits.firstOrNull { it.week >= calculatedWeek }?.date ?: "Check Dashboard"
                    
                    onFinish(user.copy(
                        pregnancyWeek = calculatedWeek,
                        lmpDate = lmpDate,
                        dueDate = if (calculatedDueDate.contains("-")) calculatedDueDate else "Unknown",
                        nextVisit = nextVisitDate
                    ))
                },
                modifier = Modifier.weight(0.6f).height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colorScheme.primary),
                shape = RoundedCornerShape(28.dp)
            ) {
                Text(strings.finishGoDashboard, color = colorScheme.onPrimary)
            }
        }
        
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun ConditionItem(label: String, iconBg: Color, isSelected: Boolean, onToggle: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { onToggle() },
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(iconBg, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                // Placeholder icon
                Icon(Icons.Default.CheckCircle, null, tint = Color.Gray.copy(0.3f))
            }
            Spacer(Modifier.width(16.dp))
            Text(label, modifier = Modifier.weight(1f), fontSize = 16.sp, color = Color(0xFF003366))
            RadioButton(selected = isSelected, onClick = { onToggle() })
        }
    }
}
