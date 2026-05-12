package com.example.mamacarebygroupce.notifications

import android.content.Context
import com.example.mamacarebygroupce.domain.logic.PregnancyEngine

class AndroidNotificationService(private val context: Context) : NotificationService {
    override fun scheduleANCNotifications(visits: List<PregnancyEngine.ANCVisit>) {
        ANCNotificationManager.scheduleANCNotifications(context, visits)
        
        NotificationScheduler.scheduleNotification(
            context,
            "MamaCare Sync Active 📋",
            "Successfully scheduled ${visits.size} clinical milestones for your journey.",
            500, 
            101
        )

        val currentTime = System.currentTimeMillis()
        val nextVisit = visits.firstOrNull { 
            try {
                val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                val date = sdf.parse(it.date)
                date != null && date.time > currentTime
            } catch (e: Exception) { false }
        }

        if (nextVisit != null) {
            // Updated to show the EXACT date calculated
            NotificationScheduler.scheduleNotification(
                context,
                "Upcoming Visit: Week ${nextVisit.week}",
                "Date: ${nextVisit.date}. Goal: ${nextVisit.purpose}. (Real alert triggers 24h before!)",
                2500,
                102
            )
        }

        NotificationScheduler.scheduleNotification(
            context,
            "Welcome to MamaCare+! ❤️",
            "Your profile is ready. We'll be with you every step of the way.",
            4500,
            103
        )
    }

    override fun scheduleRiskFollowUp() {
        val fourHoursMillis: Long = 4 * 60 * 60 * 1000 
        NotificationScheduler.scheduleNotification(
            context,
            "Health Check-in 🩺",
            "Checking in: How are you feeling now? If symptoms persist, please contact your doctor.",
            fourHoursMillis,
            201 
        )

        NotificationScheduler.scheduleNotification(
            context,
            "Risk Follow-up (Demo) 🩺",
            "How are you feeling now? We're checking in because of the symptoms you reported.",
            3000,
            202
        )
    }
}
