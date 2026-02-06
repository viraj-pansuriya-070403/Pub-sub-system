package com.viraj.pubsubsystem.service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.viraj.pubsubsystem.model.Topic;
import com.viraj.pubsubsystem.repository.ITopicRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Implementation of topic management service.
 * Provides thread-safe operations for creating, deleting, and querying topics.
 * Uses repository pattern for storage abstraction.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TopicService implements ITopicService {
    
    private final ITopicRepository topicRepository;
    private final long startTime = System.currentTimeMillis();

    @Override
    public boolean createTopic(String name) {
        if (topicRepository.existsByName(name)) {
            log.warn("Attempted to create duplicate topic: {}", name);
            return false;
        }
        Topic topic = new Topic(name);
        topicRepository.save(topic);
        log.info("Topic created: {}", name);
        return true;
    }

    @Override
    public boolean deleteTopic(String name) {
        Optional<Topic> topic = topicRepository.findByName(name);
        if (topic.isPresent()) {
            boolean deleted = topicRepository.deleteByName(name);
            if (deleted) {
                log.info("Topic deleted: {} (had {} subscribers)", name, topic.get().getSubscriberCount());
                return true;
            }
        }
        log.warn("Attempted to delete non-existent topic: {}", name);
        return false;
    }

    @Override
    public Topic getTopic(String name) {
        return topicRepository.findByName(name).orElse(null);
    }

    @Override
    public boolean topicExists(String name) {
        return topicRepository.existsByName(name);
    }

    @Override
    public List<Map<String, Object>> listTopics() {
        List<Map<String, Object>> result = new ArrayList<>();
        topicRepository.findAll().forEach(topic -> {
            Map<String, Object> topicInfo = new HashMap<>();
            topicInfo.put("name", topic.getName());
            topicInfo.put("subscribers", topic.getSubscriberCount());
            result.add(topicInfo);
        });
        return result;
    }

    @Override
    public Map<String, Object> getHealth() {
        long uptimeSec = (System.currentTimeMillis() - startTime) / 1000;
        int totalSubscribers = topicRepository.findAll().stream()
                .mapToInt(Topic::getSubscriberCount)
                .sum();

        Map<String, Object> health = new HashMap<>();
        health.put("uptime_sec", uptimeSec);
        health.put("topics", topicRepository.count());
        health.put("subscribers", totalSubscribers);
        return health;
    }

    @Override
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        Map<String, Object> topicStats = new HashMap<>();

        topicRepository.findAll().forEach(topic -> {
            Map<String, Object> topicInfo = new HashMap<>();
            topicInfo.put("messages", topic.getMessageCount());
            topicInfo.put("subscribers", topic.getSubscriberCount());
            topicStats.put(topic.getName(), topicInfo);
        });

        stats.put("topics", topicStats);
        return stats;
    }

    @Override
    public Collection<Topic> getAllTopics() {
        return topicRepository.findAll();
    }
}
