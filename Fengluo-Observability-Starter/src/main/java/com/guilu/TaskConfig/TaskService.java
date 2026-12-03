package com.guilu.TaskConfig;

import com.guilu.TaskConfig.TaskLog.TaskExecutionLog;
import com.guilu.domain.DispatchMFTask;
import com.guilu.domain.Task;
import com.guilu.domain.vo.SpringScheduledTaskDfiVo;
import com.guilu.domain.vo.TaskExecutionVo;
import com.guilu.enums.TaskStatus;
import com.guilu.exception.BusinessException.TaskException;
import com.guilu.manager.TaskManager;
import com.guilu.quartz.MfTaskUtils;
import com.guilu.quartz.constants.DataKey;
import lombok.RequiredArgsConstructor;
import org.quartz.*;

import java.util.*;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class TaskService {
    private final TaskManager taskManager;
    private final TaskExecutionLog taskExecutionLog;

    public TaskExecutionVo runTask(String id, Boolean test) {
        //返回任务的执行信息
        DispatchMFTask mfTask = taskManager.getMFTaskByName(id);
        if(mfTask == null) {
            throw new TaskException("不存在该任务");
        }
        long now = System.currentTimeMillis();
        if(!test){
            runTask(mfTask);
        } else {
            //测试任务-只运行一次
            testTask(mfTask);
        }
        return taskExecutionLog.getTaskExecution(mfTask.getTaskId(),now);
    }

    public boolean removeByTaskId(String taskId) {
        boolean b = taskManager.removeMFTaskByName(taskId);
        if(!b){
            throw new TaskException("任务取消失败");
        }
        return true;
    }

    private void runTask(DispatchMFTask mfTask){
        try {
            if(schedulerCondition(mfTask)){
                Scheduler scheduler = mfTask.getScheduler();
                if(scheduler != null){
                    scheduler.start();
                } else {
                    Scheduler s = MfTaskUtils.getSchedulerByCron(mfTask.getCron(),
                            MfTaskUtils.getJobDetail(mfTask, Map.of(DataKey.MFTASK, mfTask)));
                    mfTask.setQuartzSchedule(s, new JobKey(mfTask.getTaskId(), mfTask.getGroup()));
                    mfTask.setTaskStatus(TaskStatus.Started);
                    s.start();
                }
            }
        } catch (SchedulerException e) {
            throw new RuntimeException(e);
        }
    }
    private void testTask(DispatchMFTask mfTask){
        if(schedulerCondition(mfTask)){
            JobDetail jobDetail = MfTaskUtils.getJobDetail(mfTask, Map.of(DataKey.MFTASK, mfTask));
            try {
                Scheduler scheduler = MfTaskUtils.getSchedulerByTime(new String[]{"1","0"},jobDetail);
                scheduler.start();
            } catch (SchedulerException e) {
                throw new RuntimeException(e);
            }
        }
    }
    private boolean schedulerCondition(DispatchMFTask mfTask) {
        //判断能否进行使用调度器
        try {
            Scheduler scheduler = mfTask.getScheduler();
            if (scheduler == null) {
                return true;
            } else {
                return !scheduler.isStarted();
            }
        } catch (SchedulerException e) {
            throw new RuntimeException(e);
        }
    }
    public boolean addTask(DispatchMFTask mfTask) {
        return false;
    }
    public Set<String> getWaitTask() {
        return taskManager.getWaitTask().stream().map(Task::getTaskId).collect(Collectors.toSet());
    }
    public List<SpringScheduledTaskDfiVo> getScheduledTask() {
        return taskManager.getScheduleTasks().values().stream().map(value -> {
            SpringScheduledTaskDfiVo springScheduledTaskDfiVo = new SpringScheduledTaskDfiVo();
            springScheduledTaskDfiVo.setCancel(value.getCancel());
            springScheduledTaskDfiVo.setScheduledTaskName(value.getTaskId());
            return springScheduledTaskDfiVo;
        }).toList();
    }
}
