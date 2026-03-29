# 医疗标准库数据发布平台

## 📋 概述

医疗标准库数据发布平台是一个完整的医疗标准数据管理系统，提供数据查询、导出、统计和版本管理功能。

### 支持的数据类型

| 数据类型 | 数据量 | 描述 |
|---------|--------|------|
| ICD-10疾病诊断 | 29,984条 | 国际疾病分类第10版 |
| ICD-9手术操作 | 69,366条 | 国际疾病分类第9版临床修订 |
| RxNorm药品字典 | 103,920条 | 美国国家医学图书馆药品术语标准 |
| 临床指南 | 50条 | 临床实践指南 |

**总计**: 203,270+条真实医疗标准数据

---

## 🚀 快速开始

### 1. 数据库初始化

执行SQL脚本创建必要的数据库表：

```bash
# 在PostgreSQL中执行
psql -U postgres -d health_db -f standard_library_schema.sql
```

### 2. 启动服务

```bash
cd health-parent/health-data-center
mvn spring-boot:run
```

服务将在 `http://localhost:8080` 启动

### 3. 访问API文档

启动服务后，访问Swagger UI查看API文档：

```
http://localhost:8080/swagger-ui.html
```

---

## 📡 API接口

### 数据查询接口

#### 1. 查询ICD-10诊断数据

```bash
# 查询所有数据（分页）
curl "http://localhost:8080/api/v1/standards/diagnosis?page=1&size=20"

# 按编码查询
curl "http://localhost:8080/api/v1/standards/diagnosis?code=1A00"

# 按名称模糊查询
curl "http://localhost:8080/api/v1/standards/diagnosis?name=Cholera"

# 按分类查询
curl "http://localhost:8080/api/v1/standards/diagnosis?category=传染病"
```

**响应示例**:

```json
{
  "content": [
    {
      "id": 1,
      "code": "1A00",
      "icdName": "Cholera",
      "icdNameEn": "霍乱",
      "category": "传染病",
      "status": 1
    }
  ],
  "pageable": { ... },
  "totalPages": 1500,
  "totalElements": 29984,
  "number": 0,
  "size": 20
}
```

#### 2. 查询ICD-9手术操作数据

```bash
# 查询所有数据（分页）
curl "http://localhost:8080/api/v1/standards/operations?page=1&size=20"

# 按名称模糊查询
curl "http://localhost:8080/api/v1/standards/operations?name=阑尾切除术"
```

#### 3. 查询药品数据

```bash
# 查询所有数据（分页）
curl "http://localhost:8080/api/v1/standards/drugs?page=1&size=20"

# 按ATC编码查询
curl "http://localhost:8080/api/v1/standards/drugs?atcCode=A01"
```

#### 4. 查询临床指南数据

```bash
# 查询所有数据（分页）
curl "http://localhost:8080/api/v1/standards/guidelines?page=1&size=20"

# 按疾病类型查询
curl "http://localhost:8080/api/v1/standards/guidelines?diseaseType=糖尿病"
```

---

### 数据导出接口

#### 导出ICD-10诊断数据

```bash
# 导出CSV格式
curl "http://localhost:8080/api/v1/standards/export/diagnosis?format=csv" -o diagnosis.csv

# 导出JSON格式
curl "http://localhost:8080/api/v1/standards/export/diagnosis?format=json" -o diagnosis.json

# 导出SQL格式
curl "http://localhost:8080/api/v1/standards/export/diagnosis?format=sql" -o diagnosis.sql
```

#### 导出ICD-9手术操作数据

```bash
# 导出CSV格式
curl "http://localhost:8080/api/v1/standards/export/operations?format=csv" -o operations.csv
```

#### 导出药品数据

```bash
# 导出CSV格式
curl "http://localhost:8080/api/v1/standards/export/drugs?format=csv" -o drugs.csv
```

#### 导出临床指南数据

```bash
# 导出CSV格式
curl "http://localhost:8080/api/v1/standards/export/guidelines?format=csv" -o guidelines.csv
```

**响应示例**:

```json
{
  "fileName": "diagnosis_2026-03-29T15-30-45.123.csv",
  "filePath": "/exports/diagnosis_2026-03-29T15-30-45.123.csv",
  "fileSize": 5242880,
  "format": "CSV",
  "recordCount": 29984,
  "checksum": "a1b2c3d4e5f6...",
  "exportTime": "2026-03-29T15:30:45",
  "downloadUrl": "/api/v1/standards/download/diagnosis_2026-03-29T15-30-45.123.csv"
}
```

---

### 数据统计接口

#### 获取数据统计信息

```bash
curl "http://localhost:8080/api/v1/standards/statistics"
```

**响应示例**:

