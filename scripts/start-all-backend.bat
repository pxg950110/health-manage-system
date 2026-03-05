@echo off
chcp 65001 >nul
title 健康管理系统 - 启动后端服务
echo ========================================
echo   健康管理系统 - 后端服务启动脚本
echo ========================================
echo.

set PROJECT_ROOT=F:\python\health-management-system
cd /d %PROJECT_ROOT%

echo [1/8] 启动 Gateway 网关服务 (8080)...
start "Gateway-8080" cmd /c "cd /d %PROJECT_ROOT%\health-parent\health-gateway && mvn spring-boot:run"
timeout /t 10 /nobreak >nul

echo [2/8] 启动 Auth 认证服务 (8081)...
start "Auth-8081" cmd /c "cd /d %PROJECT_ROOT%\health-parent\health-auth-service && mvn spring-boot:run"
timeout /t 8 /nobreak >nul

echo [3/8] 启动 User 用户服务 (8082)...
start "User-8082" cmd /c "cd /d %PROJECT_ROOT%\health-parent\health-user-service && mvn spring-boot:run"
timeout /t 8 /nobreak >nul

echo [4/8] 启动 Data 数据服务 (8083)...
start "Data-8083" cmd /c "cd /d %PROJECT_ROOT%\health-parent\health-data-service && mvn spring-boot:run"
timeout /t 8 /nobreak >nul

echo [5/8] 启动 Questionnaire 问卷服务 (8084)...
start "Questionnaire-8084" cmd /c "cd /d %PROJECT_ROOT%\health-parent\health-questionnaire-service && mvn spring-boot:run"
timeout /t 8 /nobreak >nul

echo [6/8] 启动 Management 管理服务 (8086)...
start "Management-8086" cmd /c "cd /d %PROJECT_ROOT%\health-parent\health-management-service && mvn spring-boot:run"
timeout /t 8 /nobreak >nul

echo [7/8] 启动 Gamification 激励服务 (8087)...
start "Gamification-8087" cmd /c "cd /d %PROJECT_ROOT%\health-parent\health-gamification-service && mvn spring-boot:run"
timeout /t 8 /nobreak >nul

echo [8/8] 启动 Alert 预警服务 (8088)...
start "Alert-8088" cmd /c "cd /d %PROJECT_ROOT%\health-parent\health-alert-service && mvn spring-boot:run"

echo.
echo ========================================
echo   所有后端服务已启动！
echo ========================================
echo.
echo 服务地址:
echo   Gateway:      http://localhost:8080
echo   Auth:         http://localhost:8081
echo   User:         http://localhost:8082
echo   Data:         http://localhost:8083
echo   Questionnaire:http://localhost:8084
echo   Management:   http://localhost:8086
echo   Gamification: http://localhost:8087
echo   Alert:        http://localhost:8088
echo.
echo API网关: http://localhost:8080
echo.
echo 默认账号: admin
echo 默认密码: admin123
echo.
pause
