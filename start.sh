#!/bin/bash

echo "🚀 Starting TODO Engine with Docker Compose..."

# 检查Docker是否安装
if ! command -v docker &> /dev/null; then
    echo "❌ Docker is not installed. Please install Docker first."
    exit 1
fi

# 检查Docker Compose是否安装
if ! command -v docker-compose &> /dev/null; then
    echo "❌ Docker Compose is not installed. Please install Docker Compose first."
    exit 1
fi

# 启动服务
echo "🐳 Starting services..."
docker-compose up -d

# 等待服务启动
echo "⏳ Waiting for services to start..."
sleep 30

# 检查应用状态
echo "🔍 Checking application status..."
if curl -f http://localhost:8088/actuator/health > /dev/null 2>&1; then
    echo "✅ TODO Engine is running!"
    echo ""
    echo "🌐 Application URLs:"
    echo "   - Application: http://localhost:8088"
    echo "   - API Docs: http://localhost:8088/swagger-ui/index.html"
    echo "   - Health Check: http://localhost:8088/actuator/health"
    echo ""
    echo "📝 Quick Test:"
    echo "   curl -H 'X-User-Timezone: Asia/Shanghai' http://localhost:8088/actuator/health"
else
    echo "❌ Application failed to start. Check logs:"
    echo "   docker-compose logs todo-engine"
fi
