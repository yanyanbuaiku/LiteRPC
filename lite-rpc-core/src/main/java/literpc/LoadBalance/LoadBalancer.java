package literpc.LoadBalance;


import literpc.Registry.ServiceInstance;

import java.util.List;

/**
 * 负载均衡接口：从实例列表中选择一个实例
 */
public interface LoadBalancer {
    /**
     * 选择服务实例
     * @param serviceInstances 服务实例列表（从Nacos获取）
     * @return 选中的实例
     */
    ServiceInstance choose(List<ServiceInstance> serviceInstances);
}
