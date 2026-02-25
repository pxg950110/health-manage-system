@echo off
setlocal

REM 设置 Docker 路径
set "DOCKER_PATH=C:\Program Files\Docker\Docker\resources\bin"
set "PATH=%PATH%;%DOCKER_PATH%"

REM 切换到项目目录
cd /d F:\python\health-management-system

echo ============================================
echo   Health Management System - Start Services
echo ============================================
echo.
echo Starting Docker services...
echo.

docker-compose up -d

echo.
echo ============================================
echo   Services Status
echo ============================================
echo.

docker-compose ps

echo.
echo Service URLs:
echo   Frontend:        http://localhost
echo   API Gateway:     http://localhost:8080
echo   Auth Service:    http://localhost:8081
echo   User Service:    http://localhost:8082
echo   Health Service:  http://localhost:8083
echo   Questionnaire:   http://localhost:8084
echo   AI Service:      http://localhost:8085
echo   Nacos Console:   http://127.0.0.1:30848/nacos
echo.
echo ============================================
echo   Useful Commands
echo ============================================
echo.
echo View logs:    docker-compose logs -f
echo Stop services: docker-compose down
echo Restart:      docker-compose restart
echo.
pause
