package com.guilu.enums;

import lombok.Getter;

@Getter
public enum TaskType {
    BEAN("bean");
    private final String type;
    TaskType(String type){
        this.type = type;
    }
}
