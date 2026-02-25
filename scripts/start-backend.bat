@echo off
echo ========================================
echo 启动健康管理后端服务
echo ========================================

echo.
echo [1/5] 启动 Gateway 网关服务...
start "Gateway" cmd /c "cd /d E:\appData\health-manager-system\health-parent && mvn spring-boot:run -pl health-gateway"
timeout /t 15 /nobreak > nul

echo [2/5] 启动 Auth 认证服务...
start "Auth" cmd /c "cd /d E:\appData\health-manager-system\health-parent && mvn spring-boot:run -pl health-auth-service"
timeout /t 15 /nobreak > nul

echo [3/5] 启动 Data 数据服务...
start "Data" cmd /c "cd /d E:\appData\health-manager-system\health-parent && mvn spring-boot:run -pl health-data-service"
timeout /t 15 /nobreak > nul

echo [4/5] 启动 Management 管理服务...
start "Management" cmd /c "cd /d E:\appData\health-manager-system\health-parent && mvn spring-boot:run -pl health-management-service"
timeout /t 15 /nobreak > nul

echo [5/5] 启动 Questionnaire 问卷服务...
start "Questionnaire" cmd /c "cd /d E:\appData\health-manager-system\health-parent && mvn spring-boot:run -pl health-questionnaire-service"

echo.
echo ========================================
echo 所有服务启动完成！
echo ========================================
echo.
echo 服务地址:
echo   Gateway:     http://localhost:8080
echo   Auth:        http://localhost:8081
echo   Data:        http://localhost:8083
echo   Management:  http://localhost:8084
echo   Questionnaire: http://localhost:8082
echo.
echo API文档: http://localhost:8080/swagger-ui.html
echo.
pause
