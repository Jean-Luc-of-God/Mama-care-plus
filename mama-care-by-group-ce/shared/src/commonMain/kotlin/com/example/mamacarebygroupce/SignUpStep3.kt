package com.example.mamacarebygroupce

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

@Composable
fun SignUpStep3(onBack: () -> Unit, onFinish: (Set<String>, Boolean?) -> Unit) {
    val bgLight = Color(0xFFF8FBFF)
    val primaryBlue = Color(0xFF004AAD)
    val primaryCyan = Color(0xFF00D2C1)
    
    // State for health conditions
    var selectedConditions by remember { mutableStateOf(setOf<String>()) }
    var previousPregnancy by remember { mutableStateOf<Boolean?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgLight)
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
                text = "STEP 3 OF 3",
                color = primaryCyan,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            
            Row {
                Box(Modifier.size(width = 40.dp, height = 4.dp).background(primaryBlue, RoundedCornerShape(2.dp)))
                Spacer(Modifier.width(4.dp))
                Box(Modifier.size(width = 40.dp, height = 4.dp).background(primaryBlue, RoundedCornerShape(2.dp)))
                Spacer(Modifier.width(4.dp))
                Box(Modifier.size(width = 40.dp, height = 4.dp).background(primaryCyan, RoundedCornerShape(2.dp)))
            }
        }

        Spacer(Modifier.height(24.dp))
        Text("Tell Us More", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF003366))
        Text(
            "Your health history helps us tailor the most accurate guidance for your journey.",
            fontSize = 14.sp,
            color = Color(0xFF666666),
            modifier = Modifier.padding(top = 8.dp)
        )

        Spacer(Modifier.height(32.dp))
        Text("Existing Health Conditions", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF003366))
        Text("Select all that apply to you currently.", fontSize = 14.sp, color = Color(0xFF666666))

        Spacer(Modifier.height(16.dp))
        val conditions = listOf(
            "Hypertension" to Color(0xFFE8F0FE),
            "Diabetes" to Color(0xFFE0F7F1),
            "Asthma" to Color(0xFFFDF2E9),
            "None of the above" to Color(0xFFF0F4F8)
        )

        conditions.forEach { (label, color) ->
            ConditionItem(
                label = label,
                iconBg = color,
                isSelected = selectedConditions.contains(label),
                onToggle = {
                    selectedConditions = if (label == "None of the above") {
                        if (selectedConditions.contains(label)) emptySet() else setOf(label)
                    } else {
                        val newSet = selectedConditions.toMutableSet()
                        newSet.remove("None of the above")
                        if (newSet.contains(label)) newSet.remove(label) else newSet.add(label)
                        newSet
                    }
                }
            )
        }

        Spacer(Modifier.height(32.dp))
        Text("Previous Pregnancies", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF003366))
        Text("Have you been pregnant before?", fontSize = 14.sp, color = Color(0xFF666666))

        Row(Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(
                onClick = { previousPregnancy = true },
                modifier = Modifier.weight(1f).height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (previousPregnancy == true) primaryBlue else Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                border = if (previousPregnancy == true) null else BorderStroke(1.dp, Color(0xFFE0E0E0))
            ) {
                Text("Yes", color = if (previousPregnancy == true) Color.White else Color.Black)
            }
            Button(
                onClick = { previousPregnancy = false },
                modifier = Modifier.weight(1f).height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (previousPregnancy == false) primaryBlue else Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                border = if (previousPregnancy == false) null else BorderStroke(1.dp, Color(0xFFE0E0E0))
            ) {
                Text("No", color = if (previousPregnancy == false) Color.White else Color.Black)
            }
        }

        Spacer(Modifier.height(32.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F0FE)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CheckCircle, null, tint = primaryBlue, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Privacy Focused", fontWeight = FontWeight.Bold, color = primaryBlue, fontSize = 14.sp)
                    Text(
                        "Your medical data is encrypted and only used to personalize your care experience.",
                        fontSize = 12.sp,
                        color = Color(0xFF555555)
                    )
                }
            }
        }

        Spacer(Modifier.height(32.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(
                onClick = onBack,
                modifier = Modifier.weight(0.4f).height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE0E0E0)),
                shape = RoundedCornerShape(28.dp)
            ) {
                Text("Back", color = Color.Black)
            }
            Button(
                onClick = { onFinish(selectedConditions, previousPregnancy) },
                modifier = Modifier.weight(0.6f).height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = primaryBlue),
                shape = RoundedCornerShape(28.dp)
            ) {
                Text("Finish & Go to Dashboard", color = Color.White)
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
