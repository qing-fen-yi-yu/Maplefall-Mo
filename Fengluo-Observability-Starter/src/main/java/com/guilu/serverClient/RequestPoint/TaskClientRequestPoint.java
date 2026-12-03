package com.guilu.serverClient.RequestPoint;

import com.guilu.TaskConfig.TaskService;
import com.guilu.domain.DispatchMFTask;
import com.guilu.domain.vo.SpringScheduledTaskDfiVo;
import com.guilu.domain.vo.TaskExecutionVo;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import com.guilu.Constants.ClientConstant.Task;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Set;

/**
 * 任务接收节点，对当前服务中执行的任务进行执行
 */
@Slf4j
@RequestMapping(Task.TASK)
@RequiredArgsConstructor
public class TaskClientRequestPoint {
    private final TaskService taskService;
    @PostMapping(Task.RUN)
    public TaskExecutionVo runTask(@RequestParam String taskId, @RequestParam Boolean test, HttpServletRequest request) {
        return taskService.runTask(taskId,test);
    }
    @PostMapping(Task.CANCEL)
    public  boolean cancelTask(@RequestParam String taskId,HttpServletRequest request) {
        return taskService.removeByTaskId(taskId);
    }
    @PostMapping(Task.REGISTERTASK)
    public boolean addTask(@RequestBody DispatchMFTask mfTask,HttpServletRequest request){
        return taskService.addTask(mfTask);
    }
    @PostMapping(Task.GETWAITTASK)
    public Set<String> getWaitTask(){
        return taskService.getWaitTask();
    }
    @PostMapping(Task.GETSCHEDULEDTASK)
    public List<SpringScheduledTaskDfiVo> getScheduledTask(){
        return taskService.getScheduledTask();
    }
}
