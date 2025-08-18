package com.literpc.test2.service;

import api.client.AddressServiceClient;
import api.client.UserServiceClient;
import api.dto.Address;
import api.dto.User;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import literpc.domain.RpcRequest;
import literpc.domain.RpcResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@Slf4j
public class AddressController implements AddressServiceClient {
    @Autowired
    UserServiceClient userServiceClient;
    @GetMapping("/addresses/{id}")
    public Address getAddressById(@PathVariable Long id) {
        System.out.println(userServiceClient.getUserById(1L));
        return new Address(123L, "北京", "朝阳区");
    }

    @GetMapping(path = "/object")
    User ObjectTest(){
        return userServiceClient.ObjectTest(new User(123,"小王"));
    }
    @GetMapping("/testRpc")
    public RpcResponse testRpc() {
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
        return response;
    }


}
