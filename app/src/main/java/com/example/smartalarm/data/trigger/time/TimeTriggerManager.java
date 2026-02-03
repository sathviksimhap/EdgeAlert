package com.example.smartalarm.data.trigger.time;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import com.example.smartalarm.receiver.AlarmReceiver;
import com.example.smartalarm.domain.trigger.Trigger;
import java.util.Calendar;
import javax.inject.Inject;
import javax.inject.Singleton;
import dagger.hilt.android.qualifiers.ApplicationContext;

@Singleton
public class TimeTriggerManager {

    private final Context context;
    private final AlarmManager alarmManager;

    @Inject
    public TimeTriggerManager(@ApplicationContext Context context) {
        this.context = context;
        this.alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
    }

    public void schedule(Trigger trigger, long timeInMillis, String alarmId) {
        android.util.Log.e("TimeTriggerManager", "Scheduling alarm for: " + timeInMillis + " (Current: " + System.currentTimeMillis() + ")");
        Intent intent = new Intent(context, AlarmReceiver.class);
        intent.setAction("ACTION_EVALUATE_ALARM");
        intent.putExtra("ALARM_ID", Long.parseLong(alarmId));
        intent.putExtra("TRIGGER_ID", trigger.getId());

        // Unique Request Code based on Trigger ID hash or similar
        // Just cast to int for request code. 
        int requestCode = trigger.getId().hashCode(); 
        
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
            context, 
            requestCode, 
            intent, 
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // Schedule exact alarm
        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                boolean canSchedule = alarmManager.canScheduleExactAlarms();
                android.util.Log.e("TimeTriggerManager", "canScheduleExactAlarms: " + canSchedule);
                if (!canSchedule) {
                    new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                         android.widget.Toast.makeText(context, "Permission Denied: Cannot schedule exact alarms.", android.widget.Toast.LENGTH_SHORT).show();
                    });
                     // Continue trying? setAlarmClock might throw.
                }
            }
            alarmManager.setAlarmClock(
                new AlarmManager.AlarmClockInfo(timeInMillis, pendingIntent),
                pendingIntent
            );
        } catch (SecurityException e) {
            e.printStackTrace();
            // Fallback to inexact alarm
             alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                timeInMillis,
                pendingIntent
            );
            // Run on Main Thread to show Toast
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                 android.widget.Toast.makeText(context, "Exact Alarm Permission Missing. Alarm set inexactly.", android.widget.Toast.LENGTH_LONG).show();
            });
        }
    }

    public void cancel(String triggerId) {
        Intent intent = new Intent(context, AlarmReceiver.class);
        intent.setAction("ACTION_EVALUATE_ALARM");
        // We need to match the Intent structure to cancel
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
             context, 
             triggerId.hashCode(), 
             intent, 
             PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_NO_CREATE
        );
        
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent);
            pendingIntent.cancel();
        }
    }
}
