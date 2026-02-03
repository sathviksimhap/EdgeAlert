package com.example.smartalarm.domain.trigger;

public class Trigger {
    private String id;
    private TriggerType type;
    private String value; // e.g., "07:00", "Lat,Lon,Radius", "Rainy"
    
    public Trigger(String id, TriggerType type, String value) {
        this.id = id;
        this.type = type;
        this.value = value;
    }

    public String getId() { return id; }
    public TriggerType getType() { return type; }
    public String getValue() { return value; }
}
