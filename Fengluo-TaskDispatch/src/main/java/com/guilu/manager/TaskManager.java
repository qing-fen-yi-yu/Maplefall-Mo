package com.guilu.manager;

import com.guilu.domain.DispatchMFTask;
import com.guilu.domain.DispatchScheduledTask;
import com.guilu.domain.Task;
import lombok.extern.slf4j.Slf4j;
import org.quartz.SchedulerException;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Slf4j
public class TaskManager {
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

    public boolean executeMFTask(String taskId) {
        DispatchMFTask task = mfTasks.get(taskId);
        if (task == null) return false;
        task.run();
        return true;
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