```json
{
  "diagnosisCount": 29984,
  "operationCount": 69366,
  "drugCount": 103920,
  "guidelineCount": 50,
  "totalCount": 203320,
  "totalAccessCount": 15234,
  "lastUpdateTime": "2026-03-29T15:30:00",
  "currentVersion": "v1.0.0",
  "tables": {
    "diagnosis": {
      "tableName": "dict_diagnosis_icd10",
      "totalCount": 29984,
      "queryCount": 8234,
      "downloadCount": 1200,
      "apiCount": 5800,
      "lastAccessTime": "2026-03-29T15:25:30"
    },
    "operation": {
      "tableName": "dict_operation_icd9",
      "totalCount": 69366,
      "queryCount": 4567,
      "downloadCount": 890,
      "apiCount": 3677,
      "lastAccessTime": "2026-03-29T15:20:15"
    },
    "drug": {
      "tableName": "dict_drug",
      "totalCount": 103920,
      "queryCount": 12345,
      "downloadCount": 2340,
      "apiCount": 9876,
      "lastAccessTime": "2026-03-29T15:28:45"
    },
    "guideline": {
      "tableName": "clinical_guidelines",
      "totalCount": 50,
      "queryCount": 88,
      "downloadCount": 4,
      "apiCount": 81,
      "lastAccessTime": "2026-03-29T15:22:10"
    }
  }
}
```

---

### 版本管理接口

#### 获取版本列表

```bash
curl "http://localhost:8080/api/v1/standards/versions"
```

**响应示例**:

```json
[
  {
    "id": 1,
    "versionCode": "v1.0.0",
    "versionName": "初始版本",
    "releaseDate": "2026-03-29",
    "description": "首次发布医疗标准库数据",
    "dataCount": 203320,
    "status": "PUBLISHED",
    "createdAt": "2026-03-29T10:00:00",
    "createdBy": "admin",
    "updatedAt": "2026-03-29T10:00:00",
    "releaseLogs": [
      {
        "id": 1,
        "tableName": "dict_diagnosis_icd10",
        "releaseType": "FULL",
        "recordCount": 29984,
        "filePath": "/exports/v1.0.0/diagnosis.csv",
        "fileSize": 5242880,
        "fileFormat": "CSV",
        "checksum": "a1b2c3d4e5f6...",
        "releasedAt": "2026-03-29T10:00:00",
        "releasedBy": "admin"
      }
    ]
  }
]
```

#### 获取版本详情

```bash
curl "http://localhost:8080/api/v1/standards/versions/1"
```

#### 创建新版本

```bash
curl -X POST "http://localhost:8080/api/v1/standards/versions" \
  -H "Content-Type: application/json" \
  -H "X-User-Id: admin" \
  -d '{
    "versionCode": "v1.1.0",
    "versionName": "版本1.1.0",
    "releaseDate": "2026-04-01",
    "description": "新增检验项目数据"
  }'
```

#### 发布版本

```bash
curl -X POST "http://localhost:8080/api/v1/standards/versions/2/publish" \
  -H "X-User-Id: admin"
```

---

## 📊 数据导出格式

### CSV格式

```csv
code,icd_name,icd_name_en,category,status
1A00,Cholera,霍乱,传染病,1
1A01,Intestinal infection due to other Vibrio,其他弧菌肠道感染,传染病,1
```

### JSON格式

```json
[
  {
    "code": "1A00",
    "icdName": "Cholera",
    "icdNameEn": "霍乱",
    "category": "传染病",
    "status": 1
  }
]
```

### SQL格式

```sql
INSERT INTO dict_diagnosis_icd10 
(code, icd_name, icd_name_en, category, status)
VALUES 
('1A00', 'Cholera', '霍乱', '传染病', 1);
```

---

## 🏗️ 系统架构

### 技术栈

- **框架**: Spring Boot 3.2.2
- **数据库**: PostgreSQL 16
- **ORM**: Spring Data JPA
- **文档**: Swagger/OpenAPI 3.0
- **导出**: Apache Commons CSV + Jackson

### 数据库表结构

1. **standard_library_version** - 标准库版本管理表
2. **data_release_log** - 数据发布记录表
3. **data_access_statistics** - 数据访问统计表
4. **dict_diagnosis_icd10** - ICD-10疾病诊断表
5. **dict_operation_icd9** - ICD-9手术操作表
6. **dict_drug** - RxNorm药品字典表
7. **clinical_guidelines** - 临床指南表

---

## 🔒 权限说明

当前版本实现了基本的API接口，生产环境建议添加：

1. **认证**: JWT Token认证
2. **授权**: 基于角色的访问控制（RBAC）
3. **限流**: Spring Cloud Gateway限流
4. **审计**: 操作日志记录

---

## 📝 常见问题

### 1. 如何获取API访问权限？

目前API是开放的，建议在生产环境添加认证机制。

### 2. 导出的文件在哪里？

文件导出后会存储在服务器指定目录，通过返回的 `downloadUrl` 进行下载。

### 3. 如何处理大量数据导出？

对于大量数据，建议：
- 使用分页查询
- 选择增量导出
- 使用压缩格式（ZIP）

### 4. 数据更新频率如何？

数据更新频率取决于版本发布计划，建议定期发布新版本。

---

## 📞 技术支持

如有问题，请联系：

- **邮箱**: support@healthdata.com
- **项目地址**: https://github.com/your-repo/health-standard-library

---

## 📄 许可证

Apache License 2.0
