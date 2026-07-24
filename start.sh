#!/bin/bash

# PS Movie Platform - Quick Start Script

set -e

echo "🎬 PS Movie Platform - Quick Start"
echo "=================================="

# Check prerequisites
echo "Checking prerequisites..."

if ! command -v java &> /dev/null; then
    echo "❌ Java is not installed. Please install Java 21."
    exit 1
fi

if ! command -v mvn &> /dev/null; then
    echo "❌ Maven is not installed. Please install Maven 3.9+."
    exit 1
fi

if ! command -v docker &> /dev/null; then
    echo "❌ Docker is not installed. Please install Docker."
    exit 1
fi

echo "✅ All prerequisites found!"

# Start Docker services
echo ""
echo "Starting Docker services..."
cd docker
docker-compose up -d postgres redis rabbitmq elasticsearch
cd ..

echo "Waiting for services to start..."
sleep 10

# Build application
echo ""
echo "Building application..."
cd backend
mvn clean package -DskipTests -q

echo "✅ Build successful!"

# Start application
echo ""
echo "Starting application..."
java -jar target/*.jar &

echo ""
echo "=================================="
echo "✅ PS Movie Platform is starting!"
echo ""
echo "📋 API Documentation: http://localhost:8080/swagger-ui.html"
echo "🔌 Application: http://localhost:8080/api/v1"
echo ""
echo "Press Ctrl+C to stop the application"
echo "=================================="

wait
