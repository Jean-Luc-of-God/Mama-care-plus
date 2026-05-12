package com.example.mamacarebygroupce.notifications;

import android.content.Context;
import com.example.mamacarebygroupce.domain.logic.PregnancyEngine;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ANCNotificationManager {

    /**
     * Schedules real ANC notifications for the future based on WHO guidelines.
     */
    public static void scheduleANCNotifications(Context context, List<PregnancyEngine.ANCVisit> visits) {
        if (visits == null || visits.isEmpty()) return;

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        
        for (PregnancyEngine.ANCVisit visit : visits) {
            try {
                Date date = sdf.parse(visit.getDate());
                if (date != null) {
                    // Schedule for 24 hours before the actual visit date
                    long triggerTime = date.getTime() - (24 * 60 * 60 * 1000);

                    // Only schedule if the date is in the future
                    if (triggerTime > System.currentTimeMillis()) {
                        NotificationScheduler.scheduleAtTimestamp(
                            context, 
                            "Upcoming ANC Visit: Week " + visit.getWeek(), 
                            "Reminder: You have a " + visit.getPurpose() + " scheduled for tomorrow.", 
                            triggerTime, 
                            visit.getWeek() // Unique ID based on week number
                        );
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
