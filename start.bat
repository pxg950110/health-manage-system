@echo off
chcp 65001 >nul
echo ========================================
echo   Health Management System - Local Start
echo ========================================
echo.

echo [1/4] Checking environment...
python --version >nul 2>&1
if errorlevel 1 (
    echo ERROR: Python not found!
    exit /b 1
)
node --version >nul 2>&1
if errorlevel 1 (
    echo ERROR: Node.js not found!
    exit /b 1
)
echo OK: Python and Node.js found
echo.

echo [2/4] Creating database...
echo Please ensure PostgreSQL is running on 127.0.0.1:5432
echo User: postgres, Password: 123456
echo.
echo Run this command in PostgreSQL to create database:
echo   CREATE DATABASE health_db;
echo.
pause

echo [3/4] Initializing database tables...
cd /d %~dp0backend
set ANTHROPIC_API_KEY=84bdae8d7d0044dfaa17a915ba4da223.djeustiJmS2PaoEi
python init_db.py
if errorlevel 1 (
    echo ERROR: Database initialization failed!
    echo Please check PostgreSQL connection and create 'health_db' database
    pause
    exit /b 1
)
echo OK: Database initialized
echo.

echo [4/4] Starting services...
echo.
echo Backend will start on http://localhost:8000
echo API Docs: http://localhost:8000/docs
echo.
echo Press Ctrl+C to stop the backend
echo.

uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload
