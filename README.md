# LinkedIn Clone — Microservices Backend

A professional networking platform backend inspired by LinkedIn, built as a distributed microservices system using Java and Spring Boot. The project implements user authentication, posts with image uploads, social connections with degree-based traversal, and event-driven notifications via Apache Kafka.

## Overview

This backend supports core LinkedIn-like functionality:

- **User registration and login** with JWT-based authentication
- **Post creation** with optional image uploads via Cloudinary
- **Like/unlike posts** with duplicate-like prevention
- **Connection management** — send, accept, reject connection requests
- **Degree-based connection queries** (1st, 2nd, 3rd degree) powered by Neo4j
- **Event-driven notifications** — users are notified about new posts from connections, post likes, and connection request activity

All client traffic enters through a **Spring Cloud Gateway** that validates JWTs and routes requests to downstream services discovered via **Eureka**.

## Architecture

```mermaid
graph TB
    Client["Client"]

    subgraph Infrastructure
        Gateway["API Gateway<br/>:8080"]
        Eureka["Discovery Server<br/>(Eureka) :8761"]
    end

    subgraph Services
        UserSvc["User Service<br/>:9020"]
        PostsSvc["Posts Service<br/>:9010"]
        ConnSvc["Connections Service<br/>:9030"]
        NotifSvc["Notification Service<br/>:9050"]
        UploadSvc["Uploader Service<br/>:9060"]
    end

    subgraph Data Stores
        UsersDB["MySQL<br/>users_db"]
        PostsDB["MySQL<br/>posts_db"]
        NotifDB["MySQL<br/>notifications_db"]
        Neo4j["Neo4j"]
        Cloudinary["Cloudinary"]
    end

    Kafka["Apache Kafka"]

    Client --> Gateway
    Gateway --> UserSvc
    Gateway --> PostsSvc
    Gateway --> ConnSvc

    Gateway -.->|service discovery| Eureka
    UserSvc -.->|registers| Eureka
    PostsSvc -.->|registers| Eureka
    ConnSvc -.->|registers| Eureka
    NotifSvc -.->|registers| Eureka
    UploadSvc -.->|registers| Eureka

    UserSvc --> UsersDB
    PostsSvc --> PostsDB
    ConnSvc --> Neo4j
    NotifSvc --> NotifDB

    PostsSvc -->|OpenFeign| UploadSvc
    PostsSvc -->|OpenFeign| ConnSvc
    NotifSvc -->|OpenFeign| ConnSvc
    UploadSvc --> Cloudinary

    UserSvc -->|produces| Kafka
    PostsSvc -->|produces| Kafka
    ConnSvc -->|produces & consumes| Kafka
    NotifSvc -->|consumes| Kafka
```

## Microservices

| Service | Port | Responsibility | Database / External |
|---|---|---|---|
| **Discovery Server** | 8761 | Eureka service registry | — |
| **API Gateway** | 8080 | Routing, JWT validation, user ID propagation | — |
| **User Service** | 9020 | Registration, login, JWT generation | MySQL (`users_db`) |
| **Posts Service** | 9010 | Create posts (with images), likes/unlikes | MySQL (`posts_db`) |
| **Connections Service** | 9030 | Connection requests, accept/reject, degree queries | Neo4j |
| **Notification Service** | 9050 | Consume Kafka events and persist notifications | MySQL (`notifications_db`) |
| **Uploader Service** | 9060 | File uploads to Cloudinary | Cloudinary (external) |

## Features

- **Authentication** — Sign up with bcrypt-hashed passwords, login returns a JWT access token
- **JWT Gateway Filter** — API Gateway validates `Bearer` tokens and forwards `X-User-Id` header to downstream services
- **Post Creation** — Multipart form data with optional image upload (routed to Uploader Service via OpenFeign)
- **Post Likes** — Like/unlike with duplicate prevention; emits Kafka event on like
- **Connection Requests** — Send, accept, reject with validation (self-request, duplicate, already-connected checks)
- **Degree-Based Connections** — 1st, 2nd, and 3rd degree connection queries via Cypher on Neo4j
- **Sent/Received Requests** — View pending outgoing and incoming connection requests
- **Event-Driven Notifications** — Kafka consumers create notification records for:
  - New post by a connection
  - Post liked
  - Connection request received
  - Connection request accepted
