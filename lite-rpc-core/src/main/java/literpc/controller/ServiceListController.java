package literpc.controller;

import literpc.LoadBalance.LoadBalancer;
import literpc.Registry.ServiceInstance;
import literpc.annotation.LiteRpcClient;
import literpc.pathResolver.RpcPathResolverChain;
import literpc.utils.AnnotationUtil;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.stream.Collectors;

/**
 * 服务列表控制器，内部管理，线程安全
 * 包括负载均衡的选择
 */
@Component
public class ServiceListController {
    //服务名字 -> 服务列表的引用
    private final Map<String, ServiceMap> Services = new ConcurrentHashMap<>();
    @Autowired
    public RpcPathResolverChain rpcPathResolverChain;
    @Autowired
    LoadBalancer loadBalancer;

    //必须实现为线程安全的服务列表
    public class ServiceMap {
        // 使用ConcurrentHashMap存储服务实例，键为ServiceInstance的唯一标识，值为带来源信息的包装类
        // key为服务实例的toString()结果
        private final Map<String, ServiceEntry> serviceMap = new ConcurrentHashMap<>();

        private final ReadWriteLock lock = new ReentrantReadWriteLock();

        public ServiceMap() {
        }

        private void add(List<ServiceInstance> instanceList, ServiceSource source) {
            lock.writeLock().lock();
            try {
                // 初始化时添加服务实例，来源标记为REMOTE（来自注册中心）
                for (ServiceInstance instance : instanceList) {
                    ServiceEntry serviceEntry = serviceMap.get(instance.toString());
                    if (serviceEntry != null && serviceEntry.source == ServiceSource.LOCAL) {
                        continue;//本地则跳过覆盖
                    }
                    serviceMap.put(instance.toString(), new ServiceEntry(instance, source));
                }
            } finally {
                lock.writeLock().unlock();
            }
        }

        public ServiceInstance getService() {
            lock.readLock().lock();
            try {
                List<ServiceInstance> serviceList = serviceMap.values().stream()
                        .map(ServiceEntry::getServiceInstance)
                        .collect(Collectors.toList());
                return loadBalancer.choose(serviceList);
            } finally {
                lock.readLock().unlock();
            }
        }

        public void remove(List<ServiceInstance> instanceList) {
            lock.writeLock().lock();
            try {
                // 移除远程服务实例
                instanceList.forEach(serviceInstance -> {
                    ServiceEntry serviceEntry = serviceMap.get(serviceInstance.toString());
                    if (serviceEntry != null && serviceEntry.source == ServiceSource.REMOTE) {
                        serviceMap.remove(serviceInstance.toString());
                    }
                });
            } finally {
                lock.writeLock().unlock();
            }
        }

        // 获取所有服务实例
        public List<ServiceInstance> getAllServices() {
            lock.readLock().lock();
            try {
                return serviceMap.values().stream()
                        .map(ServiceEntry::getServiceInstance)
                        .collect(Collectors.toList());
            } finally {
                lock.readLock().unlock();
            }
        }

        // 获取本地服务实例
        public List<ServiceInstance> getLocalServices() {
            lock.readLock().lock();
            try {
                return serviceMap.values().stream()
                        .filter(entry -> entry.getSource() == ServiceSource.LOCAL)
                        .map(ServiceEntry::getServiceInstance)
                        .collect(Collectors.toList());
            } finally {
                lock.readLock().unlock();
            }
        }

        // 获取远程服务实例
        public List<ServiceInstance> getRemoteServices() {
            lock.readLock().lock();
            try {
                return serviceMap.values().stream()
                        .filter(entry -> entry.getSource() == ServiceSource.REMOTE)
                        .map(ServiceEntry::getServiceInstance)
                        .collect(Collectors.toList());
            } finally {
                lock.readLock().unlock();
            }
        }

        // 更新服务列表
        private void update(List<ServiceInstance> instances) {
            lock.writeLock().lock();
            try {
                // 清除指定来源的所有服务实例
                serviceMap.entrySet().removeIf(entry -> entry.getValue().getSource() == ServiceSource.REMOTE);
                // 添加新的服务实例
                for (ServiceInstance instance : instances) {
                    serviceMap.put(instance.toString(), new ServiceEntry(instance, ServiceSource.REMOTE));
                }
            } finally {
                lock.writeLock().unlock();
            }
        }
    }

    // 服务来源枚举
    private enum ServiceSource {
        LOCAL,   // 本地添加的服务
        REMOTE   // 远程注册中心的服务
    }

    // 服务条目包装类
    @Data
    private static class ServiceEntry {
        private final ServiceInstance serviceInstance;
        private final ServiceSource source;

        public ServiceEntry(ServiceInstance serviceInstance, ServiceSource source) {
            this.serviceInstance = serviceInstance;
            this.source = source;
        }
    }

    /**
     * 获取ServiceName的所有存活对象
     *
     * @param ServiceName 服务名称
     * @return ServiceName的所有存活对象
     */
    public ServiceMap getServiceMap(String ServiceName) {
        return Services.get(ServiceName);
    }

    /**
     * 根据 LiteRpcClient 添加服务信息
     *
     * @param annotation 注解元数据
     */
    public void addService(LiteRpcClient annotation) {
        String serviceName = AnnotationUtil.parseToName(annotation);
        ServiceMap serviceMap = Services.computeIfAbsent(serviceName, k -> new ServiceMap());
        //添加注解包含方法
        List<ServiceInstance> localServiceInstanceList;
        if (!AnnotationUtil.isEmpty(annotation)) {
            localServiceInstanceList = rpcPathResolverChain.resolveLocal(annotation);
            serviceMap.add(localServiceInstanceList, ServiceSource.LOCAL);
        }
        //解析远程调用
        List<ServiceInstance> instanceList;
        try {
            instanceList = rpcPathResolverChain.resolveRemote(annotation);
        } catch (Exception e) {
            return;
        }
        serviceMap.add(instanceList, ServiceSource.REMOTE);

    }

    public void addService(List<ServiceInstance> list) {
//        ServiceList serviceList = Services.get(serviceName);
//        serviceList.remove(annotation);
    }

    public ServiceInstance getServiceLoadBalance(String ServiceName) {
        ServiceMap serviceMap = Services.get(ServiceName);
        return serviceMap.getService();
    }

    public void updateService(List<ServiceInstance> serviceInstances,String serviceName) {
        ServiceMap serviceMap = Services.computeIfAbsent(serviceName, k -> new ServiceMap());
        serviceMap.update(serviceInstances);
    }
}
