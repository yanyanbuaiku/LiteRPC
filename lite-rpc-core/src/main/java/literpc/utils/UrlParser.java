package literpc.utils;

import java.net.MalformedURLException;
import java.net.URL;

/**
 * URL 解析工具类：提取主机和端口
 */
public class UrlParser {

    /**
     * 解析 URL 字符串，获取主机和端口
     * @param urlString 待解析的 URL（如 "http://localhost:8080"、"https://example.com"）
     * @return 包含 host 和 port 的结果对象
     * @throws MalformedURLException 当 URL 格式无效时抛出
     */
    public static UrlInfo parse(String urlString) {
        if (urlString == null || urlString.trim().isEmpty()) {
            throw new IllegalArgumentException("URL 字符串不能为空");
        }
        // 处理没有显式协议的情况（如 "localhost:8080" 补全为 "http://"）
        if (!urlString.startsWith("http://") && !urlString.startsWith("https://")) {
            urlString = "http://" + urlString;
        }

        URL url;
        try {
            url = new URL(urlString);
        } catch (MalformedURLException e) {
            throw new RuntimeException(e);
        }
        String host = url.getHost(); // 获取主机（域名/IP）
        int port = url.getPort();    // 获取端口（未指定时返回 -1）

        // 处理默认端口（未显式指定时，根据协议自动填充）
        if (port == -1) {
            port = url.getDefaultPort(); // HTTP 默认 80，HTTPS 默认 443
        }

        return new UrlInfo(host, port);
    }

    /**
     * 封装解析结果的内部类
     */
    public static class UrlInfo {
        private final String host;
        private final int port;

        public UrlInfo(String host, int port) {
            this.host = host;
            this.port = port;
        }

        public String getHost() {
            return host;
        }

        public int getPort() {
            return port;
        }

        @Override
        public String toString() {
            return "host: " + host + ", port: " + port;
        }
    }
}