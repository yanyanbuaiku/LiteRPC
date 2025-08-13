package literpc.Registry;

import lombok.Data;

import java.util.Map;

// 服务实例模型（封装IP、端口、服务名等信息）
@Data
public class ServiceInstance {
    private String serviceName; // 服务名（如"user-service"）
    private String ip;          // 实例IP
    private int port;           // 实例端口
    private Map<String, String> metadata; // 元数据（如权重、环境）

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getIp() {
        return ip;
    }

    public ServiceInstance(String serviceName, String ip, int port, Map<String, String> metadata) {
        this.serviceName = serviceName;
        this.ip = ip;
        this.port = port;
        this.metadata = metadata;
    }

    public ServiceInstance(String serviceName, String ip, int port) {
        this.serviceName = serviceName;
        this.ip = ip;
        this.port = port;
    }

    public ServiceInstance() {
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public Map<String, String> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, String> metadata) {
        this.metadata = metadata;
    }
}