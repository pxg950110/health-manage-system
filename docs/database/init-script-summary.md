# 数据库初始化脚本检查总结

## 执行日期
2026-03-04

## 检查范围

### 初始化脚本文件 (9个)
- `database/init/01-init-database.sql` - 数据库和扩展初始化
- `database/init/02-create-tables.sql` - 核心表结构创建
- `database/init/04-create-missing-tables.sql` - 补充缺失表结构
- `database/init/05-alter-existing-tables.sql` - 现有表结构修改
- `database/init/06-create-missing-core-tables.sql` - 核心表补充创建
- `database/init/07-create-remaining-tables.sql` - 剩余表创建
- `database/init/08-cdr-medical-surgery-tables.sql` - CDR病案和手术表
- `database/init/09-create-admin-user.sql` - 管理员用户创建
- `health-parent/database/init.sql` - 父项目基础初始化
- `health-parent/database/init-complete-schema.sql` - 完整架构初始化

### 迁移脚本 (2个)
- `health-parent/health-alert-service/src/main/resources/db/migration/V1__init_alert_tables.sql`
- `health-parent/health-data-service/src/main/resources/db/migration/V7__create_consultation_tables.sql`

### 数据初始化脚本 (3个)
- `health-parent/database/data/rbac-init.sql` - RBAC权限数据
- `health-parent/database/data/disease-types-extended-data.sql` - 疾病类型扩展数据
- `health-parent/database/data/department-staff-init.sql` - 科室员工初始化

## 发现的问题汇总

### 严重问题 (2个)
| 编号 | 问题描述 | 影响 | 修复建议 |
|------|----------|------|----------|
| DB-001 | init-complete-schema.sql 包含 DROP TABLE | 生产数据丢失 | 生产环境禁用 |
| DB-002 | V7__create_consultation_tables.sql 使用 MySQL 语法 | PostgreSQL 执行失败 | 修改为 BIGSERIAL |

### 警告问题 (6个)
| 编号 | 问题描述 | 影响 | 修复建议 |
|------|----------|------|----------|
| DB-003 | 06-create-missing-core-tables.sql 外键引用错误 | 约束创建失败 | 修正为 patients(id) |
| DB-004 | 表名单复数不一致 | 应用启动问题 | 统一使用复数 |
| DB-005 | ai_tag_models 表版本混乱 | 维护困难 | 统一表名 |
| DB-006 | rbac-init.sql 使用 COMMENT 语法 | 兼容性问题 | 使用 PG 语法 |
| DB-009 | 字符集声明不统一 | 兼容性问题 | 统一 UTF8 |
| DB-010 | patients 表主键列名不统一 | 开发混淆 | 统一使用 id |

### 提示问题 (3个)
| 编号 | 问题描述 | 影响 | 修复建议 |
|------|----------|------|----------|
| DB-007 | 脚本缺少版本注释 | 维护困难 | 添加标准头部 |
| DB-008 | 索引命名不规范 | 维护困难 | 统一命名规范 |
| DB-011 | 部分 CHECK 约束缺失 | 数据完整性 | 添加枚举约束 |

## 建议的执行顺序

### 标准初始化流程
```
01-init-database.sql
    ↓
02-create-tables.sql
    ↓
04-create-missing-tables.sql
    ↓
05-alter-existing-tables.sql
    ↓
06-create-missing-core-tables.sql
    ↓
07-create-remaining-tables.sql
    ↓
08-cdr-medical-surgery-tables.sql
    ↓
09-create-admin-user.sql
    ↓
rbac-init.sql
    ↓
disease-types-extended-data.sql
    ↓
department-staff-init.sql
```

## 交付物

### 文档
1. `docs/database/init-script-validation.md` - 详细验证报告
2. `docs/database/init-script-summary.md` - 本总结文档

### 执行脚本
1. `tests/database/run-init-scripts.sql` - 完整初始化执行脚本（含验证）
2. `tests/database/fix-identified-issues.sql` - 问题修复脚本

## 下一步建议

1. **立即修复**：
   - 修复 DB-002 (MySQL 语法问题)
   - 修复 DB-003 (外键引用错误)

2. **近期处理**：
   - 统一表名规范 (DB-004)
   - 清理 ai_tag_models 表混乱 (DB-005)

3. **长期改进**：
   - 添加脚本版本管理
   - 建立自动化测试
   - 配置 CI/CD 验证

## 执行命令参考

```bash
# 连接数据库
psql -U postgres -h localhost -p 5432 -d postgres

# 执行完整初始化脚本
psql -U postgres -h localhost -p 5432 -d health_db -f tests/database/run-init-scripts.sql

# 执行修复脚本
psql -U postgres -h localhost -p 5432 -d health_db -f tests/database/fix-identified-issues.sql
```

## 数据库配置建议

```properties
# application.properties
spring.datasource.url=jdbc:postgresql://localhost:5432/health_db
spring.datasource.username=postgres
spring.datasource.password=123456
spring.datasource.driver-class-name=org.postgresql.Driver

# JPA 配置
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false
```

## 验证清单

- [x] 所有初始化脚本语法检查完成
- [x] 脚本依赖关系分析完成
- [x] 执行顺序确定完成
- [x] 问题列表和修复建议完成
- [x] 验证报告创建完成
- [x] 执行脚本创建完成
- [ ] 问题修复（需开发团队执行）
- [ ] 测试环境验证
- [ ] 生产环境部署

---

文档版本: v1.0.0
最后更新: 2026-03-04
