# 微服务详细设计文档

## 文档信息

| 项目 | 内容 |
|------|------|
| 文档版本 | v2.0 |
| 更新日期 | 2026-02-24 |

---

## 1. health-common 公共模块

### 1.1 模块职责

提供所有微服务共用的基础组件和工具类。

### 1.2 核心组件

```
com.health.common
├── dto/                    # 数据传输对象
│   ├── Result.java         # 统一响应封装
│   └── PageResult.java     # 分页响应封装
├── exception/              # 异常处理
│   ├── BusinessException.java
│   └── GlobalExceptionHandler.java
├── constants/              # 常量定义
│   └── Constants.java
├── context/                # 上下文
│   └── UserContext.java    # 用户上下文
└── util/                   # 工具类
    └── JwtUtil.java        # JWT工具
```

### 1.3 Result 统一响应

```java
public class Result<T> {
    private Integer code;      // 状态码
    private String message;    // 提示信息
    private T data;           // 业务数据
    private Long timestamp;   // 时间戳
}
```

---

## 2. health-gateway API网关

### 2.1 模块职责

- 统一入口，路由转发
- 认证鉴权
- 限流熔断
- 日志追踪

### 2.2 路由配置

| 路径前缀 | 目标服务 | 说明 |
|----------|----------|------|
| /api/auth/** | health-auth-service | 认证接口 |
| /api/users/** | health-user-service | 用户接口 |
| /api/management/** | health-management-service | 业务管理 |
| /api/data/** | health-data-service | 数据服务 |
| /api/questionnaires/** | health-questionnaire-service | 问卷服务 |
| /api/ai/** | health-ai-service | AI服务 |

### 2.3 过滤器链

```
Request → CORS Filter → Auth Filter → Rate Limit → Route → Response
```

---

## 3. health-auth-service 认证服务

### 3.1 模块职责

- 用户登录/注册
- JWT Token 管理
- 权限验证
- 刷新令牌

### 3.2 API接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/auth/login | 用户登录 |
| POST | /api/auth/register | 用户注册 |
| POST | /api/auth/refresh | 刷新Token |
| POST | /api/auth/logout | 退出登录 |
| POST | /api/auth/change-password | 修改密码 |

### 3.3 数据模型

```sql
-- 用户表
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE,
    hashed_password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100),
    role VARCHAR(20) DEFAULT 'doctor',
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 刷新令牌表
CREATE TABLE refresh_tokens (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    token VARCHAR(500) NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

---

## 4. health-management-service 业务管理服务

### 4.1 模块职责

- 患者管理
- 慢病管理
- 随访管理
- EMPI管理
- 数据字典管理

### 4.2 核心实体

| 实体 | 表名 | 说明 |
|------|------|------|
| Patient | patients | 患者基本信息 |
| ChronicDiseaseRecord | chronic_disease_records | 慢病档案 |
| FollowUpRecord | follow_up_records | 随访记录 |
| EmpiMaster | empi_master | EMPI主索引 |
| DictDepartment | dict_department | 科室字典 |
| DictStaff | dict_staff | 员工字典 |
| DictDiagnosisIcd10 | dict_diagnosis_icd10 | 诊断字典 |
| DiseaseType | disease_types | 疾病类型 |

### 4.3 API接口

#### 患者管理
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /management/patients | 患者列表 |
| GET | /management/patients/{id} | 患者详情 |
| POST | /management/patients | 创建患者 |
| PUT | /management/patients/{id} | 更新患者 |
| DELETE | /management/patients/{id} | 删除患者 |

#### 慢病管理
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /management/chronic/search | 分页查询 |
| GET | /management/chronic/{id} | 慢病详情 |
| POST | /management/chronic | 创建档案 |
| PUT | /management/chronic/{id} | 更新档案 |
| PATCH | /management/chronic/{id}/status | 更新状态 |
| GET | /management/chronic/statistics | 统计数据 |
| GET | /management/chronic/follow-up/pending | 待随访列表 |

#### 随访管理
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /management/follow-ups/search | 分页查询 |
| GET | /management/follow-ups/{id} | 随访详情 |
| POST | /management/follow-ups | 创建随访 |
| PUT | /management/follow-ups/{id} | 更新随访 |
| GET | /management/follow-ups/statistics | 统计数据 |

---

## 5. health-data-service 数据服务

### 5.1 模块职责

- 健康档案管理
- 体检数据管理
- 门诊就诊管理
- 住院数据管理

### 5.2 核心实体

| 实体 | 表名 | 说明 |
|------|------|------|
| HealthExam | health_exam | 体检记录 |
| HealthExamExamResult | health_exam_exam_result | 检查结果 |
| HealthExamLabResult | health_exam_lab_result | 检验结果 |
| OutpatientVisit | outpatient_visit | 门诊就诊 |
| OutpatientDiagnosis | outpatient_diagnosis | 门诊诊断 |
| InpatientAdmission | inpatient_admission | 住院记录 |

---

## 6. health-questionnaire-service 问卷服务

### 6.1 模块职责

- 问卷模板管理
- 问题管理
- 问卷填写
- 结果统计

### 6.2 核心实体

| 实体 | 表名 | 说明 |
|------|------|------|
| QuestionnaireTemplate | questionnaire_templates | 问卷模板 |
| QuestionnaireQuestion | questionnaire_questions | 问题 |
| UserQuestionnaire | user_questionnaires | 用户问卷 |

---

## 7. health-ai-service AI服务

### 7.1 模块职责

- AI健康分析
- 风险评估
- 健康建议生成

### 7.2 技术实现

- 集成 Claude / GLM API
- 提示词模板管理
- 结果缓存

---

## 8. 服务间调用关系

```
┌──────────────────────────────────────────────────────────────────┐
│                        服务调用关系图                             │
├──────────────────────────────────────────────────────────────────┤
│                                                                  │
│  management-service                                              │
│       │                                                          │
│       ├──► auth-service (权限验证)                               │
│       │                                                          │
│       ├──► data-service (获取体检/就诊数据)                      │
│       │                                                          │
│       └──► questionnaire-service (获取问卷结果)                  │
│                                                                  │
│  data-service                                                    │
│       │                                                          │
│       └──► ai-service (AI分析)                                   │
│                                                                  │
│  questionnaire-service                                           │
│       │                                                          │
│       └──► ai-service (问卷分析)                                 │
│                                                                  │
│  gateway                                                         │
│       │                                                          │
│       └──► auth-service (Token验证)                              │
│                                                                  │
└──────────────────────────────────────────────────────────────────┘
```

---

## 9. 配置管理

### 9.1 Nacos配置结构

```
namespace: health-management
├── group: DEFAULT_GROUP
│   ├── health-gateway.yaml
│   ├── health-auth-service.yaml
│   ├── health-user-service.yaml
│   ├── health-data-service.yaml
│   ├── health-management-service.yaml
│   ├── health-questionnaire-service.yaml
│   └── health-ai-service.yaml
└── group: DATABASE
    └── postgres.yaml
```

### 9.2 公共配置

```yaml
spring:
  datasource:
    url: jdbc:postgresql://postgres:5432/health
    username: health_user
    password: ${DB_PASSWORD}
  jpa:
    hibernate:
      ddl-auto: none
    show-sql: false
  redis:
    host: redis
    port: 6379
```

---

*文档维护：后端开发组*
