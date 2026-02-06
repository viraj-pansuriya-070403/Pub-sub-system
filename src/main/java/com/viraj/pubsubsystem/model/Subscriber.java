package com.viraj.pubsubsystem.model;

import org.springframework.web.socket.WebSocketSession;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Represents a subscriber in the pub/sub system.
 * Messages are sent directly via WebSocket session (synchronous delivery).
 */
@Getter
@RequiredArgsConstructor
public class Subscriber {
    private final String clientId;
    private final WebSocketSession session;
}
