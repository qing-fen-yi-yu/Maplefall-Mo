package com.guilu.domain.vo;

import com.guilu.enums.TaskExecutionStatus;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TaskExecutionVo {
    private TaskExecutionStatus taskExecutionStatus;
    private String runRes;
    private String execution;
}
