package literpc.autoconfigure;

import literpc.pathResolver.RpcPathResolver;
import literpc.pathResolver.RpcPathResolverChain;
import literpc.property.LiteRpcProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * LiteRPC的Spring Boot自动配置类
 */
@Configuration
@ConditionalOnClass(name = "literpc.annotation.LiteRpcClient")
@EnableConfigurationProperties(LiteRpcProperties.class)
@ComponentScan("literpc")
public class LiteRpcAutoConfiguration {

    private final LiteRpcProperties liteRpcProperties;

    @Autowired
    public LiteRpcAutoConfiguration(LiteRpcProperties liteRpcProperties) {
        this.liteRpcProperties = liteRpcProperties;
    }

//    @Bean
//    public RpcPathResolverChain rpcPathResolverChain(List<RpcPathResolver> resolvers) {
//        return new RpcPathResolverChain(resolvers);
//    }
}