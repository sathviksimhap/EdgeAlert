package com.example.smartalarm.data.trigger.weather;

import android.content.Context;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.hilt.work.HiltWorker;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.example.smartalarm.data.local.dao.TriggerDao;
import com.example.smartalarm.data.local.entity.TriggerEntity;
import com.example.smartalarm.data.remote.WeatherApi;
import com.example.smartalarm.domain.trigger.TriggerType;
import com.example.smartalarm.domain.logic.TriggerEvaluator;
import dagger.assisted.Assisted;
import dagger.assisted.AssistedInject;
import java.util.List;
import retrofit2.Response;

@HiltWorker
public class WeatherWorker extends Worker {

    private final WeatherApi weatherApi;
    private final TriggerDao triggerDao;
    private final TriggerEvaluator evaluator;

    @AssistedInject
    public WeatherWorker(@Assisted @NonNull Context context, 
                         @Assisted @NonNull WorkerParameters workerParams,
                         WeatherApi weatherApi,
                         TriggerDao triggerDao,
                         TriggerEvaluator evaluator) {
        super(context, workerParams);
        this.weatherApi = weatherApi;
        this.triggerDao = triggerDao;
        this.evaluator = evaluator;
    }

    @NonNull
    @Override
    public Result doWork() {
        Log.d("WeatherWorker", "Polling weather...");
        try {
            // In a real app, we'd get location from LocationManager.
            // Here we use dummy coords.
            Response<WeatherApi.WeatherResponse> response = weatherApi.getCurrentWeather(0.0, 0.0).execute();
            if (response.isSuccessful() && response.body() != null) {
                String currentCondition = response.body().condition;
                Log.d("WeatherWorker", "Current Condition: " + currentCondition);

                List<TriggerEntity> weatherTriggers = triggerDao.getAllTriggers(); // Filter for WEATHER type in loop or query
                boolean stateChanged = false;
                
                for (TriggerEntity t : weatherTriggers) {
                    if (t.type == TriggerType.WEATHER) {
                        boolean isActive = t.value.equalsIgnoreCase(currentCondition);
                        if (t.isActive != isActive) {
                            triggerDao.updateTriggerStatus(t.id, isActive);
                            stateChanged = true;
                        }
                    }
                }

                if (stateChanged) {
                    evaluator.evaluateAll();
                }

                return Result.success();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Result.retry();
        }
        return Result.failure();
    }
}
