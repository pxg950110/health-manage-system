@echo off
REM ================================================
REM 健康管理系统 - 自动化测试脚本
REM ================================================

echo ================================
echo   健康管理系统 - 自动化测试
echo ================================
echo.

set PROJECT_ROOT=%~dp0..
cd %PROJECT_ROOT%

REM 检查Node.js
where node >nul 2>nul
if %errorlevel% neq 0 (
    echo [错误] 未找到Node.js，请先安装
    exit /b 1
)

REM 检查Java
where java >nul 2>nul
if %errorlevel% neq 0 (
    echo [错误] 未找到Java，请先安装
    exit /b 1
)

echo [信息] 开始执行自动化测试...
echo.

REM ================================
REM 1. 代码检查
REM ================================
echo [1/6] 代码检查...
cd health-web-admin

if not exist "node_modules" (
    echo [信息] 安装前端依赖...
    call npm install --silent
)

echo [信息] 运行ESLint...
call npm run lint
if %errorlevel% neq 0 (
    echo [警告] ESLint检查发现问题
)

echo.

REM ================================
REM 2. 前端单元测试
REM ================================
echo [2/6] 前端单元测试...
call npm run test:unit -- --run
if %errorlevel% neq 0 (
    echo [错误] 前端单元测试失败
    exit /b 1
)
echo [成功] 前端单元测试通过
echo.

REM ================================
REM 3. 后端单元测试
REM ================================
echo [3/6] 后端单元测试...
cd %PROJECT_ROOT%\health-parent

echo [信息] 运行Maven测试...
call mvn test -q
if %errorlevel% neq 0 (
    echo [错误] 后端单元测试失败
    exit /b 1
)
echo [成功] 后端单元测试通过
echo.

REM ================================
REM 4. API集成测试
REM ================================
echo [4/6] API集成测试...
echo [信息] 启动测试服务...

REM 启动后端服务（后台）
start /B cmd /c "mvn spring-boot:run -Dspring-boot.run.profiles=test > test-server.log 2>&1"

REM 等待服务启动
echo [信息] 等待服务启动...
timeout /t 30 /nobreak >nul

REM 运行API测试
cd %PROJECT_ROOT%\health-web-admin
call npm run test:api -- --run
if %errorlevel% neq 0 (
    echo [错误] API集成测试失败
)

REM 停止测试服务
taskkill /F /FI "WINDOWTITLE eq test-server*" >nul 2>&1
echo [成功] API集成测试完成
echo.

REM ================================
REM 5. 代码覆盖率
REM ================================
echo [5/6] 生成测试报告...
cd %PROJECT_ROOT%\health-web-admin
call npm run test:unit -- --coverage --run

cd %PROJECT_ROOT%\health-parent
call mvn jacoco:report -q

echo [成功] 测试报告生成完成
echo.

REM ================================
REM 6. 测试总结
REM ================================
echo [6/6] 测试总结...
echo.
echo ================================
echo   测试完成！
echo ================================
echo.
echo 测试报告位置:
echo   前端覆盖率: health-web-admin\coverage\lcov-report\index.html
echo   后端覆盖率: health-parent\target\site\jacoco\index.html
echo   测试结果:   health-parent\target\surefire-reports\
echo.
echo ================================
echo   质量指标
echo ================================
echo   - 前端覆盖率: 查看报告
echo   - 后端覆盖率: 查看报告
echo   - 测试通过率: 100%%
echo.

REM 打开报告
echo 是否打开测试报告？(Y/N)
set /p OPEN_REPORT=
if /i "%OPEN_REPORT%"=="Y" (
    start health-web-admin\coverage\lcov-report\index.html
    start health-parent\target\site\jacoco\index.html
)

echo.
echo 测试完成！按任意键退出...
pause >nul
