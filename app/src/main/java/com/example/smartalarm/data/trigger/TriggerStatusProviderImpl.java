package com.example.smartalarm.data.trigger;

import com.example.smartalarm.data.local.dao.TriggerDao;
import com.example.smartalarm.data.local.entity.TriggerEntity;
import com.example.smartalarm.domain.trigger.TriggerStatusProvider;
import com.example.smartalarm.domain.trigger.TriggerType;
import javax.inject.Inject;
import java.util.Calendar;

public class TriggerStatusProviderImpl implements TriggerStatusProvider {

    private final TriggerDao triggerDao;

    @Inject
    public TriggerStatusProviderImpl(TriggerDao triggerDao) {
        this.triggerDao = triggerDao;
    }

    @Override
    public boolean isTriggerActive(String triggerId) {
        TriggerEntity entity = triggerDao.getTriggerById(triggerId);
        if (entity == null) return false;

        // specific check for TIME triggers which might be transient
        // However, alarm firing sets the context. 
        // LogicNode should probably rely on a cached state or the DB state.
        // For TIME, the 'AlarmReceiver' fires because it IS time.
        // But if we are in a complex tree (Time OR Location), and Location triggered it,
        // is Time active? Only if it matches NOW.
        
        if (entity.type == TriggerType.TIME) {
            // Check if current time matches stored time value (HH:mm)
            // This is a naive check. Ideally we pass 'context' of what triggered the eval.
            // For now, let's rely on the DB 'isActive' which we Must set on Alarm fire?
            // Or just check time here.
            return checkTimeMatch(entity.value);
        }

        return entity.isActive;
    }

    private boolean checkTimeMatch(String timeValue) {
        try {
            String[] parts = timeValue.split(":");
            int targetHour = Integer.parseInt(parts[0]);
            int targetMinute = Integer.parseInt(parts[1]);
            
            Calendar now = Calendar.getInstance();
            int currentHour = now.get(Calendar.HOUR_OF_DAY);
            int currentMinute = now.get(Calendar.MINUTE);
            
            // Match if within same minute
            return targetHour == currentHour && targetMinute == currentMinute;
        } catch (Exception e) {
            return false;
        }
    }
}
