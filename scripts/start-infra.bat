@echo off
echo ========================================
echo 健康管理系统基础设施启动
echo ========================================
echo.

cd /d %~dp0

echo 检查 Docker 是否运行...
docker info >nul 2>&1
if errorlevel 1 (
    echo [错误] Docker 未运行，请先启动 Docker Desktop
    pause
    exit /b 1
)

echo.
echo 启动基础设施服务...
echo.

REM 停止可能存在的旧容器
docker-compose -f docker-compose.infra.yml down 2>nul

REM 启动服务
docker-compose -f docker-compose.infra.yml up -d

if errorlevel 1 (
    echo [错误] 服务启动失败
    pause
    exit /b 1
)

echo.
echo ========================================
echo 服务启动成功！
echo ========================================
echo.
echo 服务地址:
echo   PostgreSQL:   localhost:5432
echo   Redis:        localhost:6379
echo   Nacos:        http://localhost:8848/nacos
echo   Nacos (API):  localhost:30848
echo.
echo 管理工具 (需要 --profile tools):
echo   PgAdmin:      http://localhost:5050
echo   Redis Cmd:    http://localhost:8081
echo.
echo 常用命令:
echo   查看日志:     docker-compose -f docker-compose.infra.yml logs -f
echo   停止服务:     docker-compose -f docker-compose.infra.yml stop
echo   重启服务:     docker-compose -f docker-compose.infra.yml restart
echo   停止并删除:   docker-compose -f docker-compose.infra.yml down
echo   清理数据:     docker-compose -f docker-compose.infra.yml down -v
echo.
pause
