#!/bin/bash

# TODO Engine 部署脚本

set -e

ENVIRONMENT=${1:-dev}
NAMESPACE="todo-engine"

echo "开始部署 TODO Engine 到 $ENVIRONMENT 环境..."

case $ENVIRONMENT in
  "dev")
    echo "部署到开发环境..."
    docker-compose -f docker-compose.yml up -d
    ;;
  "prod")
    echo "部署到生产环境..."
    # 检查kubectl是否可用
    if ! command -v kubectl &> /dev/null; then
        echo "kubectl 未安装，请先安装 kubectl"
        exit 1
    fi
    
    # 创建命名空间
    kubectl apply -f k8s/namespace.yaml
    
    # 部署MySQL
    kubectl apply -f k8s/mysql.yaml
    
    # 等待MySQL就绪
    kubectl wait --for=condition=ready pod -l app=mysql -n $NAMESPACE --timeout=300s
    
    # 部署Redis
    kubectl apply -f k8s/redis.yaml
    
    # 等待Redis就绪
    kubectl wait --for=condition=ready pod -l app=redis -n $NAMESPACE --timeout=300s
    
    # 部署应用
    kubectl apply -f k8s/todo-app.yaml
    
    # 等待应用就绪
    kubectl wait --for=condition=ready pod -l app=todo-app -n $NAMESPACE --timeout=300s
    
    echo "部署完成！"
    echo "查看Pod状态: kubectl get pods -n $NAMESPACE"
    echo "查看服务状态: kubectl get services -n $NAMESPACE"
    ;;
  *)
    echo "未知环境: $ENVIRONMENT"
    echo "用法: $0 [dev|prod]"
    exit 1
    ;;
esac

echo "部署完成！"
