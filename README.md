# TODO Engine - Real-time Collaborative TODO List Application

## 🚀 Quick Start

```bash
# Clone the repository
git clone https://github.com/tonsonmiao/todo-engine.git
cd todo-engine

# Start all services with one command
./start.sh

# Or manually with Docker Compose
docker-compose up -d

# Check status
curl -H 'X-User-Timezone: Asia/Hong_Kong' http://localhost:8088/actuator/health
```

## 🌐 Access URLs

Once started, you can access:

- **Application**: http://localhost:8088
- **API Documentation**: http://localhost:8088/swagger-ui/index.html
- **Health Check**: http://localhost:8088/actuator/health

## 🧪 Quick Test

```bash
# Test health endpoint
curl -H 'X-User-Timezone: Asia/Hong_Kong' http://localhost:8088/actuator/health

# Test timezone endpoint
curl -H 'X-User-Timezone: America/New_York' http://localhost:8088/api/timezone/current-time
```

## 🛑 Stop Application

```bash
# Stop with script
./stop.sh

# Or manually
docker-compose down
```

---

## 📋 Prerequisites

- **Docker & Docker Compose** 
- **Java 17+** (for local development)
- **Maven 3.8+** (for local development)

## 🔧 Development Options

### Option 1: Docker Compose (Recommended)

```bash
./start.sh
```

### Option 2: Local Development

```bash
./scripts/quick-start.sh
```

### Option 3: Manual Setup

[See detailed setup instructions below]

---

## 📚 Detailed Setup Instructions

### Environment Requirements

- Java 17+
- Maven 3.8+
- MySQL 8.0+
- Redis 6.0+
- MongoDB 6.0+

### Local Development

1. **Clone Project**

```bash
git clone https://github.com/tonsonmiao/todo-engine.git
cd todo-engine
```

2. **Configure Database**

```bash
# Create database
mysql -u root -p
CREATE DATABASE todo_engine CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

3. **Configure MongoDB**

```bash
# Start MongoDB service
mongod

# Create database (optional, will be created automatically)
mongosh
use todo_engine

# Create user for authentication (optional)
db.createUser({
  user: "todoengine",
  pwd: "password",
  roles: [{ role: "readWrite", db: "todo_engine" }]
})
```

**Note**: MongoDB will be created automatically when the application starts. The database name is `todo_engine` and collections will be created as needed.

4. **Update Configuration**
   Edit database connection information in `todo-engine/src/main/resources/application.yml`.
5. **Run Application**

```bash
# Compile project
mvn clean compile

# Run application
mvn spring-boot:run -pl todo-engine
```

6. **Access Application**

- Application URL: http://localhost:8088
- API Documentation: http://localhost:8088/swagger-ui/index.html
- Health Check: http://localhost:8088/actuator/health

### Docker Deployment

```bash
# Build image
docker build -t todo-engine:latest .

# Start all services
docker-compose up -d

# View logs
docker-compose logs -f

# Stop services
docker-compose down
```

## 🏗️ System Architecture

### Module Structure

```
todo-engine/
├── todo-common/          # Common module
├── todo-security/        # Security authentication module
├── todo-database/        # Data access module
├── todo-user/           # User management module
├── todo-list/           # TODO list management module
├── todo-collaboration/  # Collaboration module
└── todo-engine/        # Main module
```

### Core Features

1. **User Management**

   - User registration/login
   - JWT authentication
   - User profile management
2. **TODO List Management**

   - Create/update/delete TODO lists
   - List permission control
   - Public/private lists
3. **TODO Item Management**

   - Create/update/delete TODO items
   - Status management (Not Started/In Progress/Completed/Cancelled)
   - Priority settings (Low/Medium/High/Urgent)
   - Due date settings
   - User assignment
4. **Collaboration Features**

   - List sharing
   - Permission management (Read/Write/Admin)

## 🌍 Timezone Support

The application supports multi-timezone users through the `X-User-Timezone` header. All timestamps are stored in UTC and converted to the user's timezone for display.

### Timezone Header Usage

Add the following header to all API requests:

```http
X-User-Timezone: Asia/Hong_Kong
```

### Supported Timezones

Common timezone examples:

- `UTC` - Coordinated Universal Time
- `Asia/Hong_Kong` - China Hong Kong Time
- `Asia/Shanghai` - China Standard Time
- `America/New_York` - Eastern Time
- `Europe/London` - Greenwich Mean Time
- `Asia/Tokyo` - Japan Standard Time
- `Australia/Sydney` - Australian Eastern Time

### API Response Format

All API responses include timezone information:

```json
{
  "code": "SUCCESS",
  "message": "Operation successful",
  "data": { },
  "timestamp": "2024-01-15 10:30:00",
  "userTimezone": "Asia/Hong_Kong",
  "userTime": "2024-01-15 18:30:00"
}
```

## 🧪 Testing

### Run Unit Tests

```bash
mvn test
```

### Run Integration Tests

```bash
mvn test -Dtest=*IntegrationTest
```

### Generate Test Coverage Report

```bash
mvn test jacoco:report -Pcoverage
```

## 🔧 Development Guide

### Code Standards

1. **Naming Conventions**

   - Class names use PascalCase
   - Method and variable names use camelCase
   - Constants use UPPER_SNAKE_CASE
   - Package names use lowercase letters
2. **Comment Standards**

   - Classes and methods must have JavaDoc comments
   - Complex logic requires inline comments
   - Use English comments
3. **Exception Handling**

   - Use custom exception classes
   - Provide meaningful error messages
   - Log detailed error information

### Database Design

#### Main Table Structure

- `users` - User table
- `todo_lists` - TODO list table
- `todo_items` - TODO item table
- `todo_list_permissions` - List permission table
- `todo_comments` - Comment table

#### Index Optimization

- User table: username, email
- List table: owner_id, is_public
- Item table: todo_list_id, status, due_date
- Permission table: todo_list_id + user_id

## 🔒 Security Considerations

1. **Authentication Security**

   - JWT token expiration control
   - Password encryption storage
   - Login failure rate limiting
2. **Authorization Security**

   - Role-based access control
   - Resource-level permission verification
   - API access rate limiting
3. **Data Security**

   - SQL injection protection
   - XSS attack protection
   - CSRF protection

## 📊 Monitoring and Operations

### Health Checks

The application provides the following health check endpoints:

- `/actuator/health` - Application health status
- `/actuator/info` - Application information
- `/actuator/metrics` - Application metrics

### Log Management

- Use SLF4J + Logback
- Structured log output
- Dynamic log level adjustment
- Log file rotation

### Performance Monitoring

- JVM metrics monitoring
- Database connection pool monitoring
- Redis connection monitoring
- API response time monitoring

## 🚀 Deployment Architecture

### Production Environment Architecture

```
Internet
    ↓
Load Balancer (Nginx)
    ↓
API Gateway (Spring Boot)
    ↓
┌─────────────────┬─────────────────┐
│   User Service  │  TODO Service   │
│                 │                 │
│  Auth Service   │Collaboration    │
│                 │   Service       │
└─────────────────┴─────────────────┘
    ↓
┌─────────────────┬─────────────────┐
│     MySQL       │     Redis       │
│   (Primary)     │   (Cache)       │
└─────────────────┴─────────────────┘
```

### Scalability Design

1. **Horizontal Scaling**

   - Stateless application design
   - Load balancing support
   - Database read-write separation
2. **Caching Strategy**

   - Redis distributed caching
   - Multi-level cache architecture
   - Cache warming mechanism
3. **Message Queue**

   - Asynchronous task processing
   - Event-driven architecture
   - Message persistence
