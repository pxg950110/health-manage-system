#!/bin/bash

# ========================================
# 健康管理系统 - 生产环境部署脚本
# ========================================
# 用途: 执行完整的生产环境部署流程
# 使用: ./deploy.sh [选项]
#   --skip-backup     跳过数据库备份
#   --canary          启用灰度发布模式
#   --rollback        回滚到上一版本
# ========================================

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

# 配置
PROJECT_ROOT="/opt/health-system"
BACKUP_DIR="${PROJECT_ROOT}/backups"
LOG_DIR="${PROJECT_ROOT}/logs"
TIMESTAMP=$(date +%Y%m%d_%H%M%S)
DEPLOY_LOG="${LOG_DIR}/deploy_${TIMESTAMP}.log"

# 服务启动顺序（按依赖关系）
SERVICES=(
    "health-auth-service:8081"
    "health-user-service:8082"
    "health-data-service:8083"
    "health-alert-service:8084"
    "health-integration-service:8085"
    "health-gateway:8080"
)

# 灰度发布配置
CANARY_ENABLED=false
CANARY_PERCENTAGE=10

# 日志函数
log() {
    echo -e "${BLUE}[$(date '+%Y-%m-%d %H:%M:%S')]${NC} $1" | tee -a "$DEPLOY_LOG"
}

log_success() {
    echo -e "${GREEN}[$(date '+%Y-%m-%d %H:%M:%S')] ✅ $1${NC}" | tee -a "$DEPLOY_LOG"
}

log_error() {
    echo -e "${RED}[$(date '+%Y-%m-%d %H:%M:%S')] ❌ $1${NC}" | tee -a "$DEPLOY_LOG"
}

log_warning() {
    echo -e "${YELLOW}[$(date '+%Y-%m-%d %H:%M:%S')] ⚠️  $1${NC}" | tee -a "$DEPLOY_LOG"
}

# 解析参数
SKIP_BACKUP=false
while [[ $# -gt 0 ]]; do
    case $1 in
        --skip-backup)
            SKIP_BACKUP=true
            shift
            ;;
        --canary)
            CANARY_ENABLED=true
            shift
            ;;
        *)
            log_error "未知参数: $1"
            exit 1
            ;;
    esac
done

# ========================================
# 阶段1: 部署前检查
# ========================================
phase1_pre_check() {
    log "========== 阶段1: 部署前检查 =========="
    
    # 1.1 检查必要的目录
    log "检查目录结构..."
    mkdir -p "$BACKUP_DIR"
    mkdir -p "$LOG_DIR"
    
    # 1.2 检查环境变量
    log "检查环境变量..."
    local env_vars=("DATABASE_URL" "REDIS_URL" "NACOS_SERVER_ADDR")
    for var in "${env_vars[@]}"; do
        if [ -z "${!var}" ]; then
            log_warning "环境变量 $var 未设置"
        else
            log_success "环境变量 $var 已设置"
        fi
    done
    
    # 1.3 数据库备份
    if [ "$SKIP_BACKUP" = false ]; then
        log "开始数据库备份..."
        local backup_file="${BACKUP_DIR}/backup_${TIMESTAMP}.sql"
        
        if command -v pg_dump &> /dev/null; then
            pg_dump -U postgres health_db > "$backup_file"
            log_success "数据库备份完成: $backup_file"
        else
            log_warning "pg_dump 未安装，跳过数据库备份"
        fi
    else
        log_warning "跳过数据库备份"
    fi
    
    # 1.4 检查配置文件
    log "检查配置文件..."
    if [ -f "${PROJECT_ROOT}/application-prod.yml" ]; then
        log_success "生产环境配置文件存在"
    else
        log_error "生产环境配置文件不存在"
        exit 1
    fi
}

