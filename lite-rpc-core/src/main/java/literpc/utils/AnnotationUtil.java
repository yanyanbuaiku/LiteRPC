package literpc.utils;

import literpc.Registry.ServiceInstance;
import literpc.annotation.LiteRpcClient;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * 注解处理工具类
 */
public class AnnotationUtil {
    /**
     * 提取注解的路径（优先 value，若 value 为空则取 url）
     * 可能为 Null
     */
    public static String[] parseToPath(LiteRpcClient annotation) {
        String[] urls = annotation.url();
        Object[] array = Arrays.stream(urls).filter(url -> !url.trim().isEmpty()).toArray();
        return (String[]) array;
    }

    /**
     * 提取注解的路径（优先 value，若 value 为空则取 url）
     */
    public static boolean isEmpty(LiteRpcClient annotation) {
        String[] urls = annotation.url();
        return urls.length > 0 && Arrays.stream(urls).anyMatch(StringUtils::hasText);
    }

    /**
     * 提取注解的调用对象名称 name
     */
    public static String parseToName(LiteRpcClient annotation) {
        String value = annotation.value();
        String name = annotation.name();
        return (value != null && !value.trim().isEmpty()) ? value.trim() : name.trim();
    }

//    public static ServiceInstance parseToServiceInstance(LiteRpcClient annotation) {
//
//        ServiceInstance serviceInstance = new ServiceInstance();
//        serviceInstance.setServiceName(annotation.name());
//        serviceInstance.setIp();
//        serviceInstance.setPort();
//
//        return serviceInstance;
//    }

}
