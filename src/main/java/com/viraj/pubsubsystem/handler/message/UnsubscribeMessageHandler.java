package com.viraj.pubsubsystem.handler.message;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

import com.viraj.pubsubsystem.model.websocket.ClientMessage;
import com.viraj.pubsubsystem.model.websocket.ServerMessage;
import com.viraj.pubsubsystem.service.IPubSubService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Handles unsubscribe messages from clients.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UnsubscribeMessageHandler implements MessageHandler {
    
    private final IPubSubService pubSubService;

    @Override
    public void handle(WebSocketSession session, ClientMessage message) throws Exception {
        // Validate required fields
        if (message.getTopic() == null || message.getClientId() == null) {
            log.warn("Unsubscribe validation failed: missing required fields");
            pubSubService.sendMessage(session, 
                ServerMessage.error(message.getRequestId(), "BAD_REQUEST", "topic and client_id are required"));
            return;
        }
        
        try {
            pubSubService.unsubscribe(message.getTopic(), message.getClientId());
            pubSubService.sendMessage(session, ServerMessage.ack(message.getRequestId(), message.getTopic()));
            log.info("Unsubscribe successful: client={}, topic={}", message.getClientId(), message.getTopic());
            
        } catch (Exception e) {
            log.error("Unsubscribe error: {}", e.getMessage(), e);
            pubSubService.sendMessage(session, 
                ServerMessage.error(message.getRequestId(), "INTERNAL", e.getMessage()));
        }
    }

    @Override
    public String getMessageType() {
        return "unsubscribe";
    }
}
