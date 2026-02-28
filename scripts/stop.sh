#!/bin/bash

# ================================================
# 健康管理系统 - 停止脚本
# ================================================

echo "================================"
echo "  健康管理系统 - 停止脚本"
echo "================================"

# 停止后端服务
echo "停止后端服务..."
pkill -f "health-gateway.jar"
pkill -f "health-auth-service.jar"
pkill -f "health-patient-service.jar"
pkill -f "health-management-service.jar"
pkill -f "health-followup-service.jar"
pkill -f "health-questionnaire-service.jar"
pkill -f "health-ai-service.jar"
pkill -f "config-service.jar"

# 停止前端服务
echo "停止前端服务..."
pkill -f "vite"

echo "✓ 所有服务已停止"
