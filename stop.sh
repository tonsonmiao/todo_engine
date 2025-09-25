#!/bin/bash

echo "🛑 Stopping TODO Engine..."

# 停止服务
docker-compose down

# 清理数据（可选）
read -p "Do you want to remove all data? (y/N): " -n 1 -r
echo
if [[ $REPLY =~ ^[Yy]$ ]]; then
    echo "🗑️  Removing all data..."
    docker-compose down -v
    docker system prune -f
fi

echo "✅ TODO Engine stopped"
