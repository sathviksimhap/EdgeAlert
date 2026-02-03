package com.example.smartalarm.di;

import android.content.Context;
import androidx.room.Room;
import com.example.smartalarm.data.local.AppDatabase;
import com.example.smartalarm.data.local.dao.AlarmDao;
import com.example.smartalarm.data.local.dao.TriggerDao;
import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.android.qualifiers.ApplicationContext;
import dagger.hilt.components.SingletonComponent;
import javax.inject.Singleton;

@Module
@InstallIn(SingletonComponent.class)
public class DatabaseModule {

    @Provides
    @Singleton
    public AppDatabase provideAppDatabase(@ApplicationContext Context context) {
        return Room.databaseBuilder(
                context,
                AppDatabase.class,
                "smart_alarm.db"
        )
        .fallbackToDestructiveMigration()
        .build();
    }

    @Provides
    public AlarmDao provideAlarmDao(AppDatabase database) {
        return database.alarmDao();
    }

    @Provides
    public TriggerDao provideTriggerDao(AppDatabase database) {
        return database.triggerDao();
    }
}
