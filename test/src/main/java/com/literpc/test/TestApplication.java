package com.literpc.test;


import literpc.annotation.EnableLiteRpcClients;
import literpc.domain.RpcRequest;
import literpc.domain.RpcResponse;
import literpc.domain.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.ApplicationContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
@EnableLiteRpcClients(basePackages = "com.literpc.test.client")
@EnableDiscoveryClient
public class TestApplication {


    public static void main(String[] args) {
        SpringApplication.run(TestApplication.class, args);

        System.out.println(222);
    }

    /**
     * RPC服务提供者控制器
     */
    @RestController
    @Slf4j
    public static class UserController {
        @Autowired
        public ApplicationContext context;
        @Autowired
        public RestTemplate restTemplate;

        @GetMapping("/users/{id}")
        public User getUserById(@PathVariable Long id) {
            boolean hasNamingService = context.containsBean("namingService");
            System.out.println("NamingService Bean是否存在：" + hasNamingService);
            System.out.println("id : --> " + id);
            return new User(id);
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
        @RequestMapping(path = "/invoke")
        public RpcResponse<Object> invoke(@RequestBody RpcRequest<Object> rpcRequest) {
            log.info("invoke : {}", rpcRequest);
            return  RpcResponse.success(rpcRequest.getBody(),rpcRequest.getRequestId());
        }
    }
}
