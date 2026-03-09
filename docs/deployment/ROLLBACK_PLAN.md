# 健康管理系统 - 回滚方案

> **文档说明**: 本文档详细描述了健康管理系统的回滚流程、触发条件和操作步骤。

---

## 📋 回滚概述

### 回滚定义

回滚是指在部署新版本后，由于发现问题或风险，将系统恢复到上一个稳定版本的操作过程。

### 回滚原则

1. **快速响应**: 发现问题后立即启动回滚流程
2. **数据安全**: 确保数据不丢失、不损坏
3. **最小影响**: 尽量减少对用户的影响
4. **完整记录**: 详细记录回滚原因和过程

---

## 🚨 回滚触发条件

### 立即回滚 (严重)

| 条件 | 阈值 | 说明 |
|------|------|------|
| 服务不可用 | 可用性 < 95% | 核心服务无法访问 |
| 错误率激增 | 错误率 > 5% | 接口大量返回错误 |
| 响应超时 | 响应时间 > 5s | 系统性能严重下降 |
| 数据丢失 | 任何数据丢失 | 数据完整性受损 |
| 安全漏洞 | 严重安全漏洞 | 存在安全风险 |

### 考虑回滚 (中等)

| 条件 | 阈值 | 说明 |
|------|------|------|
| 性能下降 | 响应时间 > 500ms | 性能明显变差 |
| 内存泄漏 | 内存持续增长 | 资源异常消耗 |
| 频繁告警 | 告警频率 > 10次/小时 | 异常告警过多 |
| 用户投诉 | 投诉量激增 | 用户体验受影响 |

### 监控回滚 (轻微)

| 条件 | 阈值 | 说明 |
|------|------|------|
| 功能缺陷 | 非核心功能异常 | 不影响主要业务 |
| UI问题 | 界面显示异常 | 不影响功能使用 |
| 兼容性 | 个别浏览器问题 | 影响范围有限 |

---

## 🎯 回滚策略

### 1. 快速回滚 (5分钟内)

**适用场景**: 严重问题，需要立即恢复

**回滚方式**:
- 停止新版本服务
- 启动旧版本服务
- 恢复数据库快照（如有必要）

**优点**: 快速恢复服务
**缺点**: 可能丢失部分数据

### 2. 完整回滚 (30分钟内)

**适用场景**: 中等问题，需要完整恢复

**回滚方式**:
- 停止所有服务
- 恢复数据库备份
- 切换代码版本
- 重启所有服务

**优点**: 数据完整恢复
**缺点**: 耗时较长

### 3. 灰度回滚 (逐步)

**适用场景**: 轻微问题，可以逐步恢复

**回滚方式**:
- 逐步减少新版本流量
- 逐步增加旧版本流量
- 持续监控指标

**优点**: 平滑过渡
**缺点**: 恢复较慢

---

## 📝 回滚流程

### 阶段1: 问题确认 (2分钟)

#### 1.1 问题识别

```bash
# 检查服务状态
./scripts/health-check.sh

# 查看错误日志
tail -f /opt/health-system/*/logs/*.log | grep ERROR

# 检查监控指标
curl http://localhost:9090/api/v1/query?query=up{job="health-system"}
```

#### 1.2 问题评估

- [ ] 确认问题严重程度
- [ ] 评估影响范围
- [ ] 判断是否需要回滚
- [ ] 选择回滚策略

#### 1.3 团队通知

```bash
# 通知相关人员
# 邮件/短信/即时通讯工具
```

通知内容:
- 问题描述
- 影响范围
- 回滚决策
- 预计时间

---

### 阶段2: 回滚准备 (3分钟)

#### 2.1 备份当前状态

```bash
# 备份当前日志
tar -czf logs_$(date +%Y%m%d_%H%M%S).tar.gz /opt/health-system/*/logs/

# 备份当前数据库（如有必要）
pg_dump -U postgres health_db > current_backup_$(date +%Y%m%d_%H%M%S).sql

# 记录当前版本
git rev-parse HEAD > current_version.txt
```

