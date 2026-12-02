package com.guilu.serverClient.client;

import com.guilu.Event.TPConfigUpdaterEvent;
import com.guilu.Event.TPCreateEvent;
import com.guilu.Manager.updater.TPUpdater;
import com.guilu.serverClient.Web.WebClientResultInfo;
import com.guilu.serverClient.Web.WebDispatchClient;
import com.guilu.domain.po.ThreadPool.BaseThreadPoolConfig;
import com.guilu.domain.po.ThreadPool.PoolCreateConfig;
import com.guilu.domain.po.ThreadPool.PoolUpdateConfig;
import com.guilu.exception.BusinessException.ThreadPoolException;
import com.guilu.instance.InstanceManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.client.ServiceInstance;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import com.guilu.Constants.ClientConstant.Pool;

/**
 * 任务分发器-只进行跨服务传输
 */
@Slf4j
public class TPUpdaterClient implements TPUpdater {
    private final InstanceManager instanceManager;
    private final WebDispatchClient webDispatchClient;
    private final String prefix;
    public TPUpdaterClient(InstanceManager instanceManager,  WebDispatchClient webDispatchClient, String prefix) {
        this.instanceManager = instanceManager;
        this.webDispatchClient = webDispatchClient;
        this.prefix = prefix;
    }
    //接收线程池配置
    @Override
    public boolean publishTPConfigEvent(TPConfigUpdaterEvent event) {
        try {
            PoolUpdateConfig poolConfig = event.getPoolConfig();
            String service = poolConfig.getService();
            Integer port = poolConfig.getPort();
            String host = poolConfig.getHost();
            List<ServiceInstance> instances = instanceManager.getInstance(service, host, port);
            return dispatchRequest(instances, poolConfig, service,prefix+Pool.UPDATE);
        } catch (Exception e) {
            throw new ThreadPoolException("线程池配置更新失败"+e.getMessage());
        }
    }

    @Override
    public boolean addTPConfig(TPCreateEvent event) throws ExecutionException, InterruptedException {
        PoolCreateConfig createConfig = event.getCreateConfig();
        String host = createConfig.getHost();
        Integer port = createConfig.getPort();
        List<ServiceInstance> instances = instanceManager.getInstance(createConfig.getService(),host,port);
        if (!dispatchRequest(instances,createConfig,createConfig.getService(),prefix+Pool.REGISTER)){
            throw new ThreadPoolException("线程池配置注册失败");
        }
        return true;
    }

    @Override
    public void removeDynamicTP(String poolName, String serviceName, String instanceConfig) throws ExecutionException, InterruptedException {
        List<ServiceInstance> instances = instanceManager.getInstance(serviceName,instanceConfig);
        if (!dispatchRequest(instances, poolName, serviceName, Pool.REMOVE)){
            throw new ThreadPoolException("线程池配置移除失败");
        }
    }

    /**
     * 该方法不进行线程池配置更新，仅用于发布线程池配置更新事件
     */
    @Override
    public boolean updateTP(BaseThreadPoolConfig threadPoolConfig) {
        return false;
    }

    private boolean dispatchRequest(List<ServiceInstance> instances,Object poolConfig,String service,String uri) throws ExecutionException, InterruptedException {
        List<CompletableFuture<WebClientResultInfo>> dispatchResult =
                webDispatchClient.postDispatch(instances, poolConfig, service, uri);
        for(CompletableFuture<WebClientResultInfo> future:dispatchResult){
            WebClientResultInfo webClientResultInfo = future.get();
            if(!webClientResultInfo.isSuccess()){
                log.error("线程池配置更新失败{}result:{}", webClientResultInfo.getErrorMsg(), webClientResultInfo.getResult());
            }
        }
        return true;
    }
}
