package com.guilu.domain.po.Task;

import com.baomidou.mybatisplus.annotation.TableField;
import java.time.LocalDateTime;
import java.io.Serializable;
import com.guilu.enums.TaskExecutionStatus;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 任务执行记录
 * </p>
 *
 * @author 归鹭
 * @since 2026-10-12
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Builder
public class TaskExecutionRecord implements Serializable {

    private Long id;
    private String taskId;
    private String groupId;
    private String handler;
    private String serviceName;
    private String instanceId;
    private String triggerType;
    private LocalDateTime scheduledAt;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Long durationMsg;
    private String durationRes;
    private TaskExecutionStatus status;
    private Integer retryCount;
    private String traceId;
    private Integer errorCode;
    private String errorMessage;
    private LocalDateTime createdAt;

}