#### 2.2 确认回滚版本

```bash
# 查看可用备份
ls -lh /opt/health-system/backups/backup_*.sql

# 确认回滚版本
echo "回滚到版本: YYYYMMDD_HHMMSS"
```

#### 2.3 准备回滚脚本

```bash
# 确认回滚脚本存在
ls -l /opt/health-system/scripts/rollback.sh

# 确认脚本权限
chmod +x /opt/health-system/scripts/rollback.sh
```

---

### 阶段3: 执行回滚 (20分钟)

#### 3.1 停止服务

```bash
# 方式1: 使用脚本
./scripts/rollback.sh YYYYMMDD_HHMMSS

# 方式2: 手动停止
for service in health-gateway health-auth-service health-user-service \
               health-data-service health-alert-service health-integration-service; do
    echo "Stopping $service..."
    kill -15 $(pgrep -f "$service")
    timeout 30 bash -c "while pgrep -f '$service' > /dev/null; do sleep 1; done"
done
```

#### 3.2 恢复数据库

```bash
# 断开所有数据库连接
psql -U postgres -c "SELECT pg_terminate_backend(pid) FROM pg_stat_activity WHERE datname='health_db' AND pid<>pg_backend_pid();"

# 恢复数据库备份
psql -U postgres health_db < /opt/health-system/backups/backup_YYYYMMDD_HHMMSS.sql

# 验证数据库
psql -U postgres -c "\dt health_db.*"
```

#### 3.3 切换代码版本

```bash
# Git 回滚
cd /opt/health-system
git checkout HEAD~1

# 或者切换到指定版本
git checkout <commit-hash>
```

#### 3.4 重启服务

```bash
# 按依赖顺序启动
SERVICES=(
    "health-auth-service:8081"
    "health-user-service:8082"
    "health-data-service:8083"
    "health-alert-service:8084"
    "health-integration-service:8085"
    "health-gateway:8080"
)

for service_port in "${SERVICES[@]}"; do
    service=$(echo "$service_port" | cut -d: -f1)
    port=$(echo "$service_port" | cut -d: -f2)
    
    cd "/opt/health-system/$service"
    nohup java -jar target/*.jar --spring.profiles.active=prod --server.port=$port > logs/$service.log 2>&1 &
    
    # 等待启动
    timeout 60 bash -c "until curl -s http://localhost:$port/actuator/health | grep -q UP; do sleep 2; done"
    
    echo "✅ $service started on port $port"
done
```

---

### 阶段4: 验证回滚 (5分钟)

#### 4.1 健康检查

```bash
# 执行健康检查
./scripts/health-check.sh
```

预期输出:
```
✅ health-gateway (端口: 8080) - 状态: 正常
✅ health-auth-service (端口: 8081) - 状态: 正常
✅ health-user-service (端口: 8082) - 状态: 正常
✅ health-data-service (端口: 8083) - 状态: 正常
✅ health-alert-service (端口: 8084) - 状态: 正常
✅ health-integration-service (端口: 8085) - 状态: 正常
```

#### 4.2 功能验证

```bash
# 登录测试
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# 用户资料测试
curl -X GET http://localhost:8080/api/user/profile \
  -H "Authorization: Bearer {token}"

# 健康记录测试
curl -X GET http://localhost:8080/api/health/records \
  -H "Authorization: Bearer {token}"
```

#### 4.3 监控验证

```bash
# 检查 Prometheus
curl http://localhost:9090/api/v1/query?query=up{job="health-system"}

# 检查关键指标
curl http://localhost:9090/api/v1/query?query=rate(http_server_requests_seconds_count{status="200"}[5m])
```

---

### 阶段5: 后续处理 (5分钟)

#### 5.1 团队通知

通知内容:
- [ ] 回滚已完成
- [ ] 系统已恢复正常
- [ ] 问题原因分析
- [ ] 后续改进计划

#### 5.2 问题记录

