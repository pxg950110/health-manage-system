@echo off
REM ================================================
REM 健康管理系统 - 测试问题修复脚本
REM ================================================

echo ================================
echo   测试问题自动修复
echo ================================
echo.

set PROJECT_ROOT=%~dp0..
cd %PROJECT_ROOT%

echo [1/5] 清理前端缓存...
cd health-web-admin
if exist "node_modules\.cache" rd /s /q "node_modules\.cache"
if exist "coverage" rd /s /q "coverage"
echo [完成] 前端缓存已清理
echo.

echo [2/5] 清理后端缓存...
cd %PROJECT_ROOT%\health-parent
call mvn clean -q
echo [完成] 后端缓存已清理
echo.

echo [3/5] 重新安装前端依赖...
cd %PROJECT_ROOT%\health-web-admin
if exist "node_modules" (
    echo [信息] 跳过安装（已存在node_modules）
    echo [提示] 如需重新安装，请删除node_modules目录
) else (
    echo [信息] 安装依赖中...
    call npm install --legacy-peer-deps --silent
)
echo.

echo [4/5] 验证环境...
where node >nul 2>nul
if %errorlevel% neq 0 (
    echo [错误] 未安装Node.js
    exit /b 1
)
echo [OK] Node.js: 
node -v

where java >nul 2>nul
if %errorlevel% neq 0 (
    echo [错误] 未安装Java
    exit /b 1
)
echo [OK] Java:
java -version 2>&1 | findstr "version"
echo.

echo [5/5] 运行基础测试...
cd %PROJECT_ROOT%\health-web-admin
echo [信息] 运行前端代码检查...
call npm run lint -- --fix
echo.

echo ================================
echo   修复完成！
echo ================================
echo.
echo 接下来可以运行：
echo   1. 前端测试: cd health-web-admin ^&^& npm run test:unit
echo   2. 后端测试: cd health-parent ^&^& mvn test
echo   3. 全部测试: scripts\test.bat
echo.
pause
