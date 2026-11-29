package com.guilu.Event;

import lombok.Getter;
import lombok.Setter;
import org.springframework.context.ApplicationEvent;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

@Getter
@Setter
public class TaskExecutionEvent extends ApplicationEvent {
    private Object task;
    private Object handler;
    private Method method;
    private Object invokeRes;
    private Throwable throwable;
    private LocalDateTime start;
    private LocalDateTime end;

    public TaskExecutionEvent(Object source, Object task, Object handler, Method method, Object invokeRes, Throwable throwable, LocalDateTime start, LocalDateTime end) {
        super(source);
        this.task = task;
        this.handler = handler;
        this.method = method;
        this.invokeRes = invokeRes;
        this.throwable = throwable;
        this.start = start;
        this.end = end;
    }
}
