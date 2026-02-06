# Web UI Guide

Interactive web interface for testing the Pub/Sub system.

**🌐 Live Demo:** [https://pub-sub-system.onrender.com](https://pub-sub-system.onrender.com)

---

## 🌐 Accessing the UI

**Live Demo:** [https://pub-sub-system.onrender.com](https://pub-sub-system.onrender.com)

**Local URL:** `http://localhost:8080`

The web UI is automatically available when the application is running.

**Try it now without installation!** Just open the live demo link above.

---

## 📋 Features

1. **Topic Management**
   - Create new topics
   - View existing topics
   - Delete topics

2. **WebSocket Operations**
   - Subscribe to topics
   - Publish messages
   - Unsubscribe from topics
   - Ping/Pong testing

3. **Real-time Updates**
   - Live message feed
   - Connection status
   - Error notifications

4. **Message History**
   - View received messages
   - Replay historical messages (last_n)

---

## 🎯 Getting Started

### 1. Start the Application

```bash
./mvnw spring-boot:run
```

Or with Docker:
```bash
docker run -p 8080:8080 pubsub-system
```

### 2. Open the UI

Navigate to `http://localhost:8080` in your web browser.

---

## 📖 UI Sections

### Connection Panel

**Location:** Top of the page

**Features:**
- **Connect Button**: Establishes WebSocket connection
- **Disconnect Button**: Closes WebSocket connection
- **Connection Status**: Shows current connection state
  - 🟢 Green: Connected
  - 🔴 Red: Disconnected
  - 🟡 Yellow: Connecting

**Usage:**
1. Click "Connect" to establish WebSocket connection
2. Wait for "Connected" status
3. You can now send/receive messages

---

### Topic Management

**Location:** Left panel

#### Create Topic

1. Enter topic name in the input field
2. Click "Create Topic" button
3. Topic appears in the topics list

**Example:**
- Topic name: `orders`
- Click "Create Topic"
- Success message: "Topic 'orders' created"

#### View Topics

- All topics are listed with subscriber count
- Format: `topic-name (X subscribers)`

#### Delete Topic

1. Find the topic in the list
2. Click the "Delete" button next to it
3. Confirm deletion

---

### Subscribe Panel

**Location:** Center-left panel

#### Subscribe to Topic

1. Select a topic from the dropdown
2. Enter your client ID (e.g., `client-1`)
3. (Optional) Enter number of historical messages to replay
4. Click "Subscribe" button

**Fields:**
- **Topic**: Select from existing topics
- **Client ID**: Your unique identifier (required)
- **Last N Messages**: Number of historical messages (0-100)

**Example:**
```
Topic: orders
Client ID: client-1
Last N: 5
```

#### Unsubscribe from Topic

1. Select the topic you're subscribed to
2. Enter your client ID
3. Click "Unsubscribe" button

---

### Publish Panel

**Location:** Center-right panel

#### Publish a Message

1. Select a topic from the dropdown
2. Enter a unique message ID
3. Enter your message payload (JSON format)
4. Click "Publish" button

**Fields:**
- **Topic**: Select from existing topics
- **Message ID**: Unique identifier (e.g., `msg-123`)
- **Payload**: JSON object with your data

**Example:**
```
Topic: orders
Message ID: msg-001
Payload:
{
  "order_id": "ORD-123",
  "amount": 99.5,
  "currency": "USD"
}
```

---

### Message Feed

**Location:** Right panel

**Features:**
- Real-time message display
- Color-coded message types:
  - 🟢 Green: Success (ack, pong)
  - 🔵 Blue: Events (published messages)
  - 🔴 Red: Errors
  - ⚪ Gray: Info messages

**Message Format:**
```
[10:30:45] ACK: Subscribe to 'orders' successful
[10:30:50] EVENT: Message received on 'orders'
[10:31:00] ERROR: Topic not found
```

---

## 🎮 Usage Scenarios

### Scenario 1: Basic Pub/Sub

**Goal:** Create a topic, subscribe, and publish a message

**Steps:**

1. **Create Topic**
   - Enter "orders" in topic name
   - Click "Create Topic"
   - ✅ Topic created

2. **Connect WebSocket**
   - Click "Connect" button
   - ✅ Status shows "Connected"

3. **Subscribe**
   - Select topic: "orders"
   - Enter client ID: "client-1"
   - Click "Subscribe"
   - ✅ See ACK message in feed

4. **Publish Message**
   - Select topic: "orders"
   - Message ID: "msg-1"
   - Payload: `{"order_id": "ORD-123"}`
   - Click "Publish"
   - ✅ See ACK and EVENT messages in feed

---

### Scenario 2: Multiple Subscribers

**Goal:** Test message fan-out to multiple subscribers

**Steps:**

1. **Open Multiple Browser Tabs**
   - Tab 1: `http://localhost:8080`
   - Tab 2: `http://localhost:8080`
   - Tab 3: `http://localhost:8080`

2. **Create Topic** (in Tab 1)
   - Topic: "notifications"

3. **Subscribe in Each Tab**
   - Tab 1: Subscribe as "client-1"
   - Tab 2: Subscribe as "client-2"
   - Tab 3: Subscribe as "client-3"

4. **Publish Message** (in any tab)
   - Topic: "notifications"
   - Message: `{"alert": "System update"}`

5. **Verify**
   - ✅ All tabs receive the message
   - ✅ Message appears in all feeds

---

### Scenario 3: Message History Replay

**Goal:** Subscribe and receive historical messages

**Steps:**

1. **Create Topic and Publish Messages**
   - Create topic "orders"
   - Publish 5 messages with different IDs

2. **Subscribe with History**
   - Topic: "orders"
   - Client ID: "late-subscriber"
   - Last N: 5
   - Click "Subscribe"

3. **Verify**
   - ✅ Receive ACK
   - ✅ Receive 5 historical EVENT messages
   - ✅ Receive new messages in real-time

---

### Scenario 4: Error Handling

**Goal:** Test error scenarios

**Steps:**

1. **Subscribe to Non-existent Topic**
   - Topic: "fake-topic" (don't create it)
   - Client ID: "test"
   - Click "Subscribe"
   - ✅ See error: "Topic 'fake-topic' not found"

2. **Publish Without Message ID**
   - Topic: "orders"
   - Leave Message ID empty
   - Click "Publish"
   - ✅ See error: "message.id is required"

3. **Subscribe Without Client ID**
   - Topic: "orders"
   - Leave Client ID empty
   - Click "Subscribe"
   - ✅ See error: "topic and client_id are required"

---

## 🎨 UI Elements

### Buttons

- **Create Topic**: Creates a new topic
- **Connect**: Establishes WebSocket connection
- **Disconnect**: Closes WebSocket connection
- **Subscribe**: Subscribes to a topic
- **Unsubscribe**: Unsubscribes from a topic
- **Publish**: Publishes a message
- **Ping**: Sends a ping to test connection
- **Clear Feed**: Clears the message feed
- **Delete** (next to topics): Deletes a topic

### Input Fields

- **Topic Name**: Name for new topic (alphanumeric, hyphens, underscores)
- **Client ID**: Your unique identifier (required for subscribe/unsubscribe)
- **Last N Messages**: Number of historical messages (0-100)
- **Message ID**: Unique identifier for message (required for publish)
- **Payload**: JSON object with message data

### Dropdowns

- **Topic Selection**: Choose from existing topics for subscribe/publish

---

## 💡 Tips

### 1. Connection Management

- Always connect before subscribing or publishing
- If connection drops, click "Connect" again
- Check connection status indicator

### 2. Topic Names

- Use descriptive names (e.g., "orders", "notifications")
- Avoid spaces (use hyphens or underscores)
- Keep names short and meaningful

### 3. Client IDs

- Use unique IDs for each client
- Format: `client-1`, `subscriber-a`, `user-123`
- Same client ID can subscribe to multiple topics

### 4. Message Payloads

- Must be valid JSON
- Can be any structure
- Examples:
  ```json
  {"order_id": "ORD-123"}
  {"user": "john", "action": "login"}
  {"temperature": 25.5, "unit": "celsius"}
  ```

### 5. Message Feed

- Scroll to see older messages
- Click "Clear Feed" to reset
- Messages are color-coded by type

---

## 🐛 Troubleshooting

### Connection Issues

**Problem:** Cannot connect to WebSocket

**Solutions:**
1. Check if application is running: `curl http://localhost:8080/health`
2. Refresh the page
3. Check browser console for errors (F12)
4. Try a different browser

---

### Topic Not Found

**Problem:** Error when subscribing/publishing

**Solutions:**
1. Create the topic first using "Create Topic"
2. Refresh topics list
3. Check topic name spelling

---

### Messages Not Received

**Problem:** Subscribed but not receiving messages

**Solutions:**
1. Verify you're subscribed (check for ACK message)
2. Ensure publisher is using the same topic name
3. Check connection status
4. Try reconnecting

---

### Invalid JSON Error

**Problem:** Error when publishing message

**Solutions:**
1. Validate JSON syntax (use online JSON validator)
2. Ensure proper quotes (double quotes, not single)
3. Example valid JSON: `{"key": "value"}`
4. Example invalid JSON: `{key: 'value'}`

---

## 🔍 Advanced Features

### 1. Multiple Topics

Subscribe to multiple topics simultaneously:
1. Subscribe to "orders" as "client-1"
2. Subscribe to "notifications" as "client-1"
3. Receive messages from both topics

### 2. Message History

Test different history sizes:
- `last_n: 0` - No history
- `last_n: 5` - Last 5 messages
- `last_n: 100` - Maximum (last 100 messages)

### 3. Ping/Pong

Test connection health:
1. Click "Ping" button
2. Receive "PONG" response
3. Check round-trip time in message feed

---

## 📊 Monitoring

### View Statistics

Open in new tab: `http://localhost:8080/stats`

Shows:
- Number of messages per topic
- Number of subscribers per topic

### Health Check

Open in new tab: `http://localhost:8080/health`

Shows:
- Application uptime
- Total topics
- Total subscribers

---

## 🎓 Learning Path

### Beginner

1. Create a topic
2. Connect WebSocket
3. Subscribe to topic
4. Publish a message
5. See the message in feed

### Intermediate

1. Create multiple topics
2. Subscribe to multiple topics
3. Publish to different topics
4. Test message history (last_n)
5. Handle errors gracefully

### Advanced

1. Open multiple browser tabs
2. Test message fan-out
3. Simulate slow consumers
4. Test concurrent publishers
5. Monitor statistics and health

---

## 📱 Browser Compatibility

**Supported Browsers:**
- ✅ Chrome 90+
- ✅ Firefox 88+
- ✅ Safari 14+
- ✅ Edge 90+

**Requirements:**
- WebSocket support
- JavaScript enabled
- Modern CSS support

---

## 🔐 Security Notes

**Development Mode:**
- No authentication required
- All clients can access all topics
- Suitable for testing only

**Production Considerations:**
- Add authentication (X-API-Key)
- Implement authorization
- Use WSS (WebSocket Secure)
- Add rate limiting

---

## 📞 Support

**Issues?**
1. Check browser console (F12)
2. Check application logs
3. Review [API_GUIDE.md](API_GUIDE.md)
4. Review [README.md](README.md)

---

**Happy Testing! 🚀**
