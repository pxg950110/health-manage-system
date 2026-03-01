# Docker 环境准备文档

## 概述

本文档描述健康管理系统的Docker环境准备步骤，包括Docker和Docker Compose的安装、配置和验证。

## 服务器列表

| 服务器名称 | 用途 | IP地址 |
|-----------|------|--------|
| dev-server-01 | 开发环境 | 192.168.1.10 |
| dev-server-02 | 开发环境 | 192.168.1.11 |
| test-server-01 | 测试环境 | 192.168.1.20 |
| prod-server-01 | 生产环境-节点1 | 192.168.1.30 |
| prod-server-02 | 生产环境-节点2 | 192.168.1.31 |
| prod-server-03 | 生产环境-节点3 | 192.168.1.32 |

## 安装步骤

### 1. 安装Docker Engine

#### Ubuntu/Debian系统

```bash
# 更新包索引并安装依赖
sudo apt-get update
sudo apt-get install -y ca-certificates curl gnupg lsb-release

# 添加Docker官方GPG密钥
sudo mkdir -p /etc/apt/keyrings
curl -fsSL https://download.docker.com/linux/ubuntu/gpg | sudo gpg --dearmor -o /etc/apt/keyrings/docker.gpg

# 设置Docker仓库
echo \
  "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.gpg] https://download.docker.com/linux/ubuntu \
  $(lsb_release -cs) stable" | sudo tee /etc/apt/sources.list.d/docker.list > /dev/null

# 安装Docker Engine
sudo apt-get update
sudo apt-get install -y docker-ce docker-ce-cli containerd.io docker-compose-plugin
```

#### CentOS/RHEL系统

```bash
# 安装yum-utils
sudo yum install -y yum-utils

# 添加Docker仓库
sudo yum-config-manager --add-repo https://download.docker.com/linux/centos/docker-ce.repo

# 安装Docker Engine
sudo yum install -y docker-ce docker-ce-cli containerd.io docker-compose-plugin
```

### 2. 配置Docker镜像加速

创建或编辑 `/etc/docker/daemon.json`:

```json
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
  "storage-driver": "overlay2"
}
```

重启Docker服务:

```bash
sudo systemctl daemon-reload
sudo systemctl restart docker
sudo systemctl enable docker
```

### 3. 配置Docker用户组

```bash
# 创建docker组（如果不存在）
sudo groupadd docker

# 将当前用户添加到docker组
sudo usermod -aG docker $USER

# 刷新组权限（需重新登录或执行）
newgrp docker
```

### 4. 验证Docker安装

```bash
# 检查Docker版本
docker --version

# 检查Docker Compose版本
docker compose version

# 运行测试容器
docker run --rm hello-world
```

### 5. 快速安装脚本

项目提供了自动化安装脚本:

```bash
# 赋予执行权限
chmod +x scripts/install-docker.sh

# 执行安装
sudo ./scripts/install-docker.sh
```

## 验证清单

- [ ] Docker Engine已安装
- [ ] Docker Compose已安装
- [ ] 镜像加速已配置
- [ ] 日志驱动已配置
- [ ] 用户组权限已配置
- [ ] 防火墙规则已设置
- [ ] 测试容器运行成功

## 常用命令

```bash
# 查看Docker版本信息
docker version

# 查看系统信息
docker info

# 查看运行中的容器
docker ps

# 查看所有容器
docker ps -a

# 查看镜像列表
docker images

# 查看容器日志
docker logs <container_id>

# 进入容器
docker exec -it <container_id> /bin/bash

# 清理未使用的资源
docker system prune -a
```

## 故障排除

### Docker服务无法启动

```bash
# 查看服务状态
sudo systemctl status docker

# 查看服务日志
sudo journalctl -u docker -n 50
```

### 镜像拉取失败

检查镜像源配置是否正确，尝试手动拉取:

```bash
docker pull ubuntu:latest
```

### 容器无法访问网络

```bash
# 检查Docker网络
docker network ls

# 检查防火墙规则
sudo iptables -L -n
```

## 下一步

完成Docker环境准备后，继续执行以下任务:
1. Kafka集群部署 (INFRA-001-02)
2. Redis集群部署 (INFRA-001-03)
3. 监控系统部署 (INFRA-001-04)
4. ELK日志系统部署 (INFRA-001-05)
5. AI平台部署 (INFRA-001-06)
