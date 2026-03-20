# 专病Mock数据快速索引

## 🚀 快速开始

### 我需要什么？
- 前端开发 → 使用JSON文件
- 后端开发 → 使用SQL脚本
- 数据库测试 → 运行SQL验证脚本

### 在哪里找到？
- **JSON文件**：`mock/chronic-disease/`
- **SQL脚本**：`database/test/mock-data-chronic-diseases.sql`
- **验证脚本**：`database/test/verify-mock-data.sql`

---

## 📂 文件导航

### 数据文件
- `stroke.json` - 脑卒中 (20条)
- `copd.json` - 慢阻肺 (20条)
- `hyperlipidemia.json` - 高脂血症 (15条)
- `gout.json` - 痛风 (15条)
- `asthma.json` - 哮喘 (15条)
- `chronic-bronchitis.json` - 慢性支气管炎 (10条)
- `cor-pulmonale.json` - 肺源性心脏病 (15条)
- `pulmonary-embolism.json` - 肺栓塞 (10条)
- `hepatitis-b.json` - 慢性乙型肝炎 (15条)
- `osteoporosis.json` - 骨质疏松症 (15条)
- `rheumatoid-arthritis.json` - 类风湿关节炎 (15条)
- `thyroid.json` - 甲状腺疾病 (15条)
- `kidney.json` - 慢性肾脏病 (15条)

### 文档文件
- `README.md` - 详细使用说明
- `DATA_REPORT.md` - 数据统计分析
- `TASK_SUMMARY.md` - 任务完成报告
- `INDEX.md` - 本文件

### 脚本文件
- `mock-data-chronic-diseases.sql` - 数据库导入脚本
- `verify-mock-data.sql` - 数据验证脚本
- `generate_disease_mock.py` - 数据生成脚本

---

## 🎯 按需求查找

### 我想... 🤔

#### ...查看某个专病的数据
1. 打开对应的JSON文件
2. 例如：脑卒中 → `stroke.json`
3. 查看数据结构和字段说明

#### ...导入数据库
```bash
psql -U postgres -d health_manager -f database/test/mock-data-chronic-diseases.sql
```

#### ...验证数据
```bash
psql -U postgres -d health_manager -f database/test/verify-mock-data.sql
```

#### ...生成更多数据
```bash
cd E:\appData\health-manager-system
python scripts\generate_disease_mock.py
```

#### ...了解数据结构
1. 查看 `README.md` 中的"数据格式"部分
2. 查看具体JSON文件中的示例
3. 参考 `DATA_REPORT.md` 中的字段说明

#### ...查找特定字段
1. 打开对应专病的JSON文件
2. 搜索字段名
3. 查看 `README.md` 中的"专病详细说明"

---

## 📊 数据统计

| 指标 | 数值 |
|-----|------|
| 专病类型 | 13种 |
| 总记录数 | 195条 |
| JSON文件 | 13个 |
| SQL脚本 | 1个 |
| 平均年龄 | 54.6岁 |
| 性别比例 | 男性51.3% / 女性48.7% |

---

## 🔍 快速搜索

### 按疾病类型搜索

| 疾病类别 | 包含专病 |
|---------|---------|
| 神经系统 | 脑卒中 |
| 呼吸系统 | 慢阻肺、哮喘、慢性支气管炎、肺栓塞 |
| 心血管系统 | 肺源性心脏病 |
| 内分泌系统 | 高脂血症、甲状腺疾病 |
| 代谢系统 | 痛风 |
| 风湿免疫 | 类风湿关节炎 |
| 骨骼系统 | 骨质疏松症 |
| 感染系统 | 慢性乙型肝炎 |
| 泌尿系统 | 慢性肾脏病 |

### 按字段类型搜索

| 字段类型 | 包含字段 |
|---------|---------|
| 基本信息 | patientId, patientName, age, gender |
| 疾病信息 | diseaseCode, diseaseName |
| 时间信息 | createTime, updateTime |
| 评估指标 | NIHSS, CAT, ACT, DAS28等 |
| 实验室指标 | BNP, D-二聚体, HBV-DNA等 |
| 功能指标 | FEV1, eGFR, T值等 |

---

## 💡 常见问题

### Q: 如何使用JSON数据？
A: 直接导入文件到JavaScript/Python项目，或使用HTTP服务提供JSON数据。

### Q: 如何验证数据正确性？
A: 运行 `verify-mock-data.sql` 脚本，检查验证输出中的"状态"列。

### Q: 能否修改数据？
A: 可以，直接编辑JSON文件，或修改生成脚本重新生成。

### Q: 数据量够吗？
A: 每种专病10-20条，可根据需要运行生成脚本增加。

### Q: 数据真实吗？
A: 数据为模拟数据，仅用于测试，不代表真实患者。

---

## 🔗 相关链接

- **项目根目录**：`E:\appData\health-manager-system`
- **数据库目录**：`E:\appData\health-manager-system\database`
- **脚本目录**：`E:\appData\health-manager-system\scripts`
- **Mock数据目录**：`E:\appData\health-manager-system\mock\chronic-disease`

---

## 📝 更新日志

### v1.0 (2026-03-20)
- ✅ 生成13种专病的Mock数据
- ✅ 总计195条患者记录
- ✅ 提供JSON和SQL两种格式
- ✅ 完整的文档和验证脚本

---

## 🎓 学习资源

### SQL使用
- PostgreSQL官方文档
- SQL教程网站
- 数据库最佳实践

### JSON使用
- MDN JSON文档
- JavaScript JSON API
- Python json模块

### 数据建模
- 数据库设计原则
- RESTful API设计
- 数据验证方法

---

**最后更新**：2026-03-20
**维护者**：后端开发 Agent
**版本**：v1.0
