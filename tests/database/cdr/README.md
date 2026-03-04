# CDR 测试脚本和数据文档

## 概述

本文档描述了健康管理系统CDR（Clinical Data Repository，临床数据仓库）的测试脚本和测试数据。

## 目录结构

```
tests/database/cdr/
├── test-cdr-unit-tests.sql          # CDR单元测试脚本
├── test-cdr-integration-tests.sql    # CDR集成测试脚本
├── generate-cdr-test-data.sql        # CDR测试数据生成脚本
├── check-cdr-data-quality.sql        # CDR数据质量检查脚本
└── README.md                         # 本文档
```

## 测试脚本说明

### 1. 单元测试 (test-cdr-unit-tests.sql)

对CDR各个表进行独立的数据完整性、约束验证测试。

**测试覆盖**:

| 表名 | 测试项 | 数量 |
|------|--------|------|
| cdr_patient_master | 结构验证、唯一性、格式验证、日期合理性 | 7项 |
| cdr_diagnosis | 完整性、格式、枚举、日期、引用完整性 | 6项 |
| cdr_lab_report | 完整性、唯一性、枚举、关联、审核 | 6项 |
| cdr_lab_result | 完整性、关联、一致性、数值范围 | 4项 |
| cdr_prescription | 完整性、唯一性、枚举、金额合理性 | 5项 |
| cdr_prescription_item | 完整性、关联、金额计算、汇总 | 4项 |
| cdr_exam_report | 完整性、枚举、关联 | 4项 |
| cdr_inpatient_visit | 完整性、日期逻辑、出院类型、费用 | 5项 |
| cdr_outpatient_visit | 完整性、日期范围、唯一性 | 3项 |
| 数据统计 | 所有表的数据量统计 | 1项 |

**执行方式**:
```bash
psql -U postgres -h localhost -p 5432 -d health_db -f tests/database/cdr/test-cdr-unit-tests.sql
```

### 2. 集成测试 (test-cdr-integration-tests.sql)

测试CDR各表之间的关联关系和数据流转。

**测试场景**:

1. **患者主索引关联完整性**: 检查所有CDR表的EMPI是否都存在于主索引表
2. **检验流程完整性**: 申请单→报告→结果的完整链路
3. **检查流程完整性**: 申请单→报告的关联
4. **处方流程完整性**: 处方→明细的关联
5. **就诊记录关联**: 住院/门诊与诊断的关联
6. **时间顺序一致性**: 各时间字段的逻辑顺序
7. **跨表数据一致性**: 同一患者在不同表的数据一致性
8. **数据覆盖范围**: 时间范围、科室分布
9. **业务场景**: 慢病患者追踪、异常结果追踪、用药分析

**执行方式**:
```bash
psql -U postgres -h localhost -p 5432 -d health_db -f tests/database/cdr/test-cdr-integration-tests.sql
```

### 3. 数据质量检查 (check-cdr-data-quality.sql)

检查CDR数据的完整性、一致性、准确性、唯一性。

**检查类别**:

| 类别 | 检查内容 |
|------|----------|
| 完整性 | 必填字段非空、关联数据完整性 |
| 一致性 | 基本信息一致、时间顺序一致、数值一致、状态一致 |
| 准确性 | 代码格式、证件号、手机号、日期范围、数值范围 |
| 唯一性 | EMPI、报告ID、就诊ID、处方ID |
| 业务规则 | 申请单数量、药品数量、住院天数、随访间隔 |
| 覆盖度 | 数据覆盖百分比、关联度 |

**执行方式**:
```bash
psql -U postgres -h localhost -p 5432 -d health_db -f tests/database/cdr/check-cdr-data-quality.sql
```

## 测试数据说明

### CDR测试数据生成 (generate-cdr-test-data.sql)

生成完整的CDR测试数据，包含以下数据类型：

| 表名 | 数据量 | 说明 |
|------|--------|------|
| cdr_patient_master | ~1000 | 患者主索引 |
| cdr_diagnosis | ~3000 | 诊断记录（含ICD-10编码） |
| cdr_lab_order | ~1600 | 检验申请单 |
| cdr_lab_report | ~1500 | 检验报告 |
| cdr_lab_result | ~15000 | 检验结果明细（含20种检验项） |
| cdr_prescription | ~800 | 处方记录 |
| cdr_prescription_item | ~3000 | 处方明细（含30种药品） |
| cdr_exam_order | ~500 | 检查申请单 |
| cdr_exam_report | ~500 | 检查报告 |
| cdr_inpatient_visit | ~250 | 住院记录 |
| cdr_outpatient_visit | ~1200 | 门诊记录 |
| cdr_health_profile_link | ~1000 | 健康档案关联 |
| cdr_medical_record | ~250 | CDR病案记录 |

