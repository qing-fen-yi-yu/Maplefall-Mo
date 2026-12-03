package com.guilu.Constants;

public interface ClientConstant {
    String POINT_HEADER_REQUEST = "POINT_REQUEST";

    interface Task{
        String TASK = "task";
        String RUN = TASK+"/run";
        String CANCEL = TASK+"/cancel";
        String GETWAITTASK = TASK+"/get/wait/tasks";
        String GETSCHEDULEDTASK = TASK+"/get/scheduled/task";
        String REGISTERTASK = TASK+"/register";
    }
    interface Pool{
        String POOL = "pool";
        String UPDATE = POOL+"/update";
        String REGISTER = POOL+"/register";
        String REMOVE = POOL+"/remove";
    }
}
