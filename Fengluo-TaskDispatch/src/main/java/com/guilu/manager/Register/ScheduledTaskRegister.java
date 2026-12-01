package com.guilu.manager.Register;

import com.guilu.domain.DispatchScheduledTask;
import com.guilu.enums.TaskStatus;
import com.guilu.manager.TaskManager;
import com.guilu.properties.SchedulerTaskProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.framework.AopProxyUtils;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.ScheduledAnnotationBeanPostProcessor;
import org.springframework.scheduling.config.ScheduledTask;
import org.springframework.scheduling.support.ScheduledMethodRunnable;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ScheduledFuture;

@Slf4j
@ConditionalOnBean(ScheduledAnnotationBeanPostProcessor.class)
@RequiredArgsConstructor
public class ScheduledTaskRegister extends AbstractTaskRegister {
    private final List<SchedulerTaskProperties> schProp;
    private final TaskManager taskManager;
    private final ScheduledAnnotationBeanPostProcessor scheduledAnnotationBeanPostProcessor;

    private static final Field FUTURE_FIELD;
    static {
        try {
            FUTURE_FIELD = ScheduledTask.class.getDeclaredField("future");
            FUTURE_FIELD.setAccessible(true);
        } catch (NoSuchFieldException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    @EventListener(ApplicationReadyEvent.class)
    public void collectFutures() {
        Set<ScheduledTask> tasks = scheduledAnnotationBeanPostProcessor.getScheduledTasks();
        for (ScheduledTask st : tasks) {
            if (!(st.getTask().getRunnable() instanceof ScheduledMethodRunnable smr)) {
                continue;
            }
            Class<?> targetClass = AopProxyUtils.ultimateTargetClass(smr.getTarget());
            Method method = smr.getMethod();
            validMethodToRegis(method);
            ScheduledFuture<?> future = null;
            try {
                future = (ScheduledFuture<?>) FUTURE_FIELD.get(st);
            } catch (IllegalAccessException e) {
                log.error("Scheduled注册失败{}",e.getMessage(), e);
            }
            String taskId = createTaskId(targetClass.getSimpleName(),method,null,null);
            DispatchScheduledTask dst = new DispatchScheduledTask(taskId,getCancel(targetClass,method),method,targetClass);
            dst.setFuture(future);
            register(dst);
            log.info("Schedule任务执行完成");
        }

    }

    @Override
    public boolean register(com.guilu.domain.Task task) {
        task.setTaskStatus(TaskStatus.Started);
        return taskManager.toRegistry(task);
    }
    private boolean getCancel(Class<?> target,Method method) {
        if(schProp != null){
            String clazz = target.getName();
            String methodName = method.getName();
            for (SchedulerTaskProperties schedulerTaskProperties : schProp) {
                if(schedulerTaskProperties.getClazz().equals(clazz) && schedulerTaskProperties.getMethod().contains(methodName)){
                    schProp.remove(schedulerTaskProperties);
                    return schedulerTaskProperties.isCancel();
                }
            }
        }
        return true;
    }
}