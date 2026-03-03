@echo off
REM ============================================================================
REM Health Management System - Phase 1 Stop All Services
REM ============================================================================

setlocal enabledelayedexpansion

echo.
echo ============================================================
echo   Health Management System - Phase 1 Infrastructure
echo   Stopping All Services
echo ============================================================
echo.

REM 切换到docker目录
cd /d "%~dp0..\.."

echo [1/5] Stopping AI Platform...
docker-compose -f docker-compose-ai.yml down
echo.

echo [2/5] Stopping Monitoring System...
docker-compose -f docker-compose.monitoring.yml down
echo.

echo [3/5] Stopping Kafka...
docker-compose -f docker-compose.kafka-single.yml down
echo.

echo [4/5] Stopping Core Infrastructure...
docker-compose -f docker-compose.infra.yml down
echo.

echo [5/5] Cleanup...
echo Removing stopped containers...
docker container prune -f >nul 2>&1
echo.

echo ============================================================
echo   All services stopped successfully!
echo ============================================================
echo.
echo Note: Data volumes are preserved. To remove data, use:
echo   docker-compose -f docker-compose.infra.yml down -v
echo.

pause
