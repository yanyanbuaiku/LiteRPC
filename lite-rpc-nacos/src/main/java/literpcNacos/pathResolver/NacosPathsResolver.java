
package literpcNacos.pathResolver;

import com.alibaba.nacos.api.exception.NacosException;
import com.alibaba.nacos.api.naming.NamingService;
import com.alibaba.nacos.api.naming.listener.EventListener;
import com.alibaba.nacos.api.naming.listener.NamingEvent;
import com.alibaba.nacos.api.naming.pojo.Instance;
import literpc.Registry.ServiceInstance;
import literpc.annotation.LiteRpcClient;
import literpc.pathResolver.RpcPathResolver;
import literpc.utils.AnnotationUtil;
import literpcNacos.Listener.NacosListener;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * NACOS服务列表解析器：
 * 从Nacos注册中心拉取服务列表
 * 解析作为路径
 */
@Component // 注册为Spring Bean，自动加入责任链
public class NacosPathsResolver implements RpcPathResolver {

    @Autowired
    ApplicationContext applicationContext;

    @Autowired
    NamingService namingService;
    @Autowired
    NacosListener listener;

    public NacosPathsResolver() {
    }

    /**
     * 此方法额外监听了服务变更
     *
     * @param reference 服务引用注解（包含value、version等信息）
     * @return
     */
    @Override
    public List<ServiceInstance> resolve(LiteRpcClient reference) {
        List<ServiceInstance> allInstances;
        try {
            String serviceName = AnnotationUtil.parseToName(reference);
            allInstances = namingService.getAllInstances(serviceName)
                    .stream()
                    .filter(Instance::isHealthy)
                    .map(instance ->
                            new ServiceInstance(serviceName
                                    , instance.getIp(), instance.getPort()))
                    .collect(Collectors.toList());
            namingService.subscribe(serviceName, listener);
        } catch (NacosException e) {
            throw new RuntimeException(e);
        }
        if (!allInstances.isEmpty()) {
            return allInstances;
        }
        return Collections.emptyList();
    }

    /**
     * 容器中存在 NamingService Bean 对象即可支持
     *
     * @param reference 服务引用注解
     * @return 是否支持
     */
    @Override
    public boolean supports(LiteRpcClient reference) {
        try {
            applicationContext.getBean(NamingService.class);
        } catch (BeansException e) {
            System.out.println("未找到 NamingService 在 IOC 中" + e);
            return false;
        }
        return true;
    }
}