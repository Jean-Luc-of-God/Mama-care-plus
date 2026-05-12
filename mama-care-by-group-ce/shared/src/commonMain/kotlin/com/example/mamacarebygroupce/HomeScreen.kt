package com.example.mamacarebygroupce

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HomeScreen(user: User, onNavigateToRisk: () -> Unit = {}, onNavigateToVisits: () -> Unit = {}) {
    val primaryBlue = Color(0xFF004AAD)
    val secondaryGreen = Color(0xFF00875A)
    val bgLightGreen = Color(0xFFE0F7F1)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.LightGray)
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    "MamaCare+",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = primaryBlue
                )
            }
            Icon(Icons.Default.Notifications, null, tint = primaryBlue, modifier = Modifier.size(24.dp))
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. Progress Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        // Background watermark icon
                        Icon(
                            Icons.Default.SmartToy, 
                            null,
                            modifier = Modifier
                                .size(120.dp)
                                .align(Alignment.BottomEnd)
                                .offset(x = 20.dp, y = 20.dp)
                                .alpha(0.05f),
                            tint = MaterialTheme.colorScheme.onSurface
                        )

                        Row(
                            modifier = Modifier.padding(24.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Week ${user.pregnancyWeek}", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = primaryBlue)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("🍴", fontSize = 16.sp) 
                                    Spacer(Modifier.width(4.dp))
                                    Text("Size of a Cantaloupe", fontSize = 16.sp, color = secondaryGreen, fontWeight = FontWeight.Bold)
                                }
                                Text("Due Date: ${user.dueDate}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(80.dp)) {
                                Canvas(modifier = Modifier.size(70.dp)) {
                                    drawArc(
                                        color = Color(0xFFE0E0E0),
                                        startAngle = 0f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                    drawArc(
                                        color = secondaryGreen,
                                        startAngle = -90f,
                                        sweepAngle = 360f * (user.healthScore / 100f),
                                        useCenter = false,
                                        style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                }
                                Text("${user.healthScore}%", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }

            // 2. AI Health Status
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(1.dp)
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(24.dp).background(secondaryGreen.copy(0.1f), RoundedCornerShape(4.dp)), contentAlignment = Alignment.Center) {
                                    Text("📈", fontSize = 12.sp)
                                }
                                Spacer(Modifier.width(12.dp))
                                Text("AI Health Status", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            }
                            Surface(color = bgLightGreen, shape = RoundedCornerShape(12.dp)) {
                                Text("Low Risk", modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), color = secondaryGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Your vital signs and latest lab results indicate a stable and healthy pregnancy journey.",
                            fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 18.sp
                        )
                        Spacer(Modifier.height(16.dp))
                        LinearProgressIndicator(
                            progress = { user.healthScore / 100f },
                            modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                            color = secondaryGreen,
                            trackColor = Color(0xFFE0E0E0)
                        )
                    }
                }
            }

            // 3. ANC Visit Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(1.dp)
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(32.dp).background(Color(0xFFE8F0FE), RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
                                    Text("🗓️", fontSize = 16.sp)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text("NEXT VISIT", fontSize = 8.sp, color = primaryBlue, fontWeight = FontWeight.Bold)
                                    Text(user.nextVisit, fontSize = 18.sp, color = primaryBlue, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("ANC Visit #4", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                        Text(
                            "General checkup and ultrasound scheduled with Dr. Sarah Chen.",
                            fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = onNavigateToVisits,
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = primaryBlue),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("View Details", fontSize = 14.sp, color = Color.White)
                        }
                    }
                }
            }

            // Recommended Actions
            item {
                Text("Recommended Actions", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            }

            item {
                ActionItem(
                    title = "AI Risk Check",
                    subtitle = "A 2-minute daily check-in to monitor your symptoms.",
                    iconBg = Color.Black,
                    onClick = onNavigateToRisk
                )
            }
            item {
                ActionItem(
                    title = "Find Nearest Hospital",
                    subtitle = "Locate maternity care centers near your current location.",
                    iconBg = primaryBlue,
                    onClick = { /* Internal Map Navigation */ }
                )
            }

            // Milestone
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSystemInDarkTheme()) Color(0xFF3E2723) else Color(0xFFFFF3E0)
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("⭐", fontSize = 20.sp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Milestone Reached!", fontWeight = FontWeight.Bold, color = if (isSystemInDarkTheme()) Color(0xFFFFAB91) else Color(0xFFE65100))
                            Text("You've tracked 50 healthy meals this month. Great job!", fontSize = 12.sp, color = if (isSystemInDarkTheme()) Color(0xFFFFAB91).copy(0.8f) else Color(0xFFE65100).copy(0.8f))
                        }
                        Text("🎉", fontSize = 20.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun ActionItem(title: String, subtitle: String, iconBg: Color, onClick: () -> Unit = {}) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).background(iconBg, RoundedCornerShape(12.dp)))
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("→", fontSize = 20.sp, color = Color(0xFF004AAD), fontWeight = FontWeight.Bold)
        }
    }
}
