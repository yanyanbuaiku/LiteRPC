package literpc.utils;

import org.springframework.web.util.UriComponentsBuilder;

import java.lang.reflect.Field;
import java.util.Arrays;

public class UrlBuilderUtil {

    /**
     * 将对象属性转换为 URL 查询参数（支持嵌套对象）
     *
     * @param url 基础URL（如 "/api/user"）
     * @param obj 参数对象（如 User 对象）
     * @return 带查询参数的完整URL（如 "/api/user?name=John&age=30"）
     */
    public static String buildUrlWithParams(String url, Object obj) {
        if (obj == null || hasPathVariables(url)) {
            return url; // 如果URL包含路径参数，直接返回原URL
        }

        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(url);
        appendParams(builder, "", obj);
        return builder.toUriString();
    }

    private static boolean hasPathVariables(String url) {
        return url.contains("{") && url.contains("}");
    }

    private static void appendParams(UriComponentsBuilder builder, String prefix, Object obj) {
        Class<?> clazz = obj.getClass();
        Field[] fields = clazz.getDeclaredFields();

        Arrays.stream(fields).forEach(field -> {
            try {
                field.setAccessible(true);
                Object value = field.get(obj);

                // 忽略空值
                if (value == null) {
                    return;
                }

                String paramName = prefix + field.getName();

                // 处理嵌套对象
                if (isCustomClass(value.getClass())) {
                    appendParams(builder, paramName + ".", value); // 递归处理嵌套字段
                } else {
                    builder.queryParam(paramName, value.toString());
                }
            } catch (IllegalAccessException e) {
                throw new RuntimeException("反射获取字段值失败", e);
            }
        });
    }

    /**
     * 判断是否为自定义类（非JDK内置类）
     */
    private static boolean isCustomClass(Class<?> clazz) {
        return !clazz.isPrimitive() &&
                !clazz.getName().startsWith("java.") &&
                !clazz.getName().startsWith("javax.");
    }
}