- **User Sync via Kafka** — When a user signs up, a `UserCreatedEvent` is published and consumed by Connections Service to create the corresponding Neo4j `User` node
- **Global Exception Handling** — `@RestControllerAdvice` with custom `ApiError` responses for `ResourceNotFoundException` and `BadRequestException`
- **Service Discovery** — All services register with Eureka; Gateway uses `lb://` URIs for load-balanced routing

## Tech Stack

| Category | Technology |
|---|---|
| Language | Java 25 |
| Framework | Spring Boot 4.1.0 |
| Cloud | Spring Cloud 2025.1.2 |
| API Gateway | Spring Cloud Gateway (WebFlux) |
| Service Discovery | Netflix Eureka |
| Inter-Service Calls | OpenFeign |
| Messaging | Apache Kafka |
| Relational DB | MySQL |
| Graph DB | Neo4j |
| File Storage | Cloudinary |
| JWT | JJWT 0.13.0 |
| Password Hashing | jBCrypt 0.4 |
| Object Mapping | ModelMapper 3.2.6 |
| Build Tool | Maven |
| Utilities | Lombok |

## Authentication & Security

The authentication flow works as follows:

1. **Registration** — Client sends `POST /api/v1/users/auth/signup` with name, email, password. Password is bcrypt-hashed and stored in MySQL. A `UserCreatedEvent` is published to Kafka.
2. **Login** — Client sends `POST /api/v1/users/auth/login` with email and password. On success, a JWT access token (100-minute expiry) is returned. The token's `sub` claim contains the user ID.
3. **Authenticated Requests** — Client includes the token as `Authorization: Bearer <token>`.
4. **Gateway Filter** — The `AuthenticationFilter` on the API Gateway extracts and validates the JWT. On success, it adds an `X-User-Id` header to the request before forwarding to downstream services.
5. **Downstream Consumption** — Posts Service and Connections Service use a `RequestInterceptor` (Spring MVC `HandlerInterceptor`) to read `X-User-Id` from the header and store it in a `ThreadLocal` via `AuthContextHolder`.

> [!WARNING]
> **Security Issues Found in Configuration Files:**
> - JWT secret key is hardcoded in `application.properties` (User Service) and `application.yml` (API Gateway)
> - MySQL credentials (`root` / `newpassword`) are hardcoded in multiple services
> - Neo4j credentials are hardcoded in Connections Service
> - Cloudinary API key and secret are hardcoded in Uploader Service's `application.yml`
>
> These should be moved to environment variables or a secrets manager before any public deployment.

**Note:** The User Service route in the API Gateway does **not** have the `AuthenticationFilter` applied, which allows unauthenticated access to `/auth/signup` and `/auth/login`. The Posts Service and Connections Service routes do require authentication.

## Communication

### Synchronous (OpenFeign)

| Caller | Target | Call |
|---|---|---|
| Posts Service | Uploader Service | Upload file (multipart) |
| Posts Service | Connections Service | Get first-degree connections for a user |
| Notification Service | Connections Service | Get first-degree connections (to fan out post notifications) |

### Asynchronous (Apache Kafka)

| Topic | Producer | Consumer | Purpose |
|---|---|---|---|
| `user-created-topic` | User Service | Connections Service | Sync new user as Neo4j node |
| `post-created-topic` | Posts Service | Notification Service | Notify connections about new post |
| `post-liked-topic` | Posts Service | Notification Service | Notify post owner about like |
| `connection-requested-topic` | Connections Service | Notification Service | Notify user of incoming request |
| `connection-accepted-topic` | Connections Service | Notification Service | Notify sender that request was accepted |

All topics are configured with 3 partitions and replication factor 1.

## Database Design

### MySQL

**User Service** (`users_db`)

