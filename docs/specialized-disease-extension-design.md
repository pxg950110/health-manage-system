# 专病管理扩展 - 新增5个专病设计方案

**创建时间**: 2026-03-19 23:26  
**设计者**: 主指挥官  
**版本**: v1.0

---

## 一、当前专病情况

### 1.1 已有专病（5个）

| 序号 | 专病名称 | 分类 | 状态 |
|------|---------|------|------|
| 1 | 高血压 | 心血管 | ⚠️ 异常（需重新执行）|
| 2 | 糖尿病 | 内分泌 | 🟢 运行中 |
| 3 | 冠心病 | 心血管 | 🟢 运行中 |
| 4 | 脑梗死 | 脑血管 | ⚠️ 异常（需重新执行）|
| 5 | 慢阻肺 | 呼吸 | ⚠️ 异常（需重新执行）|

### 1.2 任务执行情况

**运行中**: 2个任务，已运行13分钟，表现良好
**异常**: 3个任务，只运行1分钟就结束，需要重新执行

---

## 二、新增5个专病设计

### 2.1 选择原则

**选择标准**:
1. ✅ 临床常见性 - 发病率高，患者数量多
2. ✅ 指南成熟度 - 有明确的临床指南和诊疗规范
3. ✅ 慢病管理需求 - 需要长期随访和管理
4. ✅ 系统平衡性 - 覆盖不同科室和疾病类型
5. ✅ 数据可获取性 - 有明确的监测指标和评估量表

### 2.2 新增专病列表

| 序号 | 专病名称 | 英文代码 | 分类 | 临床指南 | 选择理由 |
|------|---------|----------|------|---------|----------|
| 6 | 慢性肾脏病 | CKD | 肾内科 | 中国慢性肾脏病患者合并心血管疾病诊治指南(2024) | 终末期肾病前的重要干预阶段，需要长期管理 |
| 7 | 慢性乙型肝炎 | CHB | 感染科 | 中国慢性乙型肝炎防治指南(2024) | 中国高发疾病，需要长期抗病毒治疗和监测 |
| 8 | 类风湿关节炎 | RA | 风湿免疫 | 中国类风湿关节炎诊疗指南(2024) | 自身免疫性疾病代表，需要长期药物管理 |
| 9 | 骨质疏松症 | OP | 骨科/老年科 | 中国原发性骨质疏松症诊疗指南(2024) | 老年人常见疾病，骨折风险高，需要预防管理 |
| 10 | 甲状腺疾病 | TD | 内分泌 | 中国甲状腺疾病诊治指南(2024) | 内分泌常见疾病，包括甲亢、甲减、甲状腺结节 |

---

## 三、详细设计方案

### 3.1 慢性肾脏病（CKD）

#### 组件1: 肾功能监测组件 (KidneyFunctionMonitor.vue)

**功能**:
1. 肾功能指标记录（血肌酐、eGFR、尿素氮）
2. CKD分期评估（1-5期）
3. 蛋白尿监测（尿微量白蛋白、24小时尿蛋白）
4. 肾功能趋势图
5. 透析预警

**临床指南依据**:
- CKD 1期：eGFR ≥90 ml/min/1.73m²
- CKD 2期：eGFR 60-89 ml/min/1.73m²
- CKD 3期：eGFR 30-59 ml/min/1.73m²
- CKD 4期：eGFR 15-29 ml/min/1.73m²
- CKD 5期：eGFR <15 ml/min/1.73m²

**预期时间**: 2小时

---

#### 组件2: 并发症筛查组件 (CKDComplicationScreening.vue)

**功能**:
1. 心血管并发症筛查（心电图、心脏超声）
2. 肾性贫血筛查（血红蛋白、铁代谢）
3. 矿物质骨代谢紊乱筛查（钙、磷、PTH）
4. 肾性骨病评估
5. 筛查提醒和计划

**临床指南依据**:
- 心血管并发症：每年心脏超声
- 肾性贫血：每3-6个月检测血红蛋白
- 骨代谢：每6-12个月检测钙、磷、PTH

**预期时间**: 2小时

---

#### 组件3: 延缓进展方案组件 (CKDProgressionDelay.vue)

**功能**:
1. 血压控制方案（目标<130/80 mmHg）
2. 血糖控制方案（HbA1c<7.0%）
3. 蛋白尿管理方案（ACEI/ARB使用）
4. 饮食方案（低蛋白饮食）
5. 生活方式干预

**临床指南依据**:
- ACEI/ARB为一线降压药物
- 低蛋白饮食（0.6-0.8g/kg/day）
- 避免肾毒性药物

