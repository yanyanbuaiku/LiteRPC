package literpcNacos.utils;

public class NacosUtil {

    /**
     * 从格式为 "前缀@@服务名" 的字符串中提取服务名部分
     *
     * @param inputStr 包含分隔符@@的输入字符串，例如 "DEFAULT_GROUP@@literpc-test-service"
     * @return 提取到的服务名字符串 literpc-test-service ;
     *         若不符合格式（无@@分隔符），返回空字符串
     */
    public static String extractServiceName(String inputStr) {
        // 检查输入是否为null
        if (inputStr == null) {
            throw new IllegalArgumentException("无法从中解析服务名 原因: inputStr为Null");
        }
        // 以@@为分隔符拆分字符串
        String[] parts = inputStr.split("@@");
        // 拆分后至少需要2个部分才返回服务名
        if (parts.length >= 2) {
            return parts[1];
        }
        throw new IllegalArgumentException("无法从" + inputStr + "解析服务名 原因: 格式错误");

    }
}
