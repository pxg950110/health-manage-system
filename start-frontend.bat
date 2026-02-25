@echo off
chcp 65001 >nul
echo ========================================
echo   Starting Frontend...
echo ========================================
echo.

cd /d %~dp0frontend

echo Installing dependencies...
call npm install

echo.
echo Starting frontend development server...
echo Frontend will be available at: http://localhost:3000
echo.

call npm run dev
