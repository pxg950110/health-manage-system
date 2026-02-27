@echo off
REM ================================================
REM 健康管理系统 - 停止脚本
REM ================================================

echo ================================
echo   健康管理系统 - 停止脚本
echo ================================
echo.

echo [信息] 正在停止所有服务...
echo.

REM 停止Java服务
echo [后端] 停止Java服务...
taskkill /F /FI "WINDOWTITLE eq Health-*" >nul 2>&1
taskkill /F /FI "WINDOWTITLE eq Config-*" >nul 2>&1

REM 停止Node服务
echo [前端] 停止Node服务...
taskkill /F /FI "WINDOWTITLE eq Health-Frontend" >nul 2>&1
taskkill /F /IM node.exe >nul 2>&1

REM 停止Java进程（备用）
taskkill /F /IM java.exe >nul 2>&1

echo.
echo [成功] 所有服务已停止！
echo.
pause
