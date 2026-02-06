# In-Memory Pub/Sub System

A high-performance, thread-safe pub/sub system built with Java Spring Boot. Features WebSocket-based real-time messaging and REST API for topic management.

**🌐 Live Demo:** [https://pub-sub-system.onrender.com](https://pub-sub-system.onrender.com)

---

## 🚀 Features

- **WebSocket Pub/Sub**: Real-time publish/subscribe over WebSocket (`/ws`)
- **REST API**: Topic management (create, list, delete, health, stats)
- **Thread-Safe**: Concurrent operations with ConcurrentHashMap and CopyOnWriteArrayList
- **Message History**: Ring buffer storing last 100 messages per topic
- **Message Replay**: Subscribe with `last_n` to receive historical messages
- **Clean Architecture**: Repository, Service, and Handler layers with design patterns
- **Docker Support**: Multi-stage Dockerfile for containerized deployment
- **Web UI**: Interactive testing interface at `http://localhost:8080`

---

## 📋 Requirements

- Java 21+
- Maven 3.9+
- Docker (optional, for containerized deployment)

---

## 🏃 Quick Start

### Live Demo

**Try it now:** [https://pub-sub-system.onrender.com](https://pub-sub-system.onrender.com)

No installation needed! The application is deployed and ready to use.

**Quick Test:**
```bash
# Health check
curl https://pub-sub-system.onrender.com/health

# Create a topic
curl -X POST https://pub-sub-system.onrender.com/topics \
  -H "Content-Type: application/json" \
  -d '{"name": "demo"}'

# List topics
curl https://pub-sub-system.onrender.com/topics
```

### Option 1: Run Locally

```bash
# Build and run
./mvnw spring-boot:run

# Application starts on http://localhost:8080
```

### Option 2: Run with Docker

```bash
# Build Docker image
docker build -t pubsub-system .

# Run container
docker run -p 8080:8080 pubsub-system

# Access at http://localhost:8080
```

### Option 3: Build JAR and Run

```bash
# Build JAR
./mvnw clean package

# Run JAR
java -jar target/Pub-sub-system-0.0.1-SNAPSHOT.jar
```

---

## 🚀 Deployment

### Deploy to Render, Railway, or similar platforms

The Dockerfile is optimized for cloud deployment platforms. It uses Maven from the official Docker image (no local Maven wrapper needed).

**Steps:**
1. Push your code to GitHub
2. Connect your repository to the platform
3. The platform will automatically detect the Dockerfile
4. Deploy!

**Note:** The application runs on port 8080. Most platforms automatically map their external port to your app's port 8080.

---

## 📚 Documentation

- **[API_GUIDE.md](API_GUIDE.md)** - Complete API reference with Postman examples
- **[UI_GUIDE.md](UI_GUIDE.md)** - Web UI usage guide
- **[HELP.md](HELP.md)** - Spring Boot reference documentation

---

## 🔌 API Overview

**Live API Base URL:** `https://pub-sub-system.onrender.com`

### REST API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/topics` | Create a new topic |
| GET | `/topics` | List all topics |
| DELETE | `/topics/{name}` | Delete a topic |
| GET | `/health` | Health check |
| GET | `/stats` | Get statistics |

### WebSocket Endpoint

**Local URL:** `ws://localhost:8080/ws`  
**Live URL:** `wss://pub-sub-system.onrender.com/ws`

**Client → Server Messages:**
- `subscribe` - Subscribe to a topic
- `unsubscribe` - Unsubscribe from a topic
- `publish` - Publish a message to a topic
- `ping` - Ping the server

**Server → Client Messages:**
- `ack` - Acknowledgment of successful operation
- `event` - Published message delivered to subscriber
- `error` - Error response
- `pong` - Response to ping
- `info` - Server notifications

---

## 🧪 Testing

### Automated Tests

```bash
# Run REST API tests
./test-all-apis.sh
```

### Manual Testing

1. **Web UI**: Open `http://localhost:8080` in your browser
2. **Postman**: Import examples from `API_GUIDE.md`
3. **wscat**: 
   ```bash
   npm install -g wscat
   wscat -c ws://localhost:8080/ws
   ```

---

## 🏗️ Architecture

### Layers

```
┌─────────────────────────────────────┐
│   REST API / WebSocket Endpoints   │
└──────────────┬──────────────────────┘
               │
┌──────────────▼──────────────────────┐
│   Controllers / WebSocket Handler   │
└──────────────┬──────────────────────┘
               │
┌──────────────▼──────────────────────┐
│   Message Handler Factory           │
│   (Strategy + Factory Pattern)      │
└──────────────┬──────────────────────┘
               │
┌──────────────▼──────────────────────┐
│   Service Layer                     │
│   (Business Logic)                  │
└──────────────┬──────────────────────┘
               │
┌──────────────▼──────────────────────┐
│   Repository Layer                  │
│   (Data Access)                     │
└─────────────────────────────────────┘
```

### Design Patterns

- **Repository Pattern**: Abstraction over data storage
- **Strategy Pattern**: Message handlers for different message types
- **Factory Pattern**: Handler creation and management
- **Dependency Injection**: Spring-managed beans

---

## 🔒 Thread Safety

- `ConcurrentHashMap` for topic storage
- `CopyOnWriteArrayList` for subscriber lists
- `AtomicLong` for message counters
- Synchronized WebSocket session access

---

## 📊 Performance Characteristics

- **Message History**: Last 100 messages per topic (ring buffer)
- **Concurrent Operations**: Thread-safe for multiple publishers/subscribers
- **Memory Efficient**: In-memory storage with bounded data structures
- **Fast Delivery**: Direct synchronous message delivery via WebSocket

---

## 🐛 Error Codes

| Code | Description | Example |
|------|-------------|---------|
| `BAD_REQUEST` | Invalid message format or missing required fields | "topic and client_id are required" |
| `TOPIC_NOT_FOUND` | Topic doesn't exist | "Topic 'orders' not found" |
| `INTERNAL` | Unexpected server error | Error details |

---

## 📁 Project Structure

```
src/main/java/com/viraj/pubsubsystem/
├── PubSubSystemApplication.java
├── config/
│   └── WebSocketConfig.java
├── controller/
│   └── TopicController.java
├── handler/
│   ├── PubSubWebSocketHandler.java
│   └── message/
│       ├── MessageHandler.java
│       ├── MessageHandlerFactory.java
│       ├── SubscribeMessageHandler.java
│       ├── UnsubscribeMessageHandler.java
│       ├── PublishMessageHandler.java
│       └── PingMessageHandler.java
├── model/
│   ├── Message.java
│   ├── Subscriber.java
│   ├── Topic.java
│   └── websocket/
│       ├── ClientMessage.java
│       └── ServerMessage.java
├── repository/
│   ├── ITopicRepository.java
│   └── InMemoryTopicRepository.java
└── service/
    ├── ITopicService.java
    ├── TopicService.java
    ├── IPubSubService.java
    └── PubSubService.java
```

---

## 🔧 Configuration

**Application Properties** (`src/main/resources/application.properties`):

```properties
server.port=8080
spring.application.name=Pub-sub-system
logging.level.com.viraj.pubsubsystem=INFO
```

---

## 🎯 Design Decisions

### 1. In-Memory Storage
- No external dependencies (Redis, Kafka, RabbitMQ)
- Fast access with ConcurrentHashMap
- State is not persisted across restarts

### 2. Synchronous Message Delivery
- Direct WebSocket send (no queues)
- Simpler implementation
- Lower latency

### 3. Message History
- Ring buffer with last 100 messages
- Supports `last_n` replay on subscribe
- Bounded memory usage

### 4. Thread Safety
- ConcurrentHashMap for topics
- CopyOnWriteArrayList for subscribers
- Synchronized WebSocket operations

---

## 🚦 Health Check

```bash
curl http://localhost:8080/health
```

**Response:**
```json
{
  "uptime_sec": 123,
  "topics": 2,
  "subscribers": 4
}
```

---

## 📈 Statistics

```bash
curl http://localhost:8080/stats
```

**Response:**
```json
{
  "topics": {
    "orders": {
      "messages": 42,
      "subscribers": 3
    }
  }
}
```

---

## 🐳 Docker

### Build Image

```bash
docker build -t pubsub-system .
```

### Run Container

```bash
docker run -p 8080:8080 pubsub-system
```

### Health Check

The Docker image includes a health check that runs every 30 seconds:

```dockerfile
HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:8080/health || exit 1
```

### Dockerfile Details

The Dockerfile uses a **multi-stage build** for optimization:

1. **Build Stage**: Uses `maven:3.9-eclipse-temurin-21` image
   - Maven is included in the image (no local `mvnw` needed)
   - Downloads dependencies
   - Builds the JAR file

2. **Runtime Stage**: Uses `eclipse-temurin:21-jre-alpine`
   - Minimal Alpine Linux image
   - Installs `wget` for health checks
   - Only includes JRE (not full JDK)
   - Copies JAR from build stage
   - ~200MB final image size

**Health Check:**
- Checks `/health` endpoint every 30 seconds on port 8080
- Works with all deployment platforms

**Benefits:**
- ✅ Works on any platform (Render, Railway, Heroku, etc.)
- ✅ No need for local Maven wrapper files
- ✅ Optimized for size (Alpine Linux)
- ✅ Cached layers for faster rebuilds
- ✅ Dynamic port support with health check

---

## 🤝 Contributing

This is a coding assessment project. For production use, consider:

- Persistent storage (database)
- Authentication/authorization
- Rate limiting
- Metrics and monitoring
- Horizontal scaling
- Message persistence

---

## 📝 License

This project is created as a coding assessment.

---

## 👤 Author

Viraj Pansuriya

---

## 📞 Support

For issues or questions:
1. Check the [API_GUIDE.md](API_GUIDE.md) for API usage
2. Check the [UI_GUIDE.md](UI_GUIDE.md) for web UI usage
3. Review the logs for error messages

---

**Built with ❤️ using Java Spring Boot**