| Table | Columns |
|---|---|
| `users` | `id` (PK, auto), `name`, `email` (unique), `password` |

**Posts Service** (`posts_db`)

| Table | Columns |
|---|---|
| `posts` | `post_id` (PK, auto), `content`, `user_id`, `created_at`, `image_url` |
| `post_like` | `id` (PK, auto), `post_id`, `user_id`, `created_at` |

**Notification Service** (`notifications_db`)

| Table | Columns |
|---|---|
| `notification` | `id` (PK, auto), `user_id`, `message`, `created_at` |

### Neo4j (Connections Service)

The Connections Service uses Neo4j to model the social graph. A graph database is a natural fit here because connection traversal queries (2nd and 3rd degree connections) require multi-hop relationship traversal — something that would require expensive recursive joins in a relational database but is handled efficiently by Neo4j's native graph storage.

**Node:** `User` — properties: `id`, `name`, `email`, `headline`, `location`

**Relationships:**
- `CONNECTED_TO` — bidirectional connection between two users (created on accept)
- `SENT_REQUEST` — directed edge from sender to receiver (deleted on accept/reject)

## API Documentation

### User Service (`/api/v1/users/auth`)

| Method | Endpoint | Description | Auth |
|---|---|---|---|
| `POST` | `/signup` | Register a new user | No |
| `POST` | `/login` | Login, returns JWT token | No |

### Posts Service (`/api/v1/posts`)

| Method | Endpoint | Description | Auth |
|---|---|---|---|
| `POST` | `/core` | Create a post (multipart: JSON + optional file) | Yes |
| `GET` | `/core/{post_id}` | Get a post by ID | Yes |
| `GET` | `/core/users/{userId}/allPosts` | Get all posts by a user | Yes |
| `POST` | `/likes/{postId}` | Like a post | Yes |
| `DELETE` | `/likes/{postId}` | Unlike a post | Yes |

### Connections Service (`/connections`)

| Method | Endpoint | Description | Auth |
|---|---|---|---|
| `GET` | `/core/{userId}/first-degree` | Get first-degree connections | Yes |
| `GET` | `/core/{userId}/second-degree` | Get second-degree connections | Yes |
| `GET` | `/core/{userId}/third-degree` | Get third-degree connections | Yes |
| `GET` | `/core/{userId}/request-sent` | Get all sent connection requests | Yes |
| `GET` | `/core/{userId}/request-received` | Get all received connection requests | Yes |
| `POST` | `/core/request/{userId}` | Send connection request to a user | Yes |
| `POST` | `/core/request/{senderId}/accept` | Accept a connection request | Yes |
| `POST` | `/core/request/{senderId}/reject` | Reject a connection request | Yes |

### Uploader Service (`/uploads`)

| Method | Endpoint | Description | Auth |
|---|---|---|---|
| `POST` | `/file` | Upload a file, returns Cloudinary URL | Internal (via Feign) |

> **Note:** The Notification Service is a pure Kafka consumer. It has no REST endpoints exposed — it listens to events and persists notifications to MySQL.

## Project Structure

