package com.guilu.quartz;

import com.guilu.Event.TaskExecutionEvent;
import com.guilu.EventPublisher.AbstractEventPublisher;
import com.guilu.domain.DispatchMFTask;
import com.guilu.exception.BusinessException.TaskException;
import com.guilu.quartz.constants.DataKey;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.LocalDateTime;

@Slf4j
public class MftaskJob implements Job {
    /**
     * @param context-任务中必须携带mftask参数并传入DispatchMFTask对象
     */
    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        JobDataMap data = context.getMergedJobDataMap();
        Object raw = data.get(DataKey.MFTASK);

        if (!(raw instanceof DispatchMFTask mfTask)) {
            throw new JobExecutionException(
                    "JobDataMap 中缺少 DispatchMFTask，key=" + DataKey.MFTASK);
        }

        Method method = mfTask.getMethod();
        Object target = mfTask.getRunTaskBean();
        if (target == null) {
            throw new TaskException(
                    "目标 Bean 不存在: beanName=" + mfTask.getBeanName());
        }
        Object[] args = mfTask.getArgs();
        if (args == null) {
            args = new Object[0];
        }
        Object invokeRes = null;
        Throwable throwable = null;
        LocalDateTime start = LocalDateTime.now();
        try {
            method.setAccessible(true);
            invokeRes = method.invoke(target, args);
        } catch (InvocationTargetException e) {
            throwable = e.getTargetException();
            log.error("MFTask 执行异常: taskId={}", mfTask.getTaskId(), throwable);
            throw new JobExecutionException(throwable, false);
        } catch (IllegalAccessException e) {
            throwable = e;
            throw new TaskException(
                    "无法访问目标方法（权限限制）: " + method, e);
        } catch (IllegalArgumentException e) {
            throwable = e;
            throw new TaskException("参数不匹配: method=" + method + ", args=" + args.length, e);
        }finally {
            LocalDateTime end = LocalDateTime.now();
            toWriteExecutionLog(mfTask,target,method,invokeRes,throwable,start,end);
        }
    }
    private void toWriteExecutionLog(DispatchMFTask task, Object handler,Method method,Object invokeRes,
                                     Throwable throwable, LocalDateTime start, LocalDateTime end) {
        try {
            AbstractEventPublisher.publishEvent(new TaskExecutionEvent(this,task, handler,method.getName(), invokeRes, throwable, start, end));
        } catch (Exception e) {
            log.error("发布任务执行事件失败: taskId={}", task.getTaskId(), e);
        }
    }
}