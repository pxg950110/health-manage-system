# 灰度发布策略和脚本

## 📋 当前状态

### 新服务状态（✅ 已上线）
| 服务名 | 端口 | Nacos注册 | 健康状态 |
|--------|------|-----------|----------|
| health-gateway | 8080 | ✅ | ✅ |
| health-auth-service | 8081 | ✅ | ✅ |
| health-user-center | 8082 | ✅ | ✅ |
| health-data-center | 8083 | ✅ | ✅ |
| health-intelligence | 8084 | ✅ | ✅ |
| health-support | 8085 | ✅ | ✅ |

### 旧服务状态（⚠️ 已停止）
| 服务名 | 原端口 | 状态 | 说明 |
|--------|--------|------|------|
| health-auth-service | 9000 | ❌ 已停止 | 未注册到Nacos |
| health-user-service | 9001 | ❌ 已停止 | 未注册到Nacos |
| health-data-service | 9002 | ❌ 已停止 | 未注册到Nacos |
| health-intelligence-service | 9003 | ❌ 已停止 | 未注册到Nacos |
| health-support-service | 9004 | ❌ 已停止 | 未注册到Nacos |
| health-gateway-service | 8000 | ❌ 已停止 | 未注册到Nacos |

## 🎯 发布策略

### 策略选择：直接切换

由于旧服务已经停止且未注册到Nacos，当前**新服务已经承担100%流量**。

**当前状态**:
- ✅ 新服务全部运行
- ✅ 新服务全部注册到Nacos
- ✅ 旧服务已停止
- ✅ 流量已全部切换到新服务

**后续任务**:
1. 验证新服务功能完整性
2. 监控服务性能指标
3. 准备回滚方案（如需紧急恢复）
4. 清理旧服务相关配置

## 📝 使用说明

### 1. 环境检查
```powershell
.\scripts\check-environment.ps1
```

### 2. 服务验证
```powershell
.\scripts\verify-services.ps1
```

### 3. 监控指标
```powershell
.\scripts\monitor-services.ps1
```

### 4. 紧急回滚
```powershell
.\scripts\emergency-rollback.ps1
```

## ⚠️ 注意事项

1. **数据一致性**: 新服务使用相同数据库，无需数据迁移
2. **会话管理**: JWT token在新旧服务间兼容
3. **日志记录**: 所有操作记录在 `logs/grayscale-release/`
4. **监控告警**: 配置Prometheus/Grafana监控

## 📊 监控指标

### 关键指标
- 服务可用性: 99.9%+
- 响应时间 P95: < 500ms
- 错误率: < 0.1%
- QPS: 保持稳定

### 监控端点
- Nacos控制台: http://localhost:8848/nacos
- Gateway健康检查: http://localhost:8080/actuator/health
- 各服务健康检查: http://localhost:808X/actuator/health

## 🔄 回滚计划

### 触发条件
- 错误率 > 1%
- 响应时间 P95 > 2000ms
- 服务可用性 < 99%
- 关键功能异常

### 回滚步骤
1. 停止新服务
2. 启动旧服务
3. 验证旧服务功能
4. 监控服务状态

详见: `scripts/emergency-rollback.ps1`
