package literpc.LoadBalance;

import literpc.Registry.ServiceInstance;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
@Component
public class RoundRobinLoadBalancer implements LoadBalancer {
    // 原子计数器，记录当前轮询到的索引（线程安全）
    private final AtomicInteger index = new AtomicInteger(0);

    @Override
    public ServiceInstance choose(List<ServiceInstance> serviceInstances) {
        if (serviceInstances.isEmpty()) {
            throw new IllegalArgumentException("服务实例列表为空");
        }
        // 计算当前索引（取模避免越界）
        int currentIndex = index.getAndIncrement() % serviceInstances.size();
        // 处理负数（当index溢出时可能为负）
        currentIndex = currentIndex < 0 ? currentIndex + serviceInstances.size() : currentIndex;
        return serviceInstances.get(currentIndex);
    }
}
