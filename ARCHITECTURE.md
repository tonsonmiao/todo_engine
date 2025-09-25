# TODO Engine System Architecture Document

## System Architecture Diagram

```
┌─────────────────────────────────────────────────────────────────┐
│                        TODO Engine System Architecture          │
└─────────────────────────────────────────────────────────────────┘

┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Web Client    │    │  Mobile Client  │    │ Desktop Client  │
└─────────┬───────┘    └─────────┬───────┘    └─────────┬───────┘
          │                      │                      │
          └──────────────────────┼──────────────────────┘
                                 │
                    ┌─────────────┴─────────────┐
                    │        CDN/Proxy          │
                    └─────────────┬─────────────┘
                                 │
                    ┌─────────────┴─────────────┐
                    │    Nginx/HAProxy LB       │
                    └─────────────┬─────────────┘
                                 │
        ┌────────────────────────┼────────────────────────┐
        │                       │                        │
┌───────▼────────┐    ┌─────────▼─────────┐    ┌─────────▼─────────┐
│  API Gateway   │    │ WebSocket Gateway │    │   Static Assets   │
│  - Rate Limit  │    │   - Channels      │    │   - Images        │
│  - Auth        │    │   - Auth          │    │   - Videos        │
└───────┬────────┘    └─────────┬─────────┘    └───────────────────┘
        │                       │
        └───────────────────────┼───────────────────────┐
                                │                       │
                ┌───────────────▼───────────────────────▼───────────────┐
                │                Service Layer                          │
                │  ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐    │
                │  │   User  │ │   TODO  │ │   File  │ │   ACL   │    │
                │  │ Service │ │ Service │ │ Service │ │ Service │    │
                │  └─────────┘ └─────────┘ └─────────┘ └─────────┘    │
                │  ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐    │
                │  │WebSocket│ │   Data  │ │Notification│ │ Search │    │
                │  │ Service │ │ Service │ │ Service │ │ Service │    │
                │  └─────────┘ └─────────┘ └─────────┘ └─────────┘    │
                └─────────────────────┬─────────────────────────────────┘
                                      │
                ┌─────────────────────▼─────────────────────────────────┐
                │                Storage Layer                          │
                │  ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐    │
                │  │ MongoDB │ │  MySQL  │ │   S3    │ │  Redis  │    │
                │  │TODO/Content│ │User/ACL│ │File/Media│ │Cache/Pub│    │
                │  └─────────┘ └─────────┘ └─────────┘ └─────────┘    │
                └─────────────────────────────────────────────────────┘
```

## Module Architecture

### 1. Base Module Layer

#### todo-common

- **Responsibility**: Common utility classes and exception handling
- **Main Components**:
  - `GlobalExceptionHandler` - Global exception handler
  - `ApiResponse` - Unified API response format
  - `TodoConstants` - System constants definition
  - `PageUtil` - Pagination utility class

#### todo-security

- **Responsibility**: Security authentication and authorization
- **Main Components**:
  - `SecurityConfig` - Spring Security configuration
  - `JwtAuthenticationFilter` - JWT authentication filter
  - `JwtService` - JWT service class

#### todo-database

- **Responsibility**: Data access layer
- **Main Components**:
  - Entity classes (User, TodoList, TodoItem, TodoListPermission, etc.)
  - Repository interfaces
  - Database configuration

### 2. Business Module Layer

#### todo-user

- **Responsibility**: User management
- **Main Components**:
  - `UserService` - User business logic
  - `AuthController` - Authentication controller
  - `UserController` - User management controller
  - DTO classes (UserRegistrationRequest, UserLoginRequest, etc.)

#### todo-list

- **Responsibility**: TODO list and item management
- **Main Components**:
  - `TodoListService` - List business logic
  - `TodoItemService` - Item business logic
  - `TodoListController` - List controller
  - `TodoItemController` - Item controller

#### todo-collaboration

- **Responsibility**: Collaboration features
- **Main Components**:
  - `CollaborationService` - Collaboration business logic
  - `CollaborationController` - Collaboration controller
  - Permission management features

