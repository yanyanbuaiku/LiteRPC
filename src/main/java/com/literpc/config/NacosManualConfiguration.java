package com.literpc.config;

import com.alibaba.nacos.api.exception.NacosException;
import com.alibaba.nacos.api.naming.NamingService;
import com.alibaba.nacos.client.naming.NacosNamingService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

@Configuration
//@Component
public class NacosManualConfiguration {

//    // 从配置中获取Nacos服务地址
//    @Value("${spring.cloud.nacos.discovery.server-addr}")
//    private String serverAddr;
//
//    // 手动创建NamingService Bean
//    @Bean
//    public NamingService namingService() throws NacosException {
//        // 使用Nacos客户端的默认实现创建实例
//        return new NacosNamingService(serverAddr);
//    }
}