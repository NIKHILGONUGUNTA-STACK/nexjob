# NexJob Local Development Helper Script for PowerShell
param (
    [Parameter(Position=0)]
    [ValidateSet("up", "down", "build", "logs", "frontend", "status")]
    [string]$Command = "up"
)

Write-Host "=== NexJob Engineering Workbench ===" -ForegroundColor Cyan

switch ($Command) {
    "up" {
        Write-Host "Starting Docker Compose services (Postgres, MinIO, Python, Backend)..." -ForegroundColor Green
        docker-compose up -d postgres minio intelligence backend
        Write-Host "Services started! Running health check probe..." -ForegroundColor Yellow
        Start-Sleep -Seconds 5
        docker-compose ps
    }
    "down" {
        Write-Host "Stopping all Docker Compose services..." -ForegroundColor Red
        docker-compose down
    }
    "build" {
        Write-Host "Building Docker containers..." -ForegroundColor Green
        docker-compose build
    }
    "logs" {
        docker-compose logs -f
    }
    "frontend" {
        Write-Host "Starting frontend Vite development server on http://localhost:3000..." -ForegroundColor Cyan
        Set-Location frontend
        pnpm dev
    }
    "status" {
        docker-compose ps
    }
}
