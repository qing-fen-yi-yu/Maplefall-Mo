package com.guilu.serverClient.client;

import com.guilu.domain.DispatchMFTask;
import com.guilu.domain.DispatchScheduledTask;
import com.guilu.manager.TaskManager;
import com.guilu.serverClient.Web.WebDispatchClient;
import com.guilu.instance.InstanceManager;
import com.guilu.utils.StringUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.client.ServiceInstance;
import com.guilu.Constants.ClientConstant.Task;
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
        List<ServiceInstance> instance = instanceManager.getInstance(service,instanceConfig);
        if(instanceManager.getCurInstanceId().equals(instanceConfig)){
            return taskManager.toRegistry(task);
        } else if(StringUtils.isBlank(instanceConfig)){
            return webDispatchClient.validResult(webDispatchClient.postDispatch(instance,task,service,prefix+Task.REGISTERTASK));
        } else {
        }
        return false;
    }
    public List<Object> runTask(DispatchMFTask task, String instanceId,String service, Boolean test) {
        return null;
    }

    public boolean removeMFTaskByName(String taskName, String service, String instanceConfig) {
        return false;
    }

    public Set<String> getWaitTask(String service, String instanceId) {
        return null;
    }

    public Map<String, DispatchScheduledTask> getScheduleTasks() {
            return null;
    }
}
