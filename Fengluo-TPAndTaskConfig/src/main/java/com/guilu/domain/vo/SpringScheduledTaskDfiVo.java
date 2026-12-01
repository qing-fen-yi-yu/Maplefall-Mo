package com.guilu.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class SpringScheduledTaskDfiVo {
    @ApiModelProperty("spring任务名称")
    private String scheduledTaskName;
    @ApiModelProperty("能否被取消")
    private Boolean cancel;
}
