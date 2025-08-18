package literpcNacos.Listener;

import com.alibaba.nacos.api.naming.listener.AbstractEventListener;
import com.alibaba.nacos.api.naming.listener.Event;
import com.alibaba.nacos.api.naming.listener.EventListener;
import com.alibaba.nacos.api.naming.listener.NamingEvent;
import com.alibaba.nacos.api.naming.pojo.Instance;
import literpc.Registry.RegistryListener;
import literpc.Registry.ServiceInstance;
import literpc.controller.ServiceListController;
import literpcNacos.utils.NacosUtil;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.aspectj.weaver.ast.Var;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.stream.Collectors;

@Data
@Component
public class NacosListener implements RegistryListener, EventListener {
    @Autowired
    @Lazy
    private ServiceListController serviceListController;
    private LinkedBlockingQueue<String> serviceNames = new LinkedBlockingQueue<>();

    @Override
    public void onEvent(literpc.Registry.Event event) {
        System.out.println("监听到PRC框架事件" + event);
    }

    /**
     * callback event.
     *
     * @param event event
     */
    @Override
    public void onEvent(Event event) {
        if (event instanceof NamingEvent) {
            NamingEvent namingEvent = (NamingEvent) event;
            String serviceName = NacosUtil.extractServiceName(namingEvent.getServiceName()) ;
            List<ServiceInstance> instances = namingEvent.getInstances()
                    .stream()
                    .map(instance ->
                            new ServiceInstance(instance.getServiceName(), instance.getIp(),
                                    instance.getPort(), instance.getMetadata()))
                    .collect(Collectors.toList());
            serviceListController.updateService(instances, serviceName);
        }
    }
}
