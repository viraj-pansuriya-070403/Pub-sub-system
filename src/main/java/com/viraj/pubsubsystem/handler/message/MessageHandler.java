package com.viraj.pubsubsystem.handler.message;

import org.springframework.web.socket.WebSocketSession;

import com.viraj.pubsubsystem.model.websocket.ClientMessage;

/**
 * Interface for handling different types of WebSocket messages.
 * Implements Strategy pattern for message processing.
 */
public interface MessageHandler {
    
    /**
     * Handles a client message.
     *
     * @param session the WebSocket session
     * @param message the client message
     * @throws Exception if handling fails
     */
    void handle(WebSocketSession session, ClientMessage message) throws Exception;
    
    /**
     * Gets the message type this handler supports.
     *
     * @return the message type (e.g., "subscribe", "publish")
     */
    String getMessageType();
}
