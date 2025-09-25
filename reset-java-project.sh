#!/bin/bash

echo "=== Resetting Java Project ==="

# Set Java environment
export JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home
export PATH=$JAVA_HOME/bin:$PATH

echo "Using Java:"
java -version
echo ""

# Clean all Maven projects
echo "Cleaning Maven projects..."
mvn clean -q

# Remove all target directories
echo "Removing target directories..."
find . -name "target" -type d -exec rm -rf {} + 2>/dev/null || true

# Remove IDE files
echo "Removing IDE files..."
find . -name ".classpath" -delete 2>/dev/null || true
find . -name ".project" -delete 2>/dev/null || true
find . -name ".settings" -type d -exec rm -rf {} + 2>/dev/null || true
find . -name "__CREATED_BY_JAVA_LANGUAGE_SERVER__" -type d -exec rm -rf {} + 2>/dev/null || true

# Recompile
echo "Recompiling project..."
mvn compile -DskipTests -q

echo "=== Project reset complete ==="
