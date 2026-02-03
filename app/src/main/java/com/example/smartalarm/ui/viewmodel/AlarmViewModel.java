package com.example.smartalarm.ui.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModel;
import com.example.smartalarm.data.local.dao.AlarmDao;
import com.example.smartalarm.data.local.entity.AlarmEntity;
import com.example.smartalarm.data.trigger.time.TimeTriggerManager;
import com.example.smartalarm.data.trigger.location.LocationTriggerManager;
import dagger.hilt.android.lifecycle.HiltViewModel;
import javax.inject.Inject;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import java.util.List;

@HiltViewModel
public class AlarmViewModel extends ViewModel {

    // We might need trigger managers to cancel things when alarm is disabled/deleted?
    // Ideally, the 'evaluator' handles execution, but 'TimeTriggerManager' schedules system alarms.
    // If we disable an alarm, we should cancel its pending intents.
    // For simplicity now, we won't strictly cancel, but Logic Evaluator checks 'isEnabled'.
    // However, for battery, we SHOULD cancel. 
    
    private final AlarmDao alarmDao;
    private final TimeTriggerManager timeTriggerManager;
    private final LocationTriggerManager locationTriggerManager;
    private final com.example.smartalarm.data.trigger.weather.WeatherTriggerManager weatherTriggerManager;
    private final com.example.smartalarm.data.local.dao.TriggerDao triggerDao;
    private final com.example.smartalarm.domain.logic.TriggerEvaluator triggerEvaluator;
    private final android.content.Context context;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Inject
    public AlarmViewModel(AlarmDao alarmDao, 
                          TimeTriggerManager timeTriggerManager,
                          LocationTriggerManager locationTriggerManager,
                          com.example.smartalarm.data.trigger.weather.WeatherTriggerManager weatherTriggerManager,
                          com.example.smartalarm.data.local.dao.TriggerDao triggerDao,
                          com.example.smartalarm.domain.logic.TriggerEvaluator triggerEvaluator,
                          @dagger.hilt.android.qualifiers.ApplicationContext android.content.Context context) {
        this.alarmDao = alarmDao;
        this.timeTriggerManager = timeTriggerManager;
        this.locationTriggerManager = locationTriggerManager;
        this.weatherTriggerManager = weatherTriggerManager;
        this.triggerDao = triggerDao;
        this.triggerEvaluator = triggerEvaluator;
        this.context = context;
    }

    public void saveAlarm(String name, List<com.example.smartalarm.data.local.entity.TriggerEntity> triggers, boolean isOred) {
        executor.execute(() -> {
            try {
            // 1. Construct Logic Tree & Save Triggers (but don't schedule yet)
            com.example.smartalarm.domain.logic.LogicNode root = null;
            List<com.example.smartalarm.domain.logic.LogicNode> nodes = new java.util.ArrayList<>();
            
            for (com.example.smartalarm.data.local.entity.TriggerEntity t : triggers) {
                // Save trigger entity
                triggerDao.insertTrigger(t);
                nodes.add(new com.example.smartalarm.domain.logic.TriggerNode(t.id));
            }
            
            if (nodes.size() == 1) {
                root = nodes.get(0);
            } else {
                com.example.smartalarm.domain.logic.OperatorNode.Operator op = isOred ? 
                    com.example.smartalarm.domain.logic.OperatorNode.Operator.OR : 
                    com.example.smartalarm.domain.logic.OperatorNode.Operator.AND;
                root = new com.example.smartalarm.domain.logic.OperatorNode(op, nodes);
            }

            // 2. Save Alarm to get ID
            // Generate description
            String desc = "Smart Alarm";
            if (!triggers.isEmpty()) {
                com.example.smartalarm.data.local.entity.TriggerEntity t = triggers.get(0);
                if (t.type == com.example.smartalarm.domain.trigger.TriggerType.TIME) {
                    desc = t.value; // Just the time, e.g. "08:30"
                } else if (t.type == com.example.smartalarm.domain.trigger.TriggerType.LOCATION) {
                    desc = "Loc: " + t.value;
                } else {
                    desc = "Weather: " + t.value;
                }
            }
            
            AlarmEntity alarm = new AlarmEntity(name, desc, true, root);
            long alarmId = alarmDao.insertAlarm(alarm);
            
            // 3. Register with Managers using REAL Alarm ID
            for (com.example.smartalarm.data.local.entity.TriggerEntity t : triggers) {
                if (t.type == com.example.smartalarm.domain.trigger.TriggerType.TIME) {
                    // Value format "HH:mm"
                    String[] parts = t.value.split(":");
                    int hour = Integer.parseInt(parts[0]);
                    int min = Integer.parseInt(parts[1]);
                    
                    java.util.Calendar c = java.util.Calendar.getInstance();
                    c.set(java.util.Calendar.HOUR_OF_DAY, hour);
                    c.set(java.util.Calendar.MINUTE, min);
                    c.set(java.util.Calendar.SECOND, 0);
                    if (c.before(java.util.Calendar.getInstance())) {
                         c.add(java.util.Calendar.DAY_OF_YEAR, 1);
                    }
                    
                    // PASS THE REAL ALARM ID HERE
                    timeTriggerManager.schedule(new com.example.smartalarm.domain.trigger.Trigger(t.id, t.type, t.value), c.getTimeInMillis(), String.valueOf(alarmId)); 
                    
                } else if (t.type == com.example.smartalarm.domain.trigger.TriggerType.LOCATION) {
                    // Value "Lat,Lon,Radius"
                    String[] parts = t.value.split(",");
                    double lat = Double.parseDouble(parts[0]);
                    double lon = Double.parseDouble(parts[1]);
                    float radius = Float.parseFloat(parts[2]);
                    // Location also needs alarm context? Currently it's independent, but if we wanted to fire specific alarm...
                    locationTriggerManager.addGeofence(t.id, lat, lon, radius, -1);
                    
                } else if (t.type == com.example.smartalarm.domain.trigger.TriggerType.WEATHER) {
                    weatherTriggerManager.startPolling();
                }
            }

            // 4. Trigger Immediate Evaluation 
            triggerEvaluator.evaluateAll();
            
        } catch (Exception e) {
            e.printStackTrace();
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                 android.widget.Toast.makeText(context, "Error saving alarm: " + e.getMessage(), android.widget.Toast.LENGTH_LONG).show();
            });
        }
        });
    }

    public LiveData<List<AlarmEntity>> getAlarms() {
        return alarmDao.getAllAlarms();
    }
    
    // Placeholder until DAO is fixed
    public void deleteAlarm(AlarmEntity alarm) {
        executor.execute(() -> {
            alarmDao.deleteAlarm(alarm);
        });
    }

    public void updateAlarmStatus(AlarmEntity alarm, boolean isEnabled) {
        executor.execute(() -> {
            // Update DB
            // alarmDao.update(...); matches entity
            alarm.isEnabled = isEnabled;
            alarmDao.insertAlarm(alarm); // Insert with REPLACE acts as update
        });
    }
}
