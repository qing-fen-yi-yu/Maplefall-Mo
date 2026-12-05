package com.guilu.TaskConfig.TaskLog;

import cn.hutool.core.io.FileUtil;
import com.guilu.Event.TaskExecutionEvent;
import com.guilu.domain.DispatchMFTask;
import com.guilu.domain.DispatchScheduledTask;
import com.guilu.domain.po.Task.TaskExecutionRecord;
import com.guilu.domain.po.Task.TaskExecutionLogRecord;
import com.guilu.domain.vo.TaskExecutionVo;
import com.guilu.enums.TaskExecutionStatus;
import com.guilu.exception.GlobalException;
import com.guilu.instance.InstanceManager;
import com.guilu.quartz.MftaskJob;
import com.guilu.serverClient.client.TaskClient;
import com.guilu.utils.JsonUtils;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@RequiredArgsConstructor
public class TaskExecutionLog extends MftaskJob {
    private final InstanceManager instanceManager;
    private final TaskClient taskClient;
    private static final DateTimeFormatter FILE_TS =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    private final Path writePath;


    private static final Map<String, TaskExecutionLogRecord> record = new ConcurrentHashMap<>(200);


    @EventListener(TaskExecutionEvent.class)
    public void toWriteExecutionLog(TaskExecutionEvent event) {
        TaskExecutionLogRecord taskRecord = null;
        if (event.getTask() instanceof DispatchMFTask) {
            taskRecord = recordMfTask(event);
        } else if(event.getTask() instanceof DispatchScheduledTask){
            taskRecord = recordScheduledTask(event);
        } else {
            return;
        }

        if(record.size() >= 200){
            //达到记录阈值后自动执行一次记录
            toPublishRecord();
        }
        TaskExecutionRecord taskExecution = taskRecord.getTaskExecution();
        String taskId = taskExecution.getTaskId();
        record.put(taskId,
                new TaskExecutionLogRecord(System.currentTimeMillis(), taskRecord.getTaskExecution()));
    }
    private TaskExecutionLogRecord recordMfTask(TaskExecutionEvent event){
        DispatchMFTask task = (DispatchMFTask) event.getTask();
        TaskExecutionRecord taskExecution = commonTaskExecution(event);
        taskExecution.setTriggerType(task.getTriggerType().getHandlerType());
        taskExecution.setTaskId(task.getTaskId());
        taskExecution.setGroupId(task.getGroup());

        return new TaskExecutionLogRecord(System.currentTimeMillis(), taskExecution);
    }
    private TaskExecutionLogRecord recordScheduledTask(TaskExecutionEvent event){
        TaskExecutionRecord taskExecution = commonTaskExecution(event);
        DispatchScheduledTask task = (DispatchScheduledTask)event.getTask();
        taskExecution.setTriggerType("spring scheduled");
        taskExecution.setTaskId(task.getTaskId());
        return new TaskExecutionLogRecord(System.currentTimeMillis(), taskExecution);
    }
    private TaskExecutionRecord commonTaskExecution(TaskExecutionEvent event){
        LocalDateTime end = event.getEnd();
        LocalDateTime start = event.getStart();
        Throwable throwable = event.getThrowable();
        Object invokeRes = event.getInvokeRes();
        String curService = instanceManager.getCurAppName();
        String curInstanceId = instanceManager.getCurInstanceId();
        long durationMs = Duration.between(start, end).toMillis();
        Object handler = event.getHandler();
        String method = event.getMethod();
        TaskExecutionRecord taskExecution = TaskExecutionRecord.builder()
                .startTime(start)
                .endTime(end)
                .durationMsg(durationMs)
                .handler(handler.getClass().getName() + "#" + method)
                .serviceName(curService)
                .instanceId(curInstanceId)
                .status(getStatus(throwable))
                .durationRes(invokeRes != null ? JsonUtils.parse(invokeRes).toJSONString(0) : "")
                .build();
        setThrowable(taskExecution, throwable);

        return taskExecution;
    }
    private static TaskExecutionStatus getStatus(Throwable throwable){
        if(throwable == null){
            return TaskExecutionStatus.SUCCESS;
        } else {
            return TaskExecutionStatus.ERROR;
        }
    }
    private static void setThrowable(TaskExecutionRecord taskExecution,Throwable throwable) {
        if(throwable != null){
            taskExecution.setErrorMessage(throwable.getMessage());
            if(throwable instanceof GlobalException e){
                taskExecution.setErrorCode(e.getCode());
            }
        }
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
    private TaskExecutionVo toRes(TaskExecutionRecord taskExecution){
        if(taskExecution.getStatus() == TaskExecutionStatus.SUCCESS){
            return TaskExecutionVo.builder()
                    .runRes(taskExecution.getDurationRes())
                    .taskExecutionStatus(taskExecution.getStatus())
                    .build();
        } else if(taskExecution.getStatus()==TaskExecutionStatus.ERROR){
            return TaskExecutionVo.builder()
                    .runRes(taskExecution.getDurationRes())
                    .execution(taskExecution.getErrorMessage())
                    .build();
        } else if(taskExecution.getStatus()==TaskExecutionStatus.TIMEOUT){
            return TaskExecutionVo.builder()
                    .runRes(taskExecution.getDurationRes())
                    .execution("task run timout")
                    .taskExecutionStatus(taskExecution.getStatus())
                    .build();
        }
        return null;
    }
    @Scheduled(cron = "0 */5 * * * *")
    public void toPublishRecord(){
        List<TaskExecutionLogRecord> taskExecutionLogRecords = clearOldRecord();
        if(taskExecutionLogRecords.size() < 10){
            return;
        }
        if(publishRecord(taskExecutionLogRecords)){
            taskExecutionLogRecords.forEach(
                    taskExecutionLogRecord ->
                            record.remove(taskExecutionLogRecord.getTaskExecution().getTaskId()));
        }
    }
    private List<TaskExecutionLogRecord> clearOldRecord() {
        List<TaskExecutionLogRecord> clearRecord = new ArrayList<>();
        long now = System.currentTimeMillis();
        long ttl = Duration.ofMinutes(5).toMillis();
        record.forEach((taskId, rec) -> {
            if (now - rec.getRecordTime() > ttl) {
                clearRecord.add(rec);
            }
        });
        return clearRecord;
    }
    public Map<String, TaskExecutionLogRecord> getRecord(){
        return  record;
    }
    public boolean publishRecord(List<TaskExecutionLogRecord> record){
        try {
            return taskClient.recordTaskExecution(record);
        } catch (Exception e){
            return  false;
        }
    }
    /**
     * 容器结束前进行所有记录的归档操作
     */
    @PreDestroy
    public void stop() {
        try {
            Collection<TaskExecutionLogRecord> values = getRecord().values();
            if (values.isEmpty()) {
                return;
            }
            List<TaskExecutionLogRecord> snapshot = new ArrayList<>(values);

            if (!publishRecord(snapshot)) {
                try {
                    String ts = LocalDateTime.now().format(FILE_TS);            // yyyyMMdd_HHmmss
                    String safeInstanceId = sanitizeFileName(instanceManager.getCurInstanceId());
                    Path target = Paths.get(writePath + "_" + safeInstanceId + "_" + ts + ".json");
                    File file = FileUtil.touch(target.toFile());
                    FileUtil.appendString(
                            JsonUtils.parse(snapshot).toJSONString(4),
                            file,
                            StandardCharsets.UTF_8);
                    log.info("任务执行记录数据库持久化失败，回退写入文件:{}", target.toAbsolutePath());
                } catch (Throwable t) {
                    log.error("日志记录文件写入失败，放弃本次回退", t);
                }
            }
        } catch (Throwable t) {
            log.error("关闭时任务执行记录处理失败，已忽略", t);
        }
    }
    private String sanitizeFileName(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "unknown";
        }
        return raw.replaceAll("[\\\\/:*?\"<>|@\\s]", "_");
    }
}
