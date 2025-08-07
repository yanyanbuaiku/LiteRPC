package com.literpc.test;

import com.alibaba.fastjson.JSON;
import com.literpc.annotation.EnableLiteRpcClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@EnableLiteRpcClients(basePackages = "com.literpc.test.client")
public class TestApplication {

    public static void main(String[] args) {
        SpringApplication.run(TestApplication.class, args);
    }

    /**
     * RPC服务提供者控制器
     */
    @RestController
    public static class UserController {

        @GetMapping("/users/{id}")
        public User getUserById(@PathVariable Long id) {
            System.out.println("id : --> " + id);
            return new User(id);
        }

        @GetMapping("/health")
        public String healthCheck() {
            return "OK";
        }
    }
}