package com.guilu.properties;

import com.guilu.enums.TaskDispatchType;
import com.guilu.manager.MfSchedulerManager;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Getter
@Setter
@ConfigurationProperties("task.dispatch")
public class TaskDispatchProperties {
    private boolean enabled = true;
    private List<TaskDispatchType> type = new ArrayList<>(List.of(TaskDispatchType.MFTASK));
    private Map<String, MfSchedulerManager.SchedulerSpec> scheduler = new ConcurrentHashMap<>();
    private List<SchedulerTaskProperties> scheduledAno = new ArrayList<>();
}
