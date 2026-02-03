package com.example.smartalarm.domain.logic;

import com.example.smartalarm.domain.trigger.TriggerStatusProvider;

public interface LogicNode {
    boolean evaluate(TriggerStatusProvider provider);
}
