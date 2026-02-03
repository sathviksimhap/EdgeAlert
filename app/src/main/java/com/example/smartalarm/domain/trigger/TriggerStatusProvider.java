package com.example.smartalarm.domain.trigger;

public interface TriggerStatusProvider {
    boolean isTriggerActive(String triggerId);
}
