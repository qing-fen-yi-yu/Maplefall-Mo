package com.guilu.TaskConfig.TaskLog;

import com.guilu.Event.TaskExecutionEvent;
import com.guilu.EventPublisher.AbstractEventPublisher;
import com.guilu.domain.DispatchScheduledTask;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

import java.time.LocalDateTime;

@Slf4j
@Aspect
public class ScheduledTaskLogPublisher {
    @Around("@annotation(org.springframework.scheduling.annotation.Scheduled)")
    public Object afterToPublisher(ProceedingJoinPoint point){
        LocalDateTime start = LocalDateTime.now();
        Throwable throwable = null;
        Object proceed = null;
        try {
            proceed = point.proceed();
        } catch (Throwable e) {
            throwable = e;
            throw new RuntimeException(e);
        } finally {
            Object target = point.getTarget();
            String methodName = point.getSignature().getName();
            TaskExecutionEvent taskExecutionEvent =
                    new TaskExecutionEvent(this,
                            new DispatchScheduledTask("SPRINGSCHEDULED",null,null,null)
                            ,target,methodName,proceed,throwable,start,LocalDateTime.now());
            AbstractEventPublisher.publishEvent(taskExecutionEvent);
        }
        return proceed;
    }
}
