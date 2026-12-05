package com.guilu.manager;

import com.guilu.domain.DispatchMFTask;
import com.guilu.exception.BusinessException.BadDataException;
import com.guilu.exception.BusinessException.TaskException;
import com.guilu.utils.ObjectUtils;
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

@Slf4j
@RequiredArgsConstructor
public class MfSchedulerManager {
    public static final String DEFAULT = "DEFAULT";
    public record SchedulerSpec(String threadName, Integer threadCount, Long misfireThresholdMs) {
        public static final SchedulerSpec DEFAULT_SPEC = new SchedulerSpec("org.quartz.simpl.SimpleThreadPool",10,6000_0L);
    }
    private final Map<String, SchedulerSpec> specs;
    private final Map<String, Scheduler> schedulers = new ConcurrentHashMap<>();

    public Map<String,Scheduler> get(String name) {
        String key = (name == null || name.isBlank()) ? DEFAULT : name;
        return Map.of(key,schedulers.computeIfAbsent(key, this::create));
    }
    public Map<String,Scheduler> get(){
        return get(null);
    }
    public Scheduler create(String name,SchedulerSpec spec){
        if(ObjectUtils.isNotEmpty(spec)){
            try {
                Properties p = getProperties(name, spec);
                //只进行创建调度器并不进行开启，由执行方自行决定
                return new StdSchedulerFactory(p).getScheduler();
            } catch (SchedulerException e) {
                throw new TaskException("创建调度器失败: " + name, e);
            }
        }
        throw new BadDataException("执行配置禁止为空");
    }
    private Scheduler create(String name) {
        SchedulerSpec spec = specs.getOrDefault(name, SchedulerSpec.DEFAULT_SPEC);
        return create(name, spec);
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

    /**
     *
     * @param task - task 对象
     * @param job - jobdetail对象
     * @param trigger -触发器
     */
    public void schedule(DispatchMFTask task, JobDetail job, Trigger trigger) {
        try {
            Scheduler scheduler = task.getScheduler();
            if(ObjectUtils.isEmpty(scheduler)){
                Map<String, Scheduler> stringSchedulerMap = get(task.getSchedulerType());
                scheduler = getSchedulerByMap(stringSchedulerMap);
                if(!task.getSchedulerType().equals(getSchedulerNameByMap(stringSchedulerMap))){
                    task.setSchedulerType(getSchedulerNameByMap(stringSchedulerMap));
                }
            }
            scheduler.scheduleJob(job, trigger);
            if(scheduler.isShutdown()){
                scheduler.start();
            }
            task.setQuartzSchedule(scheduler, job.getKey());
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
    public String getSchedulerNameByMap(Map<String, Scheduler> stringSchedulerMap){
        return  stringSchedulerMap.entrySet().iterator().next().getKey();
    }
    public Scheduler getSchedulerByMap(Map<String, Scheduler> stringSchedulerMap){
        return stringSchedulerMap.entrySet().iterator().next().getValue();
    }
}
