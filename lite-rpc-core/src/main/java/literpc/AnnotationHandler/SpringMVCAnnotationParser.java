package literpc.AnnotationHandler;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;


public class SpringMVCAnnotationParser {


    // 映射：注解类型 → 解析逻辑（提取路径和HTTP方法）
    private static final Map<Class<? extends Annotation>, Function<Annotation, AnnotationMeta>> ANNOTATION_HANDLERS = new HashMap<>();

    //TODO 可以在此处完成nacos的列表解析 此处为MVC拼接，不涉及HTTP请求
    static {
        // 处理 @RequestMapping
        ANNOTATION_HANDLERS.put(RequestMapping.class, annotation -> {
            RequestMapping rm = (RequestMapping) annotation;
            String[] paths = getPrioritizedPaths(rm.value(), rm.path()); // 优先value，再path
            String httpMethod = rm.method().length > 0 ? rm.method()[0].name() : "GET";
            return new AnnotationMeta(paths, httpMethod);
        });

        // 处理 @GetMapping
        ANNOTATION_HANDLERS.put(GetMapping.class, annotation -> {
            GetMapping gm = (GetMapping) annotation;
            String[] paths = getPrioritizedPaths(gm.value(), gm.path());
            return new AnnotationMeta(paths, "GET");
        });

        // 处理 @PostMapping
        ANNOTATION_HANDLERS.put(PostMapping.class, annotation -> {
            PostMapping pm = (PostMapping) annotation;
            String[] paths = getPrioritizedPaths(pm.value(), pm.path());
            return new AnnotationMeta(paths, "POST");
        });

        // 处理 @PutMapping
        ANNOTATION_HANDLERS.put(PutMapping.class, annotation -> {
            PutMapping pm = (PutMapping) annotation;
            String[] paths = getPrioritizedPaths(pm.value(), pm.path());
            return new AnnotationMeta(paths, "PUT");
        });

        // 处理 @DeleteMapping
        ANNOTATION_HANDLERS.put(DeleteMapping.class, annotation -> {
            DeleteMapping dm = (DeleteMapping) annotation;
            String[] paths = getPrioritizedPaths(dm.value(), dm.path());
            return new AnnotationMeta(paths, "DELETE");
        });
    }

    /**
     * 提取注解的路径（优先value，若value为空则取path）
     */
    private static String[] getPrioritizedPaths(String[] value, String[] path) {
        return (value != null && value.length > 0) ? value : path;
    }

    /**
     * 从方法上解析Spring MVC注解的路径和HTTP方法
     */
    public static AnnotationMeta parseMethodAnnotations(Method method) {
        // 按优先级检查注解（@RequestMapping 优先于派生注解）
        Annotation[] targetAnnotations = {
                method.getAnnotation(RequestMapping.class),
                method.getAnnotation(GetMapping.class),
                method.getAnnotation(PostMapping.class),
                method.getAnnotation(PutMapping.class),
                method.getAnnotation(DeleteMapping.class)
        };

        // 找到第一个存在的注解并解析
        Optional<AnnotationMeta> meta = Arrays.stream(targetAnnotations)
                .filter(Objects::nonNull)
                .map(anno -> ANNOTATION_HANDLERS.get(anno.annotationType()).apply(anno))
                .findFirst();

        // 处理解析结果
        AnnotationMeta annotationMeta = meta.orElseThrow(() ->
                new IllegalStateException("Method " + method.getName() + " must be annotated with a Spring MVC mapping annotation")
        );

        // 最终路径（取第一个路径或空串）
        String path = annotationMeta.paths.length > 0 ? annotationMeta.paths[0] : "";
        String httpMethod = annotationMeta.httpMethod;

        // 后续使用 path 和 httpMethod...
        System.out.println("Path: " + path + ", HTTP Method: " + httpMethod);

        return annotationMeta;
    }
}
