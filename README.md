# LiteRPC

轻量级RPC框架，类似于OpenFeign，专为Spring Boot 2设计，提供低侵入式的注解支持。
扩展包支持Nacos注册中心无缝集成

## 特性
- 基于Spring Boot 2.7+自动配置
- 注解驱动的接口定义
- 支持HTTP/JSON通信
- 内置重试机制
- 超时控制
- 与Spring生态无缝集成
- 支持Nacos注册中心无缝集成

## 快速开始

### 1. 添加依赖
```xml
<dependency>
  <groupId>literpc</groupId>
  <artifactId>lite-rpc-core</artifactId>
  <version>1.0-SNAPSHOT</version>
</dependency>
```

### 2. 配置应用
在`application.properties`中添加配置：
```properties
# 指定扫描@LiteRpcClient注解的基础包
lite.rpc.base-package=com.example.client

# 可选配置
lite.rpc.default-timeout=3000
lite.rpc.default-retry-count=0
lite.rpc.default-retry-interval=1000
```

### 3. 创建RPC客户端接口
```java
import com.literpc.annotation.LiteRpcClient;
import com.literpc.annotation.RpcMapping;
import org.springframework.web.bind.annotation.RequestParam;
//此处可不写url,将自动从nacos拉取name对应的服务列表同步
@LiteRpcClient(name = "user-service", url = "http://localhost:8080")
public interface UserServiceClient {

    @RpcMapping(path = "/users/{id}", method = "GET")
    UserDTO getUserById(@RequestParam("id") Long id);

    @RpcMapping(path = "/users", method = "POST")
    UserDTO createUser(UserCreateRequest request);

    @RpcMapping(path = "/users/{id}", method = "PUT")
    UserDTO updateUser(@RequestParam("id") Long id, UserUpdateRequest request);

    @RpcMapping(path = "/users/{id}", method = "DELETE")
    void deleteUser(@RequestParam("id") Long id);
}
```

### 4. 使用RPC客户端
```java
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController {
    //装配时框架拦截生成代理对象
    private final UserServiceClient userServiceClient;

    @Autowired
    public UserController(UserServiceClient userServiceClient) {
        this.userServiceClient = userServiceClient;
    }

    @GetMapping("/users/{id}")
    public UserDTO getUser(@PathVariable Long id) {
        return userServiceClient.getUserById(id);
    }
}
```

## 注解说明

### @LiteRpcClient
- 用于标记RPC客户端接口
- 属性:
  - `name`: 服务名称（用于服务发现）
  - `url`: 直接指定服务URL列表（如果设置则忽略服务发现）
  - `timeout`: 超时时间(毫秒)
  - `retryCount`: 重试次数
  - `retryInterval`: 重试间隔(毫秒)

### @RpcMapping
- 用于标记接口方法与远程服务的映射关系
- 属性:
  - `value/path`: 请求路径
  - `method`: HTTP请求方法
  - `consumes`: 请求参数类型
  - `produces`: 响应数据类型

## 高级特性

### 超时控制
可以在接口级别或方法级别设置超时时间：
```java
@LiteRpcClient(name = "user-service", timeout = 5000)
public interface UserServiceClient {
    // ...
}
```

### 重试机制
配置重试策略：
```java
@LiteRpcClient(name = "user-service", retryCount = 3, retryInterval = 1000)
public interface UserServiceClient {
    // ...
}
```

## 未来规划
- 支持更多序列化方式
- 增加本地缓存
- 支持熔断降级
- 增加异步调用支持
- 更新Spring原生配置支持