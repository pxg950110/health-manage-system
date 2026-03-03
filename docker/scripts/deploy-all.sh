#!/bin/bash
# ============================================================================
# Phase 1 单实例部署脚本
# Phase 1 Single Instance Deployment Script
# ============================================================================
# 使用方式:
#   ./deploy-all.sh              # 部署所有服务
#   ./deploy-all.sh kafka        # 仅部署 Kafka
#   ./deploy-all.sh redis        # 仅部署 Redis
#   ./deploy-all.sh monitoring   # 仅部署监控
#   ./deploy-all.sh ai           # 仅部署 AI 平台
#   ./deploy-all.sh tracing      # 仅部署链路追踪
#   ./deploy-all.sh stop         # 停止所有服务
#   ./deploy-all.sh status       # 查看服务状态
# ============================================================================

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 获取脚本目录
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
DOCKER_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"

# 日志函数
log_info() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

log_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

log_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# 检查 Docker 和 Docker Compose
check_prerequisites() {
    log_info "检查依赖..."

    if ! command -v docker &> /dev/null; then
        log_error "Docker 未安装，请先安装 Docker"
        exit 1
    fi

    if ! command -v docker-compose &> /dev/null; then
        log_error "Docker Compose 未安装，请先安装 Docker Compose"
        exit 1
    fi

    log_success "依赖检查通过"
}

# 创建必要的目录
create_directories() {
    log_info "创建必要的目录..."

    mkdir -p "$DOCKER_DIR/config/redis"
    mkdir -p "$DOCKER_DIR/config/prometheus"
    mkdir -p "$DOCKER_DIR/config/alertmanager/templates"
    mkdir -p "$DOCKER_DIR/config/grafana/provisioning/datasources"
    mkdir -p "$DOCKER_DIR/config/grafana/provisioning/dashboards"
    mkdir -p "$DOCKER_DIR/config/grafana/dashboards"
    mkdir -p "$DOCKER_DIR/config/nginx"
    mkdir -p "$DOCKER_DIR/scripts"
    mkdir -p "$DOCKER_DIR/data/models"
    mkdir -p "$DOCKER_DIR/data/mlflow"

    log_success "目录创建完成"
}

# 部署 Kafka (KRaft模式)
deploy_kafka() {
    log_info "部署 Kafka (KRaft模式)..."

    cd "$DOCKER_DIR"
    docker-compose -f docker-compose.kafka-kraft.yml up -d

    log_success "Kafka 部署完成"
    log_info "Kafka UI: http://localhost:9002"
    log_info "Kafka Broker: localhost:9092"
}

# 部署 Redis
deploy_redis() {
    log_info "部署 Redis (单机模式)..."

    cd "$DOCKER_DIR"
    docker-compose -f docker-compose.redis-single.yml up -d

    log_success "Redis 部署完成"
    log_info "Redis Insight: http://localhost:8001"
    log_info "Redis Commander: http://localhost:8081"
    log_info "Redis: localhost:6379"
}

# 部署监控系统
deploy_monitoring() {
    log_info "部署监控系统..."

    cd "$DOCKER_DIR"
    docker-compose -f docker-compose.monitoring.yml up -d

    log_success "监控系统部署完成"
    log_info "Prometheus: http://localhost:9090"
    log_info "Grafana: http://localhost:3000 (admin/admin123)"
    log_info "AlertManager: http://localhost:9093"
    log_info "Node Exporter: http://localhost:9100/metrics"
}

# 部署 AI 平台
deploy_ai() {
    log_info "部署 AI 平台..."

    cd "$DOCKER_DIR"
    docker-compose -f docker-compose.ai.yml up -d

    # 等待服务启动
    log_info "等待服务启动 (60秒)..."
    sleep 60

    log_success "AI 平台部署完成"
    log_info "MLflow: http://localhost:5000"
    log_info "TensorFlow Serving (REST): http://localhost:8501"
    log_info "TensorFlow Serving (gRPC): localhost:8500"
    log_info "Jupyter: http://localhost:8888 (token: jupyter123)"
    log_info "MinIO: http://localhost:9001 (minioadmin/minioadmin123)"
}

