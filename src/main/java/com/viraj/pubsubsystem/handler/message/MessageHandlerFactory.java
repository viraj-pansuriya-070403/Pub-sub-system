package com.viraj.pubsubsystem.handler.message;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

/**
 * Factory for creating and managing message handlers.
 * Implements Factory pattern with singleton handler instances.
 */
@Slf4j
@Component
public class MessageHandlerFactory {
    
    private final Map<String, MessageHandler> handlers = new HashMap<>();

    /**
     * Constructor that registers all message handlers.
     * Handlers are created once and reused (singleton pattern).
     *
     * @param messageHandlers list of all message handler beans
     */
    public MessageHandlerFactory(List<MessageHandler> messageHandlers) {
        messageHandlers.forEach(handler -> {
            handlers.put(handler.getMessageType(), handler);
            log.info("Registered message handler: {} -> {}", 
                    handler.getMessageType(), handler.getClass().getSimpleName());
        });
    }

    /**
     * Gets a handler for the specified message type.
     *
     * @param messageType the message type (e.g., "subscribe", "publish")
     * @return the handler, or null if not found
     */
    public MessageHandler getHandler(String messageType) {
        return handlers.get(messageType);
    }

    /**
     * Checks if a handler exists for the message type.
     *
     * @param messageType the message type
     * @return true if handler exists
     */
    public boolean hasHandler(String messageType) {
        return handlers.containsKey(messageType);
    }

    /**
     * Gets all registered message types.
     *
     * @return set of message types
     */
    public java.util.Set<String> getSupportedMessageTypes() {
        return handlers.keySet();
    }
}