**预期时间**: 2小时

---

### 3.2 慢性乙型肝炎（CHB）

#### 组件1: 病毒学监测组件 (VirologyMonitor.vue)

**功能**:
1. HBV DNA定量记录
2. 乙肝五项指标记录（HBsAg、HBsAb、HBeAg、HBeAb、HBcAb）
3. 病毒学应答评估
4. 耐药监测
5. 病毒学趋势图

**临床指南依据**:
- 完全病毒学应答：HBV DNA <20 IU/mL
- 部分病毒学应答：HBV DNA下降>2 log但仍可检测
- 原发性无应答：治疗24周HBV DNA下降<2 log

**预期时间**: 2小时

---

#### 组件2: 肝功能评估组件 (LiverFunctionAssessment.vue)

**功能**:
1. 肝功能指标记录（ALT、AST、TBIL、ALB）
2. 肝纤维化评估（APRI、FIB-4评分）
3. 肝硬化筛查（肝脏超声、FibroScan）
4. 肝癌风险评估（AFP、肝脏超声）
5. 肝功能分级（Child-Pugh评分）

**临床指南依据**:
- 肝功能正常化：ALT恢复正常
- 肝纤维化评估：每6-12个月
- 肝癌筛查：每6个月AFP和超声

**预期时间**: 2小时

---

#### 组件3: 抗病毒治疗方案组件 (AntiviralTherapyPlan.vue)

**功能**:
1. 抗病毒药物选择（恩替卡韦、替诺福韦、干扰素）
2. 治疗方案调整建议
3. 停药标准评估
4. 不良反应监测
5. 母婴阻断方案

**临床指南依据**:
- 一线药物：恩替卡韦、替诺福韦
- 停药标准：HBeAg阳性患者HBeAg血清学转换后巩固治疗1年
- 母婴阻断：妊娠晚期使用替诺福韦

**预期时间**: 2小时

---

### 3.3 类风湿关节炎（RA）

#### 组件1: 疾病活动度评估组件 (DiseaseActivityAssessment.vue)

**功能**:
1. DAS28评分计算
2. 关节肿胀和压痛计数
3. 晨僵时间记录
4. 疼痛评分（VAS）
5. 疾病活动度分级（缓解、低度、中度、高度）

**临床指南依据**:
- 缓解：DAS28 <2.6
- 低度活动：DAS28 2.6-3.2
- 中度活动：DAS28 3.2-5.1
- 高度活动：DAS28 >5.1

**预期时间**: 2小时

---

#### 组件2: 关节功能评估组件 (JointFunctionAssessment.vue)

**功能**:
1. HAQ评分（健康评估问卷）
2. 关节畸形记录
3. 关节影像学评估（X线、超声、MRI）
4. 关节功能分级
5. 康复训练建议

**临床指南依据**:
- HAQ评分：评估日常生活能力
- 关节影像学：每年X线检查
- 功能锻炼：保持关节活动度

**预期时间**: 2小时

---

#### 组件3: 药物治疗方案组件 (RATreatmentPlan.vue)

**功能**:
1. DMARDs药物管理（甲氨蝶呤、来氟米特、羟氯喹）
2. 生物制剂管理（TNF-α抑制剂、IL-6抑制剂）
3. 药物不良反应监测
4. 治疗方案调整建议
5. 达标治疗（Treat-to-Target）跟踪

**临床指南依据**:
- 一线药物：甲氨蝶呤
- 生物制剂：传统DMARDs无效时使用
- 达标治疗：3-6个月达到缓解或低度活动

**预期时间**: 2小时

---

### 3.4 骨质疏松症（OP）

#### 组件1: 骨密度监测组件 (BoneDensityMonitor.vue)

**功能**:
1. DXA骨密度记录（腰椎、髋部）
2. T值和Z值计算
3. 骨质疏松诊断（WHO标准）
4. 骨密度趋势图
5. 骨折风险评估（FRAX评分）

**临床指南依据**:
- 正常：T值 ≥-1.0
- 骨量减少：-2.5 < T值 < -1.0
- 骨质疏松：T值 ≤-2.5
- 严重骨质疏松：T值 ≤-2.5 + 骨折

**预期时间**: 2小时

---

#### 组件2: 骨折风险评估组件 (FractureRiskAssessment.vue)

**功能**:
1. FRAX评分计算（10年骨折风险）
2. 脆性骨折史记录
3. 跌倒风险评估
4. 骨折危险因素分析
5. 干预阈值判断

