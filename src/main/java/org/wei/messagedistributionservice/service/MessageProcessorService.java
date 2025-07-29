package org.wei.messagedistributionservice.service;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.wei.messagedistributionservice.client.MessageClient;
import org.wei.messagedistributionservice.client.MessageClientFactory;
import org.wei.messagedistributionservice.dao.Channel;
import org.wei.messagedistributionservice.dao.Group;
import org.wei.messagedistributionservice.dao.Message;
import org.wei.messagedistributionservice.dao.GroupRepository;
import org.wei.messagedistributionservice.repository.MessageRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class MessageProcessorService {
    private static final Logger logger = LoggerFactory.getLogger(MessageProcessorService.class);

    @Autowired
    private MessageQueueService messageQueueService;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private GroupRepository groupRepository;

    @PostConstruct
    public void init() {
        startMessageProcessingThread();
    }

    private void startMessageProcessingThread() {
        Thread processingThread = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    Message message = messageQueueService.dequeueMessage();
                    processMessage(message);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    logger.info("Message processing thread interrupted");
                    break;
                } catch (Exception e) {
                    logger.error("Error processing message", e);
                }
            }
        });
        processingThread.setDaemon(true);
        processingThread.start();
        logger.info("Message processing thread started");
    }

    private void processMessage(Message message) {
        try {
            logger.info("Processing message for group key: {}", message.getGroupKey());

            // Find group by groupKey with channels fetched
            Optional<Group> groupOpt = groupRepository.findByGroupKeyWithChannels(message.getGroupKey());
            if (!groupOpt.isPresent()) {
                logger.warn("Group not found for key: {}", message.getGroupKey());
                message.setStatus("FAILED");
                messageRepository.save(message);
                return;
            }

            Group group = groupOpt.get();
            Set<Channel> channels = group.getChannels();

            if (channels.isEmpty()) {
                logger.warn("No channels found for group: {}", group.getName());
                message.setStatus("FAILED");
                messageRepository.save(message);
                return;
            }

            // Send message to all channels (in a real implementation, this would actually send the messages)
            for (Channel channel : channels) {
                sendMessageToChannel(channel, message.getContent());
            }

            // Update message status
            message.setStatus("SENT");
            message.setSentAt(LocalDateTime.now());
            messageRepository.save(message);

            logger.info("Message processed successfully for group: {}", group.getName());
        } catch (Exception e) {
            logger.error("Error processing message ID: " + message.getId(), e);
            message.setStatus("FAILED");
            messageRepository.save(message);
        }
    }

    private void sendMessageToChannel(Channel channel, String content) {
        try {
            // 使用工厂方法获取客户端实例（支持缓存）
            MessageClient client = MessageClientFactory.getClient(channel);

            // 发送消息
            client.sendMessage(content);

            logger.info("Successfully sent message to channel: {} (Type: {})",
                channel.getName(), channel.getType());
        } catch (Exception e) {
            logger.error("Failed to send message to channel: {} (Type: {})",
                channel.getName(), channel.getType(), e);
        }
    }

    // Process pending messages from database (in case of application restart)
    @Scheduled(fixedDelay = 30000) // Run every 30 seconds
    public void processPendingMessages() {
        List<Message> pendingMessages = messageRepository.findByStatusOrderByCreatedAtAsc("PENDING");
        for (Message message : pendingMessages) {
            messageQueueService.enqueueMessage(message);
        }
        if (!pendingMessages.isEmpty()) {
            logger.info("Enqueued {} pending messages", pendingMessages.size());
        }
    }
}
