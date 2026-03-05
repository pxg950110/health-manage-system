@echo off
chcp 65001 >nul
title 健康管理系统 - 后端服务后台启动
echo ========================================
echo   健康管理系统 - 后台启动所有服务
echo ========================================
echo.

set PROJECT_ROOT=F:\python\health-management-system
set LOG_DIR=%PROJECT_ROOT%\logs

REM 创建日志目录
if not exist "%LOG_DIR%" mkdir "%LOG_DIR%"

echo [启动] 日志目录: %LOG_DIR%
echo.

echo [1/8] 启动 Gateway (8080)...
start /B cmd /c "cd /d %PROJECT_ROOT%\health-parent\health-gateway && mvn spring-boot:run > "%LOG_DIR%\gateway.log" 2>&1"
echo Gateway 进程已启动

echo [2/8] 启动 Auth (8081)...
start /B cmd /c "cd /d %PROJECT_ROOT%\health-parent\health-auth-service && mvn spring-boot:run > "%LOG_DIR%\auth.log" 2>&1"
echo Auth 进程已启动

echo [3/8] 启动 User (8082)...
start /B cmd /c "cd /d %PROJECT_ROOT%\health-parent\health-user-service && mvn spring-boot:run > "%LOG_DIR%\user.log" 2>&1"
echo User 进程已启动

echo [4/8] 启动 Data (8083)...
start /B cmd /c "cd /d %PROJECT_ROOT%\health-parent\health-data-service && mvn spring-boot:run > "%LOG_DIR%\data.log" 2>&1"
echo Data 进程已启动

echo [5/8] 启动 Questionnaire (8084)...
start /B cmd /c "cd /d %PROJECT_ROOT%\health-parent\health-questionnaire-service && mvn spring-boot:run > "%LOG_DIR%\questionnaire.log" 2>&1"
echo Questionnaire 进程已启动

echo [6/8] 启动 Management (8086)...
start /B cmd /c "cd /d %PROJECT_ROOT%\health-parent\health-management-service && mvn spring-boot:run > "%LOG_DIR%\management.log" 2>&1"
echo Management 进程已启动

echo [7/8] 启动 Gamification (8087)...
start /B cmd /c "cd /d %PROJECT_ROOT%\health-parent\health-gamification-service && mvn spring-boot:run > "%LOG_DIR%\gamification.log" 2>&1"
echo Gamification 进程已启动

echo [8/8] 启动 Alert (8088)...
start /B cmd /c "cd /d %PROJECT_ROOT%\health-parent\health-alert-service && mvn spring-boot:run > "%LOG_DIR%\alert.log" 2>&1"
echo Alert 进程已启动

echo.
echo ========================================
echo   所有服务已在后台启动！
echo ========================================
echo.
echo 日志文件位于: %LOG_DIR%
echo.
echo 使用以下命令查看日志:
echo   tail -f logs/gateway.log    (Git Bash)
echo   type logs\gateway.log       (CMD)
echo.
echo 按任意键退出...
pause >nul
