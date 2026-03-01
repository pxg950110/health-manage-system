#!/bin/bash
# Docker环境安装脚本
# 支持Ubuntu/Debian和CentOS/RHEL系统

set -e

# 颜色输出
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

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

# 检测操作系统
detect_os() {
    if [ -f /etc/os-release ]; then
        . /etc/os-release
        OS=$ID
        VERSION=$VERSION_ID
    else
        log_error "无法检测操作系统"
        exit 1
    fi
    log_info "检测到操作系统: $OS $VERSION"
}

# 安装Docker
install_docker() {
    log_info "开始安装Docker..."

    if command -v docker &> /dev/null; then
        log_info "Docker已安装，版本: $(docker --version)"
        return 0
    fi

    case $OS in
        ubuntu|debian)
            # Ubuntu/Debian安装
            apt-get update
            apt-get install -y \
                ca-certificates \
                curl \
                gnupg \
                lsb-release

            mkdir -p /etc/apt/keyrings
            curl -fsSL https://download.docker.com/linux/$OS/gpg | gpg --dearmor -o /etc/apt/keyrings/docker.gpg

            echo \
              "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.gpg] https://download.docker.com/linux/$OS \
              $(lsb_release -cs) stable" | tee /etc/apt/sources.list.d/docker.list > /dev/null

            apt-get update
            apt-get install -y docker-ce docker-ce-cli containerd.io docker-compose-plugin
            ;;

        centos|rhel|rocky|almalinux)
            # CentOS/RHEL安装
            yum install -y yum-utils
            yum-config-manager --add-repo https://download.docker.com/linux/centos/docker-ce.repo
            yum install -y docker-ce docker-ce-cli containerd.io docker-compose-plugin
            ;;

        *)
            log_error "不支持的操作系统: $OS"
            exit 1
            ;;
    esac

    log_info "Docker安装完成"
}

# 配置Docker镜像加速
configure_docker_mirror() {
    log_info "配置Docker镜像加速..."

    mkdir -p /etc/docker

    cat > /etc/docker/daemon.json <<EOF
{
  "registry-mirrors": [
    "https://docker.mirrors.ustc.edu.cn",
    "https://hub-mirror.c.163.com",
    "https://mirror.ccs.tencentyun.com"
  ],
  "log-driver": "json-file",
  "log-opts": {
    "max-size": "100m",
    "max-file": "3"
  },
  "storage-driver": "overlay2",
  "data-root": "/var/lib/docker"
}
EOF

    systemctl daemon-reload
    systemctl restart docker

    log_info "Docker镜像加速配置完成"
}

# 安装Docker Compose
install_docker_compose() {
    log_info "检查Docker Compose..."

    # Docker Compose V2 已包含在 docker-compose-plugin 中
    if docker compose version &> /dev/null; then
        log_info "Docker Compose已安装，版本: $(docker compose version)"
    else
        log_warn "Docker Compose未安装，请手动安装"
    fi
}

# 配置防火墙
configure_firewall() {
    log_info "配置防火墙规则..."

    if command -v firewall-cmd &> /dev/null; then
        # firewalld
        firewall-cmd --permanent --add-port=2375/tcp
        firewall-cmd --reload
    elif command -v ufw &> /dev/null; then
        # ufw
        ufw allow 2375/tcp
        ufw reload
    fi

    log_info "防火墙配置完成"
}

# 验证Docker安装
verify_docker() {
    log_info "验证Docker安装..."

    # 运行测试容器
    docker run --rm hello-world

    if [ $? -eq 0 ]; then
        log_info "Docker验证成功！"
        docker --version
        docker compose version
    else
        log_error "Docker验证失败！"
        exit 1
    fi
}

# 创建Docker用户组
create_docker_group() {
    log_info "配置Docker用户组..."

    if ! getent group docker > /dev/null; then
        groupadd docker
    fi

    # 将当前用户添加到docker组
    usermod -aG docker $USER

    log_info "请注销后重新登录以使组权限生效"
}

# 主函数
main() {
    log_info "========================================"
    log_info "Docker环境自动安装脚本"
    log_info "========================================"

    detect_os
    install_docker
    configure_docker_mirror
    install_docker_compose
    configure_firewall
    verify_docker
    create_docker_group

    log_info "========================================"
    log_info "Docker环境安装完成！"
    log_info "========================================"
}

# 执行主函数
main