### 数据特点

1. **真实性强**: 使用真实的ICD-10编码、药品名称、检验项目
2. **关联完整**: 各表之间通过EMPI、订单ID等正确关联
3. **时间合理**: 各时间字段符合业务逻辑（报告在申请之后等）
4. **异常数据**: 包含部分异常检验结果用于测试预警功能

**包含的ICD-10诊断代码**:
- I10-I15: 高血压相关
- E11-E14: 糖尿病相关
- I25: 冠心病
- I63-I64: 脑血管病
- J44: 慢阻肺
- N18: 慢性肾病
- M15-M16: 骨关节病
- C78: 恶性肿瘤

**包含的检验项目**:
- 血常规: WBC, RBC, HGB, PLT等
- 生化: GLU, HBA1C, TC, TG, ALT, AST, CREA等
- 电解质: K, NA, CL
- 甲状腺: TSH, FT3, FT4
- 凝血: PT, APTT, FIB

**包含的药品**:
- 降压药: 氨氯地平、缬沙坦、硝苯地平等
- 降糖药: 二甲双胍、格列美脲、阿卡波糖等
- 降脂药: 阿托伐他汀、瑞舒伐他汀等
- 抗血小板药: 阿司匹林、氯吡格雷等

## 执行顺序

1. **准备基础数据**:
   ```bash
   # 先执行患者基础数据生成
   psql -U postgres -h localhost -p 5432 -d health_db -f database/test/test-data-1000-patients.sql
   ```

2. **生成CDR测试数据**:
   ```bash
   psql -U postgres -h localhost -p 5432 -d health_db -f tests/database/cdr/generate-cdr-test-data.sql
   ```

3. **执行单元测试**:
   ```bash
   psql -U postgres -h localhost -p 5432 -d health_db -f tests/database/cdr/test-cdr-unit-tests.sql
   ```

4. **执行集成测试**:
   ```bash
   psql -U postgres -h localhost -p 5432 -d health_db -f tests/database/cdr/test-cdr-integration-tests.sql
   ```

5. **检查数据质量**:
   ```bash
   psql -U postgres -h localhost -p 5432 -d health_db -f tests/database/cdr/check-cdr-data-quality.sql
   ```

## 预期结果

### 单元测试预期输出

- ✅ 所有表结构验证通过
- ✅ 所有唯一性约束检查通过
- ✅ EMPI引用完整性检查通过
- ✅ 日期格式验证通过

### 集成测试预期输出

- ✅ 患者主索引覆盖所有CDR表
- ✅ 检验流程链路完整（申请→报告→结果）
- ✅ 处方流程链路完整（处方→明细）
- ✅ 时间顺序逻辑正确

### 数据质量预期输出

- 完整性: 100%通过
- 一致性: 100%通过
- 准确性: >95%通过
- 唯一性: 100%通过

## 故障排除

### 问题1: EMPI不存在

**原因**: 患者基础数据未生成
**解决**: 先执行`test-data-1000-patients.sql`

### 问题2: 科室/员工数据缺失

**原因**: 字典数据未初始化
**解决**: 执行`department-staff-init.sql`

### 问题3: 重复数据

**原因**: 多次执行生成脚本
**解决**: 使用`ON CONFLICT DO NOTHING`避免重复，或清空表后重新生成

## 附录

### A. CDR表关系图

```
cdr_patient_master (患者主索引)
    ├─── cdr_diagnosis (诊断)
    ├─── cdr_lab_order (检验申请) ──→ cdr_lab_report (检验报告) ──→ cdr_lab_result (检验结果)
    ├─── cdr_exam_order (检查申请) ──→ cdr_exam_report (检查报告)
    ├─── cdr_prescription (处方) ──→ cdr_prescription_item (处方明细)
    ├─── cdr_inpatient_visit (住院记录)
    ├─── cdr_outpatient_visit (门诊记录)
    └─── cdr_health_profile_link (健康档案关联)
```

### B. 快速测试脚本

```bash
# 一键执行所有CDR测试
cd tests/database/cdr
for script in *.sql; do
    echo "执行 $script ..."
    psql -U postgres -h localhost -p 5432 -d health_db -f "$script"
done
```
