package literpc.LoadBalance;

import literpc.Registry.ServiceInstance;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Random;
//@Component
public class RandomLoadBalancer implements LoadBalancer {
    private final Random random = new Random();

    @Override
    public ServiceInstance choose(List<ServiceInstance> serviceInstances) {
        if (serviceInstances.isEmpty()) {
            throw new IllegalArgumentException("服务实例列表为空");
        }
        // 随机选择一个实例
        int index = random.nextInt(serviceInstances.size());
        return serviceInstances.get(index);
    }
}