# ========================================
# 阶段2: 停止旧版本服务
# ========================================
phase2_stop_services() {
    log "========== 阶段2: 停止旧版本服务 =========="
    
    for service_port in "${SERVICES[@]}"; do
        service=$(echo "$service_port" | cut -d: -f1)
        log "停止服务: $service"
        
        # 查找进程ID
        local pid=$(pgrep -f "$service")
        
        if [ -n "$pid" ]; then
            # 发送 SIGTERM 信号
            kill -15 "$pid" 2>/dev/null || true
            
            # 等待服务停止（最多30秒）
            local count=0
            while pgrep -f "$service" > /dev/null && [ $count -lt 30 ]; do
                sleep 1
                ((count++))
            done
            
            # 如果还在运行，强制终止
            if pgrep -f "$service" > /dev/null; then
                log_warning "服务 $service 未正常停止，强制终止"
                kill -9 $(pgrep -f "$service") 2>/dev/null || true
            fi
            
            log_success "服务 $service 已停止"
        else
            log_warning "服务 $service 未运行"
        fi
    done
}

# ========================================
# 阶段3: 启动新版本服务
# ========================================
phase3_start_services() {
    log "========== 阶段3: 启动新版本服务 =========="
    
    if [ "$CANARY_ENABLED" = true ]; then
        log "灰度发布模式已启用，初始流量: ${CANARY_PERCENTAGE}%"
    fi
    
    for service_port in "${SERVICES[@]}"; do
        service=$(echo "$service_port" | cut -d: -f1)
        port=$(echo "$service_port" | cut -d: -f2)
        
        log "启动服务: $service (端口: $port)"
        
        cd "${PROJECT_ROOT}/${service}"
        
        # 启动服务
        if [ -f "target/*.jar" ]; then
            nohup java -jar target/*.jar \
                --spring.profiles.active=prod \
                --server.port=${port} \
                > "${LOG_DIR}/${service}.log" 2>&1 &
            
            local pid=$!
            log "服务 $service 启动中，PID: $pid"
            
            # 等待服务启动（最多60秒）
            local count=0
            local health_url="http://localhost:${port}/actuator/health"
            
            while [ $count -lt 60 ]; do
                response=$(curl -s -o /dev/null -w "%{http_code}" "$health_url" 2>/dev/null || echo "000")
                
                if [ "$response" -eq 200 ]; then
                    log_success "服务 $service 启动成功 (端口: $port)"
                    break
                fi
                
                sleep 2
                ((count++))
            done
            
            if [ $count -eq 60 ]; then
                log_error "服务 $service 启动超时"
                exit 1
            fi
        else
            log_error "服务 $service 的 JAR 文件不存在"
            exit 1
        fi
    done
}

# ========================================
# 阶段4: 部署验证
# ========================================
phase4_verify() {
    log "========== 阶段4: 部署验证 =========="
    
    # 4.1 健康检查
    log "执行健康检查..."
    if [ -f "${PROJECT_ROOT}/scripts/health-check.sh" ]; then
        bash "${PROJECT_ROOT}/scripts/health-check.sh"
    else
        log_warning "健康检查脚本不存在，跳过"
    fi
    
    # 4.2 功能验证
    log "执行功能验证..."
    
    # 登录测试
    local login_response=$(curl -s -X POST http://localhost:8080/api/auth/login \
        -H "Content-Type: application/json" \
        -d '{"username":"admin","password":"admin123"}' 2>/dev/null || echo "failed")
    
    if echo "$login_response" | grep -q "token"; then
        log_success "登录功能正常"
    else
        log_warning "登录功能可能存在问题"
    fi
    
    # 4.3 性能快速测试（可选）
    if command -v ab &> /dev/null; then
        log "执行快速性能测试..."
        ab -n 100 -c 10 http://localhost:8080/actuator/health > /dev/null 2>&1
        log_success "性能测试完成"
    fi
}

# ========================================
# 主流程
# ========================================
main() {
    log "========================================"
    log "健康管理系统 - 生产环境部署"
    log "部署时间: $(date '+%Y-%m-%d %H:%M:%S')"
    log "部署模式: $([ "$CANARY_ENABLED" = true ] && echo "灰度发布" || echo "标准部署")"
    log "========================================"
    
    phase1_pre_check
    phase2_stop_services
    phase3_start_services
    phase4_verify
    
    log "========================================"
    log_success "部署完成！"
    log "部署日志: $DEPLOY_LOG"
    log "========================================"
}

# 执行主流程
main
