package com.viraj.pubsubsystem.service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import com.viraj.pubsubsystem.model.Topic;

/**
 * Service interface for managing topics in the pub/sub system.
 */
public interface ITopicService {
    
    /**
     * Creates a new topic with the given name.
     *
     * @param name the topic name
     * @return true if created successfully, false if topic already exists
     */
    boolean createTopic(String name);
    
    /**
     * Deletes a topic by name.
     *
     * @param name the topic name
     * @return true if deleted successfully, false if topic doesn't exist
     */
    boolean deleteTopic(String name);
    
    /**
     * Retrieves a topic by name.
     *
     * @param name the topic name
     * @return the Topic object, or null if not found
     */
    Topic getTopic(String name);
    
    /**
     * Checks if a topic exists.
     *
     * @param name the topic name
     * @return true if topic exists, false otherwise
     */
    boolean topicExists(String name);
    
    /**
     * Lists all topics with their subscriber counts.
     *
     * @return list of topic information maps
     */
    List<Map<String, Object>> listTopics();
    
    /**
     * Gets system health information.
     *
     * @return health information map
     */
    Map<String, Object> getHealth();
    
    /**
     * Gets statistics for all topics.
     *
     * @return statistics map
     */
    Map<String, Object> getStats();
    
    /**
     * Gets all topics.
     *
     * @return collection of all topics
     */
    Collection<Topic> getAllTopics();
}
