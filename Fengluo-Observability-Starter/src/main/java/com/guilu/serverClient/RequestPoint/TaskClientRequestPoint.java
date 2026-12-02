package com.guilu.serverClient.RequestPoint;

import com.guilu.TaskConfig.TaskService;
import com.guilu.domain.DispatchMFTask;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import com.guilu.Constants.ClientConstant.Task;
import java.util.Set;

/**
 * 任务接收节点，对当前服务中执行的任务进行执行
 */
@Slf4j
@RequestMapping(Task.TASK)
@RequiredArgsConstructor
public class TaskClientRequestPoint {
    private final TaskService taskService;
    //todo 任务服接收节点
    @PostMapping(Task.RUN)
    public boolean runTask(HttpServletRequest request) {
        return true;
    }
    @PostMapping(Task.CANCEL)
    public  boolean cancelTask( HttpServletRequest request) {
        return true;
    }
    @PostMapping(Task.REGISTERTASK)
    public boolean addTask(@RequestBody DispatchMFTask mfTask,HttpServletRequest request){
        return true;
    }
    @PostMapping(Task.GETWAITTASK)
    public Set<String> getWaitTask(){
        return taskService.getWaitTask();
    }
}
