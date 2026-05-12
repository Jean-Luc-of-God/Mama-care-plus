package com.example.mamacarebygroupce

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mamacarebygroupce.models.AppNotification

@Composable
fun NotificationsScreen(onBack: () -> Unit) {
    val bgLight = Color(0xFFF8FBFF)
    val primaryBlue = Color(0xFF004AAD)

    // Sample notifications using the real AppNotification model
    val notifications = listOf(
        AppNotification(
            id = "1",
            type = "APPOINTMENT",
            title = "Upcoming ANC Appointment",
            message = "Your antenatal care visit is scheduled for tomorrow at 10:30 AM.",
            sentTime = System.currentTimeMillis(),
            priority = "HIGH",
            isRead = false
        ),
        AppNotification(
            id = "2",
            type = "WEEKLY_UPDATE",
            title = "Weekly Health Tip",
            message = "Remember to take your folic acid supplements today!",
            sentTime = System.currentTimeMillis(),
            priority = "NORMAL",
            isRead = true
        ),
        AppNotification(
            id = "3",
            type = "RISK_ALERT",
            title = "Risk Check Reminder",
            message = "Time for your daily symptom check-in. Stay safe!",
            sentTime = System.currentTimeMillis(),
            priority = "URGENT",
            isRead = false
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgLight)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Text(
                "Notifications",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF003366),
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        if (notifications.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No notifications yet", color = Color.Gray)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(notifications) { notification ->
                    val isUnread = !notification.isRead
                    val cardColor = if (isUnread) Color(0xFFEEF4FF) else Color.White
                    val iconTint = when (notification.type) {
                        "RISK_ALERT" -> Color(0xFFD32F2F)
                        "APPOINTMENT" -> Color(0xFF004AAD)
                        else -> Color(0xFF388E3C)
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = cardColor),
                        elevation = CardDefaults.cardElevation(1.dp)
                    ) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(iconTint.copy(0.1f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                val icon = when (notification.type) {
                                    "RISK_ALERT" -> Icons.Default.Warning
                                    "APPOINTMENT" -> Icons.Default.DateRange
                                    else -> Icons.Default.Notifications
                                }
                                Icon(icon, null, tint = iconTint, modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(16.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    notification.title,
                                    fontWeight = if (isUnread) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 14.sp
                                )
                                Text(notification.message, fontSize = 12.sp, color = Color.Gray)
                                if (notification.priority == "URGENT") {
                                    Text("⚠ Urgent", fontSize = 10.sp, color = Color(0xFFD32F2F))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
