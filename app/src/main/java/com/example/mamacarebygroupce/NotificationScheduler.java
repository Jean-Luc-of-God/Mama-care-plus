package com.example.mamacarebygroupce;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class NotificationScheduler {

    private final Context context;
    private final AlarmManager alarmManager;

    public NotificationScheduler(Context context) {
        this.context = context;
        this.alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
    }

    /**
     * Schedule a notification at a specific time in milliseconds.
     * Used for ANC appointment reminders (24hrs before visit).
     */
    public void scheduleNotification(int notifId, long triggerAtMillis, String title, String message) {
        Intent intent = new Intent(context, NotificationReceiver.class);
        intent.putExtra(NotificationReceiver.EXTRA_TITLE, title);
        intent.putExtra(NotificationReceiver.EXTRA_MESSAGE, message);
        intent.putExtra(NotificationReceiver.EXTRA_NOTIF_ID, notifId);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
            context, notifId, intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
        }
    }

    /**
     * Schedule ANC appointment reminder — fires 24 hours before the visit.
     * Call this when a visit is added in VisitsScreen.
     */
    public void scheduleANCReminder(int visitId, long visitTimeMillis, String visitTitle, String location) {
        long reminderTime = visitTimeMillis - (24 * 60 * 60 * 1000); // 24 hours before
        scheduleNotification(
            visitId,
            reminderTime,
            "🏥 ANC Visit Tomorrow",
            "Your appointment \"" + visitTitle + "\" is tomorrow at " + location + ". Don't miss it!"
        );

        // Also schedule a 2-hour reminder
        long twoHourReminder = visitTimeMillis - (2 * 60 * 60 * 1000);
        scheduleNotification(
            visitId + 1000,
            twoHourReminder,
            "⏰ ANC Visit in 2 Hours",
            "Your appointment \"" + visitTitle + "\" starts in 2 hours at " + location + "."
        );
    }

    /**
     * Schedule daily medication reminder at a fixed time each day.
     * Uses INTERVAL_DAY to repeat every 24 hours.
     */
    public void scheduleDailyMedicationReminder(long firstTriggerMillis) {
        Intent intent = new Intent(context, NotificationReceiver.class);
        intent.putExtra(NotificationReceiver.EXTRA_TITLE, "💊 Daily Medication Reminder");
        intent.putExtra(NotificationReceiver.EXTRA_MESSAGE, "Time to take your folic acid and iron supplements. Stay healthy for you and your baby!");
        intent.putExtra(NotificationReceiver.EXTRA_NOTIF_ID, 2001);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
            context, 2001, intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        alarmManager.setRepeating(
            AlarmManager.RTC_WAKEUP,
            firstTriggerMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        );
    }

    /**
     * Schedule weekly pregnancy update notification.
     * Fires every 7 days to inform mother of new pregnancy week.
     */
    public void scheduleWeeklyUpdate(long firstTriggerMillis, int pregnancyWeek) {
        scheduleNotification(
            3001,
            firstTriggerMillis,
            "🍋 Week " + pregnancyWeek + " Update!",
            "You've reached week " + pregnancyWeek + " of your pregnancy! Open MamaCare+ to see your baby's development this week."
        );
    }

    /**
     * Schedule a risk follow-up reminder after a medium/high risk symptom check.
     * Fires 6 hours after the risk was detected.
     */
    public void scheduleRiskFollowUp(String riskLevel) {
        long sixHoursLater = System.currentTimeMillis() + (6 * 60 * 60 * 1000);
        String title = riskLevel.equals("HIGH")
            ? "🔴 Urgent: Please Seek Medical Help"
            : "🟡 Risk Follow-Up Check";
        String message = riskLevel.equals("HIGH")
            ? "You reported high-risk symptoms earlier. Please contact your doctor or go to the nearest hospital immediately."
            : "How are you feeling? Please update your symptoms in MamaCare+ or see a doctor if discomfort continues.";

        scheduleNotification(4001, sixHoursLater, title, message);
    }

    /**
     * Schedule kick count reminder — daily at 9 PM for 3rd trimester mothers.
     */
    public void scheduleKickCountReminder(long firstTriggerMillis) {
        Intent intent = new Intent(context, NotificationReceiver.class);
        intent.putExtra(NotificationReceiver.EXTRA_TITLE, "👶 Kick Count Time");
        intent.putExtra(NotificationReceiver.EXTRA_MESSAGE, "Time for your daily kick count! Track your baby's movements to ensure everything is okay.");
        intent.putExtra(NotificationReceiver.EXTRA_NOTIF_ID, 5001);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
            context, 5001, intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        alarmManager.setRepeating(
            AlarmManager.RTC_WAKEUP,
            firstTriggerMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        );
    }

    /**
     * Cancel a previously scheduled notification by its ID.
     */
    public void cancelNotification(int notifId) {
        Intent intent = new Intent(context, NotificationReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
            context, notifId, intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        alarmManager.cancel(pendingIntent);
    }
}
