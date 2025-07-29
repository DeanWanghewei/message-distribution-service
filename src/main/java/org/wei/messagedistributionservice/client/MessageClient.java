package org.wei.messagedistributionservice.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.wei.messagedistributionservice.dao.Channel;

public abstract class MessageClient {
    protected final Channel channel;
    protected final ObjectMapper objectMapper;

    public MessageClient(Channel channel) {
        this.channel = channel;
        this.objectMapper = new ObjectMapper();
    }

    /**
     * 发送消息到具体的消息通道
     * @param content 消息内容
     * @throws Exception 发送过程中可能发生的异常
     */
    public abstract void sendMessage(String content) throws Exception;

    /**
     * 获取客户端的认证地址，用于缓存键
     * @return 认证地址
     */
    public abstract String getAuthAddress();
}
