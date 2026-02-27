#!/bin/bash

# ================================================
# 健康管理系统 - 构建脚本
# ================================================

echo "================================"
echo "  健康管理系统 - 构建脚本"
echo "================================"

PROJECT_ROOT=$(cd "$(dirname "$0")/.." && pwd)
cd $PROJECT_ROOT

# 颜色定义
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

# 构建后端
build_backend() {
    echo -e "${YELLOW}构建后端服务...${NC}"
    cd $PROJECT_ROOT/health-parent
    mvn clean package -DskipTests
    echo -e "${GREEN}✓ 后端构建完成${NC}"
}

# 构建前端
build_frontend() {
    echo -e "${YELLOW}构建前端应用...${NC}"
    cd $PROJECT_ROOT/health-web-admin
    npm install
    npm run build
    echo -e "${GREEN}✓ 前端构建完成${NC}"
    echo -e "${GREEN}  输出目录: dist/${NC}"
}

# 主函数
main() {
    echo "请选择构建选项："
    echo "1. 构建后端"
    echo "2. 构建前端"
    echo "3. 构建全部"
    read -p "请输入选项 (1-3): " choice
    
    case $choice in
        1)
            build_backend
            ;;
        2)
            build_frontend
            ;;
        3)
            build_backend
            build_frontend
            ;;
        *)
            echo "无效选项"
            exit 1
            ;;
    esac
    
    echo ""
    echo "================================"
    echo -e "${GREEN}  构建完成！${NC}"
    echo "================================"
}

main