```
linkedInProject/
├── APIGateway/
│   └── src/main/java/.../APIGateway/
│       ├── filters/AuthenticationFilter.java
│       ├── service/JwtService.java
│       └── ApiGatewayApplication.java
│
├── DiscoveryServer/
│   └── src/main/java/.../DiscoveryServer/
│       └── DiscoveryServerApplication.java
│
├── userService/
│   └── src/main/java/.../userService/
│       ├── controller/AuthController.java
│       ├── dto/{LoginRequestDto, SignUpRequestDto, UserDto}
│       ├── entity/User.java
│       ├── event/UserCreatedEvent.java
│       ├── exception/{ApiError, BadRequestException, GlobalExceptionHandler, ResourceNotFoundException}
│       ├── config/{AppConfig, KafkaConfig}
│       ├── repository/UserRepository.java
│       ├── service/{AuthService, JwtService, UserService}
│       └── utils/BCrypt.java
│
├── postsService/
│   └── src/main/java/.../postsService/
│       ├── auth/{AuthContextHolder, RequestInterceptor, WebConfig}
│       ├── client/{ConnectionsServiceClient, UploaderServiceClient}
│       ├── config/{AppConfig, KafkaConfig}
│       ├── controller/{PostController, PostLikeController}
│       ├── dto/{PostCreateRequestDto, PostCreateResponseDto, PostDto, PersonDto}
│       ├── entity/{Post, PostLike}
│       ├── event/{PostCreatedEvent, PostLikedEvent}
│       ├── exception/{ApiError, BadRequestException, GlobalExceptionHandler, ResourceNotFoundException}
│       ├── repository/{PostRepository, PostLikeRepository}
│       └── service/{PostService, PostLikeService}
│
├── ConnectionsService/
│   └── src/main/java/.../ConnectionsService/
│       ├── auth/{AuthContextHolder, RequestInterceptor, WebConfig}
│       ├── config/{AppConfig, KafkaConfig}
│       ├── controller/ConnectionsController.java
│       ├── dto/PersonDto.java
│       ├── entity/Person.java
│       ├── event/{ConnectionAcceptedEvent, ConnectionRequestedEvent, UserCreatedEvent}
│       ├── exception/{ApiError, BadRequestException, GlobalExceptionHandler, ResourceNotFoundException}
│       ├── repository/PersonRepository.java
│       └── service/{ConnectionsService, ConnectionsConsumer}
│
├── NotificationService/
│   └── src/main/java/.../NotificationService/
│       ├── client/ConnectionServiceClient.java
│       ├── dto/PersonDto.java
│       ├── entity/{Notification, NotificationConsumer}
│       ├── event/{ConnectionAcceptedEvent, ConnectionRequestedEvent, PostCreatedEvent, PostLikedEvent}
│       └── repository/NotificationRepository.java
│
└── UploaderService/
    └── src/main/java/.../UploaderService/
        ├── config/UploaderConfig.java
        ├── controller/UploaderController.java
        └── service/{CloudinaryUploaderService, UploaderService}
```

## Getting Started

### Prerequisites

- **Java 25** (or compatible JDK)
- **Maven** (each service has its own `mvnw` wrapper)
- **MySQL** running on `localhost:3306`
- **Neo4j** running on `localhost:7687`
- **Apache Kafka** with Zookeeper running on `localhost:9092`
- **Cloudinary account** (for file uploads)

### Database Setup

Create the following MySQL databases:

```sql
CREATE DATABASE users_db;
CREATE DATABASE posts_db;
CREATE DATABASE notifications_db;
```

Tables are auto-created by Hibernate (`ddl-auto=update`).

Neo4j does not require schema setup — nodes and relationships are created at runtime.

### Configuration

Before running, update the following in each service's `application.properties` / `application.yml`:

| Property | Service(s) | Description |
|---|---|---|
| `spring.datasource.username/password` | User, Posts, Notification | MySQL credentials |
| `spring.neo4j.authentication.username/password` | Connections | Neo4j credentials |
| `jwt.secretKey` | User Service, API Gateway | JWT signing key (must match) |
| `cloudinary.cloud-name/api-key/api-secret` | Uploader | Cloudinary credentials |
| `spring.kafka.bootstrap-servers` | User, Posts, Connections, Notification | Kafka broker address |

### Start Order

1. **Discovery Server** (Eureka must be up first)
2. **API Gateway**
3. **User Service**, **Posts Service**, **Connections Service**, **Uploader Service**, **Notification Service** (any order)

### Build & Run

Each service is an independent Spring Boot application with its own Maven wrapper:

```bash
# From each service directory, e.g.:
cd DiscoveryServer
./mvnw spring-boot:run

cd ../APIGateway
./mvnw spring-boot:run

cd ../userService
./mvnw spring-boot:run

# ... repeat for remaining services
```

On Windows, use `mvnw.cmd` instead of `./mvnw`.

## Example Request Flows

### 1. User Registration → Neo4j Sync

