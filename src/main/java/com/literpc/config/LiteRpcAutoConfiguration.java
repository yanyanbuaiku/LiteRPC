package com.literpc.config;


import com.literpc.autoconfigure.LiteRpcProperties;
import com.literpc.kryo.KryoHttpMessageConverter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * LiteRPC框架的自动配置类
 */
@Configuration
@EnableConfigurationProperties(LiteRpcProperties.class)
public class LiteRpcAutoConfiguration {

    /**
     * 配置RestTemplate，用于发送HTTP请求
     */
    @Bean
    @ConditionalOnMissingBean
    public RestTemplate restTemplate() {
        RestTemplate restTemplate = new RestTemplate();
        // 配置消息转换器，支持JSON格式
        List<HttpMessageConverter<?>> messageConverters = new ArrayList<>();
        messageConverters.add(new KryoHttpMessageConverter());
//        messageConverters.add(new MappingJackson2HttpMessageConverter());
        restTemplate.setMessageConverters(messageConverters);
        return restTemplate;
    }
}