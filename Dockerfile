# 使用OpenJDK 17作为基础镜像
FROM openjdk:17-jdk-slim

# 设置工作目录
WORKDIR /app

# 复制Maven包装器
COPY mvnw .
COPY .mvn .mvn

# 复制pom.xml文件
COPY pom.xml .

# 复制所有模块的pom.xml文件
COPY todo-*/pom.xml ./

# 下载依赖（利用Docker缓存层）
RUN ./mvnw dependency:go-offline -B

# 复制源代码
COPY . .

# 构建应用
RUN ./mvnw clean package -DskipTests

# 创建非root用户
RUN addgroup --system spring && adduser --system spring --ingroup spring

# 切换到非root用户
USER spring:spring

# 暴露端口
EXPOSE 8088

# 设置JVM参数
ENV JAVA_OPTS="-Xmx512m -Xms256m -XX:+UseG1GC -XX:+UseContainerSupport"

# 启动应用
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar todo-engine/target/todo-engine-1.0.0.jar"]
