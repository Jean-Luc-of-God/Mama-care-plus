package com.example.mamacarebygroupce.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun NotificationsScreen(
    strings: com.example.mamacarebygroupce.data.AppStrings = com.example.mamacarebygroupce.data.AppStrings.English,
    onBack: () -> Unit
) {
    val bgLight = Color(0xFFF8FBFF)
    val primaryBlue = Color(0xFF004AAD)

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
                Icon(Icons.Default.ArrowBack, contentDescription = strings.back)
            }
            Text(
                strings.notifications,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF003366),
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        val notifications = listOf(
            NotificationItem("Upcoming Appointment", "Your ANC visit with Dr. Sarah is tomorrow at 10:30 AM.", "2h ago"),
            NotificationItem("Health Tip", "Remember to take your folic acid supplements today!", "5h ago"),
            NotificationItem("Risk Check Reminder", "Time for your daily symptom check-in.", "1d ago")
        )

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(notifications) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(1.dp)
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(40.dp).background(primaryBlue.copy(0.1f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Notifications, null, tint = primaryBlue, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text(item.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(item.message, fontSize = 12.sp, color = Color.Gray)
                        }
                        Text(item.time, fontSize = 10.sp, color = Color.LightGray)
                    }
                }
            }
        }
    }
}

data class NotificationItem(val title: String, val message: String, val time: String)
