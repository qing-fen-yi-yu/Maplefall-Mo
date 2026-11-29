package com.guilu.enums;

import java.util.Set;

public enum MisFireHandlingType {
    MISFIRE_INSTRUCTION_FIRE_NOW(Set.of(TriggerType.SIMPLE,TriggerType.CRON)),
    MISFIRE_INSTRUCTION_RESCHEDULE_NOW_WITH_EXISTING_REPEAT_COUNT(Set.of(TriggerType.SIMPLE)),
    MISFIRE_INSTRUCTION_IGNORE_MISFIRE_POLICY(Set.of(TriggerType.SIMPLE,TriggerType.CRON)),
    MISFIRE_INSTRUCTION_RESCHEDULE_NEXT_WITH_REMAINING_COUNT(Set.of(TriggerType.SIMPLE))
    ,MISFIRE_INSTRUCTION_DO_NOTHING(Set.of(TriggerType.SIMPLE,TriggerType.CRON));
    private Set<TriggerType> triggerTypes;
    MisFireHandlingType(Set<TriggerType> triggerTypes){
        this.triggerTypes = triggerTypes;
    }
}
