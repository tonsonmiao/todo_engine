#!/bin/bash

set -e

echo "🚀 TODO Engine Quick Start Script"
echo "=================================="

# 检查环境
check_requirements() {
    echo "🔍 Checking requirements..."
    
    # 检查Java
    if ! command -v java &> /dev/null; then
        echo "❌ Java is not installed. Please install Java 17+"
        exit 1
    fi
    
    # 检查Maven
    if ! command -v mvn &> /dev/null; then
        echo "❌ Maven is not installed. Please install Maven 3.8+"
        exit 1
    fi
    
    # 检查Docker
    if ! command -v docker &> /dev/null; then
        echo "⚠️  Docker is not installed. Some features may not work"
    fi
    
    echo "✅ Requirements check passed"
}

# 启动依赖服务
start_dependencies() {
    echo "🐳 Starting dependencies with Docker Compose..."
    
    # 创建docker-compose.yml
    cat > docker-compose.yml << 'EOF'
version: '3.8'
services:
  mysql:
    image: mysql:8.0
    container_name: todo-engine-mysql
    environment:
      MYSQL_ROOT_PASSWORD: root
      MYSQL_DATABASE: todo_engine
      MYSQL_USER: todoengine
      MYSQL_PASSWORD: password
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost"]
      timeout: 20s
      retries: 10

  redis:
    image: redis:7-alpine
    container_name: todo-engine-redis
    ports:
      - "6379:6379"
    volumes:
      - redis_data:/data

  mongodb:
    image: mongo:6.0
    container_name: todo-engine-mongodb
    environment:
      MONGO_INITDB_ROOT_USERNAME: root
      MONGO_INITDB_ROOT_PASSWORD: rootpassword
      MONGO_INITDB_DATABASE: todo_engine
    ports:
      - "27017:27017"
    volumes:
      - mongodb_data:/data/db

volumes:
  mysql_data:
  redis_data:
  mongodb_data:
EOF

    # 启动服务
    docker-compose up -d
    
    echo "⏳ Waiting for services to be ready..."
    sleep 30
    
    echo "✅ Dependencies started successfully"
}

# 构建项目
build_project() {
    echo "🔨 Building project..."
    
    # 设置Java版本
    export JAVA_HOME=$(java -XshowSettings:properties -version 2>&1 | grep 'java.home' | cut -d'=' -f2 | tr -d ' ')
    
    # 编译项目
    mvn clean compile -DskipTests
    
    echo "✅ Project built successfully"
}

# 运行项目
run_project() {
    echo "🚀 Starting application..."
    
    # 设置环境变量
    export SPRING_PROFILES_ACTIVE=dev
    
    # 运行应用
    mvn spring-boot:run -pl todo-engine &
    
    # 等待应用启动
    echo "⏳ Waiting for application to start..."
    sleep 60
    
    # 检查应用状态
    if curl -f http://localhost:8088/actuator/health > /dev/null 2>&1; then
        echo "✅ Application started successfully!"
        echo ""
        echo "🌐 Application URLs:"
        echo "   - Application: http://localhost:8088"
        echo "   - API Docs: http://localhost:8088/swagger-ui/index.html"
        echo "   - Health Check: http://localhost:8088/actuator/health"
        echo ""
        echo "🧪 Quick Test:"
        echo "   curl -H 'X-User-Timezone: Asia/Shanghai' http://localhost:8088/actuator/health"
    else
        echo "❌ Application failed to start. Check logs for details."
        exit 1
    fi
}

# 主函数
main() {
    check_requirements
    start_dependencies
    build_project
    run_project
    
    echo ""
    echo "🎉 TODO Engine is now running!"
    echo "Press Ctrl+C to stop the application"
    
    # 等待用户中断
    trap 'echo "🛑 Stopping application..."; docker-compose down; exit 0' INT
    wait
}

# 运行主函数
main "$@"
