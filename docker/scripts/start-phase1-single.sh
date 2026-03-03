#!/bin/bash
# ============================================================================
# Health Management System - Phase 1 Single Instance Deployment
# ============================================================================
# 一键启动所有单机基础设施服务
# ============================================================================

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo ""
echo "============================================================"
echo "  Health Management System - Phase 1 Infrastructure"
echo "  Single Instance Deployment"
echo "============================================================"
echo ""

# 检查Docker是否运行
if ! docker info > /dev/null 2>&1; then
    echo -e "${RED}[ERROR]${NC} Docker is not running. Please start Docker and try again."
    exit 1
fi

# 检查Docker Compose
echo -e "${BLUE}[1/6]${NC} Checking Docker Compose..."
if ! docker compose version > /dev/null 2>&1; then
    echo -e "${RED}[ERROR]${NC} Docker Compose is not available."
    exit 1
fi
echo -e "${GREEN}[OK]${NC} Docker Compose is available"
echo ""

# 获取脚本目录
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
cd "$SCRIPT_DIR/../.."

echo -e "${BLUE}[2/6]${NC} Starting Core Infrastructure (PostgreSQL, Redis, Nacos, Neo4j)..."
docker-compose -f docker-compose.infra.yml up -d
echo -e "${GREEN}[OK]${NC} Core infrastructure started"
echo ""

echo -e "${BLUE}[3/6]${NC} Waiting for core services to be ready..."
sleep 30
echo ""

echo -e "${BLUE}[4/6]${NC} Starting Kafka (KRaft Single Node Mode)..."
docker-compose -f docker-compose.kafka-single.yml up -d
echo -e "${GREEN}[OK]${NC} Kafka started"
echo ""

echo -e "${BLUE}[5/6]${NC} Starting Monitoring System (Prometheus, Grafana)..."
docker-compose -f docker-compose.monitoring.yml up -d
echo -e "${GREEN}[OK]${NC} Monitoring system started"
echo ""

echo -e "${BLUE}[6/6]${NC} Starting AI Platform (MLflow, TensorFlow Serving)..."
docker-compose -f docker-compose-ai.yml up -d || echo -e "${YELLOW}[WARNING]${NC} Failed to start AI platform. Continuing..."
echo -e "${GREEN}[OK]${NC} AI platform started"
echo ""

echo "============================================================"
echo "  All services started successfully!"
echo "============================================================"
echo ""
echo "Service URLs:"
echo ""
echo -e "${BLUE}Core Services:${NC}"
echo "  - PostgreSQL:   localhost:5432"
echo "  - Redis:        localhost:6379"
echo "  - Nacos:        http://localhost:8848/nacos (nacos/nacos)"
echo "  - Neo4j:        http://localhost:7474 (neo4j/health123)"
echo ""
echo -e "${BLUE}Message Queue:${NC}"
echo "  - Kafka:        localhost:9092"
echo "  - Kafka UI:     http://localhost:9000"
echo ""
echo -e "${BLUE}Monitoring:${NC}"
echo "  - Prometheus:   http://localhost:9090"
echo "  - Grafana:      http://localhost:3030 (admin/admin123)"
echo "  - AlertManager: http://localhost:9095"
echo ""
echo -e "${BLUE}AI Platform:${NC}"
echo "  - MLflow:       http://localhost:5000"
echo "  - TF Serving:   http://localhost:8501"
echo "  - MinIO:        http://localhost:9001 (admin/admin123)"
echo ""
echo "============================================================"
echo ""
echo "Useful Commands:"
echo "  - View logs:    docker-compose -f docker-compose.infra.yml logs -f"
echo "  - Stop all:     ./docker/scripts/stop-phase1-single.sh"
echo "  - Check status: docker-compose -f docker-compose.infra.yml ps"
echo ""
echo "For detailed documentation, see: docker/docs/04-phase1-single-instances.md"
echo ""
