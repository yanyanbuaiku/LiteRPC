package com.literpc.test.service;

import com.literpc.test.client.UserServiceClient;
import literpc.domain.RpcRequest;
import literpc.domain.RpcResponse;
import com.literpc.test.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * RPC调用者服务，使用UserServiceClient调用远程服务
 */
@Service
public class UserRpcCallerService {

    private final UserServiceClient userServiceClient;

    @Autowired
    public UserRpcCallerService(UserServiceClient userServiceClient) {
        this.userServiceClient = userServiceClient;
    }

    /**
     * 调用远程服务获取用户信息
     */
    public User callGetUserById(Long id) {
        return userServiceClient.getUserById(id);
    }

    /**
     * 调用远程健康检查接口
     */
    public String callHealthCheck() {
        return userServiceClient.healthCheck();
    }

    public User callObject(User user) {
        return userServiceClient.ObjectTest(user);
    }

    public RpcResponse invoke(RpcRequest request) {
        return userServiceClient.invoke(request);
    }
}
