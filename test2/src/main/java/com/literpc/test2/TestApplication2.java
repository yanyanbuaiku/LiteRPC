package com.literpc.test2;


import literpc.annotation.EnableLiteRpcClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication(scanBasePackages = {"api.client","com.literpc.test2"})
@EnableLiteRpcClients(basePackages = "api.client")
@EnableDiscoveryClient
public class TestApplication2 {

    public static void main(String[] args) {
        SpringApplication.run(TestApplication2.class, args);

        System.out.println(222);
    }
}
