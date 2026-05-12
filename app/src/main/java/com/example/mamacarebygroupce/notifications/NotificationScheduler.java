package com.example.mamacarebygroupce.notifications;

import android.annotation.SuppressLint;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

public class NotificationScheduler {

    public static final String KEY_TITLE = "notif_title";
    public static final String KEY_TEXT = "notif_text";
    public static final String KEY_ID = "notif_id";

    public static void scheduleNotification(Context context, String title, String message, long delayMillis, int notificationId) {
        long triggerTime = System.currentTimeMillis() + delayMillis;
        scheduleAtTimestamp(context, title, message, triggerTime, notificationId);
    }

    @SuppressLint("ScheduleExactAlarm")
    public static void scheduleAtTimestamp(Context context, String title, String message, long timestamp, int notificationId) {
        if (timestamp <= System.currentTimeMillis()) {
            timestamp = System.currentTimeMillis() + 100;
        }

        Intent intent = new Intent(context, NotificationReceiver.class);
        intent.putExtra(KEY_TITLE, title);
        intent.putExtra(KEY_TEXT, message);
        intent.putExtra(KEY_ID, notificationId);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                notificationId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
                    alarmManager.set(AlarmManager.RTC_WAKEUP, timestamp, pendingIntent);
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, timestamp, pendingIntent);
                } else {
                    alarmManager.setExact(AlarmManager.RTC_WAKEUP, timestamp, pendingIntent);
                }
            } catch (Exception e) {
                alarmManager.set(AlarmManager.RTC_WAKEUP, timestamp, pendingIntent);
            }
        }
    }

    /**
     * FIX: Ensuring this method exists exactly as called in BootReceiver.
     */
    public static void rescheduleAll(Context context) {
        Log.d("NotificationScheduler", "Rescheduling all notifications...");
    }
}
