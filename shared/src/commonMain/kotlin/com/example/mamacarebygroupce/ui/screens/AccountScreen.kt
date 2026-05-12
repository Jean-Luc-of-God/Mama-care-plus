package com.example.mamacarebygroupce.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mamacarebygroupce.domain.models.User
import com.example.mamacarebygroupce.domain.logic.PregnancyEngine
import com.example.mamacarebygroupce.data.AppStrings

@Composable
fun AccountScreen(
    user: User,
    strings: AppStrings = AppStrings.English,
    onNavigateToInfo: () -> Unit,
    onNavigateToSecurity: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToHelp: () -> Unit,
    onLogout: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "MamaCare+",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.primary
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onNavigateToNotifications) {
                    Icon(Icons.Default.Notifications, null, tint = colorScheme.primary)
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(colorScheme.primaryContainer)
                ) {
                    Text("🤰", modifier = Modifier.align(Alignment.Center), fontSize = 16.sp)
                }
            }
        }

        Column(
            modifier = Modifier.padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(24.dp))
            // Large Avatar
            Box(contentAlignment = Alignment.BottomEnd) {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(colorScheme.primaryContainer)
                ) {
                    Text("👩‍⚕️", modifier = Modifier.align(Alignment.Center), fontSize = 60.sp)
                }
                Surface(
                    modifier = Modifier.size(32.dp),
                    shape = CircleShape,
                    color = colorScheme.secondary,
                    shadowElevation = 4.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Edit, null, tint = colorScheme.onSecondary, modifier = Modifier.size(16.dp))
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Text(user.fullName, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = colorScheme.onBackground)
            Text("🤰 ${user.pregnancyWeek} ${strings.weeksPregnant}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = colorScheme.secondary)
            Text("${strings.dueDate}: ${user.dueDate}", fontSize = 12.sp, color = colorScheme.onSurfaceVariant)

            Spacer(Modifier.height(32.dp))

            // Stats Row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                AccountStatCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Favorite,
                    label = strings.healthScore.uppercase(),
                    value = "${user.healthScore}%",
                    iconColor = colorScheme.primary,
                    bgColor = colorScheme.primaryContainer.copy(alpha = 0.5f)
                )
                
                val isKinyarwanda = strings is AppStrings.Kinyarwanda
                val visits = if (user.lmpDate.isNotEmpty()) {
                    PregnancyEngine.calculateANCVisits(user.lmpDate, isKinyarwanda)
                } else emptyList<PregnancyEngine.ANCVisit>()
                val nextVisitDate = visits.firstOrNull { it.week >= user.pregnancyWeek }?.date ?: user.nextVisit

                AccountStatCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.CalendarMonth,
                    label = strings.nextVisit.uppercase(),
                    value = nextVisitDate,
                    iconColor = colorScheme.secondary,
                    bgColor = colorScheme.secondaryContainer,
                    valueSize = 14.sp
                )
            }

            Spacer(Modifier.height(32.dp))

            // General Section Header
            Row(Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                Text(
                    if(strings is com.example.mamacarebygroupce.data.AppStrings.Kinyarwanda) "RUSANGE" else "GENERAL",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.primary
                )
            }

            // Menu Options: General
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                elevation = CardDefaults.cardElevation(1.dp)
            ) {
                Column(Modifier.padding(vertical = 8.dp)) {
                    AccountMenuItem(strings.personalDetails, Icons.Default.Person, onNavigateToInfo)
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = colorScheme.outlineVariant)
                    AccountMenuItem(strings.security, Icons.Default.Security, onNavigateToSecurity)
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = colorScheme.outlineVariant)
                    AccountMenuItem(strings.notifications, Icons.Default.Notifications, onNavigateToNotifications)
                }
            }

            Spacer(Modifier.height(24.dp))

            // App Section Header
            Row(Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                Text(
                    if(strings is com.example.mamacarebygroupce.data.AppStrings.Kinyarwanda) "APULIKASIYO" else "APPLICATION",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.primary
                )
            }

            // Menu Options: App
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                elevation = CardDefaults.cardElevation(1.dp)
            ) {
                Column(Modifier.padding(vertical = 8.dp)) {
                    AccountMenuItem(strings.helpCenter, Icons.Default.Help, onNavigateToHelp)
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = colorScheme.outlineVariant)
                    AccountMenuItem(strings.settings, Icons.Default.Settings, onNavigateToSettings)
                }
            }

            Spacer(Modifier.height(32.dp))

            // Logout Button
            Button(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth().height(60.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colorScheme.errorContainer),
                shape = RoundedCornerShape(30.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Filled.Logout, null, tint = colorScheme.error)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.logout, color = colorScheme.error, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(16.dp))
            Text(
                "${strings.version} 2.4.12 • MAMACARE+ PREMIUM",
                fontSize = 10.sp,
                color = colorScheme.outline,
                letterSpacing = 1.sp
            )
            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
fun AccountStatCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    value: String,
    iconColor: Color,
    bgColor: Color,
    valueSize: androidx.compose.ui.unit.TextUnit = 20.sp
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = bgColor
    ) {
        Column(Modifier.padding(16.dp)) {
            Icon(icon, null, tint = iconColor, modifier = Modifier.size(24.dp))
            Spacer(Modifier.height(8.dp))
            Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, fontSize = valueSize, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
fun AccountMenuItem(title: String, icon: ImageVector, onClick: () -> Unit = {}) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(16.dp))
        Text(title, modifier = Modifier.weight(1f), fontSize = 14.sp, fontWeight = FontWeight.Medium, color = colorScheme.onSurface)
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = colorScheme.outline)
    }
}
