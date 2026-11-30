package com.guilu.manager.Register;

import cn.hutool.core.lang.generator.SnowflakeGenerator;
import com.guilu.annotation.MFTask;
import com.guilu.domain.Task;
import com.guilu.exception.BusinessException.TaskException;
import com.guilu.manager.TaskManager;
import com.guilu.utils.ObjectUtils;
import com.guilu.utils.StringUtils;
import lombok.Getter;
import lombok.Setter;
import org.springframework.aop.support.AopUtils;
import org.springframework.scheduling.annotation.Scheduled;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

public abstract class AbstractTaskRegister {
    @Setter
    @Getter
    private AtomicLong seed;
    abstract public boolean register(Task task);
    protected String createTaskId(String beanName, Method method,String name,String val) {
        if(seed==null){
            Long next = new SnowflakeGenerator(Thread.currentThread().getId(), 1L).next();
            this.seed = new AtomicLong(next);
        }
        if(!StringUtils.isBlank(val)){
            return val;
        }
        if (!StringUtils.isBlank(name)) {
            return name;
        }
        String taskId = beanName + "_" + method.getName();
        if(!ObjectUtils.isEmpty(seed)){
            taskId+="_"+seed;
            seed.incrementAndGet();
        }
        return  taskId;
    }
    protected Method[] findMethod(Object bean) {
        return findMethod(AopUtils.getTargetClass(bean));
    }
    protected  Method[] findMethod(Class<?> beanClass) {
        return findMethodByAnno(beanClass,null);
    }
    protected Method[] findMethodByAnno(Class<?> beanClass,Class annotationClass) {
        List<Method> methodList = new ArrayList<>();
        if(annotationClass == null){
            return beanClass.getMethods();
        }
        if(annotationClass.isAnnotation()){
            Method[] methods = beanClass.getMethods();
            for (Method method : methods) {
                if(method.getAnnotation(annotationClass) != null){
                    methodList.add(method);
                }
            }
        }
        return methodList.toArray(new Method[0]);
    }
    protected void validMethodToRegis(Method method){
        if(method.getAnnotation(MFTask.class) != null && method.getAnnotation(Scheduled.class) != null){
            throw new TaskException("严禁同时注册双任务");
        }
    }
}
