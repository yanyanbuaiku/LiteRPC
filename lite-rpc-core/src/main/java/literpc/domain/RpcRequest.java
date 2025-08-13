package literpc.domain;

import lombok.Data;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 统一的RPC请求实体
 * @param <T> 请求体类型
 */
@Data
public class RpcRequest<T> implements Serializable {
    // ----------------- 基础信息 -----------------
    /** 请求ID（唯一标识） */
    private String requestId;

    /** 服务名（如：userService） */
    private String serviceName;

    /** 方法名（如：getUserById） */
    private String methodName;

    /** 接口版本（用于多版本兼容） */
    private String version = "1.0";

    // ----------------- 请求数据 -----------------
    /** 请求参数体（泛型支持任意类型） */
    private T body;

    /** 附加参数（K-V形式，兼容扩展字段） */
    private Map<String, Object> extParams = new HashMap<>();

    // ----------------- 控制参数 -----------------
    /** 超时时间（毫秒，默认3秒） */
    private long timeout = 3000;

    /** 重试次数（默认0不重试） */
    private int retryTimes = 0;

    /** 是否异步调用 */
    private boolean async = false;

    /** 负载均衡策略（如：random/roundRobin） */
    private String loadBalanceStrategy;

    // ----------------- 元数据 -----------------
    /** 请求头（兼容HTTP/Dubbo等协议的头部信息） */
    private Map<String, String> headers = new HashMap<>();

    /** 调用方IP（用于链路追踪） */
    private String clientIp;

    /** 时间戳（请求发起时间） */
    private long timestamp = System.currentTimeMillis();

    // ----------------- 构造方法 -----------------
    public static <T> RpcRequest<T> create(String serviceName, String methodName, T body) {
        RpcRequest<T> request = new RpcRequest<>();
        request.setServiceName(serviceName);
        request.setMethodName(methodName);
        request.setBody(body);
        request.setRequestId(generateRequestId());
        return request;
    }

    private static String generateRequestId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    // ----------------- 工具方法 -----------------
    /** 添加请求头 */
    public RpcRequest<T> addHeader(String key, String value) {
        this.headers.put(key, value);
        return this;
    }

    /** 添加扩展参数 */
    public RpcRequest<T> addExtParam(String key, Object value) {
        this.extParams.put(key, value);
        return this;
    }
}
