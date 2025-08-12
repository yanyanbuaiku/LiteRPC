// rpc-core/src/main/java/com/literpc/core/resolver/AnnotationValueResolver.java
package literpc.pathResolver;

import literpc.annotation.LiteRpcClient;
import literpc.utils.AnnotationUtil;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 基础解析器：直接解析@RpcReference的value作为路径（优先级最高）
 */
@Component // 注册为Spring Bean，自动加入责任链
public class AnnotationValueResolver implements RpcPathResolver {

    public AnnotationValueResolver() {
    }

    @Override
    public List<String> resolve(LiteRpcClient reference) {

        if (AnnotationUtil.isEmpty(reference)) {
            ArrayList<String> urls = new ArrayList<>();
            String[] strings1 = AnnotationUtil.parseToPath(reference);
            Collections.addAll(urls, strings1);
            return urls; // 直接返回注解中的value
        }
        return Collections.emptyList();
    }

    @Override
    public boolean supports(LiteRpcClient reference) {
        // 只要注解的value和url不为空，就支持解析
        return AnnotationUtil.isEmpty(reference);
    }
}