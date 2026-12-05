#!/usr/bin/env bash
# NexJob Local Development Helper Script
set -e

CMD=${1:-up}

echo "=== NexJob Engineering Workbench ==="

case "$CMD" in
    up)
        echo "Starting Docker Compose stack..."
        docker-compose up -d postgres minio intelligence backend
        sleep 5
        docker-compose ps
        ;;
    down)
        echo "Stopping Docker Compose stack..."
        docker-compose down
        ;;
    build)
        echo "Building Docker images..."
        docker-compose build
        ;;
    logs)
        docker-compose logs -f
        ;;
    frontend)
        echo "Starting frontend Vite dev server..."
        cd frontend && pnpm dev
        ;;
    status)
        docker-compose ps
        ;;
    *)
        echo "Usage: ./scripts/dev.sh [up|down|build|logs|frontend|status]"
        ;;
esac
