package com.guilu.instance;

import com.guilu.Constants.ClientConstant;
import com.guilu.constants.DynamicTPMetaKey;
import com.guilu.exception.BusinessException.ThreadPoolException;
import com.guilu.exception.RequestException.BadRequestException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.Scheduled;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

//实例管理器
@Slf4j
public class InstanceManager {
    @Getter
    private final String curAppName;
    @Getter
    private final String curInstanceId;
    private static final long ALIVE_TIME = 60000L;

    private final DiscoveryClient discoveryClient;
    private final List<AbstractInstanceManager> instanceManagers = new ArrayList<>();
    private final Map<String, Long> instanceLastTime = new ConcurrentHashMap<>();
    @Getter
    private final Map<String, ServiceInstance> instanceMap = new ConcurrentHashMap<>();

    public InstanceManager(DiscoveryClient discoveryClient, Environment environment){
        String instanceId1;
        this.curAppName = environment.getProperty("spring.application.name");
        this.discoveryClient = discoveryClient;
        try {
            instanceId1 = getServiceName(curAppName, InetAddress.getLocalHost().getHostAddress(), Integer.valueOf(Objects.requireNonNull(environment.getProperty("server.port"))));
        } catch (UnknownHostException e) {
            instanceId1 = null;
        }
        this.curInstanceId = instanceId1;
    }

    @Scheduled(cron = "*/30 * * * * *")
    public void scanInstance(){
        initInstance();
        cleanExpired();
    }
    public void initInstance() {
        if (discoveryClient == null) {
            log.error("discoveryClient is null");
            return;
        }
        List<String> services = discoveryClient.getServices();
        if (services == null || services.isEmpty()) {
            log.trace("注册中心未返回服务列表，跳过本轮扫描");
            return;
        }
        long now = System.currentTimeMillis();
        for (String service : services) {
            List<ServiceInstance> instances = discoveryClient.getInstances(service);
            if (instances == null) {
                continue;
            }
            for (ServiceInstance instance : instances) {
                String instanceKey = getService(service, instance);
                if(instance.getMetadata().containsKey(DynamicTPMetaKey.DYNAMIC_TP_SNAPSHOT_KEY)){
                    instanceMap.put(instanceKey, instance);
                    if(discoveryClient.getInstances(instanceKey.substring(0,instanceKey.indexOf("@"))) != null){
                        instanceLastTime.put(instanceKey, now);
                    }
                }
            }
        }
    }

    //当每次清理实例与注册时都会调用该方法
    public void cleanExpired() {
        List<String> removeInstances = new ArrayList<>();
        long now = System.currentTimeMillis();
        for (Map.Entry<String, Long> entry : instanceLastTime.entrySet()) {
            if (now - entry.getValue() > ALIVE_TIME) {
                String key = entry.getKey();
                instanceLastTime.remove(key);
                instanceMap.remove(key);
                removeInstances.add(key);
            }
        }
        instanceManagers.forEach(instanceManager -> instanceManager.clear(removeInstances));
    }

    public String getServiceName(String serviceName, String host, Integer port) {
        return String.format("%s@%s:%d", serviceName, host, port);
    }

    public String getService(String serviceName, ServiceInstance instance) {
        return getServiceName(serviceName, instance.getHost(), instance.getPort());
    }

    public List<ServiceInstance> getInstance(String service) {
        List<ServiceInstance> instances = new ArrayList<>();
        for(String instanceKey : instanceMap.keySet()){
            if(instanceKey.startsWith(service)){
                instances.add(instanceMap.get(instanceKey));
            }
        }
        return instances;
    }
    public void register(AbstractInstanceManager instanceManager) {
        instanceManagers.add(instanceManager);
        initInstance();
    }

    /**
     * 校验请求头
     * @param request
     */
    public boolean valiRequest(HttpServletRequest request) {
        String header = request.getHeader(ClientConstant.POINT_HEADER_REQUEST);
        String remote = request.getRemoteAddr() + ":" + request.getRemotePort();
        if (!getCurAppName().equals(header)) {
            log.warn("非法节点请求, header={}, remote={}", header, remote);
            return false;
        }
        return true;
    }

    public List<ServiceInstance> getInstance(String service, String host, Integer port){
        if(service==null){
            throw new BadRequestException("服务名不能为空");
        }
        List<ServiceInstance> instances = getInstance(service);
        if(port==null||host==null){
            log.warn("全局级配置更新");
        }else {
            instances.removeIf(instance -> !(instance.getHost()
                    .equals(host) && port.equals(instance.getPort())));
        }
        return instances;
    }
    public List<ServiceInstance> getInstance(String service, String instanceConfig){
        if(instanceConfig.isBlank()){
            return getInstance(service,null,null);
        }
        int index = instanceConfig.indexOf(":");
        if(index == -1){
            throw new BadRequestException("实例配置错误");
        }
        return getInstance(service,
                instanceConfig.substring(0,index),
                Integer.parseInt(instanceConfig.substring(index+1)));
    }
}
