package com.viraj.pubsubsystem.model;

import java.time.Instant;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents a message in the pub/sub system.
 */
@Data
@NoArgsConstructor
public class Message {
    private String id;
    private Object payload;
    private String timestamp;

    public Message(String id, Object payload) {
        this.id = id;
        this.payload = payload;
        this.timestamp = Instant.now().toString();
    }

    /**
     * Sets the timestamp to current time if not already set.
     */
    public void ensureTimestamp() {
        if (this.timestamp == null) {
            this.timestamp = Instant.now().toString();
        }
    }
}
