package com.example.smartalarm.data.local.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;
import com.example.smartalarm.data.local.converters.LogicNodeConverter;
import com.example.smartalarm.domain.logic.LogicNode;

@Entity(tableName = "alarms")
public class AlarmEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;
    
    public String name;
    public String description;
    public boolean isEnabled;

    @TypeConverters(LogicNodeConverter.class)
    public LogicNode rootNode;

    public AlarmEntity(String name, String description, boolean isEnabled, LogicNode rootNode) {
        this.name = name;
        this.description = description;
        this.isEnabled = isEnabled;
        this.rootNode = rootNode;
    }
}
