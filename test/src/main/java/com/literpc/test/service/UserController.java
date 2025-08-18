package com.literpc.test.service;

import api.client.AddressServiceClient;
import api.client.UserServiceClient;
import api.dto.User;
import literpc.domain.RpcRequest;
import literpc.domain.RpcResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.web.bind.annotation.*;

/**
 * RPC服务提供者控制器
 */
@RestController
@Slf4j
public class UserController implements UserServiceClient {
    @Autowired
    public ApplicationContext context;
//    @Autowired
//    private AddressServiceClient addressServiceClient;

    @GetMapping("/users/{id}")
    public User getUserById(@PathVariable Long id) {
        boolean hasNamingService = context.containsBean("namingService");
//        Address addressById = addressServiceClient.getAddressById(id);
//        System.out.println("addr : "+addressById);
        System.out.println("NamingService Bean是否存在：" + hasNamingService);
        System.out.println("id : --> " + id);
        return new User(id,"test");
    }

    @GetMapping(path = "/health")
    public String healthCheck() {
        System.out.println("ok");
        // {"status","OK"}
        return "{\"status\",\"OK\"}";
    }

    @RequestMapping(path = "/object")
    public User ObjectTest(@RequestBody User user) {
        System.out.println("object　:　" + user);
        return user;
    }

    @PostMapping(path = "/invoke")
    public RpcResponse postBodyTest(@RequestBody RpcRequest rpcRequest) {
        log.info("invoke : {}", rpcRequest);
        return RpcResponse.success(rpcRequest.getBody(), rpcRequest.getRequestId());
    }
}