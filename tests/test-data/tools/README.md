# 测试数据工具使用说明

## 工具列表

### 1. DataGenerator - 数据生成器

生成各种类型的测试数据并输出为SQL文件。

**使用方式：**

```bash
# 编译
javac -cp ".;postgresql-42.7.1.jar" DataGenerator.java

# 运行（生成所有测试数据）
java -cp ".;postgresql-42.7.1.jar" com.health.test.tools.DataGenerator

# 在代码中调用
DataGenerator generator = new DataGenerator();
generator.generateUsers("tests/test-data/sql/01_users.sql", 100);
generator.generatePatients("tests/test-data/sql/10_patients.sql", 500);
generator.generateBloodPressure("tests/test-data/sql/20_blood_pressure.sql", 10000);
generator.generateBloodGlucose("tests/test-data/sql/21_blood_glucose.sql", 8000);
generator.generateAlerts("tests/test-data/sql/40_alerts.sql", 2000);
```

**生成的数据类型：**
- 用户数据（100条）
- 患者数据（500条）
- 血压数据（10000条）
- 血糖数据（8000条）
- 预警数据（2000条）

---

### 2. DataImporter - 数据导入工具

将生成的SQL文件导入到数据库。

**使用方式：**

```bash
# 编译
javac -cp ".;postgresql-42.7.1.jar" DataImporter.java

# 导入单个文件
java -cp ".;postgresql-42.7.1.jar" com.health.test.tools.DataImporter tests/test-data/sql/01_users.sql

# 导入整个目录
java -cp ".;postgresql-42.7.1.jar" com.health.test.tools.DataImporter tests/test-data/sql/

# 自定义连接参数
java -cp ".;postgresql-42.7.1.jar" com.health.test.tools.DataImporter \
    --url=jdbc:postgresql://localhost:5432/postgres \
    --user=postgres \
    --password=123456 \
    --path=tests/test-data/sql/
```

**参数说明：**
- `--url`: 数据库连接URL
- `--user`: 数据库用户名
- `--password`: 数据库密码
- `--path`: SQL文件目录路径

---

### 3. DataCleaner - 数据清理工具

清理测试环境的数据，保留系统数据（id < 1000）。

**使用方式：**

```bash
# 编译
javac -cp ".;postgresql-42.7.1.jar" DataCleaner.java

# 清理所有测试数据
java -cp ".;postgresql-42.7.1.jar" com.health.test.tools.DataCleaner all

# 清理预警数据
java -cp ".;postgresql-42.7.1.jar" com.health.test.tools.DataCleaner alerts

# 清理患者数据
java -cp ".;postgresql-42.7.1.jar" com.health.test.tools.DataCleaner patients

# 清理健康数据
java -cp ".;postgresql-42.7.1.jar" com.health.test.tools.DataCleaner health

# 在代码中调用
DataCleaner cleaner = new DataCleaner(url, username, password);
cleaner.cleanAll();
cleaner.cleanTable("health_alert");
```

**清理规则：**
- 保留系统数据（id < 1000）
- 按依赖关系顺序清理（先子表后主表）
- 清理前自动备份

---

### 4. DataValidator - 数据验证工具

验证测试数据的完整性、一致性和业务规则。

**使用方式：**

```java
// 创建验证器
DataValidator validator = new DataValidator(
    "jdbc:postgresql://localhost:5432/postgres",
    "postgres",
    "123456"
);

// 执行所有验证
List<ValidationResult> results = validator.validateAll();

// 打印报告
validator.printReport(results);
```

**验证项目：**
- 用户数量和状态分布
- 患者数量、性别分布、年龄分布
- 健康数据量和数值范围
- 预警数量和级别分布

---

## SQL文件命名规范

| 序号 | 文件名 | 说明 | 数据量 |
|------|--------|------|--------|
| 01 | users.sql | 用户数据 | 100条 |
| 02 | roles.sql | 角色数据 | 10条 |
| 03 | permissions.sql | 权限数据 | 200条 |
| 04 | role_permissions.sql | 角色权限关联 | - |
| 05 | departments.sql | 部门数据 | 20条 |
| 10 | patients.sql | 患者数据 | 500条 |
| 11 | chronic_diseases.sql | 慢病数据 | 200条 |
| 12 | follow_ups.sql | 随访计划 | 1000条 |
| 13 | patient_profiles.sql | 患者档案 | 500条 |
| 20 | blood_pressure.sql | 血压数据 | 10000条 |
| 21 | blood_glucose.sql | 血糖数据 | 8000条 |
| 22 | medications.sql | 用药记录 | 3000条 |
| 23 | health_exams.sql | 体检报告 | 200条 |
| 24 | symptoms.sql | 症状记录 | 1500条 |
| 30 | diagnoses.sql | 诊断记录 | 2000条 |
| 31 | lab_reports.sql | 检验报告 | 3000条 |
| 32 | exam_reports.sql | 检查报告 | 1000条 |
| 33 | prescriptions.sql | 处方记录 | 2000条 |
| 40 | alerts.sql | 预警数据 | 2000条 |
| 41 | alert_rules.sql | 预警规则 | 50条 |
| 42 | alert_handlings.sql | 预警处理记录 | 1000条 |

---

## Maven依赖

```xml
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <version>42.7.1</version>
</dependency>
```

---

## 注意事项

1. **数据一致性**：生成数据时注意外键关系，确保主表数据先于子表数据生成
2. **数据备份**：执行清理操作前务必备份数据库
3. **测试环境**：这些工具仅用于测试环境，不要在生产环境使用
4. **连接配置**：根据实际环境修改数据库连接参数
