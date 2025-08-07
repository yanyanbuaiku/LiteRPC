package com.literpc.annotation;

import org.springframework.context.annotation.Import;
import com.literpc.scanner.LiteRpcClientScannerRegistrar;
import java.lang.annotation.*;

/**
 * 启用LiteRPC客户端功能的注解，类似Spring Cloud的@EnableFeignClients
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Import(LiteRpcClientScannerRegistrar.class)
public @interface EnableLiteRpcClients {
    /**
     * 扫描@LiteRpcClient注解的基础包
     */
    String[] basePackages() default {};

    /**
     * 指定要扫描的类
     */
    Class<?>[] basePackageClasses() default {};

    /**
     * 自定义@LiteRpcClient注解的客户端接口
     */
    Class<?>[] clients() default {};
}