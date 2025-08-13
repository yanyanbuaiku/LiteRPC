package literpc.pathResolver;

import literpc.Registry.ServiceInstance;
import literpc.annotation.LiteRpcClient;

import java.util.List;

/**
 * RPC路径解析器接口：定义解析RPC服务路径的标准
 * 扩展模块（如nacos）通过实现此接口扩展解析能力
 */
public interface RpcPathResolver {

    /**
     * 解析RPC服务路径（返回可用的服务地址列表，如["127.0.0.1:8080", "192.168.1.1:8080"]）
     * @param reference 服务引用注解（包含value、version等信息）
     * @return 解析后的服务地址列表（非空，若不支持解析则返回空列表）
     */
    List<ServiceInstance> resolve(LiteRpcClient reference);

    /**
     * 判断当前解析器是否支持该注解的解析（避免无效执行）
     * @param reference 服务引用注解
     * @return true：支持解析；false：不支持
     */
    boolean supports(LiteRpcClient reference);

    /**
     * 执行优先级（值越小优先级越高，核心框架的基础解析器可设为高优先级）
     */
    default int getOrder() {
        return 0; // 默认优先级
    }

}