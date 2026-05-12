package com.example.mamacarebygroupce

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

@Composable
fun PregnancyScreen(user: User) {
    val primaryBlue = Color(0xFF004AAD)
    val secondaryGreen = Color(0xFF00875A)
    
    var selectedWeek by remember { mutableStateOf(user.pregnancyWeek) }
    var showFullGuide by remember { mutableStateOf(false) }
    
    if (showFullGuide) {
        FullGuideView(week = selectedWeek, onBack = { showFullGuide = false })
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
                        Text("Your personal journey", fontSize = 12.sp, color = Color.Gray)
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
                                    "WEEK $selectedWeek", 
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
                    AnimatedContent(targetState = selectedWeek) { week ->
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
                                        Text("Baby Size", color = Color.White.copy(0.7f), fontSize = 12.sp)
                                        Text(
                                            getFruitForWeek(week),
                                            color = Color.White,
                                            fontSize = 28.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        Surface(color = Color.White.copy(0.2f), shape = CircleShape) {
                                            Text(
                                                "${(week * 0.7).toInt()} cm • ${(week * 20)} g",
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                                color = Color.White,
                                                fontSize = 10.sp
                                            )
                                        }
                                    }
                                    Text(getEmojiForWeek(week), fontSize = 60.sp)
                                }
                            }

                            Spacer(Modifier.height(24.dp))

                            // Daily Ritual Section
                            Text("Daily Rituals", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(16.dp))
                            
                            RitualRow("Folic Acid", "400mcg", "💊", Color(0xFFFFEBEE))
                            RitualRow("Water Intake", "2.5 Liters", "💧", Color(0xFFE3F2FD))
                            RitualRow("Kegel Exercise", "10 Reps", "🧘", Color(0xFFF3E5F5))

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
                                        Text("WEEK $week INSIGHT", fontWeight = FontWeight.Bold, color = primaryBlue, fontSize = 12.sp)
                                    }
                                    Spacer(Modifier.height(12.dp))
                                    Text(
                                        getBabyDevFact(week),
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
                                        Text("Read Full Guide", fontSize = 12.sp)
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
                                    Text(getNutritionTip(week), fontSize = 13.sp, color = Color(0xFF5D4037))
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
fun FullGuideView(week: Int, onBack: () -> Unit) {
    val primaryBlue = Color(0xFF004AAD)
    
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
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("Week $week Full Guide", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
        
        Column(modifier = Modifier.padding(24.dp)) {
            Text("What's Happening with Baby", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = primaryBlue)
            Spacer(Modifier.height(8.dp))
            Text(getFullDevFact(week), fontSize = 16.sp, lineHeight = 24.sp)
            
            Spacer(Modifier.height(32.dp))
            
            Text("Changes in Your Body", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = primaryBlue)
            Spacer(Modifier.height(8.dp))
            Text(getBodyChanges(week), fontSize = 16.sp, lineHeight = 24.sp)
            
            Spacer(Modifier.height(32.dp))
            
            Text("Nutrition & Wellness", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = primaryBlue)
            Spacer(Modifier.height(8.dp))
            Text(getNutritionTip(week), fontSize = 16.sp, lineHeight = 24.sp)
            
            Spacer(Modifier.height(40.dp))
            
            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = primaryBlue)
            ) {
                Text("Got it!")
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

// Data Providers
fun getFruitForWeek(week: Int): String = when(week) {
    in 1..3 -> "Vanilla Bean"
    in 4..5 -> "Poppy Seed"
    in 6..7 -> "Blueberry"
    8 -> "Raspberry"
    9 -> "Olive"
    10 -> "Prune"
    11 -> "Lime"
    12 -> "Plum"
    13 -> "Lemon"
    14 -> "Nectarine"
    15 -> "Apple"
    16 -> "Avocado"
    17 -> "Pear"
    18 -> "Sweet Potato"
    19 -> "Mango"
    20 -> "Banana"
    21 -> "Carrot"
    22 -> "Papaya"
    23 -> "Grapefruit"
    24 -> "Ear of Corn"
    25 -> "Rutabaga"
    26 -> "Scallion"
    27 -> "Cauliflower"
    28 -> "Eggplant"
    29 -> "Butternut Squash"
    30 -> "Cabbage"
    31 -> "Coconut"
    32 -> "Squash"
    33 -> "Pineapple"
    34 -> "Cantaloupe"
    35 -> "Honeydew"
    36 -> "Romaine Lettuce"
    37 -> "Swiss Chard"
    38 -> "Pumpkin"
    39 -> "Watermelon"
    else -> "Newborn Baby!"
}

fun getEmojiForWeek(week: Int): String = when(week) {
    in 1..13 -> "🌱"
    in 14..27 -> "👶"
    else -> "🧸"
}

fun getBabyDevFact(week: Int): String = when(week) {
    in 1..13 -> "Your baby is currently an embryo. Major organs like the heart and brain are starting to form. By the end of this trimester, the baby will have all its limbs and fingers!"
    in 14..27 -> "Your baby can now hear your heartbeat and voice. Their eyes can open and close, and they are starting to practice breathing by inhaling amniotic fluid."
    else -> "Your baby is gaining weight rapidly now to prepare for life outside the womb. Their brain is fully developed, and they are moving into the head-down position."
}

fun getFullDevFact(week: Int): String = when(week) {
    in 1..13 -> "During this first trimester, your baby goes from a single cell to a fully formed fetus. The neural tube (which becomes the brain and spinal cord) develops, and the tiny heart starts beating. Even though you can't feel it yet, they are moving their tiny limbs!"
    in 14..27 -> "This is the 'golden period'. Your baby is developing their unique fingerprints and can make facial expressions like squinting and frowning. Their hearing is sharp enough that they might jump at loud noises outside the womb."
    else -> "Your baby is busy packing on fat to stay warm after birth. Their lungs are producing surfactant, a substance that helps the air sacs in the lungs stay open. They are likely dreaming now during their sleep cycles!"
}

fun getBodyChanges(week: Int): String = when(week) {
    in 1..13 -> "You may experience fatigue, morning sickness, and frequent urination as your body ramps up hormone production (hCG and progesterone). Your breasts might feel tender as they prepare for milk production."
    in 14..27 -> "Morning sickness usually fades, replaced by increased energy. You'll start to show a 'baby bump' as your uterus grows. You might feel the first 'quickening'—tiny kicks that feel like butterflies."
    else -> "You might feel short of breath as your uterus pushes against your diaphragm. Backaches and swelling (edema) in the ankles are common. You may experience Braxton Hicks contractions as your body 'practices' for labor."
}

fun getNutritionTip(week: Int): String = when(week) {
    in 1..13 -> "Focus on Folic Acid and Vitamin B6 to help with early development and morning sickness. Stay hydrated to help with the increased blood volume."
    in 14..27 -> "Increase Iron and Vitamin C intake. Your blood volume is expanding significantly now, and iron helps prevent anemia. Magnesium can help with leg cramps."
    else -> "Omega-3 fatty acids (DHA) are vital now for your baby's final stage of brain development. Continue with calcium to keep your bones strong as the baby takes what it needs."
}
