package com.literpc.test.client;

import literpc.annotation.LiteRpcClient;
import literpc.domain.RpcRequest;
import literpc.domain.RpcResponse;
import com.literpc.test.User;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

/**
 * RPC客户端接口，用于调用用户服务
 */
@LiteRpcClient(name = "literpc-test-service", url = "http://localhost:8080")
@Component
public interface UserServiceClient {

    /**
     * 根据ID获取用户信息
     */
    @GetMapping("/users/{id}")
    User getUserById(@PathVariable("id") Long id);

    /**
     * 健康检查
     */
    @RequestMapping("/health")
    String healthCheck();

    @PostMapping(path = "/object")
    User ObjectTest(User user);

    @PostMapping(path = "/invoke")
    RpcResponse invoke(@RequestBody RpcRequest request);
}
