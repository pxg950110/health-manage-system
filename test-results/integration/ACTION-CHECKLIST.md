# 集成测试行动清单

**创建时间**: 2026-03-20 20:40
**负责人**: [待指定]
**截止日期**: [待确定]

---

## 🔴 P0 - 立即执行 (今天必须完成)

### 1. 启动认证服务

**执行人**: [后端开发]
**预计时间**: 30分钟
**优先级**: 🔴 紧急

#### 操作步骤

```powershell
# 1. 进入项目目录
cd E:\appData\health-manager-system\health-parent\health-auth-service

# 2. 检查配置文件
notepad src\main\resources\application-dev.yml

# 3. 启动服务(方法1: Maven)
mvn spring-boot:run

# 或启动服务(方法2: 如果有jar包)
# java -jar target/health-auth-service.jar

# 4. 验证服务启动(新开终端)
curl http://localhost:9101/actuator/health
```

#### 验证标准

- [ ] 服务成功启动，无错误日志
- [ ] 端口9101正在监听
- [ ] 健康检查返回正常
- [ ] Nacos显示服务已注册

```powershell
# 验证Nacos注册
curl "http://localhost:8848/nacos/v1/ns/instance/list?serviceName=health-auth-service"
```

#### 预期结果

```json
{
  "name": "health-auth-service",
  "hosts": [
    {
      "ip": "192.168.x.x",
      "port": 9101,
      "healthy": true
    }
  ]
}
```

---

### 2. 获取认证Token

**执行人**: [测试人员]
**预计时间**: 10分钟
**优先级**: 🔴 紧急
**依赖**: 任务1完成

#### 操作步骤

```powershell
# 1. 登录获取token
$token = curl -X POST http://localhost:8080/api/auth/login `
  -H "Content-Type: application/json" `
  -d '{"username":"admin","password":"admin123"}' `
  | ConvertFrom-Json `
  | Select-Object -ExpandProperty token

# 2. 验证token
echo $token

# 3. 测试API访问
curl -H "Authorization: Bearer $token" `
  http://localhost:8080/api/management/special-disease/types
```

#### 验证标准

- [ ] 登录成功，返回token
- [ ] Token格式正确(Bearer token)
- [ ] 使用token可访问API

---

### 3. 执行API集成测试

**执行人**: [测试人员]
**预计时间**: 2小时
**优先级**: 🔴 紧急
**依赖**: 任务1、2完成

#### 测试场景

##### 3.1 专病类型管理测试

```powershell
# 获取token
$token = "YOUR_TOKEN_HERE"
$headers = @{"Authorization" = "Bearer $token"}

# 1. 获取专病类型列表
Invoke-RestMethod -Uri "http://localhost:8080/api/management/special-disease/types" -Headers $headers

# 2. 创建测试专病类型
$body = @{
    diseaseCode = "TEST_001"
    diseaseName = "测试专病"
    category = "TEST"
    status = "active"
} | ConvertTo-Json

Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/management/special-disease/types" -Headers $headers -Body $body -ContentType "application/json"

# 3. 更新专病类型
# 4. 删除专病类型
```

##### 3.2 专病档案管理测试

```powershell
# 1. 查询档案列表
Invoke-RestMethod -Uri "http://localhost:8080/api/management/special-disease/search" -Headers $headers

