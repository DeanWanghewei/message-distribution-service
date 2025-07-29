package org.wei.messagedistributionservice.client;

import com.fasterxml.jackson.databind.JsonNode;
import org.wei.messagedistributionservice.dao.Channel;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URI;
import java.time.Duration;

public class WeChatWorkBotClient extends MessageClient {
    private final HttpClient httpClient;

    public WeChatWorkBotClient(Channel channel) {
        super(channel);
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    @Override
    public void sendMessage(String content) throws Exception {
        // 从认证内容中解析webhook地址
        String webhookUrl = getAuthAddress();
        
        if (webhookUrl == null || webhookUrl.isEmpty()) {
            throw new Exception("Invalid webhook URL for WeChat Work Bot");
        }

        // 构造企业微信机器人消息请求体
        // 企业微信机器人支持文本、Markdown等消息类型，这里使用Markdown类型
        String requestBody = "{\n" +
                "  \"msgtype\": \"markdown\",\n" +
                "  \"markdown\": {\n" +
                "    \"content\": \"" + escapeJsonString(content) + "\"\n" +
                "  }\n" +
                "}";

        // 发送HTTP POST请求
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(webhookUrl))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        // 检查响应状态
        if (response.statusCode() != 200) {
            throw new Exception("Failed to send message via WeChat Work Bot. Status code: " + response.statusCode() + 
                               ", Response: " + response.body());
        }
        
        // 解析响应，检查是否发送成功
        JsonNode responseJson = objectMapper.readTree(response.body());
        int errorCode = responseJson.get("errcode").asInt();
        
        if (errorCode != 0) {
            String errorMessage = responseJson.has("errmsg") ? responseJson.get("errmsg").asText() : "Unknown error";
            throw new Exception("WeChat Work Bot API error. Code: " + errorCode + ", Message: " + errorMessage);
        }
    }

    @Override
    public String getAuthAddress() {
        try {
            // 从认证内容中提取webhook URL作为缓存键
            JsonNode authJson = objectMapper.readTree(channel.getAuthContent());
            return authJson.get("webhook").asText();
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * 转义JSON字符串中的特殊字符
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