package literpc.domain;

import lombok.Data;

import java.io.Serializable;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * 统一的RPC响应实体
 * @param <T> 响应数据类型
 */
@Data
public class RpcResponse<T> implements Serializable {
    // ----------------- 基础状态 -----------------
    /** 响应状态码（200=成功，非200=失败） */
    private int code = 200;

    /** 响应消息（成功时为"OK"，失败时为错误信息） */
    private String message = "OK";

    /** 请求ID（与RpcRequest中的requestId对应） */
    private String requestId;

    // ----------------- 核心数据 -----------------
    /** 响应数据体（泛型支持任意类型） */
    private T data;

    /** 扩展元数据（如分页信息、附加字段等） */
    private Map<String, Object> metadata = new HashMap<>();

    // ----------------- 错误信息（可选） -----------------
    /** 异常类型（如NullPointerException） */
    private String exceptionType;

    /** 异常堆栈（生产环境可关闭） */
    private String stackTrace;

    /** 错误详情（用于调试） */
    private String errorDetail;

    // ----------------- 时间戳 -----------------
    /** 服务端处理完成时间 */
    private long timestamp = System.currentTimeMillis();

    // ----------------- 静态工厂方法 -----------------
    /**
     * 成功响应
     */
    public static <T> RpcResponse<T> success(T data) {
        RpcResponse<T> response = new RpcResponse<>();
        response.setData(data);
        return response;
    }

    /**
     * 成功响应（带请求ID）
     */
    public static <T> RpcResponse<T> success(T data, String requestId) {
        RpcResponse<T> response = success(data);
        response.setRequestId(requestId);
        return response;
    }

    /**
     * 失败响应
     */
    public static <T> RpcResponse<T> fail(int code, String message) {
        RpcResponse<T> response = new RpcResponse<>();
        response.setCode(code);
        response.setMessage(message);
        return response;
    }

    /**
     * 失败响应（带异常信息）
     */
    public static <T> RpcResponse<T> fail(int code, String message, Throwable ex) {
        RpcResponse<T> response = fail(code, message);
        response.setExceptionType(ex.getClass().getName());
        response.setStackTrace(Arrays.toString(ex.getStackTrace()));
        return response;
    }

    // ----------------- 工具方法 -----------------
    /** 判断是否成功 */
    public boolean isSuccess() {
        return code == 200;
    }

    /** 添加元数据 */
    public RpcResponse<T> addMetadata(String key, Object value) {
        this.metadata.put(key, value);
        return this;
    }
}
