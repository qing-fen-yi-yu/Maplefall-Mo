package com.guilu.config;

import com.guilu.instance.InstanceManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import java.net.UnknownHostException;

@Slf4j
@Configuration
public class InstanceConfiguration {
    @Bean
    public InstanceManager instanceManager(DiscoveryClient discoveryClient, Environment environment){
        return new InstanceManager(discoveryClient, environment);
    }
}
