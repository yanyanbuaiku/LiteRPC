package com.literpc.test.config;

import com.literpc.kryo.KryoHttpMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class ServerAutoConfiguration {
    @Bean
    public RestTemplate serverRestTemplate() {
        RestTemplate restTemplate = new RestTemplate();
        restTemplate.getMessageConverters().add(new KryoHttpMessageConverter()); // 注册 Kryo 转换器
//        restTemplate.getMessageConverters().add(new MappingJackson2HttpMessageConverter());
        return restTemplate;
    }
}