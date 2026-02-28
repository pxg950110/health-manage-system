@echo off
REM ================================================
REM 健康管理系统 - Windows启动脚本
REM ================================================

echo ================================
echo   健康管理系统 - 启动脚本
echo ================================
echo.

REM 设置项目根目录
set PROJECT_ROOT=%~dp0..
cd %PROJECT_ROOT%

REM 颜色设置（Windows不支持，使用echo替代）
echo [信息] 正在启动健康管理系统...
echo.

REM 1. 启动后端服务
echo [1/3] 启动后端服务...
echo.

REM 启动网关服务
echo [后端] 启动网关服务 (端口 8080)...
start "Health-Gateway" cmd /c "cd health-parent\health-gateway && mvn spring-boot:run"
timeout /t 5 /nobreak >nul

REM 启动认证服务
echo [后端] 启动认证服务 (端口 8081)...
start "Health-Auth" cmd /c "cd health-parent\health-auth-service && mvn spring-boot:run"
timeout /t 5 /nobreak >nul

REM 启动患者服务
echo [后端] 启动患者服务 (端口 8082)...
start "Health-Patient" cmd /c "cd health-parent\health-patient-service && mvn spring-boot:run"
timeout /t 5 /nobreak >nul

REM 启动健康管理服务
echo [后端] 启动健康管理服务 (端口 8083)...
start "Health-Management" cmd /c "cd health-parent\health-management-service && mvn spring-boot:run"
timeout /t 5 /nobreak >nul

REM 启动配置服务
echo [后端] 启动配置服务 (端口 8088)...
start "Config-Service" cmd /c "cd health-parent\services\config-service && mvn spring-boot:run"
timeout /t 10 /nobreak >nul

echo.
echo [成功] 后端服务启动完成！
echo.

REM 2. 启动前端服务
echo [2/3] 启动前端服务...
echo.

REM 检查node_modules是否存在
if not exist "health-web-admin\node_modules" (
    echo [前端] 安装依赖...
    cd health-web-admin
    call npm install
    cd ..
)

echo [前端] 启动开发服务器 (端口 3000)...
start "Health-Frontend" cmd /c "cd health-web-admin && npm run dev"

echo.
echo [成功] 前端服务启动完成！
echo.

REM 3. 显示访问地址
echo [3/3] 启动完成！
echo.
echo ================================
echo   访问地址
echo ================================
echo.
echo   前端地址:    http://localhost:3000
echo   API地址:     http://localhost:8080
echo   Swagger文档: http://localhost:8080/swagger-ui.html
echo.
echo   默认账号: admin
echo   默认密码: admin123
echo.
echo ================================
echo   提示
echo ================================
echo.
echo   - 各服务窗口可以独立查看日志
echo   - 关闭窗口即可停止对应服务
echo   - 如遇端口占用，请先停止占用进程
echo.
echo 按任意键退出此窗口...
pause >nul
