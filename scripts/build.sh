#!/bin/bash

# TODO Engine 构建脚本

set -e

echo "开始构建 TODO Engine..."

# 设置Java 17环境
export JAVA_HOME=/opt/homebrew/opt/openjdk@17

# 检查Java版本
echo "检查Java版本..."
java -version

# 检查Maven版本
echo "检查Maven版本..."
mvn -version

# 清理并编译
echo "清理并编译项目..."
mvn clean compile

# 运行测试
echo "运行单元测试..."
mvn test

# 生成测试覆盖率报告
echo "生成测试覆盖率报告..."
mvn jacoco:report -Pcoverage

# 打包应用
echo "打包应用..."
mvn package -DskipTests

# 构建Docker镜像
echo "构建Docker镜像..."
docker build -t todo-engine:latest .

echo "构建完成！"
echo "Docker镜像: todo-engine:latest"
echo "JAR文件位置: todo-engine/target/todo-engine-1.0.0.jar"
