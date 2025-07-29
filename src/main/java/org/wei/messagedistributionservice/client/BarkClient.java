package org.wei.messagedistributionservice.client;

import com.fasterxml.jackson.databind.JsonNode;
import org.wei.messagedistributionservice.dao.Channel;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

public class BarkClient extends MessageClient {
    private final HttpClient httpClient;

    public BarkClient(Channel channel) {
        super(channel);
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    @Override
    public void sendMessage(String content) throws Exception {
        // 从认证内容中解析Bark URL和设备key
        Map<String, String> authInfo = getAuthInfo();
        String baseUrl = authInfo.get("url");
        String deviceKey = authInfo.get("key");

        if (baseUrl == null || baseUrl.isEmpty()) {
            throw new Exception("Invalid Bark URL");
        }

        if (deviceKey == null || deviceKey.isEmpty()) {
            throw new Exception("Invalid Bark device key");
        }

        // 构造完整的URL
        String fullUrl = baseUrl;
        if (!baseUrl.endsWith("/")) {
            fullUrl += "/";
        }
        fullUrl += deviceKey;

        // 构造POST请求体
        String requestBody = "{\n" +
                "  \"body\": \"" + escapeJsonString(content) + "\"\n" +
                "}";

        // 发送HTTP POST请求
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(fullUrl))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        // 检查响应状态
        if (response.statusCode() != 200) {
            throw new Exception("Failed to send message via Bark. Status code: " + response.statusCode() +
                    ", Response: " + response.body());
        }

        // 解析响应，检查是否发送成功
        JsonNode responseJson = objectMapper.readTree(response.body());
        String code = responseJson.get("code").asText();

        if (!"200".equals(code)) {
            String message = responseJson.has("message") ? responseJson.get("message").asText() : "Unknown error";
            throw new Exception("Bark API error. Code: " + code + ", Message: " + message);
        }
    }

    @Override
    public String getAuthAddress() {
        try {
            // 从认证内容中提取Bark URL和设备key作为缓存键
            Map<String, String> authInfo = getAuthInfo();
            String baseUrl = authInfo.get("url");
            String deviceKey = authInfo.get("key");

            if (baseUrl != null && deviceKey != null) {
                return baseUrl + "/" + deviceKey;
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 从认证内容中解析Bark URL和设备key
     *
     * @return 包含url和key的Map
     * @throws Exception 解析失败时抛出异常
     */
    private Map<String, String> getAuthInfo() throws Exception {
        Map<String, String> authInfo = new HashMap<>();
        JsonNode authJson = objectMapper.readTree(channel.getAuthContent());
        authInfo.put("url", authJson.get("url").asText());
        authInfo.put("key", authJson.get("key").asText());
        return authInfo;
    }

    /**
     * 转义JSON字符串中的特殊字符
     *
     * @param str 原始字符串
     * @return 转义后的字符串
     */
    private String escapeJsonString(String str) {
        if (str == null) return null;

        return str.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\b", "\\b")
                .replace("\f", "\\f")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
