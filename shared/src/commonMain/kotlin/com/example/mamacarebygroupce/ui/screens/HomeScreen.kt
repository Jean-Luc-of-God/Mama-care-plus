package com.example.mamacarebygroupce.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalUriHandler
import com.example.mamacarebygroupce.domain.models.User
import com.example.mamacarebygroupce.domain.logic.PregnancyEngine
import com.example.mamacarebygroupce.data.AppStrings

@Composable
fun HomeScreen(
    user: User,
    strings: AppStrings = AppStrings.English,
    onNavigateToRisk: () -> Unit = {},
    onNavigateToVisits: () -> Unit = {},
    onNavigateToVoiceRecorder: () -> Unit = {}
) {
    val isKinyarwanda = strings is AppStrings.Kinyarwanda
    val weeklyInfo = PregnancyEngine.getWeeklyInfo(user.pregnancyWeek, isKinyarwanda)
    val colorScheme = MaterialTheme.colorScheme
    val uriHandler = LocalUriHandler.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background)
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
                        .background(colorScheme.primaryContainer)
                ) {
                    Text("🤰", modifier = Modifier.align(Alignment.Center))
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    "MamaCare+",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.primary
                )
            }
            IconButton(onClick = {}) {
                Icon(Icons.Default.Notifications, null, tint = colorScheme.primary)
            }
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
                    colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${strings.week} ${user.pregnancyWeek}", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = colorScheme.primary)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(weeklyInfo.fruitEmoji, fontSize = 16.sp)
                                Spacer(Modifier.width(4.dp))
                                Text("${strings.sizeOfFruit} ${weeklyInfo.fruit}", fontSize = 16.sp, color = colorScheme.secondary, fontWeight = FontWeight.Bold)
                            }
                            Text("${strings.dueDate}: ${user.dueDate}", fontSize = 12.sp, color = colorScheme.onSurfaceVariant)
                        }

                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(80.dp)) {
                            val progressPercent = ((user.pregnancyWeek / 40f) * 100).toInt().coerceIn(0, 100)
                            Canvas(modifier = Modifier.size(70.dp)) {
                                drawArc(
                                    color = colorScheme.outlineVariant,
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = colorScheme.secondary,
                                    startAngle = -90f,
                                    sweepAngle = (user.pregnancyWeek / 40f) * 360f,
                                    useCenter = false,
                                    style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }
                            Text("$progressPercent%", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = colorScheme.onSurface)
                        }
                    }
                }
            }

            // 2. AI Health Status
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                    elevation = CardDefaults.cardElevation(1.dp)
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(24.dp).background(colorScheme.secondaryContainer, RoundedCornerShape(4.dp)), contentAlignment = Alignment.Center) {
                                    Text("🤖", fontSize = 12.sp)
                                }
                                Spacer(Modifier.width(12.dp))
                                Text(strings.aiHealthStatus, fontWeight = FontWeight.Bold, color = colorScheme.onSurface)
                            }
                            Surface(color = colorScheme.secondaryContainer, shape = RoundedCornerShape(12.dp)) {
                                Text(user.riskLevel, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), color = colorScheme.secondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            strings.stablePregnancyJourney,
                            fontSize = 12.sp, color = colorScheme.onSurfaceVariant, lineHeight = 18.sp
                        )
                        Spacer(Modifier.height(16.dp))
                        LinearProgressIndicator(
                            progress = { user.healthScore / 100f },
                            modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                            color = colorScheme.secondary,
                            trackColor = colorScheme.outlineVariant
                        )
                    }
                }
            }

            // 3. ANC Visit Card
            item {
                val isKinyarwanda = strings is AppStrings.Kinyarwanda
                val visits = if (user.lmpDate.isNotEmpty()) {
                    PregnancyEngine.calculateANCVisits(user.lmpDate, isKinyarwanda)
                } else emptyList()
                
                val nextVisitData = visits.firstOrNull { it.week >= user.pregnancyWeek }
                val visitIndex = if (nextVisitData != null) visits.indexOf(nextVisitData) + 1 else 0
                val visitName = if (visitIndex > 0) "ANC #$visitIndex" else strings.nextVisit

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                    elevation = CardDefaults.cardElevation(1.dp)
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(32.dp).background(colorScheme.primaryContainer, RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
                                    Text("📅", fontSize = 16.sp)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(strings.nextVisit.uppercase(), fontSize = 8.sp, color = colorScheme.primary, fontWeight = FontWeight.Bold)
                                    Text(nextVisitData?.date ?: user.nextVisit, fontSize = 18.sp, color = colorScheme.primary, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("${strings.visits} $visitName", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = colorScheme.onSurface)
                        Text(
                            nextVisitData?.purpose ?: strings.checkupScheduled,
                            fontSize = 12.sp, color = colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = onNavigateToVisits,
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = colorScheme.primary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(strings.viewDetails, fontSize = 14.sp, color = colorScheme.onPrimary)
                        }
                    }
                }
            }

            // Recommended Actions
            item {
                Text(strings.recommendedActions, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            }

            item {
                ActionItem(
                    title = strings.aiRiskCheck,
                    subtitle = strings.dailyCheckIn,
                    icon = null,
                    emoji = "📍",
                    iconBg = colorScheme.primary,
                    onClick = onNavigateToRisk
                )
            }
            
            item {
                ActionItem(
                    title = if(isKinyarwanda) "Inyandiko y'amajwi" else "Voice Recorder",
                    subtitle = if(isKinyarwanda) "Koresha ijwi ryawe wandike ibimenyetso cyangwa inyandiko." else "Use your voice to record symptoms or quick notes.",
                    icon = Icons.Default.Mic,
                    iconBg = Color(0xFFE91E63),
                    onClick = onNavigateToVoiceRecorder
                )
            }

            item {
                val (hospitalUrl, _) = user.getNearestHospitalInfo()
                ActionItem(
                    title = strings.findNearestHospital,
                    subtitle = strings.locateMaternityCenters,
                    emoji = "🏥",
                    iconBg = colorScheme.secondary,
                    onClick = { uriHandler.openUri(hospitalUrl) }
                )
            }

            // Milestone
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = colorScheme.primaryContainer.copy(alpha = 0.5f)
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("✨", fontSize = 20.sp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(strings.milestoneReached, fontWeight = FontWeight.Bold, color = colorScheme.primary)
                            Text(strings.healthyMealsTracked, fontSize = 12.sp, color = colorScheme.onSurfaceVariant)
                        }
                        Text("🎉", fontSize = 20.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun ActionItem(
    title: String, 
    subtitle: String, 
    iconBg: Color, 
    icon: ImageVector? = null,
    emoji: String? = null,
    onClick: () -> Unit = {}
) {
    val colorScheme = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).background(iconBg, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                if (icon != null) {
                    Icon(icon, contentDescription = null, tint = Color.White)
                } else if (emoji != null) {
                    Text(emoji, color = Color.White)
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = colorScheme.onSurface)
                Text(subtitle, fontSize = 11.sp, color = colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Default.Notifications, null, tint = colorScheme.primary.copy(alpha = 0.3f), modifier = Modifier.size(20.dp))
        }
    }
}
