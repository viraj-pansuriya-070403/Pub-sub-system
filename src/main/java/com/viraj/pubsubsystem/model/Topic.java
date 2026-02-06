package com.viraj.pubsubsystem.model;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.atomic.AtomicLong;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

/**
 * Represents a topic in the pub/sub system.
 * Maintains subscribers and message history with thread-safe operations.
 */
@Slf4j
@Getter
public class Topic {
    private static final int MAX_HISTORY_SIZE = 100;
    
    private final String name;
    private final List<Subscriber> subscribers;
    private final LinkedBlockingDeque<Message> messageHistory;
    private final AtomicLong messageCount;

    public Topic(String name) {
        this.name = name;
        this.subscribers = new CopyOnWriteArrayList<>();
        this.messageHistory = new LinkedBlockingDeque<>(MAX_HISTORY_SIZE);
        this.messageCount = new AtomicLong(0);
        log.debug("Topic '{}' created", name);
    }

    /**
     * Adds a subscriber to this topic.
     *
     * @param subscriber the subscriber to add
     */
    public void addSubscriber(Subscriber subscriber) {
        subscribers.add(subscriber);
        log.debug("Subscriber '{}' added to topic '{}'", subscriber.getClientId(), name);
    }

    /**
     * Removes a subscriber from this topic.
     *
     * @param subscriber the subscriber to remove
     */
    public void removeSubscriber(Subscriber subscriber) {
        boolean removed = subscribers.remove(subscriber);
        if (removed) {
            log.debug("Subscriber '{}' removed from topic '{}'", subscriber.getClientId(), name);
        }
    }

    /**
     * Adds a message to the topic's history.
     * If history is full, removes the oldest message.
     *
     * @param message the message to add
     */
    public void addMessage(Message message) {
        // Ensure message has timestamp
        if (message.getTimestamp() == null) {
            message.ensureTimestamp();
        }

        // Add to history (ring buffer behavior)
        if (messageHistory.size() >= MAX_HISTORY_SIZE) {
            Message removed = messageHistory.pollFirst();
            log.trace("Message history full for topic '{}', removed oldest message: {}", 
                     name, removed != null ? removed.getId() : "unknown");
        }
        messageHistory.offerLast(message);
        messageCount.incrementAndGet();
    }

    /**
     * Gets the last N messages from history.
     *
     * @param n number of messages to retrieve
     * @return list of messages (may be fewer than n if not enough history)
     */
    public List<Message> getLastNMessages(int n) {
        int size = messageHistory.size();
        int startIndex = Math.max(0, size - n);
        return messageHistory.stream()
                .skip(startIndex)
                .toList();
    }

    /**
     * Gets the total number of messages published to this topic.
     *
     * @return message count
     */
    public long getMessageCount() {
        return messageCount.get();
    }

    /**
     * Gets the current number of subscribers.
     *
     * @return subscriber count
     */
    public int getSubscriberCount() {
        return subscribers.size();
    }

    /**
     * Gets the current message history size.
     *
     * @return number of messages in history
     */
    public int getHistorySize() {
        return messageHistory.size();
    }
}
