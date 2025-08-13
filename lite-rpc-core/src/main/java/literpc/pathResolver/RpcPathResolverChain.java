
package literpc.pathResolver;

import literpc.Registry.ServiceInstance;
import literpc.annotation.LiteRpcClient;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 路径解析责任链管理器：自动整合所有解析器，按优先级执行
 */
@Service
public class RpcPathResolverChain {

    // Spring自动注入所有实现了RpcPathResolver接口的Bean（包括核心框架和扩展模块的）
    private List<RpcPathResolver> resolvers;

    // 构造器注入，并按优先级排序
    public RpcPathResolverChain(List<RpcPathResolver> resolvers) {
        System.out.println("当前的RpcPathResolverChain拥有" + resolvers.toArray().length + "个解析器");
        System.out.println("分别是" + resolvers.stream().map(resolver -> resolver.toString() + " \n ").collect(Collectors.toList()));
        // 按getOrder()排序，优先级高的先执行
        this.resolvers = resolvers.stream()
                .sorted(Comparator.comparingInt(RpcPathResolver::getOrder))
                .collect(Collectors.toList());
    }

    /**
     * 执行责任链：依次调用解析器，直到找到可用的解析结果
     */
    public List<ServiceInstance> resolve(LiteRpcClient reference) {
        List<ServiceInstance> RpcPaths = new ArrayList<>();
        for (RpcPathResolver resolver : resolvers) {
            if (resolver.supports(reference)) {
                RpcPaths.addAll(resolver.resolve(reference));
            }
        }
        if (!RpcPaths.isEmpty()) {
            return RpcPaths; // 找到可用结果，返回
        }
        // 所有解析器都不支持时，抛出异常或返回默认值
        throw new IllegalArgumentException("No resolver supports RpcReference: " + reference);
    }
}