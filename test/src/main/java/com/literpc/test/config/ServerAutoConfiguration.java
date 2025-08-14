package com.literpc.test.config;

import literpc.kryo.KryoHttpMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.client.RestTemplate;

@Configuration
public class ServerAutoConfiguration {
    @Bean
    public RestTemplate serverRestTemplate() {
        // 配置消息转换器，支持JSON格式
        RestTemplate restTemplate = new RestTemplate();
        System.out.println("使用Boot客户端的RestTemplate");
        restTemplate.getMessageConverters().add( new KryoHttpMessageConverter()); // 注册 Kryo 转换器
//        restTemplate.getMessageConverters().add(0,new MappingJackson2HttpMessageConverter());


        return restTemplate;
    }
}