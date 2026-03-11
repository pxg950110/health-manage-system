@echo off
chcp 65001 >nul
echo ================================
echo 灰度发布管理工具
echo ================================
echo.
echo 请选择操作:
echo.
echo [1] 环境检查 - 检查新旧服务状态
echo [2] 服务验证 - 验证服务功能
echo [3] 性能监控 - 监控服务性能
echo [4] 紧急回滚 - 回滚到旧服务
echo [5] 查看报告 - 打开灰度发布报告
echo [0] 退出
echo.
set /p choice="请输入选项 (0-5): "

if "%choice%"=="1" goto check
if "%choice%"=="2" goto verify
if "%choice%"=="3" goto monitor
if "%choice%"=="4" goto rollback
if "%choice%"=="5" goto report
if "%choice%"=="0" goto end

echo 无效选项
pause
exit /b

:check
echo.
echo 执行环境检查...
powershell -ExecutionPolicy Bypass -File "%~dp0check-environment.ps1"
pause
exit /b

:verify
echo.
echo 执行服务验证...
powershell -ExecutionPolicy Bypass -File "%~dp0verify-services.ps1"
pause
exit /b

:monitor
echo.
echo 启动性能监控 (监控60分钟，每10秒采集一次)...
powershell -ExecutionPolicy Bypass -File "%~dp0monitor-services.ps1" -IntervalSeconds 10 -DurationMinutes 60
pause
exit /b

:rollback
echo.
echo ⚠️  警告：紧急回滚操作
echo 此操作将停止新服务并启动旧服务
echo.
set /p confirm="确认执行回滚？(输入 YES 确认): "
if "%confirm%"=="YES" (
    powershell -ExecutionPolicy Bypass -File "%~dp0emergency-rollback.ps1"
) else (
    echo 操作已取消
)
pause
exit /b

:report
echo.
echo 打开灰度发布报告...
start "" "E:\appData\health-manager-system\docs\grayscale-release-report-20260311.md"
exit /b

:end
exit /b
