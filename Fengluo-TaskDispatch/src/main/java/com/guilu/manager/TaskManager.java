package com.guilu.manager;

import com.guilu.domain.DispatchMFTask;
import com.guilu.domain.DispatchScheduledTask;
import com.guilu.domain.Task;
import com.guilu.domain.vo.TaskExecutionVo;
import com.guilu.enums.TaskExecutionStatus;
import com.guilu.enums.TriggerType;
import com.guilu.exception.BusinessException.BadDataException;
import com.guilu.exception.BusinessException.TaskException;
import com.guilu.quartz.MfTaskUtils;
import com.guilu.quartz.constants.DataKey;
import com.guilu.utils.JsonUtils;
import com.guilu.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Slf4j
@RequiredArgsConstructor
public class TaskManager {
    private final MfSchedulerManager mfSchedulerManager;
    private final Map<String, DispatchScheduledTask> scheduleTasks = new ConcurrentHashMap<>();
    private final Map<String, DispatchMFTask> mfTasks = new ConcurrentHashMap<>();
    //取消任务队列
    private final Map<String, Task> cancelTasks = new ConcurrentHashMap<>();


    public Map<String, DispatchMFTask> getMfTasks() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(mfTasks));
    }

    public Map<String, DispatchScheduledTask> getScheduleTasks() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(scheduleTasks));
    }
    public DispatchMFTask getMFTaskByName(String name){
        return mfTasks.get(name);
    }

    public DispatchScheduledTask getScheduledTaskByName(String name){
        return scheduleTasks.get(name);
    }
    public Map<String, Task> getCancelTasks() {
        return Collections.unmodifiableMap(cancelTasks);
    }
    public Task getCancelTask(String taskId){
        return cancelTasks.get(taskId);
    }
    public boolean toRegistry(Task task) {
        if (task == null) return false;
        try {
            if(task instanceof DispatchMFTask dispatchMfTask){
                return !scheduleTasks.containsKey(task.getTaskId())
                        && mfTasks.putIfAbsent(task.getTaskId(), dispatchMfTask) == null;
            } else if(task instanceof DispatchScheduledTask dispatchScheduledTask){
                return !mfTasks.containsKey(task.getTaskId())
                        && scheduleTasks.putIfAbsent(task.getTaskId(), dispatchScheduledTask) == null;
            }
        } catch (Exception e){
            log.error("注册任务失败",e);
            return false;
        }
        log.warn("该任务类型暂不支持");
        return false;
    }

    public boolean removeScheduledTaskByName(String taskId) {
        DispatchScheduledTask task = getScheduledTaskByName(taskId);
        if (task == null) {
            return false;
        }
        try {
            boolean cancel = task.cancel();
            if (!cancel) {
                log.warn("Schedule cancel error: taskId={}", taskId);
                return false;
            }
            boolean removed = scheduleTasks.remove(taskId, task);
            cancelTasks.put(taskId, task);
            return true;
        } catch (Exception e) {
            log.error("取消任务失败: taskId={}", taskId, e);
            return false;
        }
    }

    public boolean removeMFTaskByName(String taskId) {
        try {
            DispatchMFTask mfTask = getMFTaskByName(taskId);
            boolean cancel = mfTask.cancel();
            if(cancel){
                DispatchMFTask removed = mfTasks.remove(taskId);
                cancelTasks.put(taskId, mfTask);
                return true;
            } else {
                log.warn("mftask cancel error: taskId={}", taskId);
            }
        } catch (Exception e){
            log.error("取消任务失败",e);
            return false;
        }
        return false;
    }

    public TaskExecutionVo testTask(String taskId) {
        DispatchMFTask task = mfTasks.get(taskId);
        return testTask(task);
    }
    public TaskExecutionVo testTask(DispatchMFTask task) {
        if (task == null) {
            throw new BadDataException(task.getTaskId()+"定义的task不存在");
        }
        Object res = null;
        try {
            res = task.testTask();
            return TaskExecutionVo.builder()
                    .runRes(res != null ? JsonUtils.parse(res).toJSONString(0) : "")
                    .taskExecutionStatus(TaskExecutionStatus.SUCCESS)
                    .build();
        }catch (Throwable e){
            log.error("{}任务执行异常",task.getTaskId(),e);
            return TaskExecutionVo.builder()
                    .runRes(res != null ? JsonUtils.parse(res).toJSONString(0) : "")
                    .taskExecutionStatus(TaskExecutionStatus.ERROR)
                    .execution(e.getMessage())
                    .build();
        }
    }
    public TaskExecutionVo runMFTask(String taskId,Boolean test){
        return runMFTask(mfTasks.get(taskId),test);
    }
    public TaskExecutionVo runMFTask(DispatchMFTask task, Boolean test) {
        if(test){
            return testTask(task);
        }
        Scheduler scheduler = task.getScheduler();
        if(ObjectUtils.isEmpty(scheduler)){
            Map<String, Scheduler> schedulerMap = mfSchedulerManager.get(task.getSchedulerType());
            scheduler = mfSchedulerManager.getSchedulerByMap(schedulerMap);
            task.setSchedulerType(mfSchedulerManager.getSchedulerNameByMap(schedulerMap));
        }
        try {
            scheduler.scheduleJob(
                    MfTaskUtils.getJobDetail(task, Map.of(DataKey.MFTASK,task)),
                    MfTaskUtils.createTrigger(new String[]{task.getCron()}, TriggerType.CRON)
            );
            scheduler.start();
            return null;
        } catch (SchedulerException e) {
            throw new TaskException("任务执行失败",e);
        }
    }
    public Set<DispatchMFTask> getWaitTask(){
        return getMfTasks().values().stream().filter((task) ->{
            try {
                return task.getScheduler() == null || !task.getScheduler().isStarted();
            } catch (SchedulerException e) {
                throw new RuntimeException(e);
            }
        }).collect(Collectors.toSet());
    }
}