**临床指南依据**:
- 高风险：10年髋部骨折风险 ≥3% 或主要骨质疏松骨折 ≥20%
- 中风险：需要结合骨密度进一步评估
- 低风险：生活方式干预

**预期时间**: 2小时

---

#### 组件3: 抗骨质疏松治疗组件 (OsteoporosisTreatment.vue)

**功能**:
1. 药物选择（双膦酸盐、SERMs、RANKL抑制剂、PTH类似物）
2. 钙和维生素D补充方案
3. 治疗疗效监测（骨密度、骨转换标志物）
4. 药物假期管理
5. 生活方式干预（运动、营养、防跌倒）

**临床指南依据**:
- 一线药物：双膦酸盐（阿伦磷酸钠、唑来膦酸）
- 钙摄入：1000-1200 mg/day
- 维生素D：800-1000 IU/day
- 药物假期：双膦酸盐治疗5年后考虑

**预期时间**: 2小时

---

### 3.5 甲状腺疾病（TD）

#### 组件1: 甲状腺功能监测组件 (ThyroidFunctionMonitor.vue)

**功能**:
1. 甲状腺功能指标记录（TSH、FT3、FT4、TT3、TT4）
2. 甲状腺抗体监测（TPOAb、TgAb、TRAb）
3. 甲状腺功能异常识别
4. 药物调整建议
5. 甲状腺功能趋势图

**临床指南依据**:
- 甲亢：TSH降低，FT3/FT4升高
- 甲减：TSH升高，FT3/FT4降低
- 亚临床甲亢/甲减：仅TSH异常

**预期时间**: 2小时

---

#### 组件2: 甲状腺结节评估组件 (ThyroidNoduleAssessment.vue)

**功能**:
1. 甲状腺超声记录（大小、形态、回声、血流）
2. TI-RADS分级评估
3. 细针穿刺活检（FNA）指征判断
4. 结节恶性风险评估
5. 随访计划制定

**临床指南依据**:
- TI-RADS 1-2类：良性，无需FNA
- TI-RADS 3类：低度可疑，≥2.5cm考虑FNA
- TI-RADS 4类：中度可疑，≥1.5cm建议FNA
- TI-RADS 5类：高度可疑，≥1cm强烈建议FNA

**预期时间**: 2小时

---

#### 组件3: 甲状腺疾病治疗组件 (ThyroidDiseaseTreatment.vue)

**功能**:
1. 甲亢治疗方案（抗甲状腺药物、放射性碘、手术）
2. 甲减替代治疗（左甲状腺素钠）
3. 剂量调整算法
4. 治疗目标跟踪
5. 妊娠期甲状腺疾病管理

**临床指南依据**:
- 甲亢：首选抗甲状腺药物（甲巯咪唑、丙硫氧嘧啶）
- 甲减：左甲状腺素钠替代治疗
- 妊娠期：TSH目标<2.5 mIU/L（第一孕期）

**预期时间**: 2小时

---

## 四、技术实现

### 4.1 组件注册

**注册配置**:
```typescript
// 慢性肾脏病
registerComponent({
  component_code: 'CKD_KIDNEY_FUNCTION_MONITOR',
  component_name: '肾功能监测组件',
  component: KidneyFunctionMonitor,
  diseases: ['CKD', 'CHRONIC_KIDNEY_DISEASE'],
  type: 'specialized'
})

// 慢性乙型肝炎
registerComponent({
  component_code: 'CHD_VIROLOGY_MONITOR',
  component_name: '病毒学监测组件',
  component: VirologyMonitor,
  diseases: ['CHB', 'CHRONIC_HEPATITIS_B'],
  type: 'specialized'
})

// 类风湿关节炎
registerComponent({
  component_code: 'RA_DISEASE_ACTIVITY_ASSESSMENT',
  component_name: '疾病活动度评估组件',
  component: DiseaseActivityAssessment,
  diseases: ['RA', 'RHEUMATOID_ARTHRITIS'],
  type: 'specialized'
})

// 骨质疏松症
registerComponent({
  component_code: 'OP_BONE_DENSITY_MONITOR',
  component_name: '骨密度监测组件',
  component: BoneDensityMonitor,
  diseases: ['OP', 'OSTEOPOROSIS'],
  type: 'specialized'
})

// 甲状腺疾病
registerComponent({
  component_code: 'TD_THYROID_FUNCTION_MONITOR',
  component_name: '甲状腺功能监测组件',
  component: ThyroidFunctionMonitor,
  diseases: ['TD', 'THYROID_DISEASE', 'HYPERTHYROIDISM', 'HYPOTHYROIDISM'],
  type: 'specialized'
})
```

