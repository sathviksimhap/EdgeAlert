package com.example.smartalarm.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import com.example.smartalarm.data.local.entity.TriggerEntity;
import java.util.List;

@Dao
public interface TriggerDao {
    @Query("SELECT * FROM triggers WHERE id = :id")
    TriggerEntity getTriggerById(String id);

    @Query("SELECT * FROM triggers")
    List<TriggerEntity> getAllTriggers();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertTrigger(TriggerEntity trigger);
    
    @Query("UPDATE triggers SET isActive = :isActive WHERE id = :id")
    void updateTriggerStatus(String id, boolean isActive);

    @Query("DELETE FROM triggers WHERE id = :id")
    void deleteTrigger(String id);
}
