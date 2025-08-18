package literpcNacos.nacos;

import com.alibaba.nacos.api.exception.NacosException;
import com.alibaba.nacos.api.naming.NamingService;
import com.alibaba.nacos.api.naming.listener.EventListener;
import com.alibaba.nacos.api.naming.pojo.Instance;
import literpc.Registry.RegistryListener;
import literpc.Registry.RegistryService;
import literpc.Registry.ServiceInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Nacos注册中心实现
 */
@Component
public class NacosRegistry implements RegistryService {
    @Autowired
    private final NamingService namingService; // Nacos客户端核心类
    private final String group; // Nacos群组（如DEFAULT_GROUP）

    // 构造器注入Nacos客户端和配置（由Spring容器提供）
    public NacosRegistry(NamingService namingService, @Value("${spring.cloud.nacos.discovery.group:DEFAULT_GROUP}") String group) {
        this.namingService = namingService;
        this.group = group;
    }
//
//    @Override
//    public void register(ServiceInstance instance) {
//        Instance nacosInstance = new Instance();
//        nacosInstance.setIp(instance.getIp());
//        nacosInstance.setPort(instance.getPort());
//        nacosInstance.setMetadata(instance.getMetadata());
//        try {
//            // 调用Nacos API注册服务
//            namingService.registerInstance(instance.getServiceName(), group, nacosInstance);
//        } catch (NacosException e) {
//            throw new RuntimeException("Nacos注册服务失败" + nacosInstance, e);
//        }
//    }
//
//
//    @Override
//    public void unregister(ServiceInstance instance) throws NacosException {
//        Instance nacosInstance = new Instance();
//        nacosInstance.setIp(instance.getIp());
//        nacosInstance.setPort(instance.getPort());
//        nacosInstance.setMetadata(instance.getMetadata());
//        try {
//            namingService.deregisterInstance(instance.getServiceName(), nacosInstance);
//        } catch (NacosException e) {
//            throw new RuntimeException("Nacos销毁服务失败" + nacosInstance, e);
//        }
//    }
//
//    @Override
//    public List<ServiceInstance> discover(String serviceName) {
//        try {
//            // 调用Nacos API获取服务实例
//            List<Instance> nacosInstances = namingService.selectInstances(serviceName, group, true);
//            // 转换为自定义的ServiceInstance
//            return nacosInstances.stream().map(nacosInstance -> {
//                ServiceInstance instance = new ServiceInstance();
//                instance.setServiceName(serviceName);
//                instance.setIp(nacosInstance.getIp());
//                instance.setPort(nacosInstance.getPort());
//                instance.setMetadata(nacosInstance.getMetadata());
//                return instance;
//            }).collect(Collectors.toList());
//        } catch (NacosException e) {
//            throw new RuntimeException("Nacos发现服务失败", e);
//        }
//    }

    @Override
    public void subscribe(String serviceName, RegistryListener listener) throws Exception {
        namingService.subscribe(serviceName, (EventListener) listener);
    }

}