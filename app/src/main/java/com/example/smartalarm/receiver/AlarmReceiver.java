package com.example.smartalarm.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import dagger.hilt.android.AndroidEntryPoint;
import javax.inject.Inject;
import com.example.smartalarm.domain.logic.TriggerEvaluator;

@AndroidEntryPoint
public class AlarmReceiver extends BroadcastReceiver {

    @Inject
    TriggerEvaluator evaluator;

    @Override
    public void onReceive(Context context, Intent intent) {
        if ("ACTION_EVALUATE_ALARM".equals(intent.getAction())) {
            long alarmId = intent.getLongExtra("ALARM_ID", -1);
            String triggerId = intent.getStringExtra("TRIGGER_ID");
            
            Log.e("AlarmReceiver", "Received alarm check for ID: " + alarmId + ", TriggerID: " + triggerId);
            
            // Trigger specific evaluation logic
            if (alarmId != -1) {
                evaluator.evaluateAndRing(alarmId, triggerId);
            }
        }
    }
}
