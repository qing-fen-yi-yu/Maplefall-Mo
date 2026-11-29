package com.guilu.Event;

import lombok.Getter;
import lombok.Setter;
import org.springframework.context.ApplicationEvent;

import java.time.LocalDateTime;

@Getter
@Setter
public class TaskExecutionEvent extends ApplicationEvent {
    private Object task;
    private Object invokeRes;
    private Throwable throwable;
    private LocalDateTime start;
    private LocalDateTime end;

    public TaskExecutionEvent(Object source, Object task, Object invokeRes, Throwable throwable, LocalDateTime start, LocalDateTime end) {
        super(source);
        this.task = task;
        this.invokeRes = invokeRes;
        this.throwable = throwable;
        this.start = start;
        this.end = end;
    }
}
