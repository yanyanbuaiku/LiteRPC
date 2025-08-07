package com.literpc.proxy;

import com.literpc.annotation.LiteRpcClient;
import org.springframework.beans.factory.FactoryBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.Assert;
import org.springframework.web.client.RestTemplate;

import java.lang.reflect.Proxy;

/**
 * 用于创建LiteRPC客户端代理对象的FactoryBean
 */
public class LiteRpcClientFactoryBean<T> implements FactoryBean<T>, InitializingBean {
    private Class<T> rpcInterface;
    private LiteRpcInvocationHandler invocationHandler;

    @Autowired
    private RestTemplate restTemplate;

    public LiteRpcClientFactoryBean(Class<T> rpcInterface) {
        this.rpcInterface = rpcInterface;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        Assert.notNull(rpcInterface, "RPC interface must not be null");
        Assert.isTrue(rpcInterface.isInterface(), "The target type must be an interface");
        LiteRpcClient annotation = rpcInterface.getAnnotation(LiteRpcClient.class);
        Assert.notNull(annotation, "The interface must be annotated with @LiteRpcClient");

        // 创建调用处理器
        this.invocationHandler = new LiteRpcInvocationHandler(
                rpcInterface,
                restTemplate
        );
    }

    @Override
    public T getObject() throws Exception {
        // 创建JDK动态代理
        return (T) Proxy.newProxyInstance(
                rpcInterface.getClassLoader(),
                new Class<?>[]{rpcInterface},
                invocationHandler
        );
    }

    @Override
    public Class<?> getObjectType() {
        return rpcInterface;
    }

    @Override
    public boolean isSingleton() {
        return true;
    }
}