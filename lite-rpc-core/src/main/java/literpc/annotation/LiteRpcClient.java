package literpc.annotation;

import org.springframework.core.annotation.AliasFor;
import org.springframework.stereotype.Component;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标记RPC客户端接口的注解，类似于OpenFeign的@FeignClient
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface LiteRpcClient {
    /**
     * 服务名称，用于服务发现
     */
    @AliasFor("name")
    String value() default "";

    /**
     * 服务名称，与value互为别名
     */
    @AliasFor("value")
    String name() default "";

    /**
     * 服务基础URL，如果设置则直接使用该URL而不通过服务发现
     */
    String[] url() default "";

    /**
     * 服务调用超时时间(毫秒)
     */
    int timeout() default 3000;

    /**
     * 失败重试次数
     */
    int retryCount() default 0;

    /**
     * 重试间隔时间(毫秒)
     */
    int retryInterval() default 1000;

//    String serviceName();
}
