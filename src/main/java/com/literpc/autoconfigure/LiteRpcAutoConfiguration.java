package com.literpc.autoconfigure;

import com.literpc.scanner.LiteRpcClientScanner;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * LiteRPC的Spring Boot自动配置类
 */
@Configuration
@ConditionalOnClass(name = "com.literpc.annotation.LiteRpcClient")
@EnableConfigurationProperties(LiteRpcProperties.class)
public class LiteRpcAutoConfiguration {

    private final LiteRpcProperties liteRpcProperties;

    @Autowired
    public LiteRpcAutoConfiguration(LiteRpcProperties liteRpcProperties) {
        this.liteRpcProperties = liteRpcProperties;
    }

    /**
     * 注册RestTemplate Bean
     */
    @Bean
    @ConditionalOnMissingBean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }



}