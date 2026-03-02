#!/bin/bash
# 回滚脚本
# 用于快速回滚到上一个稳定版本

set -e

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
回滚脚本 - 将服务回滚到上一个稳定版本

用法: $0 [服务名称] [目标标签/版本]

服务名称:
  gateway              - API 网关
  auth                 - 认证服务
  user                 - 用户服务
  data                 - 健康数据服务
  questionnaire        - 问卷服务
  alert                - 告警服务
  ai                   - AI 服务
  frontend             - 前端
  all                  - 回滚所有服务

目标标签:
  previous             - 回滚到上一个版本（默认）
  <版本号>             - 回滚到指定版本

示例:
  $0 gateway           - 回滚网关到上一版本
  $0 auth v1.0.5       - 回滚认证服务到 v1.0.5
  $0 all previous      - 回滚所有服务

注意事项:
  - 回滚前会自动创建当前版本的备份
  - 请确保目标版本的镜像存在
  - 回滚可能需要数据库迁移，请谨慎操作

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

# 配置
REGISTRY="${REGISTRY:-ghcr.io}"
IMAGE_PREFIX="${IMAGE_PREFIX:-health-system}"
COMPOSE_FILE="${COMPOSE_FILE:-docker-compose.yml}"
BACKUP_DIR="${BACKUP_DIR:-./rollbacks}"

# 创建备份目录
mkdir -p "$BACKUP_DIR"

# 检查参数
if [ $# -lt 1 ]; then
    show_help
    exit 1
fi

SERVICE_NAME=$1
TARGET_TAG=${2:-previous}

# 备份当前配置
backup_current_config() {
    local service=$1
    local backup_file="$BACKUP_DIR/${service}_$(date +%Y%m%d_%H%M%S).txt"

    # 获取当前运行的镜像
    local current_image=$(docker-compose -f ${COMPOSE_FILE} ps -q "$service" | \
        xargs -r docker inspect --format='{{.Config.Image}}')

    if [ -n "$current_image" ]; then
        echo "$current_image" > "$backup_file"
        log_info "已备份 $service 当前镜像: $current_image"
        echo "$backup_file"
    fi
}

# 获取上一个版本
get_previous_tag() {
    local service=$1
    local backup_file=$(ls -t "$BACKUP_DIR/${service}_"*.txt 2>/dev/null | head -2 | tail -1)

    if [ -n "$backup_file" ]; then
        cat "$backup_file" | awk -F: '{print $NF}'
    else
        echo ""
    fi
}

# 回滚函数
rollback_service() {
    local service_key=$1
    local target_tag=$2
    local service_name="${SERVICE_MAP[$service_key]}"

    if [ -z "$service_name" ]; then
        log_error "未知服务: $service_key"
        return 1
    fi

    log_info "========================================="
    log_info "回滚服务: $service_name"
    log_info "========================================="

    # 备份当前版本
    backup_current_config "$service_name"

    # 确定目标镜像
    local target_image=""
    if [ "$target_tag" = "previous" ]; then
        local prev_tag=$(get_previous_tag "$service_name")
        if [ -z "$prev_tag" ]; then
            log_warn "没有找到上一个版本的备份，尝试使用 'latest-1' 标签"
            prev_tag="latest-1"
        fi
        target_image="${REGISTRY}/${IMAGE_PREFIX}/${service_name}:${prev_tag}"
    else
        target_image="${REGISTRY}/${IMAGE_PREFIX}/${service_name}:${target_tag}"
    fi

    log_info "目标镜像: $target_image"

    # 确认回滚
    read -p "确认回滚 $service_name 到 $target_image? (y/N): " confirm
    if [ "$confirm" != "y" ] && [ "$confirm" != "Y" ]; then
        log_warn "取消回滚"
        return 0
    fi

    # 拉取目标镜像
    log_info "拉取目标镜像..."
    if ! docker pull "$target_image"; then
        log_error "无法拉取目标镜像，请检查标签是否正确"
        return 1
    fi

    # 更新 docker-compose 配置并重启
    log_info "更新容器..."
    docker-compose -f ${COMPOSE_FILE} up -d --no-deps --force-recreate "$service_name"

    # 等待服务启动
    log_info "等待服务启动..."
    sleep 15

    # 健康检查
    log_info "执行健康检查..."
    if docker-compose -f ${COMPOSE_FILE} ps | grep -q "${service_name}.*Exit"; then
        log_error "$service_name 启动失败!"
        log_info "查看日志:"
        docker-compose -f ${COMPOSE_FILE} logs --tail=30 "$service_name"

        # 询问是否继续回滚其他服务
        read -p "$service_name 回滚失败，是否继续其他服务? (y/N):" continue_anyway
        if [ "$continue_anyway" != "y" ] && [ "$continue_anyway" != "Y" ]; then
            return 1
        fi
    else
        log_info "$service_name 回滚成功!"
    fi
}

# 主逻辑
log_warn "警告: 回滚操作将覆盖当前运行的版本"
read -p "是否继续? (y/N): " confirm_all
if [ "$confirm_all" != "y" ] && [ "$confirm_all" != "Y" ]; then
    log_info "取消回滚"
    exit 0
fi

if [ "$SERVICE_NAME" = "all" ]; then
    log_info "回滚所有服务..."
    failed=0
    for svc in "${!SERVICE_MAP[@]}"; do
        rollback_service "$svc" "$TARGET_TAG" || failed=1
        echo ""
    done

    if [ $failed -eq 1 ]; then
        log_error "部分服务回滚失败，请检查"
        exit 1
    fi
else
    rollback_service "$SERVICE_NAME" "$TARGET_TAG" || exit 1
fi

log_info "========================================="
log_info "回滚完成!"
log_info "当前服务状态:"
docker-compose -f ${COMPOSE_FILE} ps
log_info "========================================="
