package com.example.smartalarm.data.trigger.weather;

import android.content.Context;
import androidx.work.Constraints;
import androidx.work.NetworkType;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import dagger.hilt.android.qualifiers.ApplicationContext;
import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.concurrent.TimeUnit;

@Singleton
public class WeatherTriggerManager {

    private final WorkManager workManager;

    @Inject
    public WeatherTriggerManager(@ApplicationContext Context context) {
        this.workManager = WorkManager.getInstance(context);
    }

    public void startPolling() {
        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();

        PeriodicWorkRequest request = new PeriodicWorkRequest.Builder(WeatherWorker.class, 15, TimeUnit.MINUTES)
                .setConstraints(constraints)
                .addTag("WEATHER_POLLING")
                .build();

        workManager.enqueue(request);
    }
}
