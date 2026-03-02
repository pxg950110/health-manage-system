#!/bin/bash
# 服务快速更新脚本
# 用于快速拉取和重启单个或多个服务

set -e

# 配置
REGISTRY="${REGISTRY:-ghcr.io}"
IMAGE_PREFIX="${IMAGE_PREFIX:-health-system}"
COMPOSE_FILE="${COMPOSE_FILE:-docker-compose.yml}"

# 颜色
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m'

log_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

show_help() {
    cat << EOF
服务快速更新脚本

用法: $0 [服务名称] [镜像标签]

服务名称:
  gateway              - API 网关
  auth                 - 认证服务
  user                 - 用户服务
  data                 - 健康数据服务
  questionnaire        - 问卷服务
  alert                - 告警服务
  ai                   - AI 服务
  frontend             - 前端
  all                  - 更新所有服务

示例:
  $0 gateway latest
  $0 auth develop
  $0 all latest

环境变量:
  REGISTRY     - Docker 镜像仓库地址
  IMAGE_PREFIX - 镜像前缀
  IMAGE_TAG    - 默认镜像标签
  GITHUB_TOKEN - GitHub 认证令牌

EOF
}

# 服务映射
declare -A SERVICE_MAP=(
    ["gateway"]="health-gateway"
    ["auth"]="health-auth-service"
    ["user"]="health-user-service"
    ["data"]="health-data-service"
    ["questionnaire"]="health-questionnaire-service"
    ["alert"]="health-alert-service"
    ["ai"]="health-ai-service"
    ["frontend"]="health-frontend"
)

# 检查参数
if [ $# -lt 1 ]; then
    show_help
    exit 1
fi

SERVICE_NAME=$1
IMAGE_TAG=${2:-${IMAGE_TAG:-latest}}

# 认证
if [ -n "$GITHUB_TOKEN" ]; then
    log_info "配置容器镜像认证..."
    echo "${GITHUB_TOKEN}" | docker login ${REGISTRY} -u ${GITHUB_ACTOR:-github} --password-stdin
fi

# 更新函数
update_service() {
    local service_key=$1
    local tag=$2
    local service_name="${SERVICE_MAP[$service_key]}"

    if [ -z "$service_name" ]; then
        log_error "未知服务: $service_key"
        return 1
    fi

    local image="${REGISTRY}/${IMAGE_PREFIX}/${service_name}:${tag}"

    log_info "更新服务: $service_name"
    log_info "镜像: $image"

    # 拉取新镜像
    log_info "拉取镜像..."
    docker pull "$image" || {
        log_error "拉取镜像失败"
        return 1
    }

    # 更新 docker-compose 中的镜像
    log_info "更新容器..."
    docker-compose -f ${COMPOSE_FILE} up -d --no-deps "$service_name"

    # 等待服务启动
    log_info "等待服务启动..."
    sleep 10

    # 检查容器状态
    if docker-compose -f ${COMPOSE_FILE} ps | grep -q "${service_name}.*Exit"; then
        log_error "$service_name 启动失败!"
        docker-compose -f ${COMPOSE_FILE} logs --tail=50 "$service_name"
        return 1
    fi

    log_info "$service_name 更新成功!"
}

# 主逻辑
if [ "$SERVICE_NAME" = "all" ]; then
    log_info "更新所有服务..."
    for svc in "${!SERVICE_MAP[@]}"; do
        update_service "$svc" "$IMAGE_TAG" || {
            log_error "更新 $svc 失败，继续..."
        }
        sleep 5
    done
else
    update_service "$SERVICE_NAME" "$IMAGE_TAG" || exit 1
fi

log_info "服务更新完成!"
docker-compose -f ${COMPOSE_FILE} ps
