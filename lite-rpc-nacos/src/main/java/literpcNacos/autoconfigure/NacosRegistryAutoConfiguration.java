package literpcNacos.autoconfigure;

import com.alibaba.nacos.api.exception.NacosException;
import com.alibaba.nacos.api.naming.NamingService;
import com.alibaba.nacos.client.naming.NacosNamingService;
import literpc.Registry.RegistryService;
import literpcNacos.configCondition.NacosRegistryCondition;
import literpcNacos.nacos.NacosRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;

/**
 * Nacos注册中心的自动配置类（仅在满足条件时生效）
 * 依靠NacosRegistryCondition控制配置注入行为
 */

@Configuration
@Conditional(NacosRegistryCondition.class)
@ComponentScan("literpcNacos")
public class NacosRegistryAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public RegistryService nacosRegistry(NamingService namingService,
                                         @Value("${spring.cloud.nacos.discovery.group:DEFAULT_GROUP}") String group) {
        return new NacosRegistry(namingService, group);
    }

    @Value("${spring.cloud.nacos.discovery.server-addr}")
    private String serverAddr;

    @Bean
    @ConditionalOnMissingBean
    public NamingService namingService() throws NacosException {
        // 使用Nacos客户端的默认实现创建实例
        return new NacosNamingService(serverAddr);
    }
}
