package literpc;

import literpc.Registry.RegistryService;
import literpc.Registry.ServiceInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * RPC框架的核心处理器，依赖注册中心
 */
@Component
public class RpcProcessor {
    // 注入接口，由Spring自动选择具体实现（Nacos/Eureka等）
    @Autowired
    private RegistryService registryService;

    // 服务提供方启动时注册服务
//    public void startServer() {
//        ServiceInstance instance = new ServiceInstance();
//        instance.setServiceName("user-service");
//        instance.setIp("127.0.0.1");
//        instance.setPort(8080);
//        registryService.register(instance); // 实际调用的是Nacos或Eureka的实现
//    }
//
//    // 服务消费方调用时发现服务
//    public List<ServiceInstance> findService(String serviceName) {
//        return registryService.discover(serviceName); // 自动适配配置的注册中心
//    }
}