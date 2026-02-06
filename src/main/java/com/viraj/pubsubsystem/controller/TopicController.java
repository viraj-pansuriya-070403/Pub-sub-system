package com.viraj.pubsubsystem.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.viraj.pubsubsystem.service.ITopicService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * REST controller for topic management operations.
 * Provides endpoints for creating, deleting, listing topics and system health.
 */
@Slf4j
@RestController
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class TopicController {

    private final ITopicService topicService;

    /**
     * Creates a new topic.
     *
     * @param request map containing topic name
     * @return 201 if created, 409 if already exists, 400 if invalid
     */
    @PostMapping("/topics")
    public ResponseEntity<Map<String, String>> createTopic(@RequestBody Map<String, String> request) {
        String name = request.get("name");
        
        if (name == null || name.trim().isEmpty()) {
            log.warn("Create topic failed: empty or null name");
            Map<String, String> error = new HashMap<>();
            error.put("error", "Topic name is required");
            return ResponseEntity.badRequest().body(error);
        }

        boolean created = topicService.createTopic(name);
        Map<String, String> response = new HashMap<>();

        if (created) {
            response.put("status", "created");
            response.put("topic", name);
            log.info("Topic created successfully: {}", name);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } else {
            response.put("status", "conflict");
            response.put("topic", name);
            response.put("message", "Topic already exists");
            log.warn("Topic creation failed - already exists: {}", name);
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }
    }

    /**
     * Deletes a topic by name.
     *
     * @param name the topic name
     * @return 200 if deleted, 404 if not found
     */
    @DeleteMapping("/topics/{name}")
    public ResponseEntity<Map<String, String>> deleteTopic(@PathVariable String name) {
        boolean deleted = topicService.deleteTopic(name);
        Map<String, String> response = new HashMap<>();

        if (deleted) {
            response.put("status", "deleted");
            response.put("topic", name);
            log.info("Topic deleted successfully: {}", name);
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "not_found");
            response.put("topic", name);
            log.warn("Topic deletion failed - not found: {}", name);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }

    /**
     * Lists all topics with subscriber counts.
     *
     * @return list of topics
     */
    @GetMapping("/topics")
    public ResponseEntity<Map<String, List<Map<String, Object>>>> listTopics() {
        List<Map<String, Object>> topics = topicService.listTopics();
        Map<String, List<Map<String, Object>>> response = new HashMap<>();
        response.put("topics", topics);
        log.debug("Listed {} topics", topics.size());
        return ResponseEntity.ok(response);
    }

    /**
     * Gets system health information.
     *
     * @return health metrics
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> health = topicService.getHealth();
        log.debug("Health check: {}", health);
        return ResponseEntity.ok(health);
    }

    /**
     * Gets statistics for all topics.
     *
     * @return topic statistics
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> stats() {
        Map<String, Object> stats = topicService.getStats();
        log.debug("Stats requested");
        return ResponseEntity.ok(stats);
    }
}
