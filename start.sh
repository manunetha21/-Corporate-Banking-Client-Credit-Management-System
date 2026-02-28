#!/bin/bash

echo "🏦 Starting Corporate Banking System..."
echo "========================================"

# Check if Docker is running
if ! docker info > /dev/null 2>&1; then
    echo "❌ Error: Docker is not running. Please start Docker and try again."
    exit 1
fi

# Check if docker-compose is installed
if ! command -v docker-compose &> /dev/null; then
    echo "❌ Error: docker-compose is not installed. Please install it and try again."
    exit 1
fi

echo "✅ Docker is running"
echo ""

# Stop and remove existing containers
echo "🧹 Cleaning up existing containers..."
docker-compose down -v

echo ""
echo "🚀 Building and starting all services..."
docker-compose up --build -d

echo ""
echo "⏳ Waiting for services to be ready..."

# Wait for MongoDB
echo "Waiting for MongoDB..."
until docker exec corporate-banking-mongodb mongosh --eval "db.adminCommand('ping')" > /dev/null 2>&1; do
    sleep 2
done
echo "✅ MongoDB is ready"

# Wait for Backend
echo "Waiting for Backend..."
until curl -s http://localhost:8080/api/auth/login > /dev/null 2>&1; do
    sleep 3
done
echo "✅ Backend is ready"

# Wait for Frontend
echo "Waiting for Frontend..."
until curl -s http://localhost > /dev/null 2>&1; do
    sleep 2
done
echo "✅ Frontend is ready"

echo ""
echo "=========================================="
echo "🎉 Corporate Banking System is now running!"
echo "=========================================="
echo ""
echo "📱 Access the application:"
echo "   Frontend: http://localhost"
echo "   Backend API: http://localhost:8080/api"
echo "   MongoDB: localhost:27017"
echo ""
echo "👤 Default Login Credentials:"
echo "   Admin:    admin / admin123"
echo "   RM:       rm1 / rm123"
echo "   Analyst:  analyst1 / analyst123"
echo ""
echo "📊 View logs:"
echo "   docker-compose logs -f"
echo ""
echo "🛑 Stop the application:"
echo "   docker-compose down"
echo ""