# 2. 创建档案
# 3. 更新档案
# 4. 删除档案
```

##### 3.3 评估记录测试

```powershell
# 1. 创建评估记录
# 2. 查询评估历史
# 3. 获取最新评估
```

##### 3.4 指标监测测试

```powershell
# 1. 添加指标记录
# 2. 查询指标趋势
# 3. 获取异常指标
```

#### 验证标准

- [ ] 所有API返回200状态码
- [ ] 数据格式符合预期
- [ ] CRUD操作正常
- [ ] 错误处理正确

#### 测试记录

| 测试场景 | 测试数 | 通过数 | 失败数 | 状态 |
|---------|--------|--------|--------|------|
| 专病类型管理 | 8 | - | - | ⏸️ |
| 专病档案管理 | 8 | - | - | ⏸️ |
| 评估记录管理 | 4 | - | - | ⏸️ |
| 指标监测管理 | 5 | - | - | ⏸️ |
| 随访模板管理 | 3 | - | - | ⏸️ |

---

### 4. 生成API测试报告

**执行人**: [测试人员]
**预计时间**: 30分钟
**优先级**: 🔴 紧急
**依赖**: 任务3完成

#### 操作步骤

1. 汇总测试结果
2. 统计通过率
3. 记录问题清单
4. 生成报告文档

#### 报告模板

```markdown
# API集成测试结果

## 测试概要
- 测试时间: [时间]
- 测试场景: 5个
- 测试用例: 28个
- 通过率: [X]%

## 测试结果
[详细结果]

## 问题清单
[问题列表]

## 建议
[改进建议]
```

---

## 🟡 P1 - 本周内完成 (1-7天)

### 5. 补充缺失的5种专病

**执行人**: [前端开发]
**预计时间**: 3天
**优先级**: 🟡 重要

#### 缺失专病列表

1. 骨质疏松症 (数据库已有)
2. 类风湿关节炎 (数据库已有)
3. 抑郁症 (数据库已有)
4. [待确认1]
5. [待确认2]

#### 每种专病需实现

- [ ] 基础信息组件
- [ ] 监测组件
- [ ] 评估/管理组件

#### 验收标准

- [ ] 前端组件创建完成
- [ ] API集成测试通过
- [ ] 数据展示正确

---

### 6. 扩展功能单一专病

**执行人**: [前端开发]
**预计时间**: 2天
**优先级**: 🟡 重要

#### 需扩展专病

##### 脑卒中 (1 → 3个组件)

- [ ] 康复训练组件
- [ ] 风险评估组件
- [ ] 随访计划组件

##### 慢阻肺 (1 → 3个组件)

- [ ] 急性发作管理组件
- [ ] 氧疗记录组件
- [ ] 呼吸训练组件

##### 慢性乙肝 (2 → 4个组件)

- [ ] 治疗监测组件
- [ ] 随访计划组件

#### 验收标准

- [ ] 组件功能完整
- [ ] 用户体验良好
- [ ] 测试通过

---

### 7. 添加单元测试

**执行人**: [前端开发]
**预计时间**: 2天
**优先级**: 🟡 重要

#### 测试覆盖目标

- [ ] 核心组件测试覆盖率 ≥80%
- [ ] API模块测试覆盖率 ≥90%
- [ ] 工具函数测试覆盖率 100%

#### 测试框架

- Vitest (单元测试)
- Vue Test Utils (组件测试)

#### 示例测试

```typescript
// BloodPressureMonitor.spec.ts
import { mount } from '@vue/test-utils'
import BloodPressureMonitor from '@/components/specialized/Specialized/Hypertension/BloodPressureMonitor.vue'

