package com.guilu.config;

import com.guilu.DynamicTPConfig.TpConfigUpdater;
import com.guilu.Manager.updater.PoolUpdater;
import com.guilu.TaskConfig.TaskService;
import com.guilu.serverClient.RequestPoint.PointInterceptor;
import com.guilu.serverClient.RequestPoint.PoolClientRequestPoint;
import com.guilu.serverClient.RequestPoint.TaskClientRequestPoint;
import com.guilu.serverClient.client.TaskClient;
import com.guilu.serverClient.client.TPUpdaterClient;
import com.guilu.serverClient.Web.WebDispatchClient;
import com.guilu.instance.InstanceManager;
import com.guilu.manager.TaskManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;
import java.util.concurrent.Semaphore;

@Configuration
public class ClientConfiguration {
    @Bean
    public WebClient webClient(WebClient.Builder builder) {
        return builder
                .clientConnector(new ReactorClientHttpConnector(
                        HttpClient.create().responseTimeout(Duration.ofSeconds(3))))
                .build();
    }
    @Bean
    public WebDispatchClient webDispatchClient(WebClient webClient, @Value("${web.dispatch.semaphore.size:100}") int semaphoreSize) {
        return new WebDispatchClient(webClient, new Semaphore(semaphoreSize));
    }
    @Bean
    public PointInterceptor pointInterceptor(InstanceManager instanceManager) {
        return new PointInterceptor(instanceManager);
    }
    @ConditionalOnProperty(prefix="monitor.threadpool.dynamic", name="enabled", havingValue="true")
    @Configuration
    public static class PoolClientAndPoint{
        @Bean("TPUpdaterClient")
        @ConditionalOnMissingBean
        public TPUpdaterClient tpUpdaterClient(InstanceManager instanceManager, WebDispatchClient webDispatchClient, @Value("${server.servlet.context-path}") String prefix) {
            return new TPUpdaterClient(instanceManager, webDispatchClient, prefix);
        }
        @Bean
        public TpConfigUpdater tpConfigUpdater(ApplicationEventPublisher publisher, PoolUpdater poolUpdater) {
            return new TpConfigUpdater(publisher, poolUpdater);
        }
        @Bean
        public PoolClientRequestPoint poolClientRequestPoint(TpConfigUpdater updater){
            return new PoolClientRequestPoint(updater);
        }
    }

    @ConditionalOnProperty(prefix = "task.dispatch", name = "enabled", havingValue = "true", matchIfMissing = true)
    @Configuration
    public static class TaskClientAndPoint{
        @Bean
        public TaskClient taskClient(InstanceManager instanceManager, WebDispatchClient webDispatchClient
                ,@Value("${server.servlet.context-path}") String prefix,TaskManager taskManager) {
            return new TaskClient(instanceManager,webDispatchClient,prefix,taskManager);
        }
        @Bean
        public TaskClientRequestPoint taskClientRequestPoint(TaskService taskService){
            return new TaskClientRequestPoint(taskService);
        }
    }
}
