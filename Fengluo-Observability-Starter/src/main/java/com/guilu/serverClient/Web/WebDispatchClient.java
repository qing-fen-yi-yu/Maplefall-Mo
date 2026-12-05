package com.guilu.serverClient.Web;

import com.guilu.Constants.ClientConstant;
import com.guilu.annotation.DynamicThreadPool;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.http.HttpHeaders;
import org.springframework.web.reactive.function.client.WebClient;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.*;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

//Ob端请求调度器
@Slf4j
@RequiredArgsConstructor
public class WebDispatchClient {

    private final WebClient webClient;
    private final Semaphore semaphore;
    @DynamicThreadPool("webDispatchExecutor")
    private final ExecutorService dispatchPool = Executors.newFixedThreadPool(10);


    /**
     * post请求调度方法
     * @param instances 实例
     * @param config 传入的实体
     * @param header 校验请求头-请求头中传入对应的信息
     * @param uri 后缀路径
     */
    public List<CompletableFuture<WebClientResultInfo>> postDispatch(List<ServiceInstance> instances,
                                                                     Object config, String header,
                                                                     String uri) {
        log.trace("调度请求, instances={} header={}, uri={}",
                instances, header, uri);
        if (instances == null || instances.isEmpty()) {
            return List.of();
        }
        if (header == null || header.isBlank()) {
            throw new IllegalArgumentException("POINT_HEADER_REQUEST 不能为空");
        }
        return instances.stream()
                .map(inst -> CompletableFuture.supplyAsync(() ->
                        postDispatch(inst,config,header,uri), dispatchPool))
                .toList();
    }
    public WebClientResultInfo postDispatch(ServiceInstance instances,
                                                                     Object config, String header,
                                                                     String uri) {
        Consumer<HttpHeaders> headersConsumer =
                h -> h.set(ClientConstant.POINT_HEADER_REQUEST, header);
        try {
            semaphore.acquire();
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            return new WebClientResultInfo(false, null, "interrupted");
        }
        try {
            Boolean ok = webClient.post()
                    .uri(uriBuilder -> uriBuilder
                            .scheme("http")
                            .host(instances.getHost())
                            .port(instances.getPort())
                            .path(uri)
                            .build())
                    .headers(headersConsumer)
                    .bodyValue(config)
                    .retrieve()
                    .bodyToMono(Boolean.class)
                    .timeout(Duration.ofSeconds(2))
                    .block();
            boolean success = Boolean.TRUE.equals(ok);
            return success
                    ? new WebClientResultInfo(true, config, null)
                    : new WebClientResultInfo(false, config, "updater rejected");
        } catch (Exception e) {
            log.error("调度失败, instance={}, config={}",
                    instances.getHost() + ":" + instances.getPort(), config, e);
            return new WebClientResultInfo(false, config, e.getMessage());
        } finally {
            semaphore.release();
        }
    }
    public boolean validResult(List<CompletableFuture<WebClientResultInfo>> completableFutureList){
        boolean res = true;
        try {
            for(CompletableFuture<WebClientResultInfo> future:completableFutureList){
                res &= validResult(future.get());
            }
        } catch (ExecutionException | InterruptedException e) {
            throw new RuntimeException(e);
        }
        return res;
    }
    public boolean validResult(WebClientResultInfo webClientResultInfo){
        if(!webClientResultInfo.isSuccess()){
            log.error("请求操作失败{}result:{}", webClientResultInfo.getErrorMsg(), webClientResultInfo.getResult());
            return false;
        }
        return true;
    }
    public boolean validInstanceConfig(String instanceConfig){
        Matcher matcher = Pattern.compile("\\w@\\d{1,4}:\\d{1,5}").matcher(instanceConfig);
        return matcher.matches();
    }
}
