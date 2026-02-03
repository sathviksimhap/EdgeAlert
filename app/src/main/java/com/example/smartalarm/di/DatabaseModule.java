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
        .addCallback(new androidx.room.RoomDatabase.Callback() {
            @Override
            public void onCreate(@androidx.annotation.NonNull androidx.sqlite.db.SupportSQLiteDatabase db) {
                super.onCreate(db);
                // Preload data using raw SQL to avoid threading/recursive injection issues
                db.execSQL("INSERT INTO alarms (name, description, isEnabled, rootNode) VALUES ('Morning Routine', '07:00', 0, NULL)");
                db.execSQL("INSERT INTO alarms (name, description, isEnabled, rootNode) VALUES ('Gym', '18:30', 0, NULL)");
                db.execSQL("INSERT INTO alarms (name, description, isEnabled, rootNode) VALUES ('Rain Check', 'Weather: Rain', 0, NULL)");
            }
        })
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
