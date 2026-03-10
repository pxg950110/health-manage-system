# 医疗数据字典

本目录包含健康管理系统所需的所有医疗数据字典。

## 目录结构

```
data/dictionaries/
├── README.md                           # 本文件
├── config.json                         # 数据字典配置文件
├── icd10/                              # ICD-10疾病分类字典
│   ├── icd10-diseases.json             # 完整ICD-10疾病字典（300条记录）
│   └── categories.json                 # ICD-10分类信息（22大类）
├── surgery/                            # 手术操作字典
│   ├── icd9-cm-3.json                  # ICD-9-CM-3手术操作字典（100条记录）
│   └── categories.json                 # 手术分类信息（17大类）
├── patient-attributes/                 # 患者属性字典
│   └── attributes.json                 # 患者属性字典（70个属性）
├── drugs/                              # 药品字典（待收集）
├── lab-tests/                          # 检验项目字典（待收集）
├── imaging/                            # 影像检查字典（待收集）
└── procedures/                         # 诊疗操作字典（待收集）
```

## 数据字典说明

### 1. ICD-10疾病字典

**文件**: `icd10/icd10-diseases.json`

**数据格式**:
```json
{
  "code": "A00.0",
  "name": "霍乱，由于霍乱弧菌01，生物型霍乱",
  "category": "传染病和寄生虫病",
  "subcategory": "肠道传染病",
  "description": "古典生物型霍乱",
  "is_common": true
}
```

**字段说明**:
- `code`: ICD-10编码（符合WHO标准）
- `name`: 疾病名称（规范中文医学术语）
- `category`: 疾病大类
- `subcategory`: 疾病子类
- `description`: 疾病描述
- `is_common`: 是否为常见疾病（便于筛选）

**数据统计**:
- 记录总数: 300条
- 覆盖分类: 22个主要分类
- 常见疾病标记: 约200条

### 2. 手术操作字典

**文件**: `surgery/icd9-cm-3.json`

**数据格式**:
```json
{
  "code": "00.01",
  "name": "头部穿刺术",
  "category": "神经系统手术",
  "body_part": "头部",
  "description": "用于诊断或治疗的头部穿刺操作",
  "is_common": false
}
```

**字段说明**:
- `code`: ICD-9-CM-3手术编码
- `name`: 手术名称（规范中文医学术语）
- `category`: 手术分类
- `body_part`: 手术部位
- `description`: 手术描述
- `is_common`: 是否为常见手术

**数据统计**:
- 记录总数: 100条
- 覆盖分类: 17个主要分类
- 常见手术标记: 约60条

### 3. 患者属性字典

**文件**: `patient-attributes/attributes.json`

**数据格式**:
```json
{
  "code": "BLOOD_TYPE",
  "name": "血型",
  "type": "enum",
  "values": ["A型", "B型", "AB型", "O型", "未知"],
  "description": "患者血型信息",
  "required": true
}
```

**字段说明**:
- `code`: 属性编码（大写字母和下划线）
- `name`: 属性名称
- `type`: 数据类型（string/number/enum/array/date/datetime/text/boolean）
- `values`: 枚举值列表（仅type为enum时）
- `description`: 属性描述
- `required`: 是否为必填项
- 其他约束字段: min, max, pattern, max_length, unique, default, unit等

**数据统计**:
- 属性总数: 70个
- 必填属性: 12个
- 属性分类:
  - 基本信息: 20个
  - 健康指标: 25个
  - 生活习惯: 5个
  - 检验指标: 20个

## 数据质量标准

### ✅ 数据质量要求
- 编码准确（符合国际标准）
- 名称规范（医学术语准确）
- 分类清晰（层次分明）
- 覆盖全面（常见疾病/手术/属性）

### ✅ 格式要求
- JSON格式规范
- UTF-8编码
- 字段完整
- 无重复数据

### ✅ 验证要求
- 编码格式验证
- 必填字段验证
- 数据去重
- 分类正确性验证

## 使用方法

### 1. 加载ICD-10疾病字典
```javascript
const icd10Diseases = require('./icd10/icd10-diseases.json');
const disease = icd10Diseases.find(d => d.code === 'I10');
```

### 2. 加载手术字典
```javascript
const surgeries = require('./surgery/icd9-cm-3.json');
const surgery = surgeries.find(s => s.code === '00.01');
```

### 3. 加载患者属性字典
```javascript
const attributes = require('./patient-attributes/attributes.json');
const bloodType = attributes.find(a => a.code === 'BLOOD_TYPE');
```

## 数据来源

### ICD-10疾病分类
- WHO ICD-10官方网站
- 国家卫健委ICD-10中文版
- 医保局疾病诊断编码

### ICD-9-CM-3手术操作
- WHO ICD-9-CM-3官方标准
- 国家卫健委手术操作分类
- 医保局手术操作编码

### 患者属性
- 医院信息系统标准
- 电子病历基本数据集
- 健康档案数据标准

## 更新记录

### v1.0.0 (2026-03-10)
- ✅ 创建ICD-10疾病字典（300条记录）
- ✅ 创建ICD-9-CM-3手术字典（100条记录）
- ✅ 创建患者属性字典（70个属性）
- ✅ 创建分类配置文件
- ✅ 创建README文档

## 维护说明

### 数据更新流程
1. 从权威数据源获取最新数据
2. 数据格式转换和验证
3. 更新相应的JSON文件
4. 更新README中的统计数据
5. 提交版本控制

### 质量保证
- 定期检查数据完整性
- 验证编码格式正确性
- 检查数据一致性
- 清理重复数据

## 注意事项

1. **数据来源**: 使用权威医学数据源
2. **编码标准**: 严格遵循ICD-10和ICD-9-CM-3标准
3. **中文命名**: 使用规范的中文医学术语
4. **常见标记**: 标记常见疾病/手术，便于筛选
5. **文件大小**: 单个文件不超过1MB，大文件需拆分

## 联系方式

如有数据问题或建议，请联系数据维护团队。

---

**最后更新**: 2026-03-10  
**版本**: v1.0.0  
**维护团队**: 数据运营组