创建问题报告:
- 问题描述
- 影响范围
- 回滚原因
- 时间线
- 根本原因分析
- 改进措施

#### 5.3 文档更新

- [ ] 更新部署记录
- [ ] 更新问题追踪系统
- [ ] 更新知识库

---

## 🔧 回滚脚本详解

### rollback.sh 完整脚本

脚本位置: `/opt/health-system/scripts/rollback.sh`

#### 使用方法

```bash
# 基本用法
./rollback.sh YYYYMMDD_HHMMSS

# 示例
./rollback.sh 20260309_232100
```

#### 参数说明

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| BACKUP_DATE | String | 是 | 备份时间戳，格式: YYYYMMDD_HHMMSS |

#### 执行步骤

1. **参数验证**
   - 检查备份时间戳是否提供
   - 检查备份文件是否存在

2. **停止服务**
   - 按依赖关系逆序停止
   - 等待服务优雅关闭
   - 强制终止超时进程

3. **恢复数据库**
   - 断开所有连接
   - 执行备份恢复
   - 验证数据完整性

4. **切换代码**
   - Git 版本回退
   - 代码验证

5. **重启服务**
   - 按依赖顺序启动
   - 健康检查
   - 日志监控

6. **验证结果**
   - 执行健康检查
   - 功能验证
   - 监控验证

---

## 📊 回滚决策矩阵

### 决策流程图

```
发现问题
    │
    ├─ 评估严重程度
    │
    ├─ 严重 ────────> 立即回滚 (快速)
    │   │
    │   └─ 触发条件:
    │       - 服务不可用
    │       - 错误率 > 5%
    │       - 响应超时
    │       - 数据丢失
    │
    ├─ 中等 ────────> 考虑回滚 (完整)
    │   │
    │   └─ 触发条件:
    │       - 性能下降
    │       - 内存泄漏
    │       - 频繁告警
    │
    └─ 轻微 ────────> 监控观察 (灰度)
        │
        └─ 触发条件:
            - 功能缺陷
            - UI问题
            - 兼容性
```

### 回滚时间预估

| 回滚类型 | 预计时间 | 服务中断 | 数据丢失风险 |
|----------|----------|----------|--------------|
| 快速回滚 | 5分钟 | 是 | 低 |
| 完整回滚 | 30分钟 | 是 | 无 |
| 灰度回滚 | 60分钟 | 否 | 无 |

---

## 🎯 最佳实践

### 1. 回滚前

- ✅ 确认备份文件完整
- ✅ 通知相关团队
- ✅ 准备好回滚脚本
- ✅ 评估影响范围

### 2. 回滚中

- ✅ 严格按照流程执行
- ✅ 记录每个步骤
- ✅ 监控系统状态
- ✅ 保持沟通

### 3. 回滚后

- ✅ 验证系统恢复
- ✅ 分析问题原因
- ✅ 更新文档
- ✅ 制定改进措施

---

## 📞 应急联系

### 技术团队

| 角色 | 姓名 | 电话 | 邮箱 |
|------|------|------|------|
| 技术负责人 | - | - | - |
| 后端负责人 | - | - | - |
| 运维负责人 | - | - | - |
| DBA | - | - | - |

### 业务团队

| 角色 | 姓名 | 电话 | 邮箱 |
|------|------|------|------|
| 产品经理 | - | - | - |
| 业务负责人 | - | - | - |

---

## 📚 相关文档

- [部署报告](./DEPLOYMENT_REPORT.md)
- [部署检查清单](./DEPLOYMENT_CHECKLIST.md)
- [运维手册](../operations/OPERATIONS_MANUAL.md)
- [监控配置](../monitoring/MONITORING_GUIDE.md)

---

## 📝 回滚记录

### 回滚历史

| 日期 | 版本 | 原因 | 执行人 | 结果 |
|------|------|------|--------|------|
| - | - | - | - | - |

---

**文档版本**: v1.0  
**最后更新**: 2026-03-09  
**维护者**: DevOps Agent  
**审批人**: -
