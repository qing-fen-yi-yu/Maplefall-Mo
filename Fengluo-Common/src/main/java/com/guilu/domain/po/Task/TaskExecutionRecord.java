package com.guilu.domain.po.Task;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.IdType;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.TableId;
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

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 任务ID
     */
    @TableField("task_id")
    private String taskId;

    /**
     * 任务组ID
     */
    @TableField("group_id")
    private String groupId;
    @TableField("handler")
    private String handler;
    /**
     * 服务名
     */
    @TableField("service_name")
    private String serviceName;

    /**
     * 实例ID
     */
    @TableField("instance_id")
    private String instanceId;

    /**
     * 触发类型：CRON/SIMPLE/RETRY
     */
    @TableField("trigger_type")
    private String triggerType;

    /**
     * 计划触发时间
     */
    @TableField("scheduled_at")
    private LocalDateTime scheduledAt;

    /**
     * 开始时间
     */
    @TableField("start_time")
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    @TableField("end_time")
    private LocalDateTime endTime;

    /**
     * 执行耗时，单位毫秒
     */
    @TableField("duration_ms")
    private Long durationMs;
    /**
     * 执行结果
     */
    @TableField("duration_res")
    private String durationRes;

    /**
     * 执行状态：0成功，1失败2超时
     */
    @TableField("status")
    private TaskExecutionStatus status;
    private Integer retryCount;
    private String traceId;
    private Integer errorCode;
    private String errorMessage;
    private LocalDateTime createdAt;

}

