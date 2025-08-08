package com.literpc.test.client;

import com.literpc.annotation.LiteRpcClient;
import com.literpc.test.User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * RPC客户端接口，用于调用用户服务
 */
@LiteRpcClient(serviceName = "user-service", url = "http://localhost:8080")
public interface UserServiceClient {

    /**
     * 根据ID获取用户信息
     */
    @GetMapping("/users/{id}")
    User getUserById(@PathVariable("id") Long id);

    /**
     * 健康检查
     */
    @GetMapping("/health")
    String healthCheck();

    @GetMapping(path = "/object")
    public User ObjectTest(User user);
}