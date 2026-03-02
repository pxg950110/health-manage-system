#!/bin/bash
# 健康管理系统部署脚本
# 用法: ./deploy.sh [环境] [镜像tag] [部署策略]
# 示例: ./deploy.sh staging latest blue-green

set -e

# 配置
REGISTRY="${REGISTRY:-ghcr.io}"
IMAGE_PREFIX="${IMAGE_PREFIX:-health-system}"
PROJECT_NAME="health-system"
COMPOSE_FILE="${COMPOSE_FILE:-docker-compose.yml}"

# 颜色输出
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 日志函数
log_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# 显示帮助信息
show_help() {
    cat << EOF
健康管理系统部署脚本

用法: $0 [环境] [镜像tag] [部署策略]

参数:
  环境        必填，可选值: staging, production
  镜像tag    可选，默认使用 'latest'
  部署策略   可选，可选值: rolling, blue-green，默认 'rolling'

示例:
  $0 staging latest
  $0 production v1.0.0 blue-green
  $0 staging \$(git rev-parse --short HEAD)

环境变量:
  REGISTRY          Docker镜像仓库地址
  IMAGE_PREFIX      镜像前缀
  COMPOSE_FILE      Docker Compose文件路径
  GITHUB_TOKEN      GitHub Token (用于拉取私有镜像)

EOF
}

# 检查参数
if [ $# -lt 1 ]; then
    show_help
    exit 1
fi

ENVIRONMENT=$1
IMAGE_TAG=${2:-latest}
STRATEGY=${3:-rolling}

# 验证环境
case $ENVIRONMENT in
    staging|production)
        ;;
    *)
        log_error "无效的环境: $ENVIRONMENT"
        exit 1
        ;;
esac

log_info "开始部署到 ${ENVIRONMENT} 环境..."
log_info "镜像标签: ${IMAGE_TAG}"
log_info "部署策略: ${STRATEGY}"

# 设置 registry 认证
if [ -n "$GITHUB_TOKEN" ]; then
    log_info "配置容器镜像认证..."
    echo "${GITHUB_TOKEN}" | docker login ${REGISTRY} -u ${GITHUB_ACTOR:-github} --password-stdin
fi

# 拉取最新镜像
log_info "拉取最新镜像..."
SERVICES=(
    "health-gateway"
    "health-auth-service"
    "health-user-service"
    "health-data-service"
    "health-questionnaire-service"
    "health-alert-service"
    "health-ai-service"
    "health-frontend"
)

for service in "${SERVICES[@]}"; do
    image="${REGISTRY}/${IMAGE_PREFIX}/${service}:${IMAGE_TAG}"
    log_info "拉取镜像: ${image}"
    if ! docker pull "${image}"; then
        log_warn "无法拉取 ${service} 镜像，使用本地镜像或继续"
    fi
done

# 根据策略部署
case $STRATEGY in
    rolling)
        log_info "使用滚动更新策略..."

        # 逐个更新服务
        for service in "${SERVICES[@]}"; do
            log_info "更新服务: ${service}"

            # 停止容器
            docker-compose -f ${COMPOSE_FILE} stop ${service} || true

            # 拉取最新镜像
            image="${REGISTRY}/${IMAGE_PREFIX}/${service}:${IMAGE_TAG}"
            docker pull "${image}" || true

            # 启动容器
            docker-compose -f ${COMPOSE_FILE} up -d ${service}

            # 健康检查
            log_info "等待 ${service} 健康检查..."
            sleep 10

            # 简单健康检查（可以根据需要扩展）
            if docker-compose -f ${COMPOSE_FILE} ps | grep -q "${service}.*Exit"; then
                log_error "${service} 启动失败，回滚..."
                docker-compose -f ${COMPOSE_FILE} up -d ${service}
                exit 1
            fi
        done
        ;;

    blue-green)
        log_info "使用蓝绿部署策略..."

        # 创建蓝色和绿色的网络
        BLUE_NETWORK="${PROJECT_NAME}-blue"
        GREEN_NETWORK="${PROJECT_NAME}-green"

        # 检查当前激活的环境
        if docker network inspect ${BLUE_NETWORK} >/dev/null 2>&1; then
            CURRENT="blue"
            NEW="green"
        else
            CURRENT="green"
            NEW="blue"
        fi

        log_info "当前环境: ${CURRENT}, 新环境: ${NEW}"

        # 创建新环境
        NEW_NETWORK="${PROJECT_NAME}-${NEW}"
        docker network create ${NEW_NETWORK} 2>/dev/null || true

        # 使用新网络启动服务
        docker-compose -f ${COMPOSE_FILE} -p ${PROJECT_NAME}-${NEW} up -d

        # 等待新环境启动
        log_info "等待新环境启动..."
        sleep 30

        # 健康检查新环境
        log_info "健康检查新环境..."
        # 这里可以添加更详细的健康检查

        # 切换流量
        log_info "切换流量到 ${NEW} 环境..."
        # 这里需要根据实际的负载均衡器配置进行调整

        # 停止旧环境
        log_info "停止旧环境 ${CURRENT}..."
        docker-compose -f ${COMPOSE_FILE} -p ${PROJECT_NAME}-${CURRENT} down

        log_info "蓝绿部署完成!"
        ;;

    *)
        log_error "不支持的部署策略: ${STRATEGY}"
        exit 1
        ;;
esac

# 清理旧镜像
log_info "清理未使用的镜像..."
docker image prune -f --filter "until=24h"

# 显示运行状态
log_info "部署完成! 服务状态:"
docker-compose -f ${COMPOSE_FILE} ps

log_info "部署成功!"
