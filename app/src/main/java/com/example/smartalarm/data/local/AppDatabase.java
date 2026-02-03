package com.example.smartalarm.data.local;

import androidx.room.Database;
import androidx.room.RoomDatabase;
import com.example.smartalarm.data.local.dao.AlarmDao;
import com.example.smartalarm.data.local.dao.TriggerDao;
import com.example.smartalarm.data.local.entity.AlarmEntity;
import com.example.smartalarm.data.local.entity.TriggerEntity;

@Database(entities = {AlarmEntity.class, TriggerEntity.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    public abstract AlarmDao alarmDao();
    public abstract TriggerDao triggerDao();
}
