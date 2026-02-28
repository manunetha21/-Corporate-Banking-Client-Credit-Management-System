#!/bin/bash

echo "🛑 Stopping Corporate Banking System..."
echo "========================================"

docker-compose down

echo ""
echo "✅ All services stopped successfully"
echo ""
echo "To remove all data (including database):"
echo "   docker-compose down -v"
echo ""
