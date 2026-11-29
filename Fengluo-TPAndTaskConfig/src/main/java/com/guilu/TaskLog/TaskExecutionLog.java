package com.guilu.TaskLog;

import com.guilu.Event.TaskExecutionEvent;
import com.guilu.domain.DispatchMFTask;
import com.guilu.domain.po.TaskExecution;
import com.guilu.domain.vo.TaskExecutionLogRecord;
import com.guilu.domain.vo.TaskExecutionVo;
import com.guilu.enums.TaskExecutionStatus;
import com.guilu.exception.GlobalException;
import com.guilu.instance.InstanceManager;
import com.guilu.quartz.MftaskJob;
import com.guilu.service.ITaskExecutionService;
import com.guilu.utils.JsonUtils;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class TaskExecutionLog extends MftaskJob {
    @Resource
    private InstanceManager instanceManager;
    @Resource
    private ITaskExecutionService executionService;
    private static final Map<String, TaskExecutionLogRecord> record = new ConcurrentHashMap<>();


    @EventListener(TaskExecutionEvent.class)
    public void toWriteExecutionLog(TaskExecutionEvent event) {
        if (!(event.getTask() instanceof DispatchMFTask task)) {
            return;
        }

        LocalDateTime end = event.getEnd();
        LocalDateTime start = event.getStart();
        Throwable throwable = event.getThrowable();
        Object invokeRes = event.getInvokeRes();
        String curService = instanceManager.getCurAppName();
        String curInstanceId = instanceManager.getCurInstanceId();
        long durationMs = Duration.between(start, end).toMillis();
        Object handler = event.getHandler();
        Method method = event.getMethod();

        TaskExecution taskExecution = TaskExecution.builder()
                .startTime(start)
                .endTime(end)
                .durationMs(durationMs)
                .handler(handler.getClass().getName() + "#" + method.getName())
                .serviceName(curService)
                .instanceId(curInstanceId)
                .status(getStatus(throwable))
                .triggerType(task.getTriggerType().getHandlerType())
                .taskId(task.getTaskId())
                .groupId(task.getGroup())
                .durationRes(invokeRes != null ? JsonUtils.parse(invokeRes).toJSONString(0) : "")
                .build();

        setThrowable(taskExecution, throwable);

        record.put(task.getTaskId(),
                new TaskExecutionLogRecord(System.currentTimeMillis(), taskExecution));

        try {
            executionService.save(taskExecution);
        } catch (Exception e) {
            log.error("保存任务执行日志失败, taskId={}", task.getTaskId(), e);
        }
    }

    private static TaskExecutionStatus getStatus(Throwable throwable){
        if(throwable == null){
            return TaskExecutionStatus.SUCCESS;
        } else {
            return TaskExecutionStatus.ERROR;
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
    public TaskExecutionVo getTaskExecution(String taskId, long now){
        return getTaskExecution(taskId,3000,now);
    }
    public TaskExecutionVo getTaskExecution(String taskId, int timeout, long now) {
        long deadline = now + timeout;
        while (true) {
            TaskExecutionLogRecord red = record.get(taskId);
            if (red != null && red.getRecordTime() > now) {
                return toRes(red.getTaskExecution());
            }
            if (System.currentTimeMillis() >= deadline) {
                return null;
            }
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException(e);
            }
        }
    }
    private TaskExecutionVo toRes(TaskExecution taskExecution){
        if(taskExecution.getStatus() == TaskExecutionStatus.SUCCESS){
            return TaskExecutionVo.builder()
                    .runRes(taskExecution.getDurationRes())
                    .taskExecutionStatus(taskExecution.getStatus())
                    .build();
        } else if(taskExecution.getStatus()==TaskExecutionStatus.ERROR){
            return TaskExecutionVo.builder()
                    .runRes(taskExecution.getErrorMessage())
                    .build();
        } else if(taskExecution.getStatus()==TaskExecutionStatus.TIMEOUT){
            return TaskExecutionVo.builder()
                    .runRes("Task Time Out")
                    .taskExecutionStatus(taskExecution.getStatus())
                    .build();
        }
        return null;
    }
    @Scheduled(cron = "0 */5 * * * *")
    public void clearOldRecord() {
        long now = System.currentTimeMillis();
        long ttl = Duration.ofMinutes(5).toMillis();
        record.forEach((taskId, rec) -> {
            if (now - rec.getRecordTime() > ttl) {
                record.remove(taskId, rec);
            }
        });
    }
}