describe('BloodPressureMonitor', () => {
  it('renders correctly', () => {
    const wrapper = mount(BloodPressureMonitor)
    expect(wrapper.exists()).toBe(true)
  })

  it('displays blood pressure data', async () => {
    const wrapper = mount(BloodPressureMonitor, {
      props: {
        data: { systolic: 120, diastolic: 80 }
      }
    })
    expect(wrapper.text()).toContain('120')
    expect(wrapper.text()).toContain('80')
  })
})
```

#### 验收标准

- [ ] 所有测试通过
- [ ] 覆盖率达标
- [ ] 无明显性能问题

---

### 8. 补充数据库字段

**执行人**: [后端开发]
**预计时间**: 1天
**优先级**: 🟡 重要

#### 缺失字段

```sql
-- 为disease_types表添加字段
ALTER TABLE disease_types ADD COLUMN IF NOT EXISTS inclusion_criteria TEXT;
ALTER TABLE disease_types ADD COLUMN IF NOT EXISTS exclusion_criteria TEXT;
ALTER TABLE disease_types ADD COLUMN IF NOT EXISTS core_indicators JSONB;
ALTER TABLE disease_types ADD COLUMN IF NOT EXISTS assessment_template JSONB;
ALTER TABLE disease_types ADD COLUMN IF NOT EXISTS icon VARCHAR(100);
ALTER TABLE disease_types ADD COLUMN IF NOT EXISTS color VARCHAR(20);
```

#### 验收标准

- [ ] 字段添加成功
- [ ] 后端DTO更新
- [ ] 前端可正常使用

---

## 🟢 P2 - 两周内完成 (7-14天)

### 9. 补充缺失的17个组件

**执行人**: [前端开发]
**预计时间**: 5天
**优先级**: 🟢 一般

#### 组件分配

- 5种缺失专病: 15个组件 (3个/专病)
- 通用增强组件: 2个

#### 验收标准

- [ ] 所有组件创建完成
- [ ] 功能测试通过
- [ ] 代码审查通过

---

### 10. 完成E2E测试

**执行人**: [测试人员]
**预计时间**: 3天
**优先级**: 🟢 一般
**依赖**: 任务1-4完成

#### 测试场景

1. 用户登录流程
2. 专病档案创建流程
3. 评估记录管理流程
4. 指标监测流程
5. 数据查询和统计

#### 测试工具

- Playwright
- 浏览器: Chrome

#### 验收标准

- [ ] 所有场景测试通过
- [ ] 无阻塞性问题
- [ ] 测试报告完整

---

### 11. 性能测试和优化

**执行人**: [测试人员 + 开发]
**预计时间**: 2天
**优先级**: 🟢 一般

#### 性能指标

- API响应时间 < 2秒
- 页面加载时间 < 3秒
- 支持100并发用户
- 吞吐量 ≥ 100 TPS

#### 优化项

- [ ] 组件懒加载
- [ ] 数据缓存策略
- [ ] 图表渲染优化
- [ ] 数据库查询优化

---

### 12. 文档完善

**执行人**: [全员]
**预计时间**: 2天
**优先级**: 🟢 一般

#### 文档清单

- [ ] 组件使用文档
- [ ] API接口文档
- [ ] 开发规范文档
- [ ] 部署指南
- [ ] 用户手册

---

## 📊 进度跟踪

### 每日检查清单

- [ ] 检查认证服务运行状态
- [ ] 更新测试进度
- [ ] 记录遇到的问题
- [ ] 同步团队进度

### 每周回顾

- [ ] 统计完成率
- [ ] 评估风险
- [ ] 调整计划
- [ ] 汇报进展

---

## 📝 问题记录模板

### 问题描述
- **发现时间**: [时间]
- **发现人**: [姓名]
- **问题描述**: [详细描述]
- **影响范围**: [影响范围]
- **优先级**: [P0/P1/P2]

### 问题分析
- **根本原因**: [原因分析]
- **解决方案**: [解决方案]

### 解决进度
- [ ] 方案确认
- [ ] 开发完成
- [ ] 测试通过
- [ ] 上线部署

---

## ✅ 完成标准

### P0任务完成标准
- ✅ 认证服务正常运行
- ✅ API测试通过率 ≥95%
- ✅ 无阻塞性问题
- ✅ 测试报告完成

### 项目上线标准
- ✅ 所有P0任务完成
- ✅ P1任务完成率 ≥80%
- ✅ 功能完整度 ≥90%
- ✅ 测试覆盖率 ≥85%
- ✅ 性能指标达标
- ✅ 文档完善

---

## 📞 联系方式

**项目负责人**: [待指定]
**后端负责人**: [待指定]
**前端负责人**: [待指定]
**测试负责人**: [待指定]

**每日站会**: [时间待定]
**周会**: [时间待定]

---

**清单版本**: v1.0
**创建时间**: 2026-03-20 20:40
**最后更新**: 2026-03-20 20:40
