package com.guilu.manager;

import com.guilu.domain.DispatchMFTask;
import com.guilu.exception.BusinessException.TaskException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.JobDetail;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.Trigger;
import org.quartz.impl.StdSchedulerFactory;

import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

//todo 自定义任务执行器
@Slf4j
@RequiredArgsConstructor
public class MfSchedulerManager {
    public static final String DEFAULT = "default";
    public record SchedulerSpec(String threadName, Integer threadCount, Long misfireThresholdMs) {
        public static final SchedulerSpec DEFAULT_SPEC = new SchedulerSpec("org.quartz.simpl.SimpleThreadPool",5,6000_0L);
    }
    private final Map<String, SchedulerSpec> specs;
    private final Map<String, Scheduler> schedulers = new ConcurrentHashMap<>();

    public Scheduler get(String name) {
        String key = (name == null || name.isBlank()) ? DEFAULT : name;
        return schedulers.computeIfAbsent(key, this::create);
    }
    public Scheduler get(){
        return get(null);
    }

    private Scheduler create(String name) {
        SchedulerSpec spec = specs.getOrDefault(name, SchedulerSpec.DEFAULT_SPEC);
        Properties p = getProperties(name, spec);
        try {
            Scheduler s = new StdSchedulerFactory(p).getScheduler();
            s.start();
            return s;
        } catch (SchedulerException e) {
            throw new TaskException("创建调度器失败: " + name, e);
        }
    }

    private static Properties getProperties(String name, SchedulerSpec spec) {
        Properties p = new Properties();
        p.setProperty("org.quartz.scheduler.instanceName", "mf-" + name);
        p.setProperty("org.quartz.threadPool.class", "org.quartz.simpl.SimpleThreadPool");
        p.setProperty("org.quartz.threadPool.threadNamePrefix", "mf-" + name + "-worker");
        p.setProperty("org.quartz.jobStore.class", "org.quartz.simpl.RAMJobStore");
        p.setProperty("org.quartz.jobStore.misfireThreshold", String.valueOf(spec.misfireThresholdMs()));
        if(spec.threadName != null && !spec.threadName.isBlank()){
            p.setProperty("org.quartz.threadPool.class", spec.threadName);
        } else {
            p.setProperty("org.quartz.threadPool.threadCount", String.valueOf(spec.threadCount()));
        }
        return p;
    }

    public void schedule(DispatchMFTask task, JobDetail job, Trigger trigger) {
        try {
            Scheduler s = get(Objects.requireNonNull(task.getScheduler()).getSchedulerName());
            s.scheduleJob(job, trigger);
            task.setQuartzSchedule(s, job.getKey());
        } catch (SchedulerException e) {
            throw new TaskException("任务调度失败: " + task.getTaskId(), e);
        }
    }

    public void startAll() {
        schedulers.values().forEach(s -> {
            try { if (!s.isStarted()) s.start(); }
            catch (SchedulerException e) { log.error("启动调度器失败 {}", s, e); }
        });
    }

    public void shutdownAll() {
        schedulers.values().forEach(s -> {
            try { s.shutdown(true); }
            catch (SchedulerException e) { log.error("关闭调度器失败 {}", s, e); }
        });
        schedulers.clear();
    }
}
