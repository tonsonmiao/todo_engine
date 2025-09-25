.PHONY: help start stop build test clean

help: ## Show this help message
	@echo "TODO Engine - Available Commands:"
	@echo ""
	@grep -E '^[a-zA-Z_-]+:.*?## .*$$' $(MAKEFILE_LIST) | sort | awk 'BEGIN {FS = ":.*?## "}; {printf "\033[36m%-20s\033[0m %s\n", $$1, $$2}'

start: ## Start the application with Docker Compose
	@echo "🚀 Starting TODO Engine..."
	docker-compose up -d
	@echo "⏳ Waiting for services to start..."
	@sleep 30
	@echo "✅ TODO Engine is running!"
	@echo "🌐 Application: http://localhost:8088"
	@echo "📚 API Docs: http://localhost:8088/swagger-ui/index.html"

stop: ## Stop the application
	@echo "🛑 Stopping TODO Engine..."
	docker-compose down
	@echo "✅ TODO Engine stopped"

build: ## Build the application
	@echo "🔨 Building TODO Engine..."
	mvn clean package -DskipTests
	@echo "✅ Build completed"

test: ## Run tests
	@echo "🧪 Running tests..."
	mvn test
	@echo "✅ Tests completed"

clean: ## Clean up everything
	@echo "🧹 Cleaning up..."
	docker-compose down -v
	docker system prune -f
	@echo "✅ Cleanup completed"

logs: ## Show application logs
	@echo "📋 Showing logs..."
	docker-compose logs -f todo-engine

status: ## Check application status
	@echo "🔍 Checking status..."
	@curl -s -H 'X-User-Timezone: Asia/Shanghai' http://localhost:8088/actuator/health || echo "❌ Application not running"
