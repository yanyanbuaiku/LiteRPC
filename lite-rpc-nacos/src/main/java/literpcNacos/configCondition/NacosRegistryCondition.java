package literpcNacos.configCondition;

import org.springframework.boot.autoconfigure.condition.AllNestedConditions;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;


/**
 * NacosRegistryAutoConfiguration自动配置的管理
 * 下方同时成立时进行nacos增强:
 *      1.spring.cloud.nacos.discovery.enabled 为 false 不注入
 *      2.lite.rpc.registry.type 是 nacos 时注入
 */

public class NacosRegistryCondition extends AllNestedConditions {
    public NacosRegistryCondition() {
        super(ConfigurationPhase.PARSE_CONFIGURATION);
    }


    @ConditionalOnProperty(
            prefix = "spring.cloud.nacos.discovery",
            name = "enabled",
            havingValue = "true",
            matchIfMissing = true // 未配置时默认生效（可选，根据需求调整）
    )
    static class nacosDiscovery {
    }

    @ConditionalOnProperty(
            prefix = "lite.rpc.registry",
            name = "type",
            havingValue = "nacos",
            matchIfMissing = true // 未配置时默认生效（可选，根据需求调整）
    )
    static class liteRpcRgistry {
    }
}
