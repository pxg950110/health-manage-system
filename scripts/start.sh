#!/bin/bash

# ================================================
# 健康管理系统 - 快速启动脚本
# ================================================

echo "================================"
echo "  健康管理系统 - 启动脚本"
echo "================================"
echo ""

# 颜色定义
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# 项目根目录
PROJECT_ROOT=$(cd "$(dirname "$0")/.." && pwd)
cd $PROJECT_ROOT

# 检查Java
check_java() {
    if command -v java &> /dev/null; then
        JAVA_VERSION=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2 | cut -d'.' -f1)
        if [ "$JAVA_VERSION" -ge 17 ]; then
            echo -e "${GREEN}✓ Java $JAVA_VERSION 已安装${NC}"
            return 0
        else
            echo -e "${RED}✗ Java版本过低，需要Java 17+${NC}"
            return 1
        fi
    else
        echo -e "${RED}✗ Java未安装${NC}"
        return 1
    fi
}

# 检查Node.js
check_node() {
    if command -v node &> /dev/null; then
        NODE_VERSION=$(node -v | cut -d'v' -f2 | cut -d'.' -f1)
        if [ "$NODE_VERSION" -ge 18 ]; then
            echo -e "${GREEN}✓ Node.js $(node -v) 已安装${NC}"
            return 0
        else
            echo -e "${RED}✗ Node.js版本过低，需要18+${NC}"
            return 1
        fi
    else
        echo -e "${RED}✗ Node.js未安装${NC}"
        return 1
    fi
}

# 检查PostgreSQL
check_postgres() {
    if command -v psql &> /dev/null; then
        echo -e "${GREEN}✓ PostgreSQL 已安装${NC}"
        return 0
    else
        echo -e "${YELLOW}! PostgreSQL未安装${NC}"
        return 1
    fi
}

# 检查Redis
check_redis() {
    if command -v redis-cli &> /dev/null; then
        if redis-cli ping &> /dev/null; then
            echo -e "${GREEN}✓ Redis 运行中${NC}"
            return 0
        else
            echo -e "${YELLOW}! Redis未运行${NC}"
            return 1
        fi
    else
        echo -e "${YELLOW}! Redis未安装${NC}"
        return 1
    fi
}

# 启动后端服务
start_backend() {
    echo ""
    echo -e "${YELLOW}启动后端服务...${NC}"
    
    cd $PROJECT_ROOT/health-parent
    
    # 检查是否已编译
    if [ ! -f "health-gateway/target/health-gateway.jar" ]; then
        echo "编译后端项目..."
        mvn clean package -DskipTests -q
    fi
    
    # 启动服务
    services=(
        "health-gateway"
        "health-auth-service"
        "health-patient-service"
        "health-management-service"
        "health-followup-service"
        "health-questionnaire-service"
        "health-ai-service"
        "config-service"
    )
    
    for service in "${services[@]}"; do
        if [ -f "$service/target/$service.jar" ]; then
            echo "启动 $service..."
            nohup java -jar $service/target/$service.jar --spring.profiles.active=dev > logs/$service.log 2>&1 &
            sleep 2
        fi
    done
    
    echo -e "${GREEN}✓ 后端服务启动完成${NC}"
}

# 启动前端服务
start_frontend() {
    echo ""
    echo -e "${YELLOW}启动前端服务...${NC}"
    
    cd $PROJECT_ROOT/health-web-admin
    
    # 安装依赖
    if [ ! -d "node_modules" ]; then
        echo "安装前端依赖..."
        npm install --silent
    fi
    
    # 启动开发服务器
    echo "启动开发服务器..."
    nohup npm run dev > ../logs/frontend.log 2>&1 &
    
    echo -e "${GREEN}✓ 前端服务启动完成${NC}"
    echo -e "${GREEN}  访问地址: http://localhost:3000${NC}"
}

# 创建日志目录
create_logs_dir() {
    mkdir -p $PROJECT_ROOT/logs
}

# 主函数
main() {
    echo "检查系统环境..."
    echo ""
    
    # 环境检查
    check_java
    check_node
    check_postgres
    check_redis
    
    echo ""
    read -p "是否继续启动服务？(y/n) " -n 1 -r
    echo ""
    
    if [[ ! $REPLY =~ ^[Yy]$ ]]; then
        echo "已取消启动"
        exit 0
    fi
    
    # 创建日志目录
    create_logs_dir
    
    # 启动服务
    start_backend
    start_frontend
    
    echo ""
    echo "================================"
    echo -e "${GREEN}  所有服务启动完成！${NC}"
    echo "================================"
    echo ""
    echo "访问地址："
    echo "  前端：http://localhost:3000"
    echo "  API：http://localhost:8080"
    echo "  Swagger：http://localhost:8080/swagger-ui.html"
    echo ""
    echo "日志位置：$PROJECT_ROOT/logs/"
    echo ""
}

# 运行主函数
main
