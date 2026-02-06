# API Guide - Postman Collection

Complete API reference with examples for testing with Postman, curl, or any HTTP client.

**🌐 Live API:** [https://pub-sub-system.onrender.com](https://pub-sub-system.onrender.com)

---

## Base URLs

**Live (Production):**
```
https://pub-sub-system.onrender.com
```

**Local (Development):**
```
http://localhost:8080
```

**Note:** Use the live URL to test without installing anything!

---

## 📋 Table of Contents

1. [REST API Endpoints](#rest-api-endpoints)
2. [WebSocket API](#websocket-api)
3. [Error Codes](#error-codes)
4. [Postman Collection](#postman-collection)

---

## REST API Endpoints

### 1. Create Topic

**Endpoint:** `POST /topics`

**Request Body:**
```json
{
  "name": "orders"
}
```

**Success Response (201 Created):**
```json
{
  "topic": "orders",
  "status": "created"
}
```

**Error Response (409 Conflict):**
```json
{
  "topic": "orders",
  "message": "Topic already exists",
  "status": "conflict"
}
```

**Error Response (400 Bad Request):**
```json
{
  "error": "Topic name is required"
}
```

**cURL Example:**
```bash
# Local
curl -X POST http://localhost:8080/topics \
  -H "Content-Type: application/json" \
  -d '{"name": "orders"}'

# Live
curl -X POST https://pub-sub-system.onrender.com/topics \
  -H "Content-Type: application/json" \
  -d '{"name": "orders"}'
```

---

### 2. List Topics

**Endpoint:** `GET /topics`

**Success Response (200 OK):**
```json
{
  "topics": [
    {
      "name": "orders",
      "subscribers": 3
    },
    {
      "name": "notifications",
      "subscribers": 1
    }
  ]
}
```

**cURL Example:**
```bash
curl http://localhost:8080/topics
```

---

### 3. Delete Topic

**Endpoint:** `DELETE /topics/{name}`

**Success Response (200 OK):**
```json
{
  "topic": "orders",
  "status": "deleted"
}
```

**Error Response (404 Not Found):**
```json
{
  "topic": "orders",
  "status": "not_found"
}
```

**cURL Example:**
```bash
curl -X DELETE http://localhost:8080/topics/orders
```

---

### 4. Health Check

**Endpoint:** `GET /health`

**Success Response (200 OK):**
```json
{
  "uptime_sec": 123,
  "topics": 2,
  "subscribers": 4
}
```

**cURL Example:**
```bash
curl http://localhost:8080/health
```

---

### 5. Statistics

**Endpoint:** `GET /stats`

**Success Response (200 OK):**
```json
{
  "topics": {
    "orders": {
      "messages": 42,
      "subscribers": 3
    },
    "notifications": {
      "messages": 15,
      "subscribers": 1
    }
  }
}
```

**cURL Example:**
```bash
curl http://localhost:8080/stats
```

---

## WebSocket API

### Connection

**Local URL:** `ws://localhost:8080/ws`  
**Live URL:** `wss://pub-sub-system.onrender.com/ws`

**Connect with wscat:**
```bash
# Local
npm install -g wscat
wscat -c ws://localhost:8080/ws

# Live
wscat -c wss://pub-sub-system.onrender.com/ws
```

---

### Client → Server Messages

#### 1. Subscribe

**Request:**
```json
{
  "type": "subscribe",
  "topic": "orders",
  "client_id": "client-1",
  "last_n": 5,
  "request_id": "req-123"
}
```

**Fields:**
- `type` (required): "subscribe"
- `topic` (required): Topic name
- `client_id` (required): Unique client identifier
- `last_n` (optional): Number of historical messages to replay
- `request_id` (optional): Request correlation ID

**Success Response:**
```json
{
  "type": "ack",
  "request_id": "req-123",
  "topic": "orders",
  "status": "ok",
  "ts": "2026-02-06T10:00:00Z"
}
```

**Error Response (Missing Fields):**
```json
{
  "type": "error",
  "error": {
    "code": "BAD_REQUEST",
    "message": "topic and client_id are required"
  },
  "ts": "2026-02-06T10:00:00Z",
  "request_id": "req-123"
}
```

**Error Response (Topic Not Found):**
```json
{
  "type": "error",
  "error": {
    "code": "TOPIC_NOT_FOUND",
    "message": "Topic 'orders' not found"
  },
  "ts": "2026-02-06T10:00:00Z",
  "request_id": "req-123"
}
```

---

#### 2. Unsubscribe

**Request:**
```json
{
  "type": "unsubscribe",
  "topic": "orders",
  "client_id": "client-1",
  "request_id": "req-124"
}
```

**Fields:**
- `type` (required): "unsubscribe"
- `topic` (required): Topic name
- `client_id` (required): Client identifier
- `request_id` (optional): Request correlation ID

**Success Response:**
```json
{
  "type": "ack",
  "request_id": "req-124",
  "topic": "orders",
  "status": "ok",
  "ts": "2026-02-06T10:01:00Z"
}
```

---

#### 3. Publish

**Request:**
```json
{
  "type": "publish",
  "topic": "orders",
  "message": {
    "id": "msg-550e8400",
    "payload": {
      "order_id": "ORD-123",
      "amount": 99.5,
      "currency": "USD"
    }
  },
  "request_id": "req-125"
}
```

**Fields:**
- `type` (required): "publish"
- `topic` (required): Topic name
- `message` (required): Message object
  - `id` (required): Unique message ID
  - `payload` (required): Message content (any JSON)
- `request_id` (optional): Request correlation ID

**Success Response:**
```json
{
  "type": "ack",
  "request_id": "req-125",
  "topic": "orders",
  "status": "ok",
  "ts": "2026-02-06T10:02:00Z"
}
```

**Error Response (Missing Message):**
```json
{
  "type": "error",
  "error": {
    "code": "BAD_REQUEST",
    "message": "topic and message are required"
  },
  "ts": "2026-02-06T10:02:00Z",
  "request_id": "req-125"
}
```

**Error Response (Missing Message ID):**
```json
{
  "type": "error",
  "error": {
    "code": "BAD_REQUEST",
    "message": "message.id is required"
  },
  "ts": "2026-02-06T10:02:00Z",
  "request_id": "req-125"
}
```

---

#### 4. Ping

**Request:**
```json
{
  "type": "ping",
  "request_id": "req-126"
}
```

**Fields:**
- `type` (required): "ping"
- `request_id` (optional): Request correlation ID

**Success Response:**
```json
{
  "type": "pong",
  "request_id": "req-126",
  "ts": "2026-02-06T10:03:00Z"
}
```

---

### Server → Client Messages

#### 1. Event (Published Message)

Sent to all subscribers when a message is published to a topic.

```json
{
  "type": "event",
  "topic": "orders",
  "message": {
    "id": "msg-550e8400",
    "payload": {
      "order_id": "ORD-123",
      "amount": 99.5,
      "currency": "USD"
    }
  },
  "ts": "2026-02-06T10:04:00Z"
}
```

---

#### 2. Info (Server Notification)

Server-initiated notifications.

**Heartbeat:**
```json
{
  "type": "info",
  "msg": "ping",
  "ts": "2026-02-06T10:05:00Z"
}
```

**Topic Deleted:**
```json
{
  "type": "info",
  "topic": "orders",
  "msg": "topic_deleted",
  "ts": "2026-02-06T10:06:00Z"
}
```

---

## Error Codes

| Code | Description | Example Message |
|------|-------------|-----------------|
| `BAD_REQUEST` | Invalid message format or missing required fields | "topic and client_id are required" |
| `TOPIC_NOT_FOUND` | Topic doesn't exist | "Topic 'orders' not found" |
| `INTERNAL` | Unexpected server error | Error details |

---

## Postman Collection

### Import into Postman

1. Create a new collection named "Pub/Sub System"
2. Add the following requests:

### REST API Requests

#### 1. Create Topic

- **Method:** POST
- **URL:** `http://localhost:8080/topics`
- **Headers:** `Content-Type: application/json`
- **Body (raw JSON):**
```json
{
  "name": "orders"
}
```

#### 2. List Topics

- **Method:** GET
- **URL:** `http://localhost:8080/topics`

#### 3. Delete Topic

- **Method:** DELETE
- **URL:** `http://localhost:8080/topics/orders`

#### 4. Health Check

- **Method:** GET
- **URL:** `http://localhost:8080/health`

#### 5. Statistics

- **Method:** GET
- **URL:** `http://localhost:8080/stats`

---

### WebSocket Testing in Postman

1. Create a new WebSocket request
2. **URL:** `ws://localhost:8080/ws`
3. Click "Connect"
4. Send messages in the message panel

**Example Messages to Send:**

**Subscribe:**
```json
{"type":"subscribe","topic":"orders","client_id":"postman-client","last_n":5}
```

**Publish:**
```json
{"type":"publish","topic":"orders","message":{"id":"msg-1","payload":{"order_id":"ORD-123","amount":99.5}}}
```

**Unsubscribe:**
```json
{"type":"unsubscribe","topic":"orders","client_id":"postman-client"}
```

**Ping:**
```json
{"type":"ping"}
```

---

## Complete Test Flow

### 1. Setup

```bash
# Create topics
curl -X POST http://localhost:8080/topics \
  -H "Content-Type: application/json" \
  -d '{"name": "orders"}'

curl -X POST http://localhost:8080/topics \
  -H "Content-Type: application/json" \
  -d '{"name": "notifications"}'
```

### 2. Verify Topics

```bash
curl http://localhost:8080/topics
```

### 3. WebSocket Subscribe (using wscat)

```bash
wscat -c ws://localhost:8080/ws

# Send subscribe message
> {"type":"subscribe","topic":"orders","client_id":"test-client"}

# You'll receive ack
< {"type":"ack","request_id":null,"topic":"orders","status":"ok","ts":"..."}
```

### 4. Publish Message (in another terminal)

```bash
wscat -c ws://localhost:8080/ws

# Send publish message
> {"type":"publish","topic":"orders","message":{"id":"msg-1","payload":{"order_id":"ORD-123"}}}

# You'll receive ack
< {"type":"ack","request_id":null,"topic":"orders","status":"ok","ts":"..."}
```

### 5. Subscriber Receives Event

In the first terminal (subscriber), you'll see:
```json
{
  "type": "event",
  "topic": "orders",
  "message": {
    "id": "msg-1",
    "payload": {
      "order_id": "ORD-123"
    }
  },
  "ts": "..."
}
```

### 6. Check Statistics

```bash
curl http://localhost:8080/stats
```

### 7. Cleanup

```bash
curl -X DELETE http://localhost:8080/topics/orders
curl -X DELETE http://localhost:8080/topics/notifications
```

---

## Testing Script

A complete test script is provided: `test-all-apis.sh`

```bash
./test-all-apis.sh
```

This will test all REST API endpoints and verify responses.

---

## Tips for Testing

### 1. Use Multiple Terminals

- Terminal 1: Run the application
- Terminal 2: Subscriber (wscat)
- Terminal 3: Publisher (wscat)
- Terminal 4: REST API calls (curl)

### 2. Test Message History

```bash
# Subscribe with last_n to get historical messages
{"type":"subscribe","topic":"orders","client_id":"client-2","last_n":10}
```

### 3. Test Error Cases

```bash
# Missing topic
{"type":"subscribe","client_id":"test"}

# Missing client_id
{"type":"subscribe","topic":"orders"}

# Topic not found
{"type":"subscribe","topic":"fake-topic","client_id":"test"}

# Missing message
{"type":"publish","topic":"orders"}

# Missing message.id
{"type":"publish","topic":"orders","message":{"payload":{"test":"data"}}}
```

### 4. Monitor Logs

```bash
# Watch application logs for debugging
tail -f logs/application.log
```

---

## Common Issues

### 1. Connection Refused

**Problem:** Cannot connect to WebSocket or REST API

**Solution:** Ensure application is running on port 8080
```bash
curl http://localhost:8080/health
```

### 2. Topic Not Found

**Problem:** Subscribe/publish to non-existent topic

**Solution:** Create topic first via REST API
```bash
curl -X POST http://localhost:8080/topics \
  -H "Content-Type: application/json" \
  -d '{"name": "your-topic"}'
```

### 3. WebSocket Disconnects

**Problem:** WebSocket connection closes unexpectedly

**Solution:** Check application logs for errors. Ensure messages are valid JSON.

---

## Performance Testing

### Load Testing with Apache Bench

```bash
# Test topic creation
ab -n 1000 -c 10 -p topic.json -T application/json \
  http://localhost:8080/topics

# topic.json content:
# {"name":"test-topic"}
```

### Concurrent Subscribers

Open multiple wscat connections and subscribe to the same topic to test fan-out.

---

**For more information, see [README.md](README.md) and [UI_GUIDE.md](UI_GUIDE.md)**
