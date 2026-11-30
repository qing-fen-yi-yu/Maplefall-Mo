package com.guilu.properties;

import lombok.Data;

import java.util.List;

@Data
public class SchedulerTaskProperties {
    private String clazz;
    private List<String> method;
    private boolean cancel = true;
}
