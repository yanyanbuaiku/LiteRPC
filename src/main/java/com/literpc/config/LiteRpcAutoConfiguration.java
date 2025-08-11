package com.literpc.config;


import com.literpc.autoconfigure.LiteRpcProperties;
import com.literpc.kryo.KryoHttpMessageConverter;
import org.apache.catalina.core.ApplicationContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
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
        System.out.println("使用RPC框架的RestTemplate");

        restTemplate.getMessageConverters().add(new KryoHttpMessageConverter()); // 注册 Kryo 转换器
//        messageConverters.add(new MappingJackson2HttpMessageConverter());
        return restTemplate;
    }
}