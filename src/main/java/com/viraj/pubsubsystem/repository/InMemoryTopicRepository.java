package com.viraj.pubsubsystem.repository;

import java.util.Collection;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.springframework.stereotype.Repository;

import com.viraj.pubsubsystem.model.Topic;

import lombok.extern.slf4j.Slf4j;

/**
 * In-memory implementation of topic repository.
 * Uses ConcurrentHashMap for thread-safe operations.
 */
@Slf4j
@Repository
public class InMemoryTopicRepository implements ITopicRepository {
    
    private final ConcurrentMap<String, Topic> topics = new ConcurrentHashMap<>();

    @Override
    public Topic save(Topic topic) {
        topics.put(topic.getName(), topic);
        log.debug("Topic saved to repository: {}", topic.getName());
        return topic;
    }

    @Override
    public Optional<Topic> findByName(String name) {
        return Optional.ofNullable(topics.get(name));
    }

    @Override
    public boolean existsByName(String name) {
        return topics.containsKey(name);
    }

    @Override
    public boolean deleteByName(String name) {
        Topic removed = topics.remove(name);
        if (removed != null) {
            log.debug("Topic deleted from repository: {}", name);
            return true;
        }
        return false;
    }

    @Override
    public Collection<Topic> findAll() {
        return topics.values();
    }

    @Override
    public long count() {
        return topics.size();
    }

    @Override
    public void deleteAll() {
        int size = topics.size();
        topics.clear();
        log.info("Deleted all {} topics from repository", size);
    }
}
