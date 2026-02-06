package com.viraj.pubsubsystem.handler.message;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

import com.viraj.pubsubsystem.model.websocket.ClientMessage;
import com.viraj.pubsubsystem.model.websocket.ServerMessage;
import com.viraj.pubsubsystem.service.IPubSubService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Handles subscribe messages from clients.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SubscribeMessageHandler implements MessageHandler {
    
    private final IPubSubService pubSubService;

    @Override
    public void handle(WebSocketSession session, ClientMessage message) throws Exception {
        // Validate required fields
        if (message.getTopic() == null || message.getClientId() == null) {
            log.warn("Subscribe validation failed: missing required fields");
            pubSubService.sendMessage(session, 
                ServerMessage.error(message.getRequestId(), "BAD_REQUEST", "topic and client_id are required"));
            return;
        }
        
        try {
            pubSubService.subscribe(
                    message.getTopic(),
                    message.getClientId(),
                    session,
                    message.getLastN()
            );

            pubSubService.sendMessage(session, ServerMessage.ack(message.getRequestId(), message.getTopic()));
            log.info("Subscribe successful: client={}, topic={}", message.getClientId(), message.getTopic());
            
        } catch (IllegalArgumentException e) {
            log.warn("Subscribe failed - topic not found: {}", message.getTopic());
            pubSubService.sendMessage(session, 
                ServerMessage.error(message.getRequestId(), "TOPIC_NOT_FOUND", "Topic '" + message.getTopic() + "' not found"));
        }
    }

    @Override
    public String getMessageType() {
        return "subscribe";
    }
}
