package com.guilu.domain;

import com.guilu.Event.TaskExecutionEvent;
import com.guilu.EventPublisher.AbstractEventPublisher;
import com.guilu.enums.TaskStatus;
import com.guilu.enums.TriggerType;
import com.guilu.exception.BusinessException.TaskException;
import com.guilu.manager.TaskManager;
import com.guilu.quartz.MfTaskUtils;
import com.guilu.quartz.constants.DataKey;
import com.guilu.quartz.constants.GroupName;
import com.guilu.utils.ObjectUtils;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.support.AopUtils;
import org.springframework.context.ApplicationContext;
import org.springframework.lang.Nullable;
import org.springframework.util.ReflectionUtils;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
public class DispatchMFTask extends Task{
    @Getter
    private final String beanName;
    @Getter
    private final Object[] args;
    @Getter
    @Setter
    private String schedulerType;
    @Nullable
    @Getter
    private volatile Scheduler scheduler; // Quartz调度器
    @Nullable
    private volatile JobKey jobKey;
    @Getter
    @Setter
    private volatile String group;
    @Setter
    @Getter
    private TriggerType triggerType;
    @Setter
    @Getter
    private String cron;

    private final ApplicationContext applicationContext;
    private TaskManager taskManager;

    public DispatchMFTask(String beanName, Method method, String taskId,
                          Object[] args,String cron,
                          String schedulerType,
                          ApplicationContext applicationContext) {
        super(taskId,method);
        this.beanName = beanName;
        this.args = args == null ? new Object[0] : args.clone();
        this.applicationContext = applicationContext;
        this.jobKey = new JobKey(getTaskId());
        this.cron = cron;
        this.group = GroupName.DEFAULT; //默认为Bean
        this.schedulerType = schedulerType.isBlank() ? "DEFAULT":schedulerType;
        regisScheduler();
    }
    private void regisScheduler(){
        try {
            this.scheduler = MfTaskUtils.getSchedulerByCron(cron,
                    MfTaskUtils.getJobDetail(this,
                            Map.of(DataKey.MFTASK,this)
                    ));
            setTaskStatus(TaskStatus.NO);
        } catch (SchedulerException e) {
            log.error("{}任务自创建调度器失败",getTaskId());
        }
    }
    public Object testTask() {
        if(ObjectUtils.isEmpty(taskManager)){
            this.taskManager = applicationContext.getBean(TaskManager.class);
        }
        Object bean = applicationContext.getBean(beanName);
        if(ObjectUtils.isEmpty(bean)){
            boolean removeRes = taskManager.removeMFTaskByName(getTaskId());
            if (!removeRes) {
                log.error("无效调度任务移除失败");
            }
            throw new TaskException("执行类Bean不存在");
        }
        try {
            Method invocable = AopUtils.selectInvocableMethod(getMethod(), bean.getClass());
            ReflectionUtils.makeAccessible(invocable);
            return invocable.invoke(bean, args.clone());
        } catch (InvocationTargetException | IllegalAccessException e) {
            log.error("测试任务执行业务异常 taskId={}, target={}#{}",
                    getTaskId(), getMethod().getDeclaringClass().getSimpleName(), getMethod().getName(),
                    e);
        }
        return null;
    }

    public void setQuartzSchedule(Scheduler scheduler, JobKey jobKey) {
        this.scheduler = scheduler;
        this.jobKey = jobKey;
    }

    public boolean cancel() {
        Scheduler scheduler1 = scheduler;
        if (scheduler1 == null || jobKey == null){
            log.warn("任务取消失败,cause:任务调度器/jobkey为null");
            return false;
        }
        try {
            return scheduler1.deleteJob(jobKey);
        } catch (SchedulerException e) {
            log.error("取消 Quartz 任务失败 taskId={}", getTaskId(), e);
        }
        return false;
    }
    public Object getRunTaskBean(){
        return applicationContext.getBean(beanName);
    }
    public void toWriteExecutionLog(DispatchMFTask task, Object handler, Method method, Object invokeRes,
                                    Throwable throwable, LocalDateTime start, LocalDateTime end) {
        try {
            AbstractEventPublisher.publishEvent(new TaskExecutionEvent(this,task, handler,method.getName(), invokeRes, throwable, start, end));
        } catch (Exception e) {
            log.error("发布任务执行事件失败: taskId={}", task.getTaskId(), e);
        }
    }
}
