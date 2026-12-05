package com.guilu.manager.Register;

import com.guilu.annotation.MFTask;
import com.guilu.domain.DispatchMFTask;
import com.guilu.domain.Task;
import com.guilu.enums.TaskStatus;
import com.guilu.enums.TriggerType;
import com.guilu.manager.MfSchedulerManager;
import com.guilu.manager.TaskManager;
import com.guilu.quartz.constants.DataKey;
import com.guilu.quartz.MfTaskUtils;
import com.guilu.quartz.constants.GroupName;
import com.guilu.utils.ObjectUtils;
import com.guilu.utils.StringUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.*;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationContext;
import org.springframework.context.event.EventListener;
import org.springframework.lang.NonNull;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@RequiredArgsConstructor
public class MfTaskRegister extends AbstractTaskRegister implements BeanPostProcessor {
    Set<Scheduler> startupTask = ConcurrentHashMap.newKeySet();
    private final TaskManager taskManager;
    private final ApplicationContext applicationContext;
    private final MfSchedulerManager mfSchedulerManager;
    @Override
    public Object postProcessAfterInitialization(@NonNull Object bean, @NonNull String beanName) throws BeansException {
        Class<?> beanClass = AopUtils.getTargetClass(bean);
        Method[] methods = findMethodByAnno(beanClass, MFTask.class);
        for(Method method : methods){
            MFTask annotation = method.getAnnotation(MFTask.class);
            if(!ObjectUtils.isEmpty(annotation)){
                validMethodToRegis(method);
                Parameter[] parameters = method.getParameters();
                String taskId = createTaskId(beanName, method,annotation.name(),annotation.value());
                DispatchMFTask dispatchMFTask = new DispatchMFTask(beanName,method,taskId,parameters,
                        annotation.cron(),annotation.schedulerType()
                        ,applicationContext);

                if(annotation.startup() && !StringUtils.isBlank(annotation.cron())){
                    // 需要进行立即启动的任务
                    try {
                        Scheduler schedulerByCron = dispatchMFTask.getScheduler();
                        // 执行器为空则进行二次构建执行器
                        if(schedulerByCron == null){
                            Map<String, Scheduler> schedulerMap = mfSchedulerManager.get(annotation.schedulerType());
                            schedulerByCron = mfSchedulerManager.getSchedulerByMap(schedulerMap);
                            schedulerByCron.scheduleJob(
                                    MfTaskUtils.getJobDetail(dispatchMFTask, Map.of(DataKey.MFTASK,dispatchMFTask)),
                                    MfTaskUtils.createTrigger(new String[]{dispatchMFTask.getCron()},TriggerType.CRON)
                                    );
                            String schedulerName = mfSchedulerManager.getSchedulerNameByMap(schedulerMap);
                            if(!annotation.schedulerType().equals(schedulerName)){
                                dispatchMFTask.setSchedulerType(schedulerName);
                            }
                        }
                        if(ObjectUtils.isNotEmpty(schedulerByCron)){
                            startupTask.add(schedulerByCron);
                            dispatchMFTask.setQuartzSchedule(schedulerByCron,new JobKey(taskId, GroupName.DEFAULT));
                            dispatchMFTask.setTaskStatus(TaskStatus.Started);
                            dispatchMFTask.setTriggerType(TriggerType.CRON);
                        } else {
                            log.error("任务执行失败");
                        }
                    } catch (SchedulerException e) {
                        log.error(e.getMessage(),e);
                    }
                }
                if(!register(dispatchMFTask)){
                    log.error("{taskId}注册失败");
                }
            }
        }
        return bean;
    }
    @EventListener(ApplicationReadyEvent.class)
    public void toStart() {
        for (Scheduler s : startupTask) {
            try {
                if (!s.isStarted()) {
                    s.start();
                    startupTask.remove(s);
                }
            } catch (SchedulerException e) {
                log.error("{}初始化任务调度失败",s,e);
            }
        }
        startupTask.clear();
    }
    @Override
    public boolean register(Task task) {
        if(ObjectUtils.isEmpty(task)){
            log.error("任务参数为空");
            return false;
        }
        return taskManager.toRegistry(task);
    }
}