#### todo-notification

- **Responsibility**: Notification service
- **Main Components**:
  - Notification sending service
  - Message queue processing
  - Real-time notification push

### 3. Gateway Module Layer

#### todo-engine

- **Responsibility**: Application entry point and configuration
- **Main Components**:
  - `TodoEngineApplication` - Main application class
  - `OpenApiConfig` - Swagger configuration
  - Application configuration files

## Data Flow Architecture

### 1. User Authentication Flow

```
User Request → JWT Filter → Authentication Manager → User Service → Database
    ↓
Generate JWT Token → Return to Client
```

### 2. TODO Operation Flow

```
Client Request → API Gateway → Business Service → Permission Check → Database Operation
    ↓
Return Result → Cache Update → Real-time Notification → Client Update
```

### 3. Collaboration Flow

```
User A Operation → Permission Validation → Database Update → Message Publish → User B Receive
    ↓
Real-time Sync → Conflict Resolution → Status Sync
```

## Technology Selection

### 1. Backend Technology Stack

- **Java 17**: Provides better performance and language features
- **Spring Boot 3**: Enterprise application framework with complete ecosystem
- **Spring Security**: Security framework supporting JWT authentication
- **Spring Data JPA**: Data access abstraction layer simplifying database operations
- **MySQL 8**: Mature relational database supporting complex queries
- **Redis**: High-performance cache and session storage

### 2. Deployment Technology Stack

- **Docker**: Containerized deployment ensuring environment consistency
- **Kubernetes**: Container orchestration supporting high availability and auto-scaling
- **Nginx**: Reverse proxy and load balancing
- **Maven**: Project build and dependency management

### 3. Monitoring and Operations

- **Spring Actuator**: Application monitoring and health checks
- **Micrometer**: Metrics collection
- **Logback**: Log management
- **JaCoCo**: Code coverage

## Design Pattern Applications

### 1. Layered Architecture Pattern

- Controller Layer
- Service Layer
- Repository Layer (Data Access)
- Entity Layer

### 2. Dependency Injection Pattern

- Use Spring's IoC container to manage object lifecycle
- Inject dependencies through constructor

### 3. Strategy Pattern

- Different authentication strategies
- Different permission validation strategies

### 4. Observer Pattern

- Event-driven notification mechanism
- Real-time collaboration status synchronization

## Performance Optimization Strategies

### 1. Database Optimization

- Reasonable index design
- Query optimization
- Connection pool configuration
- Read-write separation

### 2. Caching Strategy

- Redis distributed caching
- Multi-level cache architecture
- Cache warming
- Cache update strategies

### 3. Application Optimization

- Asynchronous processing
- Connection pool optimization
- JVM parameter tuning
- Code optimization

## Security Architecture

### 1. Authentication Security

- JWT stateless authentication
- Token expiration mechanism
- Password encryption storage
- Login failure rate limiting

### 2. Authorization Security

- Role-based access control
- Resource-level permission verification
- API access rate limiting

### 3. Data Security

- SQL injection protection
- XSS attack protection
- CSRF protection
- Data encryption transmission

## Scalability Design

### 1. Horizontal Scaling

- Stateless application design
- Load balancing support
- Database sharding
- Microservice architecture

### 2. Vertical Scaling

- Dynamic resource adjustment
- Auto-scaling
- Performance monitoring
- Capacity planning

## Monitoring and Operations

### 1. Application Monitoring

- Health check endpoints
- Performance metrics collection
- Error log monitoring
- Business metrics statistics

### 2. Infrastructure Monitoring

- Server resource monitoring
- Database performance monitoring
- Network traffic monitoring
- Storage space monitoring

### 3. Alert Mechanism

- Threshold alerts
- Exception alerts
- Business alerts
- Automatic recovery

## Deployment Architecture

### 1. Development Environment

- Local Docker Compose
- Development database
- Debug tool integration

### 2. Test Environment

- Kubernetes cluster
- Test data
- Automated testing

### 3. Production Environment

- High availability cluster
- Load balancing
- Data backup
- Disaster recovery
