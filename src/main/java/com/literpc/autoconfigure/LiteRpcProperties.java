package com.literpc.autoconfigure;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * LiteRPC的配置属性类，用于读取application.properties或application.yml中的配置
 */
@ConfigurationProperties(prefix = "lite.rpc")
public class LiteRpcProperties {
    /**
     * 扫描@LiteRpcClient注解的基础包路径
     */
    private String basePackage;

    /**
     * 默认超时时间(毫秒)
     */
    private int defaultTimeout = 3000;

    /**
     * 默认重试次数
     */
    private int defaultRetryCount = 0;

    /**
     * 默认重试间隔(毫秒)
     */
    private int defaultRetryInterval = 1000;

    public String getBasePackage() {
        return basePackage;
    }

    public void setBasePackage(String basePackage) {
        this.basePackage = basePackage;
    }

    public int getDefaultTimeout() {
        return defaultTimeout;
    }

    public void setDefaultTimeout(int defaultTimeout) {
        this.defaultTimeout = defaultTimeout;
    }

    public int getDefaultRetryCount() {
        return defaultRetryCount;
    }

    public void setDefaultRetryCount(int defaultRetryCount) {
        this.defaultRetryCount = defaultRetryCount;
    }

    public int getDefaultRetryInterval() {
        return defaultRetryInterval;
    }

    public void setDefaultRetryInterval(int defaultRetryInterval) {
        this.defaultRetryInterval = defaultRetryInterval;
    }
}