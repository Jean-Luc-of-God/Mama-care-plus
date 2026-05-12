package com.example.mamacarebygroupce.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storage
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
fun SecurityScreen(
    strings: com.example.mamacarebygroupce.data.AppStrings = com.example.mamacarebygroupce.data.AppStrings.English,
    onBack: () -> Unit,
    onOpenTerms: () -> Unit = {},
    onOpenPrivacy: () -> Unit = {},
    onOpenDataUsage: () -> Unit = {}
) {
    val colorScheme = MaterialTheme.colorScheme
    val primaryBlue = Color(0xFF004AAD)
    val secondaryGreen = Color(0xFF00875A)

    var biometricEnabled by remember { mutableStateOf(true) }
    var alertsEnabled by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = strings.back, tint = colorScheme.onBackground)
            }

            Text(
                text = strings.security,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.primary,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            Text(
                text = if(strings is com.example.mamacarebygroupce.data.AppStrings.Kinyarwanda) "AMAKURU KURI APULIKASIYO" else "ABOUT THE PLATFORM",
                color = secondaryGreen,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if(strings is com.example.mamacarebygroupce.data.AppStrings.Kinyarwanda) "Urubuga rwanyu rwizewe." else "Your Digital Sanctuary.",
                color = primaryBlue,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = if(strings is com.example.mamacarebygroupce.data.AppStrings.Kinyarwanda) "MamaCare+ irinda amakuru y'ubuzima bwawe kandi ikagufasha mu rugendo rwawe rw'isama." else "MamaCare+ protects your health information and supports safe access to your pregnancy journey.",
                color = colorScheme.onSurfaceVariant,
                fontSize = 15.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Info, contentDescription = "App Version", tint = colorScheme.primary)
                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if(strings is com.example.mamacarebygroupce.data.AppStrings.Kinyarwanda) "Verisiyo ya apulikasiyo" else "App Version",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurface
                        )
                        Text(
                            text = "Build 2.4.1 (Stable Release)",
                            color = colorScheme.onSurfaceVariant,
                            fontSize = 14.sp
                        )
                    }

                    Text(
                        text = if(strings is com.example.mamacarebygroupce.data.AppStrings.Kinyarwanda) "IGEZEHO" else "UP TO DATE",
                        color = colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = if(strings is com.example.mamacarebygroupce.data.AppStrings.Kinyarwanda) "Amahitamo y'umutekano" else "Security Options",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column {
                    SecuritySwitchItem(
                        title = if(strings is com.example.mamacarebygroupce.data.AppStrings.Kinyarwanda) "Kwinjira n'ibikumwe" else "Biometric Login",
                        subtitle = if(strings is com.example.mamacarebygroupce.data.AppStrings.Kinyarwanda) "Koresha igikumwe cyangwa mu maso" else "Use fingerprint or face unlock",
                        icon = Icons.Default.Security,
                        checked = biometricEnabled,
                        onCheckedChange = { biometricEnabled = it }
                    )

                    HorizontalDivider(thickness = 0.5.dp, color = colorScheme.outlineVariant)

                    SecuritySwitchItem(
                        title = if(strings is com.example.mamacarebygroupce.data.AppStrings.Kinyarwanda) "Imenyesha ry'umutekano" else "Security Alerts",
                        subtitle = if(strings is com.example.mamacarebygroupce.data.AppStrings.Kinyarwanda) "Bona imenyesha ry'ibikorwa bya konti" else "Get alerts for important account activity",
                        icon = Icons.Default.Lock,
                        checked = alertsEnabled,
                        onCheckedChange = { alertsEnabled = it }
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = if(strings is com.example.mamacarebygroupce.data.AppStrings.Kinyarwanda) "Amategeko n'Ibanga" else "Legal & Privacy",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column {
                    SecurityMenuItem(
                        title = if(strings is com.example.mamacarebygroupce.data.AppStrings.Kinyarwanda) "Amategeko n'amabwiriza" else "Terms & Conditions",
                        icon = Icons.Default.Policy,
                        onClick = onOpenTerms
                    )

                    HorizontalDivider(thickness = 0.5.dp, color = colorScheme.outlineVariant)

                    SecurityMenuItem(
                        title = if(strings is com.example.mamacarebygroupce.data.AppStrings.Kinyarwanda) "Amabwiriza y'ibanga" else "Privacy Policy",
                        icon = Icons.Default.Security,
                        onClick = onOpenPrivacy
                    )

                    HorizontalDivider(thickness = 0.5.dp, color = colorScheme.outlineVariant)

                    SecurityMenuItem(
                        title = if(strings is com.example.mamacarebygroupce.data.AppStrings.Kinyarwanda) "Ikoreshwa ry'amakuru" else "Your Data Usage",
                        icon = Icons.Default.Storage,
                        onClick = onOpenDataUsage
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun SecurityMenuItem(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = title, tint = colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = title,
            modifier = Modifier.weight(1f),
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = colorScheme.onSurface
        )

        Icon(
            Icons.AutoMirrored.Filled.ArrowForwardIos,
            contentDescription = "Open $title",
            tint = colorScheme.outline,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
fun SecuritySwitchItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = title, tint = colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = colorScheme.onSurface
            )
            Text(
                text = subtitle,
                fontSize = 13.sp,
                color = colorScheme.onSurfaceVariant
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}