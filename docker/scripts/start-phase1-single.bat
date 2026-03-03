@echo off
REM ============================================================================
REM Health Management System - Phase 1 Single Instance Deployment
REM ============================================================================
REM 一键启动所有单机基础设施服务
REM ============================================================================

setlocal enabledelayedexpansion

echo.
echo ============================================================
echo   Health Management System - Phase 1 Infrastructure
echo   Single Instance Deployment
echo ============================================================
echo.

REM 检查Docker是否运行
docker info >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Docker is not running. Please start Docker and try again.
    pause
    exit /b 1
)

echo [1/6] Checking Docker Compose...
docker compose version >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Docker Compose is not available.
    pause
    exit /b 1
)
echo [OK] Docker Compose is available
echo.

REM 切换到docker目录
cd /d "%~dp0..\.."

echo [2/6] Starting Core Infrastructure (PostgreSQL, Redis, Nacos, Neo4j)...
docker-compose -f docker-compose.infra.yml up -d
if %errorlevel% neq 0 (
    echo [ERROR] Failed to start core infrastructure.
    pause
    exit /b 1
)
echo [OK] Core infrastructure started
echo.

echo [3/6] Waiting for core services to be ready...
timeout /t 30 /nobreak >nul
echo.

echo [4/6] Starting Kafka (KRaft Single Node Mode)...
docker-compose -f docker-compose.kafka-single.yml up -d
if %errorlevel% neq 0 (
    echo [ERROR] Failed to start Kafka.
    pause
    exit /b 1
)
echo [OK] Kafka started
echo.

echo [5/6] Starting Monitoring System (Prometheus, Grafana)...
docker-compose -f docker-compose.monitoring.yml up -d
if %errorlevel% neq 0 (
    echo [ERROR] Failed to start monitoring system.
    pause
    exit /b 1
)
echo [OK] Monitoring system started
echo.

echo [6/6] Starting AI Platform (MLflow, TensorFlow Serving)...
docker-compose -f docker-compose-ai.yml up -d
if %errorlevel% neq 0 (
    echo [WARNING] Failed to start AI platform. Continuing...
) else (
    echo [OK] AI platform started
)
echo.

echo ============================================================
echo   All services started successfully!
echo ============================================================
echo.
echo Service URLs:
echo.
echo Core Services:
echo   - PostgreSQL:   localhost:5432
echo   - Redis:        localhost:6379
echo   - Nacos:        http://localhost:8848/nacos (nacos/nacos)
echo   - Neo4j:        http://localhost:7474 (neo4j/health123)
echo.
echo Message Queue:
echo   - Kafka:        localhost:9092
echo   - Kafka UI:     http://localhost:9000
echo.
echo Monitoring:
echo   - Prometheus:   http://localhost:9090
echo   - Grafana:      http://localhost:3030 (admin/admin123)
echo   - AlertManager: http://localhost:9095
echo.
echo AI Platform:
echo   - MLflow:       http://localhost:5000
echo   - TF Serving:   http://localhost:8501
echo   - MinIO:        http://localhost:9001 (admin/admin123)
echo.
echo ============================================================
echo.
echo Useful Commands:
echo   - View logs:    docker-compose -f docker-compose.infra.yml logs -f
echo   - Stop all:     docker-compose -f docker-compose.infra.yml down
echo                  docker-compose -f docker-compose.kafka-single.yml down
echo                  docker-compose -f docker-compose.monitoring.yml down
echo                  docker-compose -f docker-compose-ai.yml down
echo   - Check status: docker-compose -f docker-compose.infra.yml ps
echo.
echo For detailed documentation, see: docker/docs/04-phase1-single-instances.md
echo.

pause
