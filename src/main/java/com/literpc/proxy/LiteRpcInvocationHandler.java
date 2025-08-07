package com.literpc.proxy;

import com.alibaba.fastjson.JSON;
import com.literpc.annotation.LiteRpcClient;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.http.*;
import org.springframework.util.ReflectionUtils;
import org.springframework.web.client.RestTemplate;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * RPC调用处理器，负责实际的远程服务调用逻辑
 */
public class LiteRpcInvocationHandler implements InvocationHandler {
    private final Class<?> rpcInterface;
    private final String serviceName;
    private final String serviceUrl;
    private final int timeout;
    private final int retryCount;
    private final int retryInterval;
    private final RestTemplate restTemplate;

    public LiteRpcInvocationHandler(Class<?> rpcInterface, RestTemplate restTemplate) {
        this.rpcInterface = rpcInterface;
        this.restTemplate = restTemplate;
        LiteRpcClient annotation = rpcInterface.getAnnotation(LiteRpcClient.class);
        this.serviceName = annotation.name();
        this.serviceUrl = annotation.url();
        this.timeout = annotation.timeout();
        this.retryCount = annotation.retryCount();
        this.retryInterval = annotation.retryInterval();
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        // 如果是Object类的方法，直接调用
        if (Object.class.equals(method.getDeclaringClass())) {
            return ReflectionUtils.invokeMethod(method, proxy, args);
        }

        // 获取Spring MVC注解信息
        RequestMapping requestMapping = method.getAnnotation(RequestMapping.class);
        GetMapping getMapping = method.getAnnotation(GetMapping.class);
        PostMapping postMapping = method.getAnnotation(PostMapping.class);
        PutMapping putMapping = method.getAnnotation(PutMapping.class);
        DeleteMapping deleteMapping = method.getAnnotation(DeleteMapping.class);

        String[] paths = {};
        String httpMethod;

        if (requestMapping != null) {
            paths = requestMapping.value();
            if (requestMapping.method().length > 0) {
                httpMethod = requestMapping.method()[0].name();
            } else {
                httpMethod = "GET";
            }
        } else if (getMapping != null) {
            paths = getMapping.value();
            httpMethod = "GET";
        } else if (postMapping != null) {
            paths = postMapping.value();
            httpMethod = "POST";
        } else if (putMapping != null) {
            paths = putMapping.value();
            httpMethod = "PUT";
        } else if (deleteMapping != null) {
            paths = deleteMapping.value();
            httpMethod = "DELETE";
        } else {
            throw new IllegalStateException("Method " + method.getName() + " must be annotated with a Spring MVC mapping annotation");
        }

        String path = paths.length > 0 ? paths[0] : "";

        // 构建请求URL
        String url = buildUrl(path);

        // 构建请求头
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // 构建请求参数
        Object requestBody = buildRequestBody(method, null);
        HttpEntity<Object> requestEntity = new HttpEntity<>(requestBody, headers);

        // 执行请求（带重试机制）
        return executeWithRetry(() -> doExecuteRequest(httpMethod, url, requestEntity, method.getReturnType(), args));
    }

    private String buildUrl(String path) {
        // 路径已从Spring MVC注解提取
        if (path == null || path.isEmpty()) {
            path = "";
        }

        // 如果指定了url，则直接使用
        if (!serviceUrl.isEmpty()) {
            return serviceUrl + (path.startsWith("/") ? path : ("/" + path));
        }

        // 否则通过服务名获取（这里简化处理，实际应该通过服务发现）
        return "http://" + serviceName + (path.startsWith("/") ? path : ("/" + path));
    }

    private Object buildRequestBody(Method method, Object[] args) {
        // 简单处理：如果只有一个参数且不是基本类型，则作为请求体
        if (args != null && args.length == 1 && !method.getParameterTypes()[0].isPrimitive()) {
            return args[0];
        }

        // 多个参数则封装为Map
        if (args != null && args.length > 0) {
            Map<String, Object> paramMap = new HashMap<>();
            for (int i = 0; i < args.length; i++) {
                paramMap.put("param" + (i + 1), args[i]);
            }
            return paramMap;
        }

        return null;
    }

    private Object doExecuteRequest(String httpMethod, String url, HttpEntity<Object> requestEntity, Class<?> returnType, Object... uriVariables) {
        String method = httpMethod.toUpperCase();
        ResponseEntity<String> response;

        switch (method) {
            case "GET":
                response = restTemplate.exchange(url, HttpMethod.GET, requestEntity, String.class, uriVariables);
                break;
            case "POST":
                response = restTemplate.exchange(url, HttpMethod.POST, requestEntity, String.class);
                break;
            case "PUT":
                response = restTemplate.exchange(url, HttpMethod.PUT, requestEntity, String.class);
                break;
            case "DELETE":
                response = restTemplate.exchange(url, HttpMethod.DELETE, requestEntity, String.class);
                break;
            default:
                throw new IllegalArgumentException("Unsupported HTTP method: " + method);
        }

        if (response.getStatusCode().is2xxSuccessful()) {
            return JSON.parseObject(response.getBody(), returnType);
        } else {
            throw new RuntimeException("RPC call failed with status code: " + response.getStatusCodeValue() + ", response: " + response.getBody());
        }
    }

    private Object executeWithRetry(RpcCallable callable) throws Throwable {
        Throwable lastException = null;

        for (int i = 0; i <= retryCount; i++) {
            try {
                return callable.call();
            } catch (Exception e) {
                lastException = e;
                if (i < retryCount) {
                    TimeUnit.MILLISECONDS.sleep(retryInterval);
                }
            }
        }

        throw lastException != null ? lastException : new RuntimeException("RPC call failed after " + retryCount + " retries");
    }

    @FunctionalInterface
    private interface RpcCallable {
        Object call() throws Exception;
    }
}