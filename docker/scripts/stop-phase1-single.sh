#!/bin/bash
# ============================================================================
# Health Management System - Phase 1 Stop All Services
# ============================================================================

echo ""
echo "============================================================"
echo "  Health Management System - Phase 1 Infrastructure"
echo "  Stopping All Services"
echo "============================================================"
echo ""

# 获取脚本目录
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
cd "$SCRIPT_DIR/../.."

echo "[1/5] Stopping AI Platform..."
docker-compose -f docker-compose-ai.yml down
echo ""

echo "[2/5] Stopping Monitoring System..."
docker-compose -f docker-compose.monitoring.yml down
echo ""

echo "[3/5] Stopping Kafka..."
docker-compose -f docker-compose.kafka-single.yml down
echo ""

echo "[4/5] Stopping Core Infrastructure..."
docker-compose -f docker-compose.infra.yml down
echo ""

echo "[5/5] Cleanup..."
echo "Removing stopped containers..."
docker container prune -f > /dev/null 2>&1
echo ""

echo "============================================================"
echo "  All services stopped successfully!"
echo "============================================================"
echo ""
echo "Note: Data volumes are preserved. To remove data, use:"
echo "  docker-compose -f docker-compose.infra.yml down -v"
echo ""
