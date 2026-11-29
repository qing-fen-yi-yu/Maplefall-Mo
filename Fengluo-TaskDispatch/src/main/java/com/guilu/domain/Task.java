package com.guilu.domain;

import com.guilu.enums.TaskStatus;
import lombok.Data;

@Data
public abstract class Task {
    private String taskId;
    private TaskStatus taskStatus;
    protected Task(String taskId) {
        if (taskId == null || taskId.isBlank()) {
            throw new IllegalArgumentException("taskId must not be blank");
        }
        this.taskStatus = TaskStatus.NO;
        this.taskId = taskId;
    }
}
