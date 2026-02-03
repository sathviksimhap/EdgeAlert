package com.example.smartalarm.domain.logic;

import com.example.smartalarm.domain.trigger.TriggerStatusProvider;

public class TriggerNode implements LogicNode {
    private String triggerId;

    public TriggerNode(String triggerId) {
        this.triggerId = triggerId;
    }

    @Override
    public boolean evaluate(TriggerStatusProvider provider) {
        return provider.isTriggerActive(triggerId);
    }
}
