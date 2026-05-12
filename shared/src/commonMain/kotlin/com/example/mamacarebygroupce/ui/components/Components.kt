package com.example.mamacarebygroupce.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mamacarebygroupce.ui.screens.Screen
import kotlin.math.roundToInt

@Composable
fun DraggableAIButton(onClick: () -> Unit) {
    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(0f) }

    Box(modifier = Modifier.fillMaxSize()) {
        Surface(
            modifier = Modifier
                .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                .size(64.dp)
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp)
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        offsetX += dragAmount.x
                        offsetY += dragAmount.y
                    }
                }
                .clickable { onClick() },
            shape = CircleShape,
            color = Color(0xFF004AAD),
            shadowElevation = 10.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.SmartToy,
                    contentDescription = "AI Assistant",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}

@Composable
fun MamaNavbar(currentScreen: Screen, onScreenSelected: (Screen) -> Unit) {
    val colorScheme = MaterialTheme.colorScheme

    Surface(
        shadowElevation = 16.dp,
        tonalElevation = 8.dp,
        color = colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        NavigationBar(
            containerColor = colorScheme.surface,
            modifier = Modifier.height(80.dp)
        ) {
            val items = listOf(
                NavbarItem("HOME", Icons.Default.Home, Screen.Home),
                NavbarItem("JOURNEY", Icons.Default.Favorite, Screen.Pregnancy),
                NavbarItem("VISITS", Icons.Default.DateRange, Screen.Visits),
                NavbarItem("RISK", Icons.Default.Warning, Screen.Risk),
                NavbarItem("ACCOUNT", Icons.Default.Person, Screen.Account),
                NavbarItem("VOICE", Icons.Default.Mic, Screen.VoiceRecorder)
            )

            items.forEach { item ->
                val isSelected = currentScreen == item.screen
                NavigationBarItem(
                    selected = isSelected,
                    alwaysShowLabel = false, // Fix: Show label only when selected to save space
                    onClick = { onScreenSelected(item.screen) },
                    icon = {
                        Icon(
                            item.icon,
                            contentDescription = item.label,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    label = {
                        Text(
                            item.label,
                            fontSize = 9.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = colorScheme.primary,
                        selectedTextColor = colorScheme.primary,
                        unselectedIconColor = colorScheme.onSurfaceVariant,
                        unselectedTextColor = colorScheme.onSurfaceVariant,
                        indicatorColor = colorScheme.primaryContainer
                    )
                )
            }
        }
    }
}

data class NavbarItem(val label: String, val icon: ImageVector, val screen: Screen)