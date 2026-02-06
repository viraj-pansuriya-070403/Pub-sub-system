package com.viraj.pubsubsystem.model.websocket;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.viraj.pubsubsystem.model.Message;

import lombok.Data;

/**
 * Represents a message from server to client via WebSocket.
 * Supports ack, event, error, pong, and info message types.
 * Null fields are excluded from JSON serialization.
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ServerMessage {
    private String type; // ack, event, error, pong, info
    
    @JsonProperty("request_id")
    private String requestId;
    
    private String topic;
    private Message message;
    private Map<String, String> error;
    private String status;
    private String msg;
    private String ts;

    public ServerMessage() {
        this.ts = Instant.now().toString();
    }

    /**
     * Creates an acknowledgment message.
     *
     * @param requestId the request ID to echo
     * @param topic the topic name
     * @return ServerMessage with type "ack"
     */
    public static ServerMessage ack(String requestId, String topic) {
        ServerMessage msg = new ServerMessage();
        msg.setType("ack");
        msg.setRequestId(requestId);
        msg.setTopic(topic);
        msg.setStatus("ok");
        return msg;
    }

    /**
     * Creates an event message for delivering published content.
     *
     * @param topic the topic name
     * @param message the message to deliver
     * @return ServerMessage with type "event"
     */
    public static ServerMessage event(String topic, Message message) {
        ServerMessage msg = new ServerMessage();
        msg.setType("event");
        msg.setTopic(topic);
        msg.setMessage(message);
        return msg;
    }

    /**
     * Creates an error message.
     *
     * @param requestId the request ID to echo
     * @param code the error code
     * @param errorMsg the error message
     * @return ServerMessage with type "error"
     */
    public static ServerMessage error(String requestId, String code, String errorMsg) {
        ServerMessage msg = new ServerMessage();
        msg.setType("error");
        msg.setRequestId(requestId);
        Map<String, String> errorMap = new HashMap<>();
        errorMap.put("code", code);
        errorMap.put("message", errorMsg);
        msg.setError(errorMap);
        return msg;
    }

    /**
     * Creates a pong message in response to ping.
     *
     * @param requestId the request ID to echo
     * @return ServerMessage with type "pong"
     */
    public static ServerMessage pong(String requestId) {
        ServerMessage msg = new ServerMessage();
        msg.setType("pong");
        msg.setRequestId(requestId);
        return msg;
    }

    /**
     * Creates an info message for server notifications.
     *
     * @param infoMsg the info message content
     * @return ServerMessage with type "info"
     */
    public static ServerMessage info(String infoMsg) {
        ServerMessage msg = new ServerMessage();
        msg.setType("info");
        msg.setMsg(infoMsg);
        return msg;
    }

    /**
     * Creates a topic deleted notification.
     *
     * @param topic the deleted topic name
     * @return ServerMessage with type "info"
     */
    public static ServerMessage topicDeleted(String topic) {
        ServerMessage msg = new ServerMessage();
        msg.setType("info");
        msg.setTopic(topic);
        msg.setMsg("topic_deleted");
        return msg;
    }
}
