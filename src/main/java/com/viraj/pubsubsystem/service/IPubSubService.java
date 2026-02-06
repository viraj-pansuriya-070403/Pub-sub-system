package com.viraj.pubsubsystem.service;

import org.springframework.web.socket.WebSocketSession;

import com.viraj.pubsubsystem.model.Message;
import com.viraj.pubsubsystem.model.websocket.ServerMessage;

/**
 * Service interface for pub/sub operations.
 */
public interface IPubSubService {
    
    /**
     * Subscribes a client to a topic.
     *
     * @param topicName the topic name
     * @param clientId the client identifier
     * @param session the WebSocket session
     * @param lastN optional number of historical messages to replay
     * @throws IllegalArgumentException if topic not found
     * @throws Exception if subscription fails
     */
    void subscribe(String topicName, String clientId, WebSocketSession session, Integer lastN) throws Exception;
    
    /**
     * Unsubscribes a client from a topic.
     *
     * @param topicName the topic name
     * @param clientId the client identifier
     */
    void unsubscribe(String topicName, String clientId);
    
    /**
     * Publishes a message to a topic.
     *
     * @param topicName the topic name
     * @param message the message to publish
     * @throws IllegalArgumentException if topic not found
     * @throws Exception if publish fails
     */
    void publish(String topicName, Message message) throws Exception;
    
    /**
     * Sends a server message to a WebSocket session.
     *
     * @param session the WebSocket session
     * @param message the server message to send
     * @throws Exception if send fails
     */
    void sendMessage(WebSocketSession session, ServerMessage message) throws Exception;
    
    /**
     * Removes a WebSocket session and cleans up all subscriptions.
     *
     * @param session the WebSocket session to remove
     */
    void removeSession(WebSocketSession session);
}
