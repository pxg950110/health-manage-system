#!/bin/bash
# Redis集群初始化脚本

set -e

echo "========================================"
echo "Redis集群初始化"
echo "========================================"

# 密码
PASSWORD="health123"

# 等待Redis节点启动
echo "等待Redis节点启动..."
sleep 15

# 创建集群
echo "创建Redis集群..."
docker exec -it redis-1 redis-cli -a $PASSWORD --cluster create \
  redis-1:6379 \
  redis-2:6379 \
  redis-3:6379 \
  redis-4:6379 \
  redis-5:6379 \
  redis-6:6379 \
  --cluster-replicas 1 \
  --cluster-yes

# 等待集群稳定
sleep 5

# 检查集群状态
echo ""
echo "检查集群状态..."
docker exec -it redis-1 redis-cli -a $PASSWORD cluster nodes

echo ""
echo "集群信息:"
docker exec -it redis-1 redis-cli -a $PASSWORD cluster info

echo ""
echo "========================================"
echo "Redis集群初始化完成！"
echo "========================================"
echo ""
echo "访问Redis Insight: http://localhost:8001"
echo "连接信息:"
echo "  地址: redis-1"
echo "  端口: 6379"
echo "  密码: health123"
