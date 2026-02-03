package com.example.smartalarm.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import com.example.smartalarm.data.local.dao.TriggerDao;
import com.example.smartalarm.domain.logic.TriggerEvaluator;
import com.google.android.gms.location.Geofence;
import com.google.android.gms.location.GeofencingEvent;
import dagger.hilt.android.AndroidEntryPoint;
import javax.inject.Inject;
import java.util.List;
import java.util.List;

@AndroidEntryPoint
public class GeofenceReceiver extends BroadcastReceiver {

    @Inject TriggerEvaluator evaluator;
    @Inject TriggerDao triggerDao;

    @Override
    public void onReceive(Context context, Intent intent) {
        GeofencingEvent event = GeofencingEvent.fromIntent(intent);
        if (event.hasError()) {
            Log.e("GeofenceReceiver", "Error: " + event.getErrorCode());
            return;
        }

        int transition = event.getGeofenceTransition();
        boolean isActive = (transition == Geofence.GEOFENCE_TRANSITION_ENTER);

        List<Geofence> triggeringGeofences = event.getTriggeringGeofences();
        
        // Use a background thread executor (basic one here, ideally injected)
        java.util.concurrent.ExecutorService executor = java.util.concurrent.Executors.newSingleThreadExecutor();

        executor.execute(() -> {
            for (Geofence g : triggeringGeofences) {
                String triggerId = g.getRequestId();
                Log.d("GeofenceReceiver", "Geofence transition: " + triggerId + " -> " + isActive);
                
                // 1. Update DB State
                triggerDao.updateTriggerStatus(triggerId, isActive);
                
                // 2. Evaluate Logic
                // For simplicity, re-evaluate ALL active alarms when context changes.
                evaluator.evaluateAll();
            }
        });
    }
}
