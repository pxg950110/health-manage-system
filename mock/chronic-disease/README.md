# 专病管理Mock数据说明

## 概述

本目录包含13种专病的Mock数据，总计195条测试记录，用于支持前端开发和测试。

## 数据文件列表

| 专病类型 | 文件名 | 数据条数 | 主要字段 |
|---------|-------|---------|---------|
| 脑卒中 | stroke.json | 20 | NIHSS评分、溶栓时间、康复评估 |
| 慢阻肺 | copd.json | 20 | 肺功能、CAT评分、GOLD分级 |
| 高脂血症 | hyperlipidemia.json | 15 | 血脂指标、心血管风险 |
| 痛风 | gout.json | 15 | 尿酸值、发作记录 |
| 哮喘 | asthma.json | 15 | ACT评分、用药方案 |
| 慢性支气管炎 | chronic-bronchitis.json | 10 | 肺功能、症状监测 |
| 肺源性心脏病 | cor-pulmonale.json | 15 | BNP、肺动脉压 |
| 肺栓塞 | pulmonary-embolism.json | 10 | D-二聚体、CTPA |
| 慢性乙型肝炎 | hepatitis-b.json | 15 | 病毒载量、肝功能 |
| 骨质疏松症 | osteoporosis.json | 15 | 骨密度、骨折风险 |
| 类风湿关节炎 | rheumatoid-arthritis.json | 15 | 关节检查、功能评估 |
| 甲状腺疾病 | thyroid.json | 15 | 甲状腺功能、结节 |
| 慢性肾脏病 | kidney.json | 15 | eGFR、透析方案 |
| **总计** | - | **195** | - |

## 数据格式

### JSON格式

每种专病的JSON文件包含一个数组，每个元素代表一个患者的专病记录。

#### 示例：脑卒中数据

```json
{
  "patientId": "P20260001",
  "patientName": "张建国",
  "age": 65,
  "gender": "男",
  "diseaseCode": "STROKE",
  "diseaseName": "脑卒中",
  "nihssScore": 8,
  "strokeType": "缺血性",
  "thrombolysisTime": "2026-03-15 11:45",
  "consciousness": "清醒",
  "hemiplegiaSide": "右侧",
  "speechDisorder": true,
  "swallowingDisorder": false,
  "rehabilitationScore": {
    "mRS": 2,
    "barthelIndex": 75,
    "fuglMeyer": 156
  },
  "createTime": "2026-03-15 08:30:00",
  "updateTime": "2026-03-20 10:15:00"
}
```

#### 示例：慢阻肺数据

```json
{
  "patientId": "P20260021",
  "patientName": "李秀英",
  "age": 68,
  "gender": "女",
  "diseaseCode": "COPD",
  "diseaseName": "慢性阻塞性肺疾病",
  "lungFunction": {
    "fev1": 2.1,
    "fev1Percent": 68,
    "fvc": 3.5,
    "fev1FvcRatio": 60
  },
  "catScore": 18,
  "mMRCScore": 2,
  "goldGrade": "2",
  "exacerbationCount": 2,
  "oxygenTherapy": false,
  "smokingHistory": "已戒烟",
  "smokingPackYears": 35,
  "createTime": "2026-03-14 09:00:00",
  "updateTime": "2026-03-20 10:15:00"
}
```

### SQL格式

SQL脚本位于：`E:\appData\health-manager-system\database\test\mock-data-chronic-diseases.sql`

该脚本包含：
1. 专病组件配置数据（13条）
2. 临床指南数据（13条）
3. 评估量表数据（4条）
4. 组件注册数据（12条）
5. 患者专病记录（195条）

## 使用方法

### 方法1：直接使用JSON文件

```javascript
// 前端JavaScript示例
import strokeData from './mock/chronic-disease/stroke.json';

// 获取所有脑卒中患者
const strokePatients = strokeData;

// 根据条件筛选
const severeStroke = strokeData.filter(p => p.nihssScore > 15);

// 显示患者列表
strokeData.forEach(patient => {
  console.log(`${patient.patientName} - NIHSS: ${patient.nihssScore}`);
});
```

```python
# 后端Python示例
import json

# 读取脑卒中数据
with open('mock/chronic-disease/stroke.json', 'r', encoding='utf-8') as f:
    stroke_data = json.load(f)

# 筛选数据
severe_cases = [p for p in stroke_data if p['nihssScore'] > 15]
```

### 方法2：使用SQL脚本导入数据库

```bash
# 连接到PostgreSQL数据库
psql -U postgres -d health_manager -f database/test/mock-data-chronic-diseases.sql
```

