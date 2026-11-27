package com.guilu.domain;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.springframework.lang.Nullable;

import java.util.concurrent.ScheduledFuture;

//spring任务调度类无法与MfTask一样可以被动态调动，最终只能交由spring管理，这里进行记录,以及保留任务调度器的修改
@Getter
@EqualsAndHashCode(callSuper = true)
public class DispatchScheduledTask extends Task{
    @Setter
    @Nullable
    private volatile ScheduledFuture<?> future;

    public DispatchScheduledTask(String taskId) {
        super(taskId);
    }

    public boolean cancel() {
        ScheduledFuture<?> scheduledFuture = future;
        return scheduledFuture == null || scheduledFuture.cancel(false);
    }
}
