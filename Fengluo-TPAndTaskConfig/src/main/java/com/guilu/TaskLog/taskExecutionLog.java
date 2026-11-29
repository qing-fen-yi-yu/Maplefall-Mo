package com.guilu.TaskLog;

import com.guilu.Event.TaskExecutionEvent;
import com.guilu.domain.DispatchMFTask;
import com.guilu.domain.po.TaskExecution;
import com.guilu.exception.GlobalException;
import com.guilu.instance.InstanceManager;
import com.guilu.quartz.MftaskJob;
import com.guilu.service.ITaskExecutionService;
import com.guilu.utils.JsonUtils;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;

@Slf4j
@Component
public class taskExecutionLog extends MftaskJob {
    @Resource
    private InstanceManager instanceManager;
    @Resource
    private ITaskExecutionService executionService;
    @EventListener(TaskExecutionEvent.class)
    public void toWriteExecutionLog(TaskExecutionEvent event) {
        if(!(event.getTask() instanceof  DispatchMFTask task)) {
            return;
        }
        LocalDateTime end = event.getEnd();
        LocalDateTime start = event.getStart();
        Throwable throwable = event.getThrowable();
        Object invokeRes = event.getInvokeRes();
        String curService = instanceManager.getCurAppName();
        String curInstanceId = instanceManager.getCurInstanceId();
        Duration duration = Duration.between(start, end);
        long durationMs = duration.toMillis();

        TaskExecution taskExecution = TaskExecution.builder()
                .startTime(start)
                .endTime(end)
                .durationMs(durationMs)
                .serviceName(curService)
                .instanceId(curInstanceId)
                .status(getStatus(throwable))
                .triggerType(task.getTriggerType().getHandlerType())
                .taskId(task.getTaskId())
                .groupId(task.getGroup())
                .durationRes(invokeRes != null ? JsonUtils.parse(invokeRes).toJSONString(0) : "")
                .build();
        executionService.save(setThrowable(taskExecution,throwable));
    }
    private static int getStatus(Throwable throwable){
        if(throwable == null){
            return 0;
        } else {
            return 1;
        }
    }
    private static TaskExecution setThrowable(TaskExecution taskExecution,Throwable throwable) {
        if(throwable != null){
            taskExecution.setErrorMessage(throwable.getMessage());
            if(throwable instanceof GlobalException e){
                taskExecution.setErrorCode(e.getCode());
            }
        }
        return taskExecution;
    }
}
