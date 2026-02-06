package com.viraj.pubsubsystem.handler;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.viraj.pubsubsystem.handler.message.MessageHandler;
import com.viraj.pubsubsystem.handler.message.MessageHandlerFactory;
import com.viraj.pubsubsystem.model.websocket.ClientMessage;
import com.viraj.pubsubsystem.model.websocket.ServerMessage;
import com.viraj.pubsubsystem.service.IPubSubService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * WebSocket handler for pub/sub operations.
 * Delegates message handling to specific handlers via factory pattern.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PubSubWebSocketHandler extends TextWebSocketHandler {

    private final IPubSubService pubSubService;
    private final MessageHandlerFactory handlerFactory;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        log.info("WebSocket connection established: {}", session.getId());
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        try {
            String payload = message.getPayload();
            log.debug("Received message from {}: {}", session.getId(), payload);
            
            ClientMessage clientMessage = objectMapper.readValue(payload, ClientMessage.class);
            String messageType = clientMessage.getType();

            // Get handler from factory
            MessageHandler handler = handlerFactory.getHandler(messageType);
            
            if (handler != null) {
                handler.handle(session, clientMessage);
            } else {
                log.warn("Unknown message type: {}", messageType);
                sendError(session, clientMessage.getRequestId(), "BAD_REQUEST", 
                         "Unknown message type: " + messageType);
            }
            
        } catch (Exception e) {
            log.error("Error processing message: {}", e.getMessage(), e);
            sendError(session, null, "INTERNAL", "Failed to process message: " + e.getMessage());
        }
    }

    private void sendError(WebSocketSession session, String requestId, String code, String message) throws Exception {
        pubSubService.sendMessage(session, ServerMessage.error(requestId, code, message));
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        log.info("WebSocket connection closed: {} (status: {})", session.getId(), status);
        pubSubService.removeSession(session);
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        log.error("WebSocket transport error for session {}: {}", session.getId(), exception.getMessage(), exception);
        pubSubService.removeSession(session);
    }
}
