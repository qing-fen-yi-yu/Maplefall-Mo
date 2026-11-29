package com.guilu.enums;

public enum TriggerType {
    CRON("cron"),SIMPLE("simple");
    private String handlerType;

    TriggerType(String handlerType) {
        this.handlerType = handlerType;
    }

    public String getHandlerType() {
        return handlerType;
    }
}
