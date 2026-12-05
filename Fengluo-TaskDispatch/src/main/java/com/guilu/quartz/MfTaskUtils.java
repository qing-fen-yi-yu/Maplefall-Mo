package com.guilu.quartz;

import com.guilu.domain.DispatchMFTask;
import com.guilu.enums.TriggerType;
import com.guilu.exception.BusinessException.TaskException;
import com.guilu.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.quartz.*;
import org.quartz.impl.StdSchedulerFactory;

import java.util.Map;

@Slf4j
public class MfTaskUtils {
    private static final SchedulerFactory schedulerFactory = new StdSchedulerFactory();
    public static Scheduler getSchedulerByCron(String cronStr, JobDetail jobDetail) throws SchedulerException {
        Scheduler scheduler = schedulerFactory.getScheduler();
        scheduler.scheduleJob(jobDetail, createTrigger(new String[]{cronStr}, TriggerType.CRON));
        return scheduler;
    }

    /**
     * @param config-config 中第一个参数为执行次数，第二个参数为执行间隔
     */
    public static Scheduler getSchedulerByTime(String[] config,JobDetail jobDetail) throws SchedulerException {
        Scheduler scheduler = schedulerFactory.getScheduler();
        scheduler.scheduleJob(jobDetail, createTrigger(config,TriggerType.SIMPLE));
        return scheduler;
    }
    public static JobDetail getJobDetail(DispatchMFTask task,JobDataMap jobDataMap) {
        return JobBuilder.newJob(MftaskJob.class)
                .withIdentity(new JobKey(task.getTaskId(), task.getGroup()))
                .usingJobData(jobDataMap)
                .build();
    }
    public static JobDetail getJobDetail(DispatchMFTask task, Map<String, Object> map) {
        return getJobDetail(task,toJobDataMap(map));
    }

    /**
     * @param map - -任务中必须携带mftask参数并传入DispatchMFTask对象
     */
    public static JobDataMap toJobDataMap(Map<String,Object> map){
        JobDataMap jobDataMap = new JobDataMap();
        jobDataMap.putAll(map);
        return  jobDataMap;
    }
    public static Trigger createTrigger(String[] st,TriggerType triggerType){
        if(st==null||st.length==0|| StringUtils.isBlank(st[0])){
            throw new TaskException("任务配置参数为空");
        }
        //todo 暂时不考虑错过策略
        if(triggerType.equals(TriggerType.SIMPLE)){
            if(StringUtils.isBlank(st[1])) throw new TaskException("任务配置参数为空");
            SimpleScheduleBuilder simpleScheduleBuilder = SimpleScheduleBuilder.simpleSchedule()
                    .withMisfireHandlingInstructionFireNow()
                    .withRepeatCount(Integer.parseInt(st[0]))
                    .withIntervalInSeconds(StringUtils.isBlank(st[1]) ? 0:Integer.parseInt(st[1]));
            return TriggerBuilder.newTrigger()
                    .startNow()
                    .withSchedule(simpleScheduleBuilder)
                    .build();
        } else if(triggerType.equals(TriggerType.CRON)){
            CronScheduleBuilder cronScheduleBuilder = CronScheduleBuilder.cronSchedule(st[0]);
            return TriggerBuilder.newTrigger()
                    .startNow()
                    .withSchedule(cronScheduleBuilder)
                    .build();
        }
        log.error("该触发策略不存在");
        return null;
    }
}
