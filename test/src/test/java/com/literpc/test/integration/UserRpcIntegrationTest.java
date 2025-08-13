package com.literpc.test.integration;

import com.literpc.test.TestApplication;
import com.literpc.test.User;
import com.literpc.test.service.UserRpcCallerService;
import literpc.pathResolver.RpcPathResolver;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.client.RestTemplate;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * RPC集成测试，验证提供者和调用者功能
 */
@SpringBootTest(classes = TestApplication.class)
public class UserRpcIntegrationTest {

    @Autowired
    private UserRpcCallerService userRpcCallerService;



    /**
     * 测试健康检查接口
     */
    @Test
    public void testHealthCheck() {
        String result = userRpcCallerService.callHealthCheck();
        System.out.println(result);
//        assertEquals("OK", result, "健康检查接口调用失败");
    }

    /**
     * 测试获取用户信息接口
     */
    @Test
    public void testGetUserById() {
        Long userId = 123L;
        User result = userRpcCallerService.callGetUserById(userId);
        System.out.println(result);
//        assertTrue(result.contains("User: " + userId), "用户信息获取失败");
    }
    @Autowired
    private RestTemplate restTemplate;
    @Test
    public void testObject() {
        User result = userRpcCallerService.callObject(new User(999,"fasong"));
        System.out.println(result);
//        assertTrue(result.contains("User: " + userId), "用户信息获取失败");
    }

    @Test
    public void testThread() {
        for (int i = 0; i < 5000; i++) {
            int finalI = i;
            new Thread(() -> {
                userRpcCallerService.callObject(new User(finalI));
//                System.out.println(result);
            }).start();
        }
    }
}