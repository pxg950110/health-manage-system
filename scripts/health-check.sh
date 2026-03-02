#!/bin/bash
# 健康检查脚本
# 检查所有服务的健康状态

set -e

# 配置
GATEWAY_URL="${GATEWAY_URL:-http://localhost:8080}"
TIMEOUT="${TIMEOUT:-5}"
MAX_RETRIES="${MAX_RETRIES:-3}"

# 颜色
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m'

# 服务端点配置
declare -A SERVICES=(
    ["API Gateway"]="${GATEWAY_URL}/actuator/health"
    ["Auth Service"]="${GATEWAY_URL}/auth/actuator/health"
    ["User Service"]="${GATEWAY_URL}/user/actuator/health"
    ["Data Service"]="${GATEWAY_URL}/data/actuator/health"
    ["Questionnaire Service"]="${GATEWAY_URL}/questionnaire/actuator/health"
    ["Alert Service"]="${GATEWAY_URL}/alert/actuator/health"
    ["AI Service"]="http://localhost:8085/health"
    ["Frontend"]="http://localhost:80"
)

echo "========================================"
echo "健康管理系统 - 服务健康检查"
echo "========================================"
echo ""

ALL_HEALTHY=true

for service in "${!SERVICES[@]}"; do
    url="${SERVICES[$service]}"
    status="${RED}❌ DOWN${NC}"
    details=""

    for i in $(seq 1 $MAX_RETRIES); do
        response=$(curl -s -o /dev/null -w "%{http_code}" --connect-timeout $TIMEOUT "$url" 2>/dev/null || echo "000")

        if [ "$response" = "200" ] || [ "$response" = "302" ]; then
            # 获取详细健康信息
            health_json=$(curl -s --connect-timeout $TIMEOUT "$url" 2>/dev/null || echo "{}")
            status_text=$(echo "$health_json" | grep -o '"status":"[^"]*"' | cut -d'"' -f4 2>/dev/null || echo "UP")

            if [ "$status_text" = "UP" ] || [ "$status_text" = "healthy" ]; then
                status="${GREEN}✅ UP${NC}"
                details=" (HTTP $response)"
                break
            else
                status="${YELLOW}⚠️ DEGRADED${NC}"
                details=" (HTTP $response, status: $status_text)"
            fi
        elif [ "$response" = "404" ]; then
            # 可能没有 actuator 端点，尝试根路径
            root_response=$(curl -s -o /dev/null -w "%{http_code}" --connect-timeout $TIMEOUT "$(dirname $url)" 2>/dev/null || echo "000")
            if [ "$root_response" = "200" ]; then
                status="${GREEN}✅ UP${NC}"
                details=" (HTTP $root_response)"
                break
            fi
        fi

        if [ $i -lt $MAX_RETRIES ]; then
            sleep 2
        fi
    done

    printf "%-25s %s%s\n" "$service:" "$status" "$details"

    if [[ "$status" == *"DOWN"* ]] || [[ "$status" == *"DEGRADED"* ]]; then
        ALL_HEALTHY=false
    fi
done

echo ""
echo "========================================"

if [ "$ALL_HEALTHY" = true ]; then
    echo -e "${GREEN}所有服务运行正常!${NC}"
    exit 0
else
    echo -e "${RED}部分服务异常，请检查!${NC}"
    exit 1
fi
