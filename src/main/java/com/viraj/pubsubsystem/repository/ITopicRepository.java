package com.viraj.pubsubsystem.repository;

import java.util.Collection;
import java.util.Optional;

import com.viraj.pubsubsystem.model.Topic;

/**
 * Repository interface for topic storage operations.
 * Provides abstraction over the underlying storage mechanism.
 */
public interface ITopicRepository {
    
    /**
     * Saves a topic to the repository.
     *
     * @param topic the topic to save
     * @return the saved topic
     */
    Topic save(Topic topic);
    
    /**
     * Finds a topic by name.
     *
     * @param name the topic name
     * @return Optional containing the topic if found
     */
    Optional<Topic> findByName(String name);
    
    /**
     * Checks if a topic exists by name.
     *
     * @param name the topic name
     * @return true if topic exists
     */
    boolean existsByName(String name);
    
    /**
     * Deletes a topic by name.
     *
     * @param name the topic name
     * @return true if deleted, false if not found
     */
    boolean deleteByName(String name);
    
    /**
     * Retrieves all topics.
     *
     * @return collection of all topics
     */
    Collection<Topic> findAll();
    
    /**
     * Counts the total number of topics.
     *
     * @return topic count
     */
    long count();
    
    /**
     * Deletes all topics.
     */
    void deleteAll();
}
