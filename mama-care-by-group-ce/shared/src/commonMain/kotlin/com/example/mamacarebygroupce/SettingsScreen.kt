package com.example.mamacarebygroupce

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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit,
    onNavigateToPrivacy: () -> Unit,
    onNavigateToTerms: () -> Unit,
    onNavigateToHelp: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    isDarkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit
) {
    val bgLight = if (isDarkMode) Color(0xFF121212) else Color(0xFFF8FBFF)
    val primaryBlue = Color(0xFF004AAD)
    val textGrey = Color(0xFF666666)
    val textDark = if (isDarkMode) Color.White else Color(0xFF003366)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgLight)
            .verticalScroll(rememberScrollState())
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = textGrey)
            }
            Text(
                "Settings",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = textDark,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            // Section: APP PREFERENCES
            SettingsSectionTitle("APP PREFERENCES", primaryBlue)
            SettingsCard(isDarkMode) {
                SettingsItem("Language", "English (US)", Icons.Default.Language, isDarkMode)
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = Color.LightGray)
                SettingsToggleItem("Dark Mode", "System Default", Icons.Default.Brightness4, isDarkMode, isDarkMode, onToggleDarkMode)
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = Color.LightGray)
                SettingsItem("Notifications", "Manage all alert types", Icons.Default.NotificationsActive, isDarkMode, onClick = onNavigateToNotifications)
            }

            Spacer(Modifier.height(24.dp))

            // Section: LEGAL & POLICIES
            SettingsSectionTitle("LEGAL & POLICIES", Color(0xFF00875A))
            SettingsCard(isDarkMode) {
                SettingsItem(
                    "Privacy Policy",
                    "How we handle your health data",
                    Icons.Default.PrivacyTip,
                    isDarkMode,
                    onClick = onNavigateToPrivacy
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = Color.LightGray)
                SettingsItem(
                    "Terms of Service",
                    "MamaCare+ usage agreement",
                    Icons.Default.Description,
                    isDarkMode,
                    onClick = onNavigateToTerms
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = Color.LightGray)
                SettingsItem("Data Protection (GDPR)", "Your rights over your medical history", Icons.Default.GppGood, isDarkMode)
            }

            Spacer(Modifier.height(24.dp))

            // Section: ABOUT
            SettingsSectionTitle("ABOUT", textGrey)
            SettingsCard(isDarkMode) {
                SettingsItem("Version Info", "MamaCare+ Premium 2.4.12", Icons.Default.Info, isDarkMode)
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = Color.LightGray)
                SettingsItem("Help & Support", "Contact our medical team", Icons.Default.SupportAgent, isDarkMode, onClick = onNavigateToHelp)
            }

            Spacer(Modifier.height(40.dp))

            // Logout Button
            Button(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFEE8E8)),
                shape = RoundedCornerShape(28.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Filled.Logout, null, tint = Color.Red)
                    Spacer(Modifier.width(8.dp))
                    Text("Logout Session", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
fun SettingsSectionTitle(title: String, color: Color) {
    Text(
        text = title,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = color,
        modifier = Modifier.padding(start = 8.dp, bottom = 12.dp)
    )
}

@Composable
fun SettingsCard(isDarkMode: Boolean, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = if (isDarkMode) Color(0xFF1E1E1E) else Color.White),
        elevation = CardDefaults.cardElevation(1.dp),
        content = content
    )
}

@Composable
fun SettingsItem(title: String, subtitle: String, icon: ImageVector, isDarkMode: Boolean, onClick: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(if (isDarkMode) Color(0xFF2C2C2C) else Color(0xFFF5F9FF), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = Color(0xFF004AAD), modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold, color = if (isDarkMode) Color.White else Color(0xFF003366), fontSize = 14.sp)
            Text(subtitle, fontSize = 12.sp, color = if (isDarkMode) Color.LightGray else Color(0xFF666666))
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color.LightGray)
    }
}

@Composable
fun SettingsToggleItem(title: String, subtitle: String, icon: ImageVector, isDarkMode: Boolean, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(if (isDarkMode) Color(0xFF2C2C2C) else Color(0xFFF5F9FF), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = Color(0xFF004AAD), modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold, color = if (isDarkMode) Color.White else Color(0xFF003366), fontSize = 14.sp)
            Text(subtitle, fontSize = 12.sp, color = if (isDarkMode) Color.LightGray else Color(0xFF666666))
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Color(0xFF004AAD)
            )
        )
    }
}
