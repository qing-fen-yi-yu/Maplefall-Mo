package com.guilu.domain.vo;

import com.guilu.domain.po.TaskExecution;
import lombok.Data;

@Data
public class TaskExecutionLogRecord{
    private long recordTime;
    private TaskExecution taskExecution;

    public TaskExecutionLogRecord(long recordTime, TaskExecution taskExecution) {
        this.recordTime = recordTime;
        this.taskExecution = taskExecution;
    }
}
