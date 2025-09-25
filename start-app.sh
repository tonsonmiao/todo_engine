#!/bin/bash

echo "=== Starting Todo Engine Application ==="

# Set Java environment
export JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home
export PATH=$JAVA_HOME/bin:$PATH

echo "Using Java:"
java -version
echo ""

# Check if project is compiled
if [ ! -d "todo-engine/target/classes" ]; then
    echo "Project not compiled. Compiling now..."
    mvn clean compile -DskipTests -q
    if [ $? -ne 0 ]; then
        echo "Compilation failed!"
        exit 1
    fi
fi

# Start the application
echo "Starting Todo Engine Application..."
cd todo-engine
java -Dspring.profiles.active=dev \
     -Djava.awt.headless=true \
     -cp "target/classes:../todo-common/target/classes:../todo-security/target/classes:../todo-database/target/classes:../todo-user/target/classes:../todo-list/target/classes:../todo-collaboration/target/classes:target/dependency/*" \
     com.sleekflow.todoengine.gateway.TodoEngineApplication
