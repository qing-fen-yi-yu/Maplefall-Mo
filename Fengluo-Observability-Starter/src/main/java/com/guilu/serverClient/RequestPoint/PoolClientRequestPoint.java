package com.guilu.serverClient.RequestPoint;

import com.guilu.DynamicTPConfig.TpConfigUpdater;
import com.guilu.Event.TPCreateEvent;
import com.guilu.domain.po.ThreadPool.PoolCreateConfig;
import com.guilu.domain.po.ThreadPool.PoolUpdateConfig;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import com.guilu.Constants.ClientConstant.Pool;

@Slf4j
@RestController
@RequestMapping(Pool.POOL)
@RequiredArgsConstructor
public class PoolClientRequestPoint {
    private final TpConfigUpdater updater;

    @PostMapping(Pool.UPDATE)
    public boolean updateTP(@Valid @RequestBody PoolUpdateConfig config,
                            HttpServletRequest request) {
        log.trace("接收线程池配置更新请求, config={}", config);
        boolean ok = updater.updateTP(config);
        if (!ok) {
            log.warn("线程池配置更新未生效, poolName={}, config={}", config.getPoolName(), config);
        }
        return ok;
    }
    //接收线程池配置注册请求
    @PostMapping(Pool.REGISTER)
    public boolean registerTP(@Valid @RequestBody PoolCreateConfig config,
                            HttpServletRequest request){
        log.trace("接收线程池配置注册请求, config={}", config);
        boolean ok = updater.addTPConfig(new TPCreateEvent(this,config));
        if (!ok) {
            log.warn("线程池配置注册未生效, poolName={}, config={}", config.getPoolName(), config);
        }
        return ok;
    }

    @PostMapping(Pool.REMOVE)
    public boolean removeTP(@RequestParam String poolName,
                            HttpServletRequest request) {
        log.trace("接收线程池配置删除请求, poolName={}", poolName);
        updater.removeDynamicTP(poolName,null,null);
        return true;
    }
}