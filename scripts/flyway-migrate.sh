#!/bin/bash

# Flyway数据库迁移脚本

set -e

echo "开始执行Flyway数据库迁移..."

# 设置Java 17环境
export JAVA_HOME=/opt/homebrew/opt/openjdk@17

# 检查参数
PROFILE=${1:-dev}
echo "使用环境配置: $PROFILE"

# 根据环境设置数据库连接信息
case $PROFILE in
  "dev")
    DB_URL="jdbc:mysql://localhost:3306/todo_engine_dev?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true"
    DB_USER="root"
    DB_PASSWORD="Qwe!@#123"
    ;;
  "test")
    DB_URL="jdbc:mysql://localhost:3306/todo_engine_test?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true"
    DB_USER="root"
    DB_PASSWORD="Qwe!@#123"
    ;;
  "prod")
    DB_URL="jdbc:mysql://localhost:3306/todo_engine?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true"
    DB_USER="root"
    DB_PASSWORD="Qwe!@#123"
    ;;
  *)
    echo "未知环境: $PROFILE"
    echo "用法: $0 [dev|test|prod]"
    exit 1
    ;;
esac

# 执行Flyway迁移
echo "执行数据库迁移..."
mvn flyway:migrate -Dflyway.url=$DB_URL -Dflyway.user=$DB_USER -Dflyway.password=$DB_PASSWORD

echo "数据库迁移完成！"