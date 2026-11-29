package com.guilu.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum TaskExecutionStatus {
    SUCCESS(0),ERROR(1),TIMEOUT(3);
    @EnumValue
    @JsonValue
    private Integer status;
    TaskExecutionStatus(Integer status) {
        this.status = status;
    }

}
