package org.wei.messagedistributionservice.client;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import org.wei.messagedistributionservice.dao.Channel;

import java.util.concurrent.TimeUnit;

public class MessageClientFactory {
    // 使用Guava Cache缓存已创建的客户端
    // 缓存键为认证地址，而不是Channel ID
    private static final Cache<String, MessageClient> clientCache = CacheBuilder.newBuilder()
            .maximumSize(100) // 最多缓存100个客户端
            .expireAfterWrite(10, TimeUnit.MINUTES) // 10分钟后过期
            .build();

    /**
     * 根据Channel创建或获取缓存的客户端实例
     * @param channel 渠道信息
     * @return 消息客户端实例
     */
    public static MessageClient getClient(Channel channel) throws Exception {
        String authAddress = getAuthAddressForChannel(channel);

        // 从缓存中获取客户端
        MessageClient client = clientCache.getIfPresent(authAddress);
        if (client != null) {
            return client;
        }

        // 如果缓存中没有，创建新的客户端
        client = createClient(channel);
        clientCache.put(authAddress, client);
        return client;
    }

    /**
     * 根据Channel类型创建相应的客户端实例
     * @param channel 渠道信息
     * @return 消息客户端实例
     * @throws Exception 不支持的渠道类型
     */
    private static MessageClient createClient(Channel channel) throws Exception {
        switch (channel.getType()) {
            case WECHAT_WORK:
                return new WeChatWorkClient(channel);
            case WECHAT_WORK_BOT:
                return new WeChatWorkBotClient(channel);
            case BARK:
                return new BarkClient(channel);
            default:
                throw new Exception("Unsupported channel type: " + channel.getType());
        }
    }

    /**
     * 获取Channel的认证地址，用于缓存键
     * @param channel 渠道信息
     * @return 认证地址
     */
    private static String getAuthAddressForChannel(Channel channel) {
        // 这里应该根据不同的Channel类型提取认证地址
        // 简化实现，直接返回认证内容作为缓存键
        return channel.getAuthContent();
    }

    /**
     * 清除缓存中的客户端实例
     * @param authAddress 认证地址
     */
    public static void removeClient(String authAddress) {
        clientCache.invalidate(authAddress);
    }

    /**
     * 清除所有缓存的客户端实例
     */
    public static void removeAllClients() {
        clientCache.invalidateAll();
    }
}