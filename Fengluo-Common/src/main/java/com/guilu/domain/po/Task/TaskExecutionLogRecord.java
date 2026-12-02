package com.guilu.domain.po.Task;

import lombok.Data;

@Data
public class TaskExecutionLogRecord{
    private long recordTime;
    private TaskExecutionRecord taskExecution;

    public TaskExecutionLogRecord(long recordTime, TaskExecutionRecord taskExecution) {
        this.recordTime = recordTime;
        this.taskExecution = taskExecution;
    }
}
