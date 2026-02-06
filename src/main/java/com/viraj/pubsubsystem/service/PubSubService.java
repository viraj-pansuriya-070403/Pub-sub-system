package com.viraj.pubsubsystem.service;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.viraj.pubsubsystem.model.Message;
import com.viraj.pubsubsystem.model.Subscriber;
import com.viraj.pubsubsystem.model.Topic;
import com.viraj.pubsubsystem.model.websocket.ServerMessage;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Implementation of pub/sub service.
 * Handles subscribe, unsubscribe, publish operations and message delivery.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PubSubService implements IPubSubService {
    
    private final ITopicService topicService;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Map<String, Map<String, Subscriber>> topicSubscribers = new ConcurrentHashMap<>();

    @Override
    public void subscribe(String topicName, String clientId, WebSocketSession session, Integer lastN) throws Exception {
        Topic topic = topicService.getTopic(topicName);
        if (topic == null) {
            log.warn("Subscribe failed: topic '{}' not found for client '{}'", topicName, clientId);
            throw new IllegalArgumentException("TOPIC_NOT_FOUND");
        }

        Subscriber subscriber = new Subscriber(clientId, session);
        topic.addSubscriber(subscriber);

        topicSubscribers.computeIfAbsent(topicName, k -> new ConcurrentHashMap<>())
                .put(clientId, subscriber);

        log.info("Client '{}' subscribed to topic '{}'", clientId, topicName);

        // Send historical messages if requested
        if (lastN != null && lastN > 0) {
            List<Message> history = topic.getLastNMessages(lastN);
            log.debug("Replaying {} historical messages to client '{}'", history.size(), clientId);
            for (Message msg : history) {
                sendMessage(session, ServerMessage.event(topicName, msg));
            }
        }
    }

    @Override
    public void unsubscribe(String topicName, String clientId) {
        Topic topic = topicService.getTopic(topicName);
        if (topic != null) {
            Map<String, Subscriber> subscribers = topicSubscribers.get(topicName);
            if (subscribers != null) {
                Subscriber subscriber = subscribers.remove(clientId);
                if (subscriber != null) {
                    topic.removeSubscriber(subscriber);
                    log.info("Client '{}' unsubscribed from topic '{}'", clientId, topicName);
                }
            }
        }
    }

    @Override
    public void publish(String topicName, Message message) throws Exception {
        Topic topic = topicService.getTopic(topicName);
        if (topic == null) {
            log.warn("Publish failed: topic '{}' not found", topicName);
            throw new IllegalArgumentException("TOPIC_NOT_FOUND");
        }

        // Add to history
        topic.addMessage(message);
        log.debug("Message '{}' published to topic '{}'", message.getId(), topicName);

        // Fan-out to all subscribers
        ServerMessage event = ServerMessage.event(topicName, message);
        int subscriberCount = topic.getSubscribers().size();
        int successCount = 0;

        for (Subscriber subscriber : topic.getSubscribers()) {
            try {
                sendMessage(subscriber.getSession(), event);
                successCount++;
            } catch (IOException e) {
                log.error("Failed to send message to subscriber '{}': {}", 
                         subscriber.getClientId(), e.getMessage());
            }
        }

        log.info("Message '{}' delivered to {}/{} subscribers on topic '{}'", 
                message.getId(), successCount, subscriberCount, topicName);
    }

    @Override
    public void sendMessage(WebSocketSession session, ServerMessage message) throws IOException {
        if (session == null || !session.isOpen()) {
            log.warn("Cannot send message: session is null or closed");
            return;
        }

        String json = objectMapper.writeValueAsString(message);
        synchronized (session) {
            session.sendMessage(new TextMessage(json));
        }
    }

    @Override
    public void removeSession(WebSocketSession session) {
        String sessionId = session.getId();
        log.debug("Removing session: {}", sessionId);

        int removedCount = 0;
        // Remove subscriber from all topics
        topicSubscribers.forEach((topicName, subscribers) -> {
            subscribers.entrySet().removeIf(entry -> {
                Subscriber sub = entry.getValue();
                if (sub.getSession().getId().equals(sessionId)) {
                    Topic topic = topicService.getTopic(topicName);
                    if (topic != null) {
                        topic.removeSubscriber(sub);
                    }
                    log.info("Removed client '{}' from topic '{}' due to session close", 
                            sub.getClientId(), topicName);
                    return true;
                }
                return false;
            });
        });

        log.info("Session {} removed, cleaned up {} subscriptions", sessionId, removedCount);
    }
}
