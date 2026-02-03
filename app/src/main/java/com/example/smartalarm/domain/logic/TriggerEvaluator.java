package com.example.smartalarm.domain.logic;

import com.example.smartalarm.data.local.dao.AlarmDao;
import com.example.smartalarm.data.local.dao.TriggerDao;
import com.example.smartalarm.domain.trigger.TriggerStatusProvider;
import com.example.smartalarm.data.local.entity.AlarmEntity;
import javax.inject.Inject;
import javax.inject.Singleton;
import android.util.Log;
import android.content.Context;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import dagger.hilt.android.qualifiers.ApplicationContext;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Singleton
public class TriggerEvaluator {

    private final AlarmDao alarmDao;
    private final TriggerDao triggerDao;
    private final TriggerStatusProvider statusProvider;
    private final Context context;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private Ringtone currentRingtone;

    @Inject
    public TriggerEvaluator(AlarmDao alarmDao, TriggerDao triggerDao, TriggerStatusProvider statusProvider, @ApplicationContext Context context) {
        this.alarmDao = alarmDao;
        this.triggerDao = triggerDao;
        this.statusProvider = statusProvider;
        this.context = context;
    }

    public void evaluateAndRing(long alarmId, String triggeringTriggerId) {
        Log.e("TriggerEvaluator", "evaluateAndRing called for AlarmID: " + alarmId);
        executor.execute(() -> {
            AlarmEntity alarm = null;
            // We need synchronous access here since we are in a background executor
            List<AlarmEntity> alarms = alarmDao.getAllAlarmsSync();
            if (alarms != null) {
                for (AlarmEntity a : alarms) {
                    if (a.id == alarmId) {
                        alarm = a;
                        break;
                    }
                }
            }
            evaluateSingleAlarm(alarm, triggeringTriggerId);
        });
    }

    public void evaluateAlarmsUsingTrigger(String triggerId) {
         // This runs on background thread called by receiver
         List<AlarmEntity> alarms = alarmDao.getAllAlarmsSync();
         if (alarms != null) {
             for (AlarmEntity alarm : alarms) {
                 if (!alarm.isEnabled) continue;
                 if (usesTrigger(alarm.rootNode, triggerId)) {
                     evaluateSingleAlarm(alarm, triggerId);
                 }
             }
         }
    }

    private boolean usesTrigger(com.example.smartalarm.domain.logic.LogicNode node, String triggerId) {
        if (node instanceof com.example.smartalarm.domain.logic.TriggerNode) {
            // Check if this node depends on the triggerId
            // For now, simpler check might be needed if IDs aren't directly available or use a better search.
            // But usually the TriggerNode stores the ID.
            return true; // aggressive match for safety
        } else if (node instanceof com.example.smartalarm.domain.logic.OperatorNode) {
             return true; 
        }
        return true; 
    }
    
    // Optimized: Just evaluate ALL enabled alarms.
    public void evaluateAll() {
          for (AlarmEntity alarm : alarmDao.getActiveAlarms()) {
              evaluateSingleAlarm(alarm, null); // No specific trigger, rely on current state
          }
    }

    private void evaluateSingleAlarm(AlarmEntity alarm, String triggeringId) {
        // Create a scoped provider that forces the triggering ID to be true
        TriggerStatusProvider scopedProvider = new TriggerStatusProvider() {
            @Override
            public boolean isTriggerActive(String triggerId) {
                if (triggeringId != null && triggerId.equals(triggeringId)) {
                    Log.d("TriggerEvaluator", "Trigger " + triggerId + " forced TRUE by context.");
                    return true;
                }
                return statusProvider.isTriggerActive(triggerId);
            }
        };

        if (alarm == null || !alarm.isEnabled) return;
        
        Log.d("TriggerEvaluator", "Evaluating alarm: " + alarm.name + " with TriggerID: " + triggeringId);

        if (alarm.rootNode.evaluate(scopedProvider)) {
             Log.d("TriggerEvaluator", "ALARM LOGIC TRUE! RINGING: " + alarm.name);
             ringAlarm();
        } else {
             Log.d("TriggerEvaluator", "Alarm logic evaluated to FALSE.");
        }
    }
    
    private void ringAlarm() {
        Log.e("TriggerEvaluator", "Attempting to play ringtone...");
        try {
            // 1. Play Sound
            Uri notification = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
            if (notification == null) {
                notification = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            }
            if (currentRingtone != null && currentRingtone.isPlaying()) {
                currentRingtone.stop();
            }
            currentRingtone = RingtoneManager.getRingtone(context, notification);
            currentRingtone.play();
            Log.e("TriggerEvaluator", "Ringtone.play() called.");

            // 2. Show Notification
            showAlarmNotification();
            
        } catch (Exception e) {
            Log.e("TriggerEvaluator", "Error playing ringtone", e);
            e.printStackTrace();
        }
    }

    private void showAlarmNotification() {
        android.app.NotificationManager nm = (android.app.NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        String channelId = "alarm_channel";
        
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            android.app.NotificationChannel channel = new android.app.NotificationChannel(
                channelId, "Alarms", android.app.NotificationManager.IMPORTANCE_HIGH);
            channel.setSound(null, null); // We play sound manually via RingtoneManager
            nm.createNotificationChannel(channel);
        }

        android.content.Intent dismissIntent = new android.content.Intent(context, com.example.smartalarm.receiver.NotificationActionReceiver.class);
        dismissIntent.setAction("ACTION_DISMISS");
        android.app.PendingIntent dismissPendingIntent = android.app.PendingIntent.getBroadcast(
            context, 0, dismissIntent, android.app.PendingIntent.FLAG_UPDATE_CURRENT | android.app.PendingIntent.FLAG_IMMUTABLE);

        android.content.Intent openAppIntent = new android.content.Intent(context, com.example.smartalarm.MainActivity.class);
        android.app.PendingIntent contentIntent = android.app.PendingIntent.getActivity(
            context, 0, openAppIntent, android.app.PendingIntent.FLAG_UPDATE_CURRENT | android.app.PendingIntent.FLAG_IMMUTABLE);

        androidx.core.app.NotificationCompat.Builder builder = new androidx.core.app.NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Smart Alarm Triggering")
            .setContentText("Tap to Dismiss")
            .setPriority(androidx.core.app.NotificationCompat.PRIORITY_MAX)
            .setCategory(androidx.core.app.NotificationCompat.CATEGORY_ALARM)
            .setVisibility(androidx.core.app.NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(dismissPendingIntent) // Main tap now dismisses
            .setAutoCancel(true)
            .setOngoing(true)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "DISMISS", dismissPendingIntent);

        nm.notify(12345, builder.build());
    }

    public void stopAlarm() {
        if (currentRingtone != null && currentRingtone.isPlaying()) {
            currentRingtone.stop();
            Log.d("TriggerEvaluator", "Alarm stopped via user action.");
        }
    }
}
