package com.example.mamacarebygroupce

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DraggableAIButton(
    onClick: () -> Unit,
    onLongClick: () -> Unit = {}
) {
    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(0f) }
    var isHidden by remember { mutableStateOf(false) }
    var side by remember { mutableStateOf(Alignment.CenterEnd) }
    
    val density = LocalDensity.current
    val buttonSize = 64.dp
    val buttonSizePx = with(density) { buttonSize.toPx() }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val screenWidth = with(density) { maxWidth.toPx() }
        val screenHeight = with(density) { maxHeight.toPx() }

        // Animate visibility based on hidden state
        val alpha by animateFloatAsState(if (isHidden) 0.3f else 1f)
        val translationX by animateFloatAsState(
            targetValue = if (isHidden) {
                if (offsetX > screenWidth / 2) (buttonSizePx / 2) else (-buttonSizePx / 2)
            } else 0f,
            animationSpec = tween(300)
        )

        Surface(
            modifier = Modifier
                .offset { 
                    IntOffset(
                        (offsetX + translationX).roundToInt(), 
                        offsetY.roundToInt()
                    ) 
                }
                .size(buttonSize)
                .padding(8.dp)
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { isHidden = false },
                        onDragEnd = {
                            // Snap to nearest side and "hide" if close to edge
                            if (offsetX > screenWidth * 0.7f || offsetX < screenWidth * 0.1f) {
                                isHidden = true
                            }
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            offsetX = (offsetX + dragAmount.x).coerceIn(-50f, screenWidth - buttonSizePx + 50f)
                            offsetY = (offsetY + dragAmount.y).coerceIn(0f, screenHeight - buttonSizePx)
                        }
                    )
                }
                .combinedClickable(
                    onClick = { 
                        if (isHidden) isHidden = false 
                        else onClick() 
                    },
                    onLongClick = onLongClick
                ),
            shape = CircleShape,
            color = Color(0xFF004AAD).copy(alpha = alpha),
            shadowElevation = if (isHidden) 2.dp else 10.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isHidden) Icons.Default.ChevronLeft else Icons.Default.SmartToy,
                    contentDescription = "AI Assistant",
                    tint = Color.White,
                    modifier = Modifier.size(if (isHidden) 24.dp else 32.dp)
                )
            }
        }
    }
}

@Composable
fun MamaNavbar(currentScreen: Screen, onScreenSelected: (Screen) -> Unit) {
    Surface(
        shadowElevation = 16.dp,
        tonalElevation = 8.dp,
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.height(80.dp)
        ) {
            val items = listOf(
                NavbarItem("HOME", Icons.Default.Home, Screen.Home),
                NavbarItem("PREGNANCY", Icons.Default.Favorite, Screen.Pregnancy),
                NavbarItem("VISITS", Icons.Default.DateRange, Screen.Visits),
                NavbarItem("RISK", Icons.Default.Warning, Screen.Risk), 
                NavbarItem("ACCOUNT", Icons.Default.Person, Screen.Account)
            )

            items.forEach { item ->
                val isSelected = currentScreen == item.screen
                NavigationBarItem(
                    selected = isSelected,
                    onClick = { onScreenSelected(item.screen) },
                    icon = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            if (isSelected) {
                                Surface(
                                    modifier = Modifier.size(40.dp, 32.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(0xFFE0F7F1)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            item.icon,
                                            contentDescription = item.label,
                                            tint = Color(0xFF00875A),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            } else {
                                Icon(
                                    item.icon,
                                    contentDescription = item.label,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    },
                    label = {
                        Text(
                            item.label,
                            fontSize = 9.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) Color(0xFF00875A) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = Color.Transparent
                    )
                )
            }
        }
    }
}

data class NavbarItem(val label: String, val icon: ImageVector, val screen: Screen)
