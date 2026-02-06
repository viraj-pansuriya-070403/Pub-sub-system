package com.viraj.pubsubsystem.model.websocket;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.viraj.pubsubsystem.model.Message;

import lombok.Data;

/**
 * Represents a message from client to server via WebSocket.
 * Supports subscribe, unsubscribe, publish, and ping operations.
 */
@Data
public class ClientMessage {
    private String type; // subscribe, unsubscribe, publish, ping
    private String topic;
    private Message message;
    
    @JsonProperty("client_id")
    private String clientId;
    
    @JsonProperty("last_n")
    private Integer lastN;
    
    @JsonProperty("request_id")
    private String requestId;
}
