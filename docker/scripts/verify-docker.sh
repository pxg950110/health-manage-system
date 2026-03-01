#!/bin/bash
# Docker环境验证脚本

set -e

echo "========================================"
echo "Docker环境验证"
echo "========================================"

# 颜色定义
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m'

PASS_COUNT=0
FAIL_COUNT=0

# 验证函数
check_pass() {
    echo -e "${GREEN}✓${NC} $1"
    ((PASS_COUNT++))
}

check_fail() {
    echo -e "${RED}✗${NC} $1"
    ((FAIL_COUNT++))
}

check_warn() {
    echo -e "${YELLOW}⚠${NC} $1"
}

# 1. 检查Docker是否安装
echo ""
echo "[1] 检查Docker安装..."
if command -v docker &> /dev/null; then
    DOCKER_VERSION=$(docker --version | awk '{print $3}' | sed 's/,//')
    check_pass "Docker已安装 (版本: $DOCKER_VERSION)"
else
    check_fail "Docker未安装"
    exit 1
fi

# 2. 检查Docker服务状态
echo ""
echo "[2] 检查Docker服务状态..."
if systemctl is-active --quiet docker; then
    check_pass "Docker服务正在运行"
else
    check_fail "Docker服务未运行"
fi

# 3. 检查Docker是否开机自启
echo ""
echo "[3] 检查Docker开机自启..."
if systemctl is-enabled --quiet docker; then
    check_pass "Docker已设置开机自启"
else
    check_warn "Docker未设置开机自启"
fi

# 4. 检查Docker Compose
echo ""
echo "[4] 检查Docker Compose..."
if docker compose version &> /dev/null; then
    COMPOSE_VERSION=$(docker compose version | awk '{print $4}' | sed 's/,//')
    check_pass "Docker Compose已安装 (版本: $COMPOSE_VERSION)"
else
    check_fail "Docker Compose未安装"
fi

# 5. 检查Docker镜像加速配置
echo ""
echo "[5] 检查Docker镜像加速配置..."
if [ -f /etc/docker/daemon.json ]; then
    if grep -q "registry-mirrors" /etc/docker/daemon.json; then
        check_pass "Docker镜像加速已配置"
    else
        check_warn "Docker镜像加速未配置"
    fi
else
    check_warn "/etc/docker/daemon.json 不存在"
fi

# 6. 检查Docker日志配置
echo ""
echo "[6] 检查Docker日志配置..."
if [ -f /etc/docker/daemon.json ]; then
    if grep -q "log-driver" /etc/docker/daemon.json; then
        check_pass "Docker日志驱动已配置"
    else
        check_warn "Docker日志驱动未配置"
    fi
fi

# 7. 检查Docker网络
echo ""
echo "[7] 检查Docker网络..."
DOCKER_NETWORKS=$(docker network ls --format '{{.Name}}' | wc -l)
if [ $DOCKER_NETWORKS -gt 0 ]; then
    check_pass "Docker网络正常 (发现 $DOCKER_NETWORKS 个网络)"
else
    check_warn "未发现Docker网络"
fi

# 8. 运行测试容器
echo ""
echo "[8] 运行测试容器..."
if docker run --rm hello-world > /dev/null 2>&1; then
    check_pass "Docker测试容器运行成功"
else
    check_fail "Docker测试容器运行失败"
fi

# 9. 检查Docker存储驱动
echo ""
echo "[9] 检查Docker存储驱动..."
STORAGE_DRIVER=$(docker info 2>/dev/null | grep 'Storage Driver' | awk '{print $3}')
if [ "$STORAGE_DRIVER" = "overlay2" ]; then
    check_pass "存储驱动为 overlay2"
else
    check_warn "存储驱动为 $STORAGE_DRIVER (推荐使用overlay2)"
fi

# 10. 检查Docker用户组
echo ""
echo "[10] 检查Docker用户组..."
if groups | grep -q docker; then
    check_pass "当前用户在docker组中"
else
    check_warn "当前用户不在docker组中"
fi

# 11. 检查系统资源
echo ""
echo "[11] 检查系统资源..."
TOTAL_MEM=$(free -g | awk '/^Mem:/{print $2}')
if [ $TOTAL_MEM -ge 4 ]; then
    check_pass "系统内存: ${TOTAL_MEM}GB"
else
    check_warn "系统内存不足: ${TOTAL_MEM}GB (推荐至少4GB)"
fi

DISK_SPACE=$(df -h /var/lib/docker | awk 'NR==2{print $4}' | sed 's/G//')
if [ ${DISK_SPACE%.*} -ge 50 ]; then
    check_pass "Docker磁盘空间: ${DISK_SPACE}"
else
    check_warn "Docker磁盘空间不足: ${DISK_SPACE} (推荐至少50GB)"
fi

# 12. 检查端口占用
echo ""
echo "[12] 检查关键端口..."
PORTS=(2181 9092 6379 9090 3000 9200 5601 5000 9000)
OCCUPIED_PORTS=()

for port in "${PORTS[@]}"; do
    if netstat -tuln 2>/dev/null | grep -q ":$port " || ss -tuln 2>/dev/null | grep -q ":$port "; then
        OCCUPIED_PORTS+=($port)
    fi
done

if [ ${#OCCUPIED_PORTS[@]} -eq 0 ]; then
    check_pass "所有关键端口未被占用"
else
    check_warn "以下端口已被占用: ${OCCUPIED_PORTS[*]}"
fi

# 输出总结
echo ""
echo "========================================"
echo "验证结果汇总"
echo "========================================"
echo -e "${GREEN}通过: $PASS_COUNT${NC}"
echo -e "${RED}失败: $FAIL_COUNT${NC}"
echo "总计: $((PASS_COUNT + FAIL_COUNT))"

if [ $FAIL_COUNT -eq 0 ]; then
    echo ""
    echo -e "${GREEN}Docker环境验证通过！${NC}"
    exit 0
else
    echo ""
    echo -e "${RED}Docker环境验证失败，请检查上述问题！${NC}"
    exit 1
fi
