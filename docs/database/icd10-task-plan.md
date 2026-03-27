# ICD-10字典数据任务计划

> ⚠️ **已废弃 - DEPRECATED**
>
> **废弃日期**: 2026-03-28
> **废弃原因**: 历史任务清理
> **状态**: 此计划已停止执行，不再维护
>
> ---

## 项目概述
将完整的ICD-10国际疾病分类字典数据导入到PostgreSQL数据库的`dict_diagnosis_icd10`表中。

## 数据库信息
- **容器名称**: postgres-latest
- **数据库名**: postgres
- **表名**: dict_diagnosis_icd10
- **SQL文件**: e:\appData\health-manager-system\services\database\icd10-complete-dict-data.sql

## 表结构
```sql
CREATE TABLE IF NOT EXISTS dict_diagnosis_icd10 (
    id BIGSERIAL PRIMARY KEY,
    icd_code VARCHAR(10) UNIQUE NOT NULL,
    icd_name VARCHAR(500) NOT NULL,
    icd_name_en VARCHAR(500),
    parent_code VARCHAR(10),
    chapter VARCHAR(50),
    block VARCHAR(100),
    category VARCHAR(100),
    is_leaf BOOLEAN DEFAULT true,
    is_main BOOLEAN DEFAULT true,
    is_chronic BOOLEAN DEFAULT false,
    is_infectious BOOLEAN DEFAULT false,
    gender_specific VARCHAR(10),
    age_range VARCHAR(50),
    description TEXT,
    synonyms JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

## ICD-10章节结构 (共22章)

| 章节 | 编码范围 | 描述 | 状态 |
|------|----------|------|------|
| 第一章 | A00-B99 | 感染性疾病和寄生虫病 | ✅ 已完成 |
| 第二章 | C00-D48 | 肿瘤 | ✅ 已完成 |
| 第三章 | D50-D89 | 血液和造血器官疾病 | ✅ 已完成 |
| 第四章 | E00-E90 | 内分泌、营养和代谢疾病 | ✅ 已完成 |
| 第五章 | F00-F99 | 精神和行为障碍 | ✅ 已完成 |
| 第六章 | G00-G99 | 神经系统疾病 | ✅ 已完成 |
| 第七章 | H00-H59 | 眼和附器疾病 | ✅ 已完成 |
| 第八章 | H60-H95 | 耳和乳突疾病 | ✅ 已完成 |
| 第九章 | I00-I99 | 循环系统疾病 | ✅ 已完成 |
| 第十章 | J00-J99 | 呼吸系统疾病 | ✅ 已完成 |
| 第十一章 | K00-K93 | 消化系统疾病 | ✅ 已完成 |
| 第十二章 | L00-L99 | 皮肤和皮下组织疾病 | ✅ 已完成 |
| 第十三章 | M00-M99 | 肌肉骨骼系统和结缔组织疾病 | ✅ 已完成 |
| 第十四章 | N00-N99 | 泌尿生殖系统疾病 | ✅ 已完成 |
| 第十五章 | O00-O99 | 妊娠、分娩和产褥期 | ✅ 已完成 |
| 第十六章 | P00-P96 | 围产期疾病 | ✅ 已完成 |
| 第十七章 | Q00-Q99 | 先天性畸形、变形和染色体异常 | ✅ 已完成 |
| 第十八章 | R00-R99 | 症状、体征和临床与实验室异常所见 | ✅ 已完成 |
| 第十九章 | S00-T98 | 损伤、中毒和外因的某些其他后果 | 🔄 进行中 (S00-S79已完成) |
| 第二十章 | V01-Y98 | 外因导致的发病和死亡 | ⏳ 待处理 |
| 第二十一章 | Z00-Z99 | 影响健康状态和保健机构接触的因素 | ⏳ 待处理 |
| 第二十二章 | U00-U99 | 特殊目的编码 | ⏳ 待处理 |

## 任务清单

### 阶段一：数据生成 (进行中)
- [x] 创建数据库表结构
- [x] 生成第1-18章数据
- [x] 生成第19章 S00-S79 损伤数据
- [ ] 生成第19章 S80-S99 膝、小腿、踝和足损伤数据
- [ ] 生成第19章 T00-T98 多部位损伤、中毒数据
- [ ] 生成第20章 V01-Y98 外因编码数据
- [ ] 生成第21章 Z00-Z99 健康因素数据
- [ ] 生成第22章 U00-U99 特殊编码数据

### 阶段二：数据导入
- [x] 执行SQL脚本导入数据库 (当前已导入6771条)
- [ ] 完成剩余数据导入
- [ ] 验证数据完整性

### 阶段三：诊断明细字典
- [ ] 获取ICD-10明细诊断字典数据
- [ ] 创建诊断明细字典表
- [ ] 导入明细诊断数据

## 当前进度
- **已导入记录数**: 6771条
- **SQL文件行数**: 8605行
- **完成章节**: 18章完整 + 第19章部分

## 执行命令
```powershell
# 复制SQL文件到容器
docker cp "e:\appData\health-manager-system\services\database\icd10-complete-dict-data.sql" postgres-latest:/tmp/icd10-data.sql

# 执行SQL脚本
docker exec -i postgres-latest psql -U postgres -d postgres -f /tmp/icd10-data.sql

# 查询记录数
docker exec -i postgres-latest psql -U postgres -d postgres -c "SELECT COUNT(*) FROM dict_diagnosis_icd10;"

# 按章节统计
docker exec -i postgres-latest psql -U postgres -d postgres -c "SELECT chapter, COUNT(*) FROM dict_diagnosis_icd10 GROUP BY chapter ORDER BY chapter;"
```

## 注意事项
1. SQL文件编码使用UTF-8
2. 中文字符使用中文逗号"，"而非英文逗号","
3. 每个INSERT语句以分号结尾
4. 布尔值使用PostgreSQL格式：true/false
5. NULL值表示空字段

## 更新日志
- 2026-02-23: 完成第1-18章数据生成和导入
- 2026-02-23: 完成第19章 S00-S79 损伤数据生成
- 2026-02-23: 当前已导入6771条记录
