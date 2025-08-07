package com.literpc.scanner;

import com.literpc.annotation.LiteRpcClient;
import com.literpc.proxy.LiteRpcClientFactoryBean;
import org.springframework.beans.factory.annotation.AnnotatedBeanDefinition;
import org.springframework.beans.factory.config.BeanDefinitionHolder;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.support.GenericBeanDefinition;
import org.springframework.context.annotation.ClassPathBeanDefinitionScanner;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.util.StringUtils;

import java.util.Set;

/**
 * RPC客户端扫描器，用于扫描带有@LiteRpcClient注解的接口并注册为Spring Bean
 */
public class LiteRpcClientScanner extends ClassPathBeanDefinitionScanner {

    public LiteRpcClientScanner(BeanDefinitionRegistry registry) {
        super(registry, false);
        // 注册默认过滤器
        registerDefaultFilters();
        // 添加@LiteRpcClient注解过滤器
        addIncludeFilter(new AnnotationTypeFilter(LiteRpcClient.class));
    }

    @Override
    protected Set<BeanDefinitionHolder> doScan(String... basePackages) {
        Set<BeanDefinitionHolder> beanDefinitions = super.doScan(basePackages);
        if (beanDefinitions.isEmpty() && StringUtils.hasText(String.join(",", basePackages))) {
            //todo 异常改造
            logger.warn("No Lite RPC client interfaces found in packages: " + String.join(",", basePackages), null);
        } else {
            processBeanDefinitions(beanDefinitions);
        }
        return beanDefinitions;
    }

    @Override
    protected boolean isCandidateComponent(AnnotatedBeanDefinition beanDefinition) {
        // 只扫描接口
        return beanDefinition.getMetadata().isInterface() && beanDefinition.getMetadata().isIndependent();
    }

    private void processBeanDefinitions(Set<BeanDefinitionHolder> beanDefinitions) {
        GenericBeanDefinition definition;

        for (BeanDefinitionHolder holder : beanDefinitions) {
            definition = (GenericBeanDefinition) holder.getBeanDefinition();
            String beanClassName = definition.getBeanClassName();

            // 设置FactoryBean
            definition.setBeanClass(LiteRpcClientFactoryBean.class);
            definition.getConstructorArgumentValues().addGenericArgumentValue(beanClassName);
            definition.setAutowireMode(GenericBeanDefinition.AUTOWIRE_BY_TYPE);
        }
    }
}