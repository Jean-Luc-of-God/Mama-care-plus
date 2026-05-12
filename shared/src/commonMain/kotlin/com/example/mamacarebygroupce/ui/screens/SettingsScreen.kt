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
    strings: com.example.mamacarebygroupce.data.AppStrings = com.example.mamacarebygroupce.data.AppStrings.English,
    onBack: () -> Unit,
    onLogout: () -> Unit,
    onNavigateToPrivacy: () -> Unit,
    onNavigateToTerms: () -> Unit,
    onNavigateToHelp: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    isDarkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit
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
                .padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = strings.back, tint = colorScheme.onSurfaceVariant)
            }
            Text(
                strings.settings,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            // Section: APP PREFERENCES
            SettingsSectionTitle(if(strings is com.example.mamacarebygroupce.data.AppStrings.Kinyarwanda) "AMAHITAMO YA APULIKASIYO" else "APP PREFERENCES", colorScheme.primary)
            SettingsCard {
                SettingsItem(if(strings is com.example.mamacarebygroupce.data.AppStrings.Kinyarwanda) "Ururimi" else "Language", if(strings is com.example.mamacarebygroupce.data.AppStrings.Kinyarwanda) "Ikinyarwanda" else "English (US)", Icons.Default.Language)
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = colorScheme.outlineVariant)
                SettingsToggleItem(if(strings is com.example.mamacarebygroupce.data.AppStrings.Kinyarwanda) "Uburyo bw'umwijima" else "Dark Mode", "System Default", Icons.Default.Brightness4, isDarkMode, onToggleDarkMode)
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = colorScheme.outlineVariant)
                SettingsItem(strings.notifications, if(strings is com.example.mamacarebygroupce.data.AppStrings.Kinyarwanda) "Genzura imenyesha ryose" else "Manage all alert types", Icons.Default.NotificationsActive, onClick = onNavigateToNotifications)
            }

            Spacer(Modifier.height(24.dp))

            // Section: LEGAL & POLICIES
            SettingsSectionTitle(if(strings is com.example.mamacarebygroupce.data.AppStrings.Kinyarwanda) "AMATEGEKO N'AMABWIRIZA" else "LEGAL & POLICIES", colorScheme.secondary)
            SettingsCard {
                SettingsItem(
                    if(strings is com.example.mamacarebygroupce.data.AppStrings.Kinyarwanda) "Amabwiriza y'ibanga" else "Privacy Policy",
                    if(strings is com.example.mamacarebygroupce.data.AppStrings.Kinyarwanda) "Uko turesha amakuru yawe" else "How we handle your health data",
                    Icons.Default.PrivacyTip,
                    onClick = onNavigateToPrivacy
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = colorScheme.outlineVariant)
                SettingsItem(
                    if(strings is com.example.mamacarebygroupce.data.AppStrings.Kinyarwanda) "Amategeko na Serivisi" else "Terms of Service",
                    "MamaCare+ usage agreement",
                    Icons.Default.Description,
                    onClick = onNavigateToTerms
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = colorScheme.outlineVariant)
                SettingsItem("Data Protection (GDPR)", if(strings is com.example.mamacarebygroupce.data.AppStrings.Kinyarwanda) "Uburenganzira bwawe" else "Your rights over your medical history", Icons.Default.GppGood)
            }

            Spacer(Modifier.height(24.dp))

            // Section: ABOUT
            SettingsSectionTitle(if(strings is com.example.mamacarebygroupce.data.AppStrings.Kinyarwanda) "IBYEREKEYE APULIKASIYO" else "ABOUT", colorScheme.onSurfaceVariant)
            SettingsCard {
                SettingsItem(if(strings is com.example.mamacarebygroupce.data.AppStrings.Kinyarwanda) "Amakuru ya Verisiyo" else "Version Info", "MamaCare+ Premium 2.4.12", Icons.Default.Info)
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = colorScheme.outlineVariant)
                SettingsItem(strings.helpCenter, if(strings is com.example.mamacarebygroupce.data.AppStrings.Kinyarwanda) "Vugana n'itsinda ry'abaganga" else "Contact our medical team", Icons.Default.SupportAgent, onClick = onNavigateToHelp)
            }

            Spacer(Modifier.height(40.dp))

            // Logout Button
            Button(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colorScheme.errorContainer.copy(alpha = 0.2f)),
                shape = RoundedCornerShape(28.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Filled.Logout, null, tint = colorScheme.error)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.logout, color = colorScheme.error, fontWeight = FontWeight.Bold)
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
fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(1.dp),
        content = content
    )
}

@Composable
fun SettingsItem(title: String, subtitle: String, icon: ImageVector, onClick: () -> Unit = {}) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(colorScheme.primaryContainer.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = colorScheme.primary, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold, color = colorScheme.onSurface, fontSize = 14.sp)
            Text(subtitle, fontSize = 12.sp, color = colorScheme.onSurfaceVariant)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = colorScheme.outline)
    }
}

@Composable
fun SettingsToggleItem(title: String, subtitle: String, icon: ImageVector, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(colorScheme.primaryContainer.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = colorScheme.primary, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold, color = colorScheme.onSurface, fontSize = 14.sp)
            Text(subtitle, fontSize = 12.sp, color = colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colorScheme.onPrimary,
                checkedTrackColor = colorScheme.primary
            )
        )
    }
}
