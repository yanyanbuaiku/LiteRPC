package com.literpc.nacos;

import lombok.Data;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;

import java.util.List;
import java.util.Map;

/**
 * 注册中心通用接口
 */
@ConditionalOnBean
public interface RegistryService {
    // 注册服务（服务提供方调用）
    void register(ServiceInstance instance);
    
    // 注销服务（服务下线时调用）
    void unregister(ServiceInstance instance);
    
    // 发现服务实例（服务消费方调用，获取服务名对应的所有实例）
    List<ServiceInstance> discover(String serviceName);
    
    // 监听服务变化（可选，如实例上下线通知）
    void subscribe(String serviceName, RegistryListener listener);
}

