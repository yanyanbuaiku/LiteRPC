package literpc.pathResolver;

import literpc.Registry.ServiceInstance;
import literpc.annotation.LiteRpcClient;
import literpc.utils.AnnotationUtil;
import literpc.utils.UrlParser;
import org.springframework.stereotype.Component;
import sun.net.util.URLUtil;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 基础解析器：直接解析@RpcReference的value作为路径（优先级最高）
 */
@Component // 注册为Spring Bean，自动加入责任链
public class AnnotationValueResolver implements RpcPathResolver {

    public AnnotationValueResolver() {
    }

    @Override
    public List<ServiceInstance> resolve(LiteRpcClient reference) {
        String serviceName = AnnotationUtil.parseToName(reference);
        List<UrlParser.UrlInfo> urlInfos = Arrays.stream(reference.url())
                .map(UrlParser::parse)
                .collect(Collectors.toList());

        return urlInfos.stream()
                .map(urlInfo ->
                        new ServiceInstance(serviceName, urlInfo.getHost(), urlInfo.getPort()))
                .collect(Collectors.toList()); // 直接返回注解中的value
    }

    @Override
    public boolean supports(LiteRpcClient reference) {
        // 只要注解的value和url不为空，就支持解析
        return AnnotationUtil.isEmpty(reference);
    }
}