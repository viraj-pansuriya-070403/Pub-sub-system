package com.viraj.pubsubsystem.handler.message;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

import com.viraj.pubsubsystem.model.websocket.ClientMessage;
import com.viraj.pubsubsystem.model.websocket.ServerMessage;
import com.viraj.pubsubsystem.service.IPubSubService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Handles publish messages from clients.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PublishMessageHandler implements MessageHandler {
    
    private final IPubSubService pubSubService;

    @Override
    public void handle(WebSocketSession session, ClientMessage message) throws Exception {
        // Validate required fields
        if (message.getTopic() == null || message.getMessage() == null) {
            log.warn("Publish validation failed: missing topic or message");
            pubSubService.sendMessage(session, 
                ServerMessage.error(message.getRequestId(), "BAD_REQUEST", "topic and message are required"));
            return;
        }
        
        if (message.getMessage().getId() == null) {
            log.warn("Publish validation failed: missing message.id");
            pubSubService.sendMessage(session, 
                ServerMessage.error(message.getRequestId(), "BAD_REQUEST", "message.id is required"));
            return;
        }
        
        try {
            pubSubService.publish(message.getTopic(), message.getMessage());
            pubSubService.sendMessage(session, ServerMessage.ack(message.getRequestId(), message.getTopic()));
            log.info("Publish successful: topic={}, messageId={}", 
                    message.getTopic(), message.getMessage().getId());
            
        } catch (IllegalArgumentException e) {
            log.warn("Publish failed - topic not found: {}", message.getTopic());
            pubSubService.sendMessage(session, 
                ServerMessage.error(message.getRequestId(), "TOPIC_NOT_FOUND", "Topic '" + message.getTopic() + "' not found"));
        }
    }

    @Override
    public String getMessageType() {
        return "publish";
    }
}
