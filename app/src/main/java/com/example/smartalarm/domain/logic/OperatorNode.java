package com.example.smartalarm.domain.logic;

import com.example.smartalarm.domain.trigger.TriggerStatusProvider;
import java.util.List;

public class OperatorNode implements LogicNode {
    public enum Operator { AND, OR }
    
    private Operator operator;
    private List<LogicNode> children;

    public OperatorNode(Operator operator, List<LogicNode> children) {
        this.operator = operator;
        this.children = children;
    }

    @Override
    public boolean evaluate(TriggerStatusProvider provider) {
        if (children == null || children.isEmpty()) return false;

        boolean result = (operator == Operator.AND); // true for AND, false for OR identity

        if (operator == Operator.AND) {
            for (LogicNode child : children) {
                if (!child.evaluate(provider)) return false;
            }
            return true;
        } else { // OR
             for (LogicNode child : children) {
                if (child.evaluate(provider)) return true;
            }
            return false;
        }
    }
}
