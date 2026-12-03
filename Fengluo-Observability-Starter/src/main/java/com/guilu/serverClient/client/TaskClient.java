package com.guilu.serverClient.client;

import com.guilu.domain.DispatchMFTask;
import com.guilu.domain.DispatchScheduledTask;
import com.guilu.domain.po.Task.TaskExecutionLogRecord;
import com.guilu.exception.BusinessException.BadDataException;
import com.guilu.manager.TaskManager;
import com.guilu.serverClient.Web.WebDispatchClient;
import com.guilu.instance.InstanceManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.client.ServiceInstance;
import com.guilu.Constants.ClientConstant.Task;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@RequiredArgsConstructor
public class TaskClient {
    private final InstanceManager instanceManager;
    private final WebDispatchClient webDispatchClient;
    private final String prefix;
    private final TaskManager taskManager;

    //todo 服务调用发送请求点
    public boolean registerTask(DispatchMFTask task,String service,String instanceConfig){
        if(!validInstanceConfig(instanceConfig)){
            throw new BadDataException("InstanceConfig格式错误，要求:service@ip:port");
        }
        List<ServiceInstance> instance = instanceManager.getInstance(service,instanceConfig);
        if(service.equals(instanceManager.getCurAppName()) && instanceManager.getCurInstanceId().equals(instanceConfig)){
            return taskManager.toRegistry(task);
        }
        return webDispatchClient.validResult(
                webDispatchClient.postDispatch(instance,task,service,prefix+Task.REGISTERTASK));
    }
    public List<Object> runTask(DispatchMFTask task, String instanceConfig,String service, Boolean test) {
        if(!validInstanceConfig(instanceConfig)){
            throw new BadDataException("InstanceConfig格式错误，要求:service@ip:port");
        }
        return null;
    }

    public boolean removeMFTaskByName(String taskName, String service, String instanceConfig) {
        if(!validInstanceConfig(instanceConfig)){
            throw new BadDataException("InstanceConfig格式错误，要求:service@ip:port");
        }
        return false;
    }

    public Set<String> getWaitTask(String service, String instanceConfig) {
        if(!validInstanceConfig(instanceConfig)){
            throw new BadDataException("InstanceConfig格式错误，要求:service@ip:port");
        }
        return null;
    }

    public Map<String, DispatchScheduledTask> getScheduleTasks() {
            return null;
    }
    public Map<String, TaskExecutionLogRecord> getRecord(String service,String instanceConfig) {
        if(!validInstanceConfig(instanceConfig)){
            throw new BadDataException("InstanceConfig格式错误，要求:service@ip:port");
        }
        return null;
    }

    private final String RECORDSERVICE = "TaskTpConfigApplication";
    //任务执行记录发送器
    public boolean recordTaskExecution(Collection<TaskExecutionLogRecord> records){
        List<ServiceInstance> instance = instanceManager.getInstance(RECORDSERVICE);
        if(instance.isEmpty()){
            log.error("任务调度中心记录节点以全部关闭，记录将丢失");
        }
        return webDispatchClient.validResult(
                webDispatchClient.postDispatch(List.of(instance.get(0)),records,null,""
                ));
    }
    /**
     * @param instanceConfig -实例配置
     * @return 实例格式校验结果
     */
    private boolean validInstanceConfig(String instanceConfig){
        return webDispatchClient.validInstanceConfig(instanceConfig);
    }
}
