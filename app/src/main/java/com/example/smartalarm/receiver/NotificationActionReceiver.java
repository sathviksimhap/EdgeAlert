package com.example.smartalarm.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import dagger.hilt.android.AndroidEntryPoint;
import javax.inject.Inject;
import com.example.smartalarm.domain.logic.TriggerEvaluator;

@AndroidEntryPoint
public class NotificationActionReceiver extends BroadcastReceiver {

    @Inject
    TriggerEvaluator evaluator;

    @Override
    public void onReceive(Context context, Intent intent) {
        if ("ACTION_DISMISS".equals(intent.getAction())) {
            Log.d("NotificationActionReceiver", "Dismiss clicked");
            evaluator.stopAlarm();
            
            // Cancel notification
            android.app.NotificationManager nm = (android.app.NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            nm.cancel(12345); // Constant ID for now
        }
    }
}
