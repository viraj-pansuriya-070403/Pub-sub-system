package com.viraj.pubsubsystem.handler.message;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

import com.viraj.pubsubsystem.model.websocket.ClientMessage;
import com.viraj.pubsubsystem.model.websocket.ServerMessage;
import com.viraj.pubsubsystem.service.IPubSubService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Handles ping messages from clients.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PingMessageHandler implements MessageHandler {
    
    private final IPubSubService pubSubService;

    @Override
    public void handle(WebSocketSession session, ClientMessage message) throws Exception {
        pubSubService.sendMessage(session, ServerMessage.pong(message.getRequestId()));
        log.debug("Pong sent for session: {}", session.getId());
    }

    @Override
    public String getMessageType() {
        return "ping";
    }
}
