package com.example.mamacarebygroupce.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mamacarebygroupce.domain.models.User
import com.example.mamacarebygroupce.domain.logic.PregnancyEngine
import com.example.mamacarebygroupce.data.AppStrings

@Composable
fun PregnancyScreen(user: User, strings: AppStrings = AppStrings.English) {
    val primaryBlue = Color(0xFF004AAD)
    val secondaryGreen = Color(0xFF00875A)
    val isKinyarwanda = strings is AppStrings.Kinyarwanda
    
    var selectedWeek by remember { mutableStateOf(user.pregnancyWeek) }
    var showFullGuide by remember { mutableStateOf(false) }
    
    if (showFullGuide) {
        FullGuideView(week = selectedWeek, strings = strings, onBack = { showFullGuide = false })
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Custom Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(primaryBlue.copy(0.1f), Color.Transparent)))
                    .padding(horizontal = 24.dp, vertical = 20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "MamaCare+",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = primaryBlue
                        )
                        Text(strings.pregnancyJourney, fontSize = 12.sp, color = Color.Gray)
                    }
                    IconButton(
                        onClick = { /* Open Notifications */ },
                        modifier = Modifier.background(Color.White, CircleShape).size(40.dp)
                    ) {
                        Icon(Icons.Default.Notifications, "Alerts", tint = primaryBlue, modifier = Modifier.size(20.dp))
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 100.dp)
            ) {
                // Week Selector Section
                item {
                    Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(color = secondaryGreen.copy(0.1f), shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    "${strings.week.uppercase()} $selectedWeek", 
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    color = secondaryGreen, 
                                    fontSize = 12.sp, 
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        
                        Spacer(Modifier.height(16.dp))
                        
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items((1..40).toList()) { weekNum ->
                                val isSelected = weekNum == selectedWeek
                                val isUserWeek = weekNum == user.pregnancyWeek
                                
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(
                                            when {
                                                isSelected -> primaryBlue
                                                isUserWeek -> primaryBlue.copy(0.1f)
                                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(0.5f)
                                            }
                                        )
                                        .border(
                                            width = if (isUserWeek && !isSelected) 2.dp else 0.dp,
                                            color = if (isUserWeek) primaryBlue else Color.Transparent,
                                            shape = RoundedCornerShape(20.dp)
                                        )
                                        .clickable { selectedWeek = weekNum },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            "$weekNum", 
                                            fontSize = 20.sp, 
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                        if (isUserWeek) {
                                            Box(Modifier.size(4.dp).background(if (isSelected) Color.White else primaryBlue, CircleShape))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Main Content Area
                item {
                    val info = PregnancyEngine.getWeeklyInfo(selectedWeek, isKinyarwanda)
                    AnimatedContent(targetState = info) { weeklyInfo ->
                        Column(Modifier.padding(horizontal = 24.dp, vertical = 16.dp)) {
                            // Baby Size Card
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(32.dp),
                                colors = CardDefaults.cardColors(containerColor = primaryBlue)
                            ) {
                                Row(
                                    modifier = Modifier.padding(24.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(strings.babySize, color = Color.White.copy(0.7f), fontSize = 12.sp)
                                        Text(
                                            weeklyInfo.fruit,
                                            color = Color.White,
                                            fontSize = 28.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        Surface(color = Color.White.copy(0.2f), shape = CircleShape) {
                                            Text(
                                                "${(selectedWeek * 0.7).toInt()} cm • ${(selectedWeek * 20)} g",
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                                color = Color.White,
                                                fontSize = 10.sp
                                            )
                                        }
                                    }
                                    Text(weeklyInfo.fruitEmoji, fontSize = 60.sp)
                                }
                            }

                            Spacer(Modifier.height(24.dp))

                            // Daily Ritual Section
                            Text(strings.dailyRituals, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(16.dp))
                            
                            RitualRow(strings.folicAcid, "400mcg", "💊", Color(0xFFFFEBEE))
                            RitualRow(strings.waterIntake, "2.5 Liters", "💧", Color(0xFFE3F2FD))
                            RitualRow(strings.kegelExercise, "10 Reps", "🧘", Color(0xFFF3E5F5))

                            Spacer(Modifier.height(32.dp))

                            // Development Insight
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(0.3f),
                                shape = RoundedCornerShape(24.dp)
                            ) {
                                Column(Modifier.padding(20.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.AutoAwesome, null, tint = primaryBlue, modifier = Modifier.size(20.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("${strings.weeklyAdvice.uppercase()} $selectedWeek", fontWeight = FontWeight.Bold, color = primaryBlue, fontSize = 12.sp)
                                    }
                                    Spacer(Modifier.height(12.dp))
                                    Text(
                                        PregnancyEngine.getBabyDevFact(selectedWeek, isKinyarwanda),
                                        fontSize = 15.sp,
                                        lineHeight = 22.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Spacer(Modifier.height(16.dp))
                                    Button(
                                        onClick = { showFullGuide = true }, 
                                        colors = ButtonDefaults.buttonColors(containerColor = primaryBlue),
                                        contentPadding = PaddingValues(horizontal = 20.dp),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text(strings.readFullGuide, fontSize = 12.sp)
                                        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.size(14.dp).padding(start = 4.dp))
                                    }
                                }
                            }
                            
                            Spacer(Modifier.height(24.dp))
                            
                            // Health Tip
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1)),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Lightbulb, null, tint = Color(0xFFFFA000))
                                    Spacer(Modifier.width(12.dp))
                                    Text(PregnancyEngine.getNutritionTip(selectedWeek, isKinyarwanda), fontSize = 13.sp, color = Color(0xFF5D4037))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FullGuideView(week: Int, strings: AppStrings, onBack: () -> Unit) {
    val primaryBlue = Color(0xFF004AAD)
    val isKinyarwanda = strings is AppStrings.Kinyarwanda
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
    ) {
        // Simple Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back)
            }
            Text("${strings.week} $week ${strings.readFullGuide}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
        
        Column(modifier = Modifier.padding(24.dp)) {
            Text(strings.whatsHappeningWithBaby, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = primaryBlue)
            Spacer(Modifier.height(8.dp))
            Text(PregnancyEngine.getFullDevFact(week, isKinyarwanda), fontSize = 16.sp, lineHeight = 24.sp)
            
            Spacer(Modifier.height(32.dp))
            
            Text(strings.changesInYourBody, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = primaryBlue)
            Spacer(Modifier.height(8.dp))
            Text(PregnancyEngine.getBodyChanges(week, isKinyarwanda), fontSize = 16.sp, lineHeight = 24.sp)
            
            Spacer(Modifier.height(32.dp))
            
            Text(strings.weeklyAdvice, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = primaryBlue)
            Spacer(Modifier.height(8.dp))
            Text(PregnancyEngine.getNutritionTip(week, isKinyarwanda), fontSize = 16.sp, lineHeight = 24.sp)
            
            Spacer(Modifier.height(40.dp))
            
            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = primaryBlue)
            ) {
                Text(strings.gotIt)
            }
        }
    }
}

@Composable
fun RitualRow(title: String, target: String, emoji: String, color: Color) {
    var checked by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (checked) color.copy(0.5f) else Color.Transparent)
            .clickable { checked = !checked }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(40.dp).background(color, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(emoji, fontSize = 20.sp)
        }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(target, fontSize = 12.sp, color = Color.Gray)
        }
        Checkbox(
            checked = checked, 
            onCheckedChange = { checked = it },
            colors = CheckboxDefaults.colors(checkedColor = Color.DarkGray)
        )
    }
}
