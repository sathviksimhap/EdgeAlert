package com.example.smartalarm.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Delete;
import com.example.smartalarm.data.local.entity.AlarmEntity;
import androidx.lifecycle.LiveData;
import java.util.List;

@Dao
public interface AlarmDao {
    @Query("SELECT * FROM alarms")
    androidx.lifecycle.LiveData<List<AlarmEntity>> getAllAlarms();

    @Query("SELECT * FROM alarms")
    List<AlarmEntity> getAllAlarmsSync();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertAlarm(AlarmEntity alarm);

    @Delete
    void deleteAlarm(AlarmEntity alarm);
    
    @Query("SELECT * FROM alarms WHERE isEnabled = 1")
    List<AlarmEntity> getActiveAlarms();
}
