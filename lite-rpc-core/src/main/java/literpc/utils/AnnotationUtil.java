package literpc.utils;

import literpc.annotation.LiteRpcClient;
import org.springframework.util.StringUtils;

import java.util.Arrays;

/**
 * 注解处理工具类
 */
public class AnnotationUtil {
    /**
     * 提取注解的路径（优先 value，若 value 为空则取 url）
     * 可能为 Null
     */
    public static String[] parseToPath(LiteRpcClient annotation) {
//        String value = annotation.value();
        return annotation.url();
//        return (value != null && value.length > 0) ? value : path;
//        return (value != null && !value.isEmpty() )? value : url;
    }

    /**
     * 提取注解的路径（优先 value，若 value 为空则取 url）
     */
    public static boolean isEmpty(LiteRpcClient annotation) {
        String[] urls = annotation.url();
        return urls.length > 0 && Arrays.stream(urls).anyMatch(StringUtils::hasText);
    }
}
