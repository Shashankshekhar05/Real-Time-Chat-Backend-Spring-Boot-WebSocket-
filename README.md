# Real-Time Chat Backend (Spring Boot + WebSocket)

A production-ready one-to-one real-time chat backend built with Java Spring Boot, WebSocket (STOMP), JWT authentication, and MySQL.
Designed with clean architecture, stateless REST APIs, and secure WebSocket authentication.

## 🚀 Features

### Authentication & Security
- JWT-based user registration and login
- Stateless REST APIs secured with Spring Security
- BCrypt password hashing
- JWT validation for both REST APIs and WebSocket connections

### Real-Time Messaging
- One-to-one messaging using WebSocket + STOMP
- Secure WebSocket authentication via JWT on CONNECT
- Message echo to sender for UI confirmation
- Private user queues using `/user/queue/messages`

### User Presence
- Real-time online/offline user status
- Multi-session support (user can be connected from multiple devices)
- Presence events broadcast via `/topic/status`

### Persistence & History
- Messages persisted in MySQL
- Paginated chat history API
- Efficient indexed queries for chat retrieval

## 🛠 Technology Stack

| Category | Technology |
|----------|-----------|
| Language | Java 17+ (tested on Java 20) |
| Framework | Spring Boot 3.2.0 |
| Security | Spring Security + JWT (JJWT 0.11.5) |
| Real-Time | Spring WebSocket + STOMP |
| Database | MySQL 8.0+ |
| ORM | Spring Data JPA (Hibernate) |
| Build Tool | Maven |
| Testing | JUnit 5, Spring Boot Test |

## 📋 Prerequisites

- Java 17 or higher
- MySQL 8.0 or higher
- Maven 3.6+

## 🔧 Setup Instructions

### 1️⃣ Clone Repository
```bash
git clone <repository-url>
cd Real-Time-Socket-Based-Assignment
```

### 2️⃣ Configure Database

Create database (optional – auto-created if missing):
```sql
CREATE DATABASE chatdb;
```

Update `application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/chatdb?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=your_mysql_password
```

### 3️⃣ Configure JWT
```properties
jwt.secret=YourSecureRandom256BitSecretKey
jwt.expiration=86400000
```

⚠️ **For production, always use environment variables.**

### 4️⃣ Build & Run
```bash
mvn clean install
mvn spring-boot:run
```

Server starts at: **http://localhost:8080**

## 📡 REST API Endpoints

### 🔐 Authentication

#### Register
**POST** `/api/auth/register`
```json
{
  "username": "alice",
  "email": "alice@test.com",
  "password": "password123"
}
```

#### Login
**POST** `/api/auth/login`
```json
{
  "username": "alice",
  "password": "password123"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "userId": 1,
  "username": "alice",
  "email": "alice@test.com"
}
```

### 💬 Chat APIs

#### Get Chat History
**GET** `/api/messages/history/{otherUserId}?page=0&size=50`

**Headers:**
```
Authorization: Bearer <JWT>
```

Returns paginated messages between authenticated user and `{otherUserId}`.

#### Get Online Users
**GET** `/api/messages/online-users`

**Headers:**
```
Authorization: Bearer <JWT>
```

## 🔌 WebSocket Usage

### Connection

**Endpoint:** `ws://localhost:8080/ws`

Client connection (SockJS + STOMP):
```javascript
const socket = new SockJS('http://localhost:8080/ws');
const stompClient = Stomp.over(socket);

stompClient.connect(
  { Authorization: 'Bearer ' + jwtToken },
  () => console.log('Connected')
);
```

### Subscribe to Private Messages
```javascript
stompClient.subscribe('/user/queue/messages', (message) => {
  console.log(JSON.parse(message.body));
});
```

### Send Message
```javascript
stompClient.send('/app/chat.send', {}, JSON.stringify({
  receiverId: 2,
  content: "Hello!"
}));
```

### 👤 User Presence Events

**Subscribe:**
```javascript
stompClient.subscribe('/topic/status', (message) => {
  console.log(JSON.parse(message.body));
});
```

**Payload:**
```json
{
  "userId": 1,
  "username": "alice",
  "isOnline": true,
  "lastSeen": "2025-12-19T19:00:00"
}
```

## 📊 Database Schema (Simplified)

### Users
```sql
users(
  id BIGINT PK,
  username VARCHAR(50) UNIQUE,
  email VARCHAR(100) UNIQUE,
  password VARCHAR(255),
  created_at TIMESTAMP
)
```

### Messages
```sql
messages(
  id BIGINT PK,
  sender_id BIGINT,
  receiver_id BIGINT,
  content TEXT,
  timestamp TIMESTAMP
)
```

### User Sessions
```sql
user_sessions(
  id BIGINT PK,
  user_id BIGINT,
  session_id VARCHAR(255),
  connected_at TIMESTAMP,
  disconnected_at TIMESTAMP
)
```

## 🏗 Project Structure
```
com.chat
├── config        # Security & WebSocket config
├── controller    # REST & WebSocket controllers
├── dto           # Request/Response DTOs
├── model         # JPA entities
├── repository    # Spring Data JPA repositories
├── service       # Business logic
└── ChatApplication.java
```

## 🔐 Security Design

- REST APIs protected by JWT filter
- WebSocket authentication enforced on STOMP CONNECT
- No HTTP session storage (stateless REST)
- WebSocket sessions tracked separately for presence

## 🚀 Deployment Notes

For production:
- Use strong JWT secrets (env vars)
- Restrict CORS origins
- Enable HTTPS
- Use managed MySQL instance
- Disable SQL logging

**Example:**
```bash
export JWT_SECRET=strong_random_secret
export DB_PASSWORD=secure_password
```

## 🧪 Testing

- Unit tests for authentication and messaging services
- Uses Spring Boot Test + JUnit 5

**Run tests:**
```bash
mvn test
```

## 🧭 Future Enhancements

- Read receipts & delivery acknowledgements
- Group chats
- File & media sharing
- Typing indicators
- Rate limiting
- Push notifications
- End-to-end encryption

## 📄 License

Educational / assignment use.

## 👨‍💻 Author

Built as part of a Real-Time Socket-Based Assignment using Spring Boot and WebSocket.
