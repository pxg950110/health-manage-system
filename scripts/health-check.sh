#!/bin/bash

# ========================================
# 健康管理系统 - 服务健康检查脚本
# ========================================
# 用途: 检查所有微服务的健康状态
# 使用: ./health-check.sh
# ========================================

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 服务列表
SERVICES=(
    "health-gateway:8080"
    "health-auth-service:8081"
    "health-user-service:8082"
    "health-data-service:8083"
    "health-alert-service:8084"
    "health-integration-service:8085"
)

# 计数器
TOTAL=${#SERVICES[@]}
SUCCESS=0
FAILED=0

echo "========================================"
echo "健康管理系统 - 服务健康检查"
echo "检查时间: $(date '+%Y-%m-%d %H:%M:%S')"
echo "========================================"
echo ""

for service_port in "${SERVICES[@]}"; do
    service=$(echo "$service_port" | cut -d: -f1)
    port=$(echo "$service_port" | cut -d: -f2)
    url="http://localhost:${port}/actuator/health"
    
    # 尝试健康检查
    response=$(curl -s -o /dev/null -w "%{http_code}" --max-time 5 "$url" 2>/dev/null || echo "000")
    
    if [ "$response" -eq 200 ]; then
        echo -e "${GREEN}✅${NC} $service (端口: $port) - 状态: 正常"
        ((SUCCESS++))
    else
        echo -e "${RED}❌${NC} $service (端口: $port) - 状态: 异常 (HTTP $response)"
        ((FAILED++))
    fi
done

echo ""
echo "========================================"
echo "检查结果汇总:"
echo "  总计: $TOTAL 个服务"
echo -e "  ${GREEN}正常: $SUCCESS${NC}"
echo -e "  ${RED}异常: $FAILED${NC}"
echo "========================================"

# 如果有失败的服务，返回非零状态码
if [ $FAILED -gt 0 ]; then
    exit 1
fi

exit 0
