package org.wei.messagedistributionservice.client;

import org.wei.messagedistributionservice.dao.Channel;

public class WeChatWorkClient extends MessageClient {
    public WeChatWorkClient(Channel channel) {
        super(channel);
    }

    @Override
    public void sendMessage(String content) throws Exception {
        // 这里应该实现企业微信的实际发送逻辑
        // 从channel.getAuthContent()获取认证信息
        // 调用企业微信API发送消息
        System.out.println("Sending message via WeChat Work to: " + getAuthAddress());
        System.out.println("Message content: " + content);

        // 示例实现（实际应该调用企业微信API）:
        // 1. 解析channel.getAuthContent()获取webhook地址或其他认证信息
        // 2. 构造请求体
        // 3. 发送HTTP请求到企业微信API
        // 4. 处理响应结果
    }

    @Override
    public String getAuthAddress() {
        // 从认证内容中提取webhook地址或其他标识符作为缓存键
        return channel.getAuthContent();
    }
}