# 部署链路追踪
deploy_tracing() {
    log_info "部署链路追踪系统..."

    cd "$DOCKER_DIR"
    docker-compose -f docker-compose.skywalking.yml up -d

    # 等待 Elasticsearch 启动
    log_info "等待 Elasticsearch 启动 (60秒)..."
    sleep 60

    log_success "链路追踪系统部署完成"
    log_info "SkyWalking UI: http://localhost:8080"
    log_info "Elasticsearch: http://localhost:9200"
    log_info "OAP Server: http://localhost:12800"
    log_info "Jaeger UI: http://localhost:16686"
}

# 停止所有服务
stop_all() {
    log_info "停止所有服务..."

    cd "$DOCKER_DIR"

    docker-compose -f docker-compose.kafka-kraft.yml down
    docker-compose -f docker-compose.redis-single.yml down
    docker-compose -f docker-compose.monitoring.yml down
    docker-compose -f docker-compose.ai.yml down
    docker-compose -f docker-compose.skywalking.yml down

    log_success "所有服务已停止"
}

# 查看服务状态
show_status() {
    log_info "服务状态:"

    cd "$DOCKER_DIR"

    echo ""
    echo "=== Kafka (KRaft) ==="
    docker-compose -f docker-compose.kafka-kraft.yml ps

    echo ""
    echo "=== Redis ==="
    docker-compose -f docker-compose.redis-single.yml ps

    echo ""
    echo "=== Monitoring ==="
    docker-compose -f docker-compose.monitoring.yml ps

    echo ""
    echo "=== AI Platform ==="
    docker-compose -f docker-compose.ai.yml ps

    echo ""
    echo "=== Tracing ==="
    docker-compose -f docker-compose.skywalking.yml ps
}

# 部署所有服务
deploy_all() {
    log_info "开始基础设施部署..."
    echo ""

    check_prerequisites
    create_directories

    # 按依赖顺序部署
    deploy_kafka
    echo ""

    deploy_redis
    echo ""

    deploy_monitoring
    echo ""

    deploy_ai
    echo ""

    deploy_tracing
    echo ""

    log_success "=========================================="
    log_success "Phase 1 部署完成!"
    log_success "=========================================="
    echo ""
    log_info "服务访问地址:"
    echo "  - Kafka UI:         http://localhost:9002"
    echo "  - Redis Insight:    http://localhost:8001"
    echo "  - Prometheus:       http://localhost:9090"
    echo "  - Grafana:          http://localhost:3000"
    echo "  - AlertManager:     http://localhost:9093"
    echo "  - MLflow:           http://localhost:5000"
    echo "  - TF Serving:       http://localhost:8501"
    echo "  - Jupyter:          http://localhost:8888"
    echo "  - MinIO Console:    http://localhost:9001"
    echo "  - SkyWalking UI:    http://localhost:8080"
    echo "  - Jaeger UI:        http://localhost:16686"
    echo ""
}

# 主函数
main() {
    case "${1:-all}" in
        kafka)
            check_prerequisites
            deploy_kafka
            ;;
        redis)
            check_prerequisites
            deploy_redis
            ;;
        monitoring)
            check_prerequisites
            deploy_monitoring
            ;;
        ai)
            check_prerequisites
            deploy_ai
            ;;
        tracing)
            check_prerequisites
            deploy_tracing
            ;;
        stop)
            stop_all
            ;;
        status)
            show_status
            ;;
        all)
            deploy_all
            ;;
        *)
            echo "使用方式: $0 [kafka|redis|monitoring|ai|tracing|stop|status|all]"
            echo ""
            echo "命令:"
            echo "  kafka      - 仅部署 Kafka"
            echo "  redis      - 仅部署 Redis"
            echo "  monitoring - 仅部署监控系统"
            echo "  ai         - 仅部署 AI 平台"
            echo "  tracing    - 仅部署链路追踪"
            echo "  stop       - 停止所有服务"
            echo "  status     - 查看服务状态"
            echo "  all        - 部署所有服务 (默认)"
            exit 1
            ;;
    esac
}

# 执行主函数
main "$@"
