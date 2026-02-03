package com.example.smartalarm.data.local.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import com.example.smartalarm.domain.trigger.TriggerType;

@Entity(tableName = "triggers")
public class TriggerEntity {
    @PrimaryKey(autoGenerate = false)
    @androidx.annotation.NonNull
    public String id; // UUID or generated String
    
    public TriggerType type;
    public String value; // Config value
    public boolean isActive; // Current runtime state

    public TriggerEntity(String id, TriggerType type, String value) {
        this.id = id;
        this.type = type;
        this.value = value;
        this.isActive = false;
    }
}
