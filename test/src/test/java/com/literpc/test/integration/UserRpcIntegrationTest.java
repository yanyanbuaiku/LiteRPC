package com.literpc.test.integration;

import api.client.AddressServiceClient;
import api.client.UserServiceClient;
import api.dto.Address;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;

import literpc.domain.RpcRequest;
import literpc.domain.RpcResponse;
import api.dto.User;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;

/**
 * RPC集成测试，验证提供者和调用者功能
 */
@Slf4j
@SpringBootTest()
public class UserRpcIntegrationTest {

    @Autowired
    private UserServiceClient userServiceClient;
    @Autowired
    private RestTemplate restTemplate;

    //    @Autowired
    private AddressServiceClient addressServiceClient;

    /**
     * 测试健康检查接口
     */
    @Test
    public void testHealthCheck() {
        String result = userServiceClient.healthCheck();
        System.out.println(result);
//        assertEquals("OK", result, "健康检查接口调用失败");
    }

    /**
     * 测试获取用户信息接口
     */
    @Test
    public void testGetUserById() {
        Long userId = 123L;
        User result = userServiceClient.getUserById(userId);
        System.out.println(result);
//        assertTrue(result.contains("User: " + userId), "用户信息获取失败");
    }

    @Test
    public void testObject() {
        User result = userServiceClient.ObjectTest(new User(999, "fasong"));
        System.out.println(result);
//        assertTrue(result.contains("User: " + userId), "用户信息获取失败");
    }

    @Test()
    public void testRpc() {
        Map<String, Object> paramsMap = new HashMap<>();
        paramsMap.put("id", 123L);
        paramsMap.put("name", "小王");
        paramsMap.put("age", 18);
        paramsMap.put("sex", "男");
        paramsMap.put("address", "北京");
        paramsMap.put("phone", "12345678901");
        RpcRequest<Map<String, Object>> request = RpcRequest.create(
                "userService",
                "getUserById",
                paramsMap
        );
        request.setTimeout(5000); // 设置超时
        request.addHeader("token", "xxxx"); // 添加鉴权头
        RpcResponse response = userServiceClient.postBodyTest(request);
        log.info("RPC Response: {}", JSON.toJSONString(response, SerializerFeature.PrettyFormat));
    }

    @Test
    public void testThread() throws InterruptedException {
        int ThreadCount = 1000;
        CountDownLatch count = new CountDownLatch(ThreadCount);
        System.out.println(11);
        for (int i = 0; i < ThreadCount; i++) {
            int finalI = i;
            new Thread(() -> {
//                userRpcCallerService.callObject(new User(finalI,String.valueOf(finalI)));
                Map<String, Object> paramsMap = new HashMap<>();
                paramsMap.put("id", 123L);
                paramsMap.put("name", "小王");
                paramsMap.put("age", 18);
                paramsMap.put("sex", "男");
                paramsMap.put("address", "北京");
                paramsMap.put("phone", "12345678901");
                RpcRequest<Map<String, Object>> request = RpcRequest.create(
                        "userService",
                        "getUserById",
                        paramsMap
                );
                request.setTimeout(5000); // 设置超时
                request.addHeader("token", "xxxx"); // 添加鉴权头
                RpcResponse response = userServiceClient.postBodyTest(request);
//                log.info(response.getRequestId());
                count.countDown();
//                System.out.println(result);
            }).start();
        }
        count.await();
    }

    @Disabled
    @Test
    public void testAddress() {
        Address addressById = addressServiceClient.getAddressById(100L);
        System.out.println(addressById);
//        assertTrue(result.contains("User: " + userId), "用户信息获取失败");
    }
}
