package com.guilu.quartz;

import com.guilu.domain.DispatchMFTask;
import org.quartz.*;
import org.quartz.impl.StdSchedulerFactory;

import java.util.Map;

public class MfTaskUtils {
    private static final SchedulerFactory schedulerFactory = new StdSchedulerFactory();
    public static Scheduler getSchedulerByCron(String cronStr, JobDetail jobDetail) throws SchedulerException {
        Scheduler scheduler = schedulerFactory.getScheduler();
        CronTrigger trigger = TriggerBuilder.newTrigger()
                .startNow()
                .withIdentity(cronStr)
                .withSchedule(CronScheduleBuilder.cronSchedule(cronStr))
                .build();
        scheduler.scheduleJob(jobDetail, trigger);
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
    public static JobDataMap createJobDataMap(){
        return new JobDataMap();
    }
    private static JobDataMap toJobDataMap(Map<String,Object> map){
        JobDataMap jobDataMap = new JobDataMap();
        jobDataMap.putAll(map);
        return  jobDataMap;
    }
}
