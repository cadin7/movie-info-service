#!/bin/bash

# ABOUTME: This script helps set up the development environment for the movie info service.
# ABOUTME: It starts Docker containers, waits for them to be ready, and verifies the setup.

set -e

echo "🎬 Movie Info Service - Setup Script"
echo "======================================"
echo ""

# Check if Docker is installed
if ! command -v docker &> /dev/null; then
    echo "❌ Docker is not installed. Please install Docker first."
    exit 1
fi

# Check if Docker Compose is available
if ! command -v docker-compose &> /dev/null && ! docker compose version &> /dev/null; then
    echo "❌ Docker Compose is not installed. Please install Docker Compose first."
    exit 1
fi

# Start containers
echo "📦 Starting MySQL and Redis containers..."
docker-compose up -d

# Wait for MySQL
echo "⏳ Waiting for MySQL to be ready..."
for i in {1..30}; do
    if docker exec movie-info-mysql mysqladmin ping -h localhost -u movie -pmovie &> /dev/null; then
        echo "✅ MySQL is ready!"
        break
    fi
    if [ $i -eq 30 ]; then
        echo "❌ MySQL failed to start within 30 seconds"
        exit 1
    fi
    sleep 1
done

# Wait for Redis
echo "⏳ Waiting for Redis to be ready..."
for i in {1..10}; do
    if docker exec movie-info-redis redis-cli ping &> /dev/null; then
        echo "✅ Redis is ready!"
        break
    fi
    if [ $i -eq 10 ]; then
        echo "❌ Redis failed to start within 10 seconds"
        exit 1
    fi
    sleep 1
done

echo ""
echo "✨ Setup complete!"
echo ""
echo "Next steps:"
echo "1. Set your API keys:"
echo "   export OMDB_API_KEY=your_key_here"
echo "   export TMDB_API_KEY=your_key_here"
echo ""
echo "2. Run the application:"
echo "   ./mvnw spring-boot:run"
echo ""
echo "3. Test the API:"
echo "   curl 'http://localhost:8080/movies/Inception?api=OMDB'"
echo ""

