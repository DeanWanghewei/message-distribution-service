package org.wei.messagedistributionservice.service;

import org.springframework.stereotype.Service;
import org.wei.messagedistributionservice.dao.Message;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

@Service
public class MessageQueueService {
    private final BlockingQueue<Message> messageQueue = new LinkedBlockingQueue<>();

    public void enqueueMessage(Message message) {
        try {
            messageQueue.put(message);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Failed to enqueue message", e);
        }
    }

    public Message dequeueMessage() throws InterruptedException {
        return messageQueue.take();
    }

    public int getQueueSize() {
        return messageQueue.size();
    }
}