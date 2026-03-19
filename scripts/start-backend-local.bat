@echo off
echo ========================================
echo 启动健康管理后端服务 (本地开发 - 无需Nacos)
echo ========================================
echo.
echo [1/5] 启动 Gateway 网关服务...
start "Gateway" cmd /c "cd /d E:\appData\health-manager-system\health-parent && mvn spring-boot:run -pl health-gateway -Dspring-boot.run.profiles=local

echo.
echo [2/5] 启动 Auth 认证服务...
start "Auth" cmd /c "cd /d E:\appData\health-manager-system\health-parent && mvn spring-boot:run -pl health-auth-service -Dspring-boot.run.profiles=local

echo.
echo [3/5] 启动数据数据服务...
start "Data" cmd /c "cd /d E:\appData\health-manager-system\health-parent && mvn spring-boot:run -pl health-data-service -Dspring-boot.run.profiles=local

echo.
echo[4/5] 启动 Management 管理服务...
start "Management" cmd /c "cd /d E:\appData\health-manager-system\health-parent && mvn spring-boot:run -pl health-management-service -Dspring-boot.run.profiles=local

echo.
echo ========================================
echo 所有服务启动完成!
echo ========================================
echo.
echo 服务地址:
echo   Gateway:     http://localhost:8080
echo   Auth:        http://localhost:8081
echo   Data:        http://localhost:8082
echo   Management:  http://localhost:8084
echo.
echo API文档: http://localhost:8080/swagger-ui.html
echo.
pause