---

### 4.2 API接口

**慢性肾脏病API**:
- GET /api/management/ckd/kidney-function - 获取肾功能数据
- POST /api/management/ckd/kidney-function - 添加肾功能记录
- GET /api/management/ckd/complications - 获取并发症筛查数据
- GET /api/management/ckd/progression-delay - 获取延缓进展方案

**慢性乙型肝炎API**:
- GET /api/management/chb/virology - 获取病毒学数据
- POST /api/management/chb/virology - 添加病毒学记录
- GET /api/management/chb/liver-function - 获取肝功能数据
- GET /api/management/chb/antiviral-therapy - 获取抗病毒治疗方案

**类风湿关节炎API**:
- GET /api/management/ra/disease-activity - 获取疾病活动度
- POST /api/management/ra/disease-activity - 添加疾病活动度记录
- GET /api/management/ra/joint-function - 获取关节功能数据
- GET /api/management/ra/treatment - 获取治疗方案

**骨质疏松症API**:
- GET /api/management/op/bone-density - 获取骨密度数据
- POST /api/management/op/bone-density - 添加骨密度记录
- GET /api/management/op/fracture-risk - 获取骨折风险
- GET /api/management/op/treatment - 获取治疗方案

**甲状腺疾病API**:
- GET /api/management/td/thyroid-function - 获取甲状腺功能
- POST /api/management/td/thyroid-function - 添加甲状腺功能记录
- GET /api/management/td/nodule-assessment - 获取结节评估
- GET /api/management/td/treatment - 获取治疗方案

---

## 五、开发任务清单

### 5.1 任务统计

| 专病 | 组件数 | 预计时间 | 负责人 |
|------|--------|----------|--------|
| 慢性肾脏病 | 3个 | 6小时 | frontend |
| 慢性乙型肝炎 | 3个 | 6小时 | frontend |
| 类风湿关节炎 | 3个 | 6小时 | frontend |
| 骨质疏松症 | 3个 | 6小时 | frontend |
| 甲状腺疾病 | 3个 | 6小时 | frontend |
| **总计** | **15个** | **30小时** | - |

---

### 5.2 任务列表

**慢性肾脏病（3个任务）**:
1. 任务6.1：肾功能监测组件开发（2小时）
2. 任务6.2：并发症筛查组件开发（2小时）
3. 任务6.3：延缓进展方案组件开发（2小时）

**慢性乙型肝炎（3个任务）**:
1. 任务7.1：病毒学监测组件开发（2小时）
2. 任务7.2：肝功能评估组件开发（2小时）
3. 任务7.3：抗病毒治疗方案组件开发（2小时）

**类风湿关节炎（3个任务）**:
1. 任务8.1：疾病活动度评估组件开发（2小时）
2. 任务8.2：关节功能评估组件开发（2小时）
3. 任务8.3：药物治疗方案组件开发（2小时）

**骨质疏松症（3个任务）**:
1. 任务9.1：骨密度监测组件开发（2小时）
2. 任务9.2：骨折风险评估组件开发（2小时）
3. 任务9.3：抗骨质疏松治疗组件开发（2小时）

**甲状腺疾病（3个任务）**:
1. 任务10.1：甲状腺功能监测组件开发（2小时）
2. 任务10.2：甲状腺结节评估组件开发（2小时）
3. 任务10.3：甲状腺疾病治疗组件开发（2小时）

---

## 六、数据库扩展

### 6.1 新增疾病类型

需要在`disease_types`表中添加5个新疾病：

```sql
INSERT INTO disease_types (code, name, category, description) VALUES
('CKD', '慢性肾脏病', '肾内科', '慢性肾脏病（CKD）是指肾脏结构和功能异常超过3个月'),
('CHB', '慢性乙型肝炎', '感染科', '慢性乙型肝炎是由乙型肝炎病毒引起的肝脏慢性炎症'),
('RA', '类风湿关节炎', '风湿免疫', '类风湿关节炎是一种以对称性多关节炎为主要表现的自身免疫性疾病'),
('OP', '骨质疏松症', '骨科/老年科', '骨质疏松症是一种以骨量降低和骨组织微结构破坏为特征的代谢性骨病'),
('TD', '甲状腺疾病', '内分泌', '甲状腺疾病包括甲状腺功能亢进、甲状腺功能减退、甲状腺结节等');
```

---

### 6.2 新增专病组件配置

需要在`specialized_disease_configs`表中添加5个新配置：

