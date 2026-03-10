# 患者属性字典

## 📊 数据概览

- **总属性数**: 103个
- **分类数**: 6个主分类
- **数据格式**: JSON
- **用途**: 患者信息管理、电子病历

---

## 📋 分类列表

| 分类 | 属性数 | 说明 |
|------|--------|------|
| basic_info | 20 | 基本信息（姓名、性别、年龄等） |
| contact_info | 15 | 联系方式（电话、地址、邮箱等） |
| health_info | 44 | 健康信息（血型、过敏史、体检指标等） |
| insurance_info | 7 | 保险信息（医保类型、保险号等） |
| emergency_contact | 7 | 紧急联系人信息 |
| medical_records | 10 | 医疗记录相关 |

---

## 📝 数据格式

### 基本信息示例

```json
{
  "field": "patient_id",
  "name": "患者ID",
  "type": "string",
  "required": true,
  "description": "患者唯一标识符"
}
```

### 枚举类型示例

```json
{
  "field": "blood_type",
  "name": "血型",
  "type": "enum",
  "values": ["A", "B", "AB", "O", "未知"],
  "required": false
}
```

### 数值范围示例

```json
{
  "field": "heart_rate",
  "name": "心率",
  "type": "integer",
  "unit": "次/分",
  "range": [40, 200]
}
```

---

## 📋 属性类型说明

| 类型 | 说明 | 示例 |
|------|------|------|
| string | 字符串 | 姓名、地址 |
| integer | 整数 | 年龄、心率 |
| float | 浮点数 | 体温、BMI |
| date | 日期 | 出生日期 |
| enum | 枚举 | 血型、性别 |
| array | 数组 | 过敏史、用药史 |
| object | 对象 | 家族病史 |
| file | 文件 | 照片 |

---

## 💻 使用示例

```python
import json

# 加载数据
with open('attributes-complete.json', 'r', encoding='utf-8') as f:
    attributes = json.load(f)

# 获取基本信息属性
basic = attributes['basic_info']
for attr in basic:
    print(f"{attr['name']}: {attr['type']}")

# 生成表单字段
def generate_form_field(attr):
    field = {
        'name': attr['field'],
        'label': attr['name'],
        'type': attr['type'],
        'required': attr.get('required', False)
    }
    
    if attr['type'] == 'enum':
        field['options'] = attr['values']
    elif attr['type'] in ['integer', 'float']:
        field['range'] = attr.get('range')
    
    return field

# 生成患者表单
patient_form = {
    'basic_info': [generate_form_field(attr) for attr in attributes['basic_info']],
    'health_info': [generate_form_field(attr) for attr in attributes['health_info']]
}
```

---

## 📚 参考标准

- 医院信息系统(HIS)标准
- 电子病历(EMR)规范
- 医疗信息交换标准(HL7 FHIR)
- 国家卫生健康委员会数据标准

---

## 🏥 主要属性列表

### 基本信息 (20个)
- patient_id: 患者ID
- name: 姓名
- gender: 性别
- birth_date: 出生日期
- age: 年龄
- id_card: 身份证号
- nationality: 国籍
- ethnicity: 民族
- marriage_status: 婚姻状况
- occupation: 职业
- education: 文化程度
- birth_place: 出生地
- native_place: 籍贯
- political_status: 政治面貌
- religion: 宗教信仰
- photo: 照片
- height_date: 身高测量日期
- weight_date: 体重测量日期

### 健康信息 (44个)
- blood_type: 血型
- rh_factor: Rh因子
- height: 身高
- weight: 体重
- bmi: BMI
- blood_pressure_systolic: 收缩压
- blood_pressure_diastolic: 舒张压
- heart_rate: 心率
- temperature: 体温
- respiratory_rate: 呼吸频率
- oxygen_saturation: 血氧饱和度
- vision_left: 左眼视力
- vision_right: 右眼视力
- hearing_left: 左耳听力
- hearing_right: 右耳听力
- allergies: 过敏史
- chronic_diseases: 慢性病史
- surgical_history: 手术史
- smoking_status: 吸烟状况
- drinking_status: 饮酒状况
- exercise_frequency: 运动频率
- pain_score: 疼痛评分
- mobility_status: 活动能力
- mental_status: 精神状态
... (更多)

---

*最后更新: 2026-03-10*
