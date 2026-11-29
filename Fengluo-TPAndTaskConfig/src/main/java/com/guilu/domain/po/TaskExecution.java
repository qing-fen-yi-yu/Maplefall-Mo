package com.guilu.domain.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;

import com.guilu.enums.TaskExecutionStatus;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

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
@Accessors(chain = true)
@TableName("task_execution")
@Builder
public class TaskExecution implements Serializable {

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

    /**
     * 当前重试次数
     */
    @TableField("retry_count")
    private Integer retryCount;

    /**
     * 请求ID
     */
    @TableField("request_id")
    private String requestId;

    /**
     * 链路追踪ID
     */
    @TableField("trace_id")
    private String traceId;

    /**
     * 错误码
     */
    @TableField("error_code")
    private Integer errorCode;

    /**
     * 错误信息
     */
    @TableField("error_message")
    private String errorMessage;

    /**
     * 结果摘要
     */
    @TableField("result_summary")
    private String resultSummary;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
