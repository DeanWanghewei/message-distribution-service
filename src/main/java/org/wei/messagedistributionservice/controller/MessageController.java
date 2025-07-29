package org.wei.messagedistributionservice.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.wei.messagedistributionservice.dao.Message;
import org.wei.messagedistributionservice.repository.MessageRepository;
import org.wei.messagedistributionservice.service.MessageQueueService;

import java.util.Map;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private MessageQueueService messageQueueService;

    /**
     * 接收需要转发的消息
     * @param groupKey 群组key
     * @param payload 消息内容，包含markdown格式的内容
     * @return 响应结果
     */
    @PostMapping("/forward/{groupKey}")
    public ResponseEntity<?> forwardMessage(
            @PathVariable String groupKey,
            @RequestBody Map<String, String> payload) {
        
        try {
            // 获取消息内容
            String content = payload.get("content");
            if (content == null || content.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Message content is required");
            }

            // 创建消息记录
            Message message = new Message(groupKey, content);
            message = messageRepository.save(message);

            // 将消息放入队列
            messageQueueService.enqueueMessage(message);

            // 返回成功响应
            return ResponseEntity.ok().body(Map.of(
                "messageId", message.getId(),
                "status", "Message queued for delivery",
                "timestamp", message.getCreatedAt()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Failed to process message: " + e.getMessage());
        }
    }
}