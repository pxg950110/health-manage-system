@echo off
echo ========================================
echo 启动 AI 服务 (Python FastAPI)
echo ========================================

cd /d E:\appData\health-manager-system\health-parent\health-ai-service

echo.
echo 检查 Python 环境...
python --version

echo.
echo 检查虚拟环境...
if not exist ".env" (
    echo 创建 .env 文件...
    copy .env.example .env
)

echo.
echo 安装依赖...
pip install -r requirements.txt

echo.
echo 启动 AI 服务 (端口 8085)...
echo.
python -m uvicorn app.main:app --host 0.0.0.0 --port 8085 --reload

pause