```sql
INSERT INTO specialized_disease_configs (disease_code, disease_name, category, clinical_guideline, components, follow_up_frequency, assessment_scales) VALUES
('CKD', '慢性肾脏病', '肾内科', '中国慢性肾脏病患者合并心血管疾病诊治指南(2024)', 
 '[{"code":"CKD_KIDNEY_FUNCTION_MONITOR","name":"肾功能监测组件"},{"code":"CKD_COMPLICATION_SCREENING","name":"并发症筛查组件"},{"code":"CKD_PROGRESSION_DELAY","name":"延缓进展方案组件"}]'::jsonb,
 '每3个月', 
 '[{"code":"EGFR","name":"eGFR计算"},{"code":"CKD_STAGING","name":"CKD分期"},{"code":"PROTEINURIA","name":"蛋白尿评估"}]'::jsonb),

('CHB', '慢性乙型肝炎', '感染科', '中国慢性乙型肝炎防治指南(2024)', 
 '[{"code":"CHD_VIROLOGY_MONITOR","name":"病毒学监测组件"},{"code":"CHD_LIVER_FUNCTION_ASSESSMENT","name":"肝功能评估组件"},{"code":"CHD_ANTIVIRAL_THERAPY_PLAN","name":"抗病毒治疗方案组件"}]'::jsonb,
 '每3个月', 
 '[{"code":"HBV_DNA","name":"HBV DNA定量"},{"code":"LIVER_FIBROSIS","name":"肝纤维化评估"},{"code":"HCC_RISK","name":"肝癌风险评估"}]'::jsonb),

('RA', '类风湿关节炎', '风湿免疫', '中国类风湿关节炎诊疗指南(2024)', 
 '[{"code":"RA_DISEASE_ACTIVITY_ASSESSMENT","name":"疾病活动度评估组件"},{"code":"RA_JOINT_FUNCTION_ASSESSMENT","name":"关节功能评估组件"},{"code":"RA_TREATMENT_PLAN","name":"药物治疗方案组件"}]'::jsonb,
 '每1-3个月', 
 '[{"code":"DAS28","name":"DAS28评分"},{"code":"HAQ","name":"HAQ评分"},{"code":"RADIOGRAPHIC","name":"影像学评估"}]'::jsonb),

('OP', '骨质疏松症', '骨科/老年科', '中国原发性骨质疏松症诊疗指南(2024)', 
 '[{"code":"OP_BONE_DENSITY_MONITOR","name":"骨密度监测组件"},{"code":"OP_FRACTURE_RISK_ASSESSMENT","name":"骨折风险评估组件"},{"code":"OP_OSTEOSPOROSIS_TREATMENT","name":"抗骨质疏松治疗组件"}]'::jsonb,
 '每6-12个月', 
 '[{"code":"DXA","name":"DXA骨密度"},{"code":"FRAX","name":"FRAX评分"},{"code":"T_SCORE","name":"T值评估"}]'::jsonb),

('TD', '甲状腺疾病', '内分泌', '中国甲状腺疾病诊治指南(2024)', 
 '[{"code":"TD_THYROID_FUNCTION_MONITOR","name":"甲状腺功能监测组件"},{"code":"TD_NODULE_ASSESSMENT","name":"甲状腺结节评估组件"},{"code":"TD_DISEASE_TREATMENT","name":"甲状腺疾病治疗组件"}]'::jsonb,
 '每1-3个月', 
 '[{"code":"THYROID_FUNCTION","name":"甲状腺功能"},{"code":"TI_RADS","name":"TI-RADS分级"},{"code":"FNA","name":"细针穿刺指征"}]'::jsonb);
```

---

## 七、预期成果

### 7.1 交付物

**前端组件**: 15个Vue组件
**API接口**: 20个RESTful API端点
**数据库配置**: 5个疾病类型 + 5个组件配置
**文档**: 5个组件文档

---

### 7.2 总体统计

**专病总数**: 10个（原5个 + 新增5个）
**组件总数**: 30个（原15个 + 新增15个）
**预计总耗时**: 60小时（原30小时 + 新增30小时）

---

## 八、执行计划

### 8.1 立即执行

1. 将5个新专病信息录入飞书任务表（15个子任务）
2. 等待当前2个运行中任务完成
3. 评估运行中任务的输出质量

### 8.2 并发执行

**策略**: 
- 最多同时运行3个任务
- 优先处理已有专病的异常任务
- 然后启动新增专病的任务

**执行顺序**:
1. 第一批：修复高血压、脑梗死、慢阻肺的异常任务
2. 第二批：启动新增5个专病的任务（每次3个）

---

**设计方案已完成！准备录入飞书任务表！** ✅
