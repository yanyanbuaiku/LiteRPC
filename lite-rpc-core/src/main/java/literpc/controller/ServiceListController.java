package literpc.controller;

import literpc.LoadBalance.LoadBalancer;
import literpc.Registry.ServiceInstance;
import literpc.annotation.LiteRpcClient;
import literpc.pathResolver.RpcPathResolverChain;
import literpc.utils.AnnotationUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * 服务列表控制器，内部管理，线程安全
 * 包括负载均衡的选择
 */
@Component
public class ServiceListController {
    //服务名字 -> 服务列表的引用
    private final Map<String, ServiceList> Services = new ConcurrentHashMap<>();
    @Autowired
    public RpcPathResolverChain rpcPathResolverChain;
    @Autowired
    LoadBalancer loadBalancer;

    //必须实现为线程安全的服务列表
    public class ServiceList {
        private final List<ServiceInstance> service;

        private final ReadWriteLock lock = new ReentrantReadWriteLock();


        public ServiceList(LiteRpcClient annotation) {
            this.service = rpcPathResolverChain.resolve(annotation);
        }

        public void add(LiteRpcClient annotation) {
            lock.writeLock().lock();
            List<ServiceInstance> resolve = rpcPathResolverChain.resolve(annotation);
            service.addAll(resolve);
            lock.writeLock().unlock();
        }

        public ServiceInstance getService() {
            lock.readLock().lock();
            ServiceInstance serviceInstance = loadBalancer.choose(service);
            lock.readLock().unlock();
            return serviceInstance;
        }
    }

    /**
     * 获取ServiceName的所有存活对象
     *
     * @param ServiceName 服务名称
     * @return ServiceName的所有存活对象
     */
    public ServiceList getServiceList(String ServiceName) {
        return Services.get(ServiceName);
    }

    /**
     * 根据 LiteRpcClient 添加服务信息
     *
     * @param annotation 注解元数据
     */
    public void addService(LiteRpcClient annotation) {
        String serviceName = AnnotationUtil.parseToName(annotation);
        ServiceList serviceList = Services.get(serviceName);
        if (serviceList == null) {//初始化
            Services.put(serviceName, new ServiceList(annotation));
        } else {//添加
            serviceList.add(annotation);
        }

    }

    public ServiceInstance getServiceLoadBalance(String ServiceName) {
        ServiceList serviceList = Services.get(ServiceName);
        return serviceList.getService();
    }

}
