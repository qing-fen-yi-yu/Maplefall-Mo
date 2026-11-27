package com.guilu.manager.Register;

import com.guilu.annotation.MFTask;
import com.guilu.domain.DispatchMFTask;
import com.guilu.domain.Task;
import com.guilu.manager.TaskManager;
import com.guilu.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.ApplicationContext;
import org.springframework.lang.NonNull;

import java.lang.reflect.Method;

@Slf4j
@RequiredArgsConstructor
public class MfTaskRegister extends AbstractTaskRegister implements BeanPostProcessor {

    private final TaskManager taskManager;
    private final ApplicationContext applicationContext;

    @Override
    public Object postProcessAfterInitialization(@NonNull Object bean, @NonNull String beanName) throws BeansException {
        Class<?> beanClass = AopUtils.getTargetClass(bean);
        for (Method method : findMethodByAnno(beanClass, MFTask.class)) {
            MFTask anno = method.getAnnotation(MFTask.class);
            if (anno == null) continue;

            String taskId = createTaskId(beanName, method, anno.name(), anno.value());
            DispatchMFTask task = new DispatchMFTask(
                    beanName, method, taskId, method.getParameters(), applicationContext);
            if (!register(task)) {
                log.error("任务注册失败（taskId 冲突）: taskId={}", taskId);
            }
        }
        return bean;
    }

    @Override
    public boolean register(Task task) {
        if (ObjectUtils.isEmpty(task)) {
            log.error("任务参数为空");
            return false;
        }
        return taskManager.toRegistry(task);
    }
}