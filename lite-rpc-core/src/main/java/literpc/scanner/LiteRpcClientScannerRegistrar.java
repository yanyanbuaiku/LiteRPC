package literpc.scanner;

import literpc.annotation.EnableLiteRpcClients;
import literpc.scanner.LiteRpcClientScanner;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ImportBeanDefinitionRegistrar;
import org.springframework.core.annotation.AnnotationAttributes;
import org.springframework.core.type.AnnotationMetadata;
import org.springframework.util.ClassUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 用于注册LiteRpcClientScanner的ImportBeanDefinitionRegistrar
 * 使用LiteRpcClientScanner完成接口的扫描
 */
@ComponentScan
public class LiteRpcClientScannerRegistrar implements ImportBeanDefinitionRegistrar {

    @Override
    public void registerBeanDefinitions(AnnotationMetadata importingClassMetadata, BeanDefinitionRegistry registry) {
        // 获取@EnableLiteRpcClients注解的属性
        AnnotationAttributes attributes = AnnotationAttributes.fromMap(
                importingClassMetadata.getAnnotationAttributes(EnableLiteRpcClients.class.getName()));

        // 创建扫描器
        LiteRpcClientScanner scanner = new LiteRpcClientScanner(registry);

        // 解析基础包
        //全类名解析
        List<String> basePackages = new ArrayList<>();
        for (String pkg : attributes.getStringArray("basePackages")) {
            if (StringUtils.hasText(pkg)) {
                basePackages.add(pkg);
            }
        }
        //类对象解析
        for (Class<?> clazz : attributes.getClassArray("basePackageClasses")) {
            basePackages.add(ClassUtils.getPackageName(clazz));
        }

        // 如果没有指定基础包，则使用注解所在类的包
        if (basePackages.isEmpty()) {
            basePackages.add(ClassUtils.getPackageName(importingClassMetadata.getClassName()));
        }

        // 执行扫描
        scanner.scan(StringUtils.toStringArray(basePackages));
    }
}