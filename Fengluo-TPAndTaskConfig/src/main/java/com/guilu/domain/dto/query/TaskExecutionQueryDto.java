package com.guilu.domain.dto.query;

import com.guilu.domain.query.QueryPage;
import com.guilu.enums.TaskExecutionStatus;
import com.guilu.utils.queryUtil.QueryType;
import com.guilu.utils.queryUtil.annotations.FieldQuery;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@EqualsAndHashCode(callSuper = true)
@Data
public class TaskExecutionQueryDto extends QueryPage {
    @FieldQuery
    private Long id;
    @FieldQuery
    private String taskId;
    @FieldQuery
    private String groupId;
    @FieldQuery
    private String serviceName;
    @FieldQuery
    private String instanceId;
    @FieldQuery(queryName = "start_time")
    private LocalDateTime runStartTime;
    @FieldQuery(queryName = "end_time")
    private LocalDateTime runEndTime;
    @FieldQuery
    private TaskExecutionStatus status;
    @ApiModelProperty("查询执行时间以上的任务")
    @FieldQuery(queryType = QueryType.GE)
    private Integer runMs;
}
