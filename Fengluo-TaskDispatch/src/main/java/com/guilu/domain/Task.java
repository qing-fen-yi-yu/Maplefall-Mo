package com.guilu.domain;

import com.guilu.enums.TaskStatus;
import lombok.Data;

import java.lang.reflect.Method;

@Data
public abstract class Task {
    private String taskId;
    private TaskStatus taskStatus;
    private final Method method;
    protected Task(String taskId,Method method) {
        if (taskId == null || taskId.isBlank()) {
            throw new IllegalArgumentException("taskId must not be blank");
        }
        this.taskStatus = TaskStatus.NO;
        this.taskId = taskId;
        this.method = method;
    }
}