```sql
-- 查询所有脑卒中患者
SELECT
    patient_no,
    patient_name,
    clinical_data->>'nihssScore' as nihss_score,
    clinical_data->>'strokeType' as stroke_type
FROM patient_disease_records
WHERE disease_code = 'STROKE';

-- 按疾病类型统计
SELECT
    disease_code,
    disease_name,
    COUNT(*) as patient_count,
    AVG((clinical_data->>'age')::INT) as avg_age
FROM patient_disease_records
GROUP BY disease_code, disease_name
ORDER BY disease_code;
```

## 数据特点

### 患者姓名
- 真实可信的中文名字（张建国、李秀英等）
- 性别分布合理

### 年龄分布
- 年龄范围：25-80岁
- 根据专病特点调整：
  - 脑卒中：55-75岁
  - 慢阻肺：55-80岁
  - 骨质疏松：55-80岁（女性偏多）
  - 哮喘：20-60岁
  - 痛风：35-70岁（男性偏多）

### 临床指标
- 每种专病包含专业临床指标
- 数值范围符合临床实际
- 包含完整的嵌套对象结构

### 时间戳
- 创建时间：过去20天内随机
- 更新时间：最近随机

## 数据生成脚本

如需修改数据或生成更多记录，可以使用Python脚本：

```bash
cd E:\appData\health-manager-system
python scripts\generate_disease_mock.py
```

脚本位置：`scripts/generate_disease_mock.py`

## 专病详细说明

### 1. 脑卒中 (STROKE)
- NIHSS评分：2-20分
- 卒中类型：缺血性、出血性、腔隙性
- 康复评估：mRS、Barthel指数、Fugl-Meyer

### 2. 慢阻肺 (COPD)
- 肺功能：FEV1、FEV1%、FVC、FEV1/FVC
- CAT评分：10-35分
- GOLD分级：1-4级

### 3. 高脂血症 (HYPERLIPIDEMIA)
- 血脂指标：总胆固醇、LDL-C、HDL-C、甘油三酯
- 心血管风险：低、中、高、极高危

### 4. 痛风 (GOUT)
- 尿酸值：400-700 μmol/L
- 发作频率：每月、每季、每年、偶发
- 受累关节：跖趾、踝、膝、腕等

### 5. 哮喘 (ASTHMA)
- ACT评分：10-25分
- 控制水平：完全、部分、未控制
- 哮喘类型：过敏性、非过敏性等

### 6. 慢性支气管炎 (CHRONIC_BRONCHITIS)
- 咳嗽严重程度：轻、中、重
- 痰量：少量、中等、大量
- 呼吸困难分级：0-3级

### 7. 肺源性心脏病 (COR_PULMONALE)
- NYHA分级：I-IV级
- BNP：100-1100 pg/mL
- 肺动脉压：20-50 mmHg

### 8. 肺栓塞 (PULMONARY_EMBOLISM)
- D-二聚体：500-2500 ng/mL
- Wells评分：1-9分
- 抗凝药物：华法林、利伐沙班等

### 9. 慢性乙型肝炎 (HEPATITIS_B)
- HBV-DNA：1万-100万 copies/mL
- 肝功能：ALT、AST
- 纤维化分期：S0-S4

### 10. 骨质疏松症 (OSTEOPOROSIS)
- T值：-4.0 ~ -1.0
- 骨密度：0.6-0.8 g/cm²
- FRAX评分：5-25分

### 11. 类风湿关节炎 (RHEUMATOID_ARTHRITIS)
- DAS28评分：1.0-5.0
- 关节计数：触痛、肿胀
- 晨僵时间：10-130分钟

### 12. 甲状腺疾病 (THYROID)
- 甲状腺功能：TSH、FT3、FT4
- 疾病类型：甲亢、甲减、结节、桥本
- 结节大小：5-25mm

### 13. 慢性肾脏病 (CKD)
- eGFR：5-90 mL/min
- CKD分期：1期-5期
- 透析类型：血液透析、腹膜透析

## 注意事项

1. **数据真实性**：所有数据为模拟数据，仅用于测试和开发，不得用于真实医疗场景。
2. **隐私保护**：患者姓名为随机生成的虚构姓名，不涉及真实个人隐私。
3. **临床准确性**：临床指标范围经过参考，但仅供参考，不代表真实诊疗标准。
4. **数据一致性**：JSON和SQL两种格式数据一致，可根据需要选择使用。

## 联系方式

如有问题或建议，请联系开发团队。

---

**生成日期**：2026-03-20
**数据版本**：v1.0
**总计记录**：195条
**文件大小**：约90KB
