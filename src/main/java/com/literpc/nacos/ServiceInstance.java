package com.literpc.nacos;

import lombok.Data;

import java.util.Map;

// 服务实例模型（封装IP、端口、服务名等信息）
@Data
public class ServiceInstance {
    private String serviceName; // 服务名（如"user-service"）
    private String ip;          // 实例IP
    private int port;           // 实例端口
    private Map<String, String> metadata; // 元数据（如权重、环境）
}