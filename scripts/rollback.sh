#!/bin/bash

# ========================================
# 健康管理系统 - 回滚脚本
# ========================================
# 用途: 回滚到指定版本的部署
# 使用: ./rollback.sh YYYYMMDD_HHMMSS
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
ROLLBACK_LOG="${LOG_DIR}/rollback_${TIMESTAMP}.log"

# 服务列表
SERVICES=(
    "health-auth-service:8081"
    "health-user-service:8082"
    "health-data-service:8083"
    "health-alert-service:8084"
    "health-integration-service:8085"
    "health-gateway:8080"
)

# 日志函数
log() {
    echo -e "${BLUE}[$(date '+%Y-%m-%d %H:%M:%S')]${NC} $1" | tee -a "$ROLLBACK_LOG"
}

log_success() {
    echo -e "${GREEN}[$(date '+%Y-%m-%d %H:%M:%S')] ✅ $1${NC}" | tee -a "$ROLLBACK_LOG"
}

log_error() {
    echo -e "${RED}[$(date '+%Y-%m-%d %H:%M:%S')] ❌ $1${NC}" | tee -a "$ROLLBACK_LOG"
}

log_warning() {
    echo -e "${YELLOW}[$(date '+%Y-%m-%d %H:%M:%S')] ⚠️  $1${NC}" | tee -a "$ROLLBACK_LOG"
}

# 检查参数
if [ -z "$1" ]; then
    log_error "缺少备份时间戳参数"
    echo "使用方法: ./rollback.sh YYYYMMDD_HHMMSS"
    echo "可用备份:"
    ls -lh "${BACKUP_DIR}"/backup_*.sql 2>/dev/null || echo "  无可用备份"
    exit 1
fi

BACKUP_DATE=$1
BACKUP_FILE="${BACKUP_DIR}/backup_${BACKUP_DATE}.sql"

# 验证备份文件
if [ ! -f "$BACKUP_FILE" ]; then
    log_error "备份文件不存在: $BACKUP_FILE"
    echo "可用备份:"
    ls -lh "${BACKUP_DIR}"/backup_*.sql 2>/dev/null || echo "  无可用备份"
    exit 1
fi

log "========================================"
log "健康管理系统 - 回滚操作"
log "回滚时间: $(date '+%Y-%m-%d %H:%M:%S')"
log "回滚到版本: $BACKUP_DATE"
log "========================================"

# ========================================
# 阶段1: 停止所有服务
# ========================================
log "========== 阶段1: 停止所有服务 =========="

for service_port in "${SERVICES[@]}"; do
    service=$(echo "$service_port" | cut -d: -f1)
    log "停止服务: $service"
    
    pid=$(pgrep -f "$service")
    if [ -n "$pid" ]; then
        kill -15 "$pid" 2>/dev/null || true
        
        # 等待服务停止
        count=0
        while pgrep -f "$service" > /dev/null && [ $count -lt 30 ]; do
            sleep 1
            ((count++))
        done
        
        # 强制终止
        if pgrep -f "$service" > /dev/null; then
            kill -9 $(pgrep -f "$service") 2>/dev/null || true
        fi
        
        log_success "服务 $service 已停止"
    else
        log_warning "服务 $service 未运行"
    fi
done

# ========================================
# 阶段2: 恢复数据库
# ========================================
log "========== 阶段2: 恢复数据库 =========="

if command -v psql &> /dev/null; then
    log "开始恢复数据库..."
    
    # 断开所有连接
    psql -U postgres -c "SELECT pg_terminate_backend(pid) FROM pg_stat_activity WHERE datname='health_db' AND pid<>pg_backend_pid();" 2>/dev/null || true
    
    # 恢复数据库
    psql -U postgres health_db < "$BACKUP_FILE"
    
    log_success "数据库恢复完成"
else
    log_warning "psql 未安装，跳过数据库恢复"
fi

# ========================================
# 阶段3: 切换到旧版本代码
# ========================================
log "========== 阶段3: 切换到旧版本代码 =========="

cd "$PROJECT_ROOT"

if [ -d ".git" ]; then
    log "切换 Git 版本..."
    git checkout HEAD~1 2>/dev/null || log_warning "Git 版本切换失败"
    log_success "代码版本切换完成"
else
    log_warning "不是 Git 仓库，跳过代码回滚"
fi

# ========================================
# 阶段4: 重启服务
# ========================================
log "========== 阶段4: 重启服务 =========="

for service_port in "${SERVICES[@]}"; do
    service=$(echo "$service_port" | cut -d: -f1)
    port=$(echo "$service_port" | cut -d: -f2)
    
    log "启动服务: $service (端口: $port)"
    
    cd "${PROJECT_ROOT}/${service}"
    
    if [ -f "target/*.jar" ]; then
        nohup java -jar target/*.jar \
            --spring.profiles.active=prod \
            --server.port=${port} \
            > "${LOG_DIR}/${service}.log" 2>&1 &
        
        # 等待服务启动
        count=0
        health_url="http://localhost:${port}/actuator/health"
        
        while [ $count -lt 60 ]; do
            response=$(curl -s -o /dev/null -w "%{http_code}" "$health_url" 2>/dev/null || echo "000")
            
            if [ "$response" -eq 200 ]; then
                log_success "服务 $service 启动成功"
                break
            fi
            
            sleep 2
            ((count++))
        done
        
        if [ $count -eq 60 ]; then
            log_error "服务 $service 启动超时"
        fi
    else
        log_warning "服务 $service 的 JAR 文件不存在"
    fi
done

# ========================================
# 阶段5: 验证回滚
# ========================================
log "========== 阶段5: 验证回滚 =========="

if [ -f "${PROJECT_ROOT}/scripts/health-check.sh" ]; then
    bash "${PROJECT_ROOT}/scripts/health-check.sh"
fi

log "========================================"
log_success "回滚完成！"
log "回滚日志: $ROLLBACK_LOG"
log "========================================"