```
Client
  → POST /api/v1/users/auth/signup  {name, email, password}
  → API Gateway (no auth filter on this route)
  → User Service
     → Bcrypt hash password → save to MySQL (users_db)
     → Publish UserCreatedEvent to Kafka (user-created-topic)
  → Connections Service (Kafka consumer)
     → Create User node in Neo4j
  ← 201 Created with UserDto
```

### 2. Create Post with Image → Notify Connections

```
Client
  → POST /api/v1/posts/core  (multipart: JSON + image)
     Authorization: Bearer <jwt>
  → API Gateway
     → Validate JWT → inject X-User-Id header
  → Posts Service
     → Feign call to Uploader Service → upload to Cloudinary → get URL
     → Save post to MySQL (posts_db)
     → Publish PostCreatedEvent to Kafka (post-created-topic)
  → Notification Service (Kafka consumer)
     → Feign call to Connections Service → get first-degree connections
     → Create notification for each connected user in MySQL (notifications_db)
  ← 201 Created with {content, url}
```

### 3. Send Connection Request → Notify Receiver

```
Client
  → POST /connections/core/request/{receiverId}
     Authorization: Bearer <jwt>
  → API Gateway
     → Validate JWT → inject X-User-Id header
  → Connections Service
     → Validate: not self, not already connected, no duplicate request
     → Create SENT_REQUEST relationship in Neo4j
     → Publish ConnectionRequestedEvent to Kafka
  → Notification Service (Kafka consumer)
     → Create notification for receiver
  ← 200 OK
```

## Design Decisions

- **Microservices** — Each domain concern (users, posts, connections, notifications, uploads) is isolated into its own service with its own database, allowing independent development and deployment.

- **API Gateway (Spring Cloud Gateway)** — Provides a single entry point for clients. Handles JWT validation centrally so downstream services don't need their own Spring Security configuration — they just read the trusted `X-User-Id` header.

- **Neo4j for Connections** — Social connection queries like "find friends of friends of friends" require multi-hop graph traversal. Neo4j handles these with native Cypher queries (`MATCH (a)-[:CONNECTED_TO]-(b)-[:CONNECTED_TO]-(c)`) instead of expensive recursive SQL joins.

- **Apache Kafka** — Used to decouple services that don't need synchronous responses. User creation, post creation, likes, and connection events are published as Kafka events. The Notification Service consumes these asynchronously, so the primary request path isn't blocked by notification logic.

- **OpenFeign** — Used for synchronous inter-service calls where the response is needed immediately (e.g., uploading a file and getting the URL back, or fetching connections to fan out notifications).

- **Eureka Service Discovery** — Services register themselves and the API Gateway uses `lb://` URIs for client-side load balancing. This avoids hardcoding service URLs.

## Future Improvements

- [ ] **Docker Compose** — No containerization exists currently. Adding a `docker-compose.yml` for all services + MySQL + Neo4j + Kafka would simplify local development.
- [ ] **Centralized Configuration** — Consider Spring Cloud Config Server to manage properties across services instead of duplicating config files.
- [ ] **CI/CD Pipeline** — Automated build, test, and deployment pipeline.
- [ ] **Distributed Tracing** — Add Micrometer Tracing / Zipkin to trace requests across services.
- [ ] **Rate Limiting** — Add rate limiting at the API Gateway level.
- [ ] **User Profile Management** — The `UserService` class is empty — profile update/view functionality is not yet implemented.
- [ ] **Comments on Posts** — No comment functionality exists yet.
- [ ] **Notification Retrieval API** — Notifications are persisted but there is no REST endpoint to fetch them.
- [ ] **Input Validation** — DTOs don't use Bean Validation annotations (`@NotBlank`, `@Email`, etc.).
- [ ] **Pagination** — List endpoints (posts, connections) don't support pagination.
- [ ] **Externalize Secrets** — Move all hardcoded credentials to environment variables or a vault.
- [ ] **Spring Security** — Currently not using Spring Security's filter chain; authentication is handled manually via Gateway filter and interceptors.

## Author

*Author information not specified in the repository.*
