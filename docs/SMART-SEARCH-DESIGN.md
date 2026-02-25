# 智能搜索功能设计

## 功能概述

通过自然语言描述，使用 GLM5 模型将用户输入转换为结构化的检索条件，实现智能数据检索。

---

## 一、功能架构

```
┌─────────────────────────────────────────────────────────────┐
│                      用户界面层                              │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  输入: "查找最近一个月血糖偏高的糖尿病患者"           │   │
│  └─────────────────────────────────────────────────────┘   │
│                           ↓                                 │
├─────────────────────────────────────────────────────────────┤
│                      AI 解析层                              │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  GLM5: 解析自然语言 → 生成检索条件 JSON              │   │
│  └─────────────────────────────────────────────────────┘   │
│                           ↓                                 │
├─────────────────────────────────────────────────────────────┤
│                      条件转换层                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  检索条件 JSON → 数据库查询条件                      │   │
│  └─────────────────────────────────────────────────────┘   │
│                           ↓                                 │
├─────────────────────────────────────────────────────────────┤
│                      数据访问层                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  执行查询 → 返回结果数据                              │   │
│  └─────────────────────────────────────────────────────┘   │
│                           ↓                                 │
├─────────────────────────────────────────────────────────────┤
│                      结果展示层                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  渲染查询结果，支持进一步筛选                         │   │
│  └─────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
```

---

## 二、GLM5 Prompt 设计

### 2.1 系统提示词

```
你是一个医疗数据检索助手。你的任务是将用户的自然语言描述转换为结构化的检索条件。

你可以检索的数据类型包括：
1. 患者 (patients) - 患者基本信息
2. 检验报告 (lab_reports) - 实验室检验结果
3. 检查报告 (exam_reports) - 影像、超声等检查
4. 诊断记录 (diagnoses) - 门诊/住院诊断
5. 慢病档案 (chronic_records) - 慢性病管理档案
6. 随访记录 (follow_ups) - 随访管理记录

可用的检索字段包括：
- 时间范围: startDate, endDate
- 患者属性: gender, ageMin, ageMax, name
- 疾病相关: diseaseName, diseaseCategory, icdCode
- 检验相关: examType, itemName, resultValue, abnormalFlag
- 状态: status, isActive

请根据用户描述生成 JSON 格式的检索条件。
```

### 2.2 示例对话

**用户**: 查找最近一个月血糖偏高的糖尿病患者

**GLM5 输出**:
```json
{
  "dataType": "chronic_records",
  "conditions": [
    {
      "field": "diseaseName",
      "operator": "contains",
      "value": "糖尿病"
    },
    {
      "field": "status",
      "operator": "eq",
      "value": "active"
    }
  ],
  "relatedQueries": [
    {
      "dataType": "lab_reports",
      "joinField": "empi",
      "conditions": [
        {
          "field": "itemName",
          "operator": "contains",
          "value": "血糖"
        },
        {
          "field": "abnormalFlag",
          "operator": "eq",
          "value": "H"
        },
        {
          "field": "reportDate",
          "operator": "gte",
          "value": "2026-01-25"
        }
      ]
    }
  ],
  "sort": {
    "field": "riskScore",
    "order": "desc"
  },
  "pagination": {
    "page": 1,
    "size": 20
  },
  "explanation": "查找状态为活跃的糖尿病患者，并关联查询最近一个月内血糖结果偏高的检验报告，按风险评分降序排列"
}
```

---

## 三、检索条件 JSON Schema

### 3.1 完整 Schema

```json
{
  "$schema": "http://json-schema.org/draft-07/schema#",
  "type": "object",
  "required": ["dataType"],
  "properties": {
    "dataType": {
      "type": "string",
      "enum": ["patients", "lab_reports", "exam_reports", "diagnoses", "chronic_records", "follow_ups"],
      "description": "主查询的数据类型"
    },
    "conditions": {
      "type": "array",
      "items": {
        "type": "object",
        "required": ["field", "operator", "value"],
        "properties": {
          "field": { "type": "string" },
          "operator": {
            "type": "string",
            "enum": ["eq", "neq", "gt", "gte", "lt", "lte", "contains", "startsWith", "endsWith", "in", "between"]
          },
          "value": { "type": ["string", "number", "boolean", "array"] }
        }
      }
    },
    "relatedQueries": {
      "type": "array",
      "description": "关联查询，用于复杂的多表关联",
      "items": {
        "type": "object",
        "properties": {
          "dataType": { "type": "string" },
          "joinField": { "type": "string" },
          "conditions": { "type": "array" }
        }
      }
    },
    "aggregations": {
      "type": "object",
      "description": "聚合统计",
      "properties": {
        "count": { "type": "boolean" },
        "sum": { "type": "array", "items": { "type": "string" } },
        "avg": { "type": "array", "items": { "type": "string" } },
        "groupBy": { "type": "array", "items": { "type": "string" } }
      }
    },
    "sort": {
      "type": "object",
      "properties": {
        "field": { "type": "string" },
        "order": { "type": "string", "enum": ["asc", "desc"] }
      }
    },
    "pagination": {
      "type": "object",
      "properties": {
        "page": { "type": "integer", "minimum": 1 },
        "size": { "type": "integer", "minimum": 1, "maximum": 100 }
      }
    },
    "explanation": {
      "type": "string",
      "description": "对检索条件的自然语言解释"
    }
  }
}
```

### 3.2 操作符说明

| 操作符 | 说明 | 示例 |
|--------|------|------|
| eq | 等于 | gender eq "男" |
| neq | 不等于 | status neq "deleted" |
| gt | 大于 | age gt 60 |
| gte | 大于等于 | riskScore gte 80 |
| lt | 小于 | bloodSugar lt 7.0 |
| lte | 小于等于 | bloodPressure lte 140 |
| contains | 包含 | name contains "张" |
| in | 在列表中 | status in ["active", "stable"] |
| between | 范围 | age between [40, 60] |

---

## 四、API 接口设计

### 4.1 智能搜索接口

```typescript
POST /api/ai/smart-search

// 请求体
{
  "query": "查找最近一个月血糖偏高的糖尿病患者",
  "context": {
    "userId": "user123",
    "roles": ["doctor"],
    "department": "内分泌科"
  }
}

// 响应
{
  "code": 200,
  "data": {
    "searchConditions": {
      // GLM5 生成的检索条件 JSON
    },
    "results": [
      // 查询结果数据
    ],
    "total": 42,
    "explanation": "查找状态为活跃的糖尿病患者..."
  }
}
```

### 4.2 检索条件解析接口

```typescript
POST /api/ai/parse-query

// 请求体
{
  "query": "查找最近一个月血糖偏高的糖尿病患者"
}

// 响应
{
  "code": 200,
  "data": {
    "dataType": "chronic_records",
    "conditions": [...],
    "explanation": "..."
  }
}
```

### 4.3 执行检索接口

```typescript
POST /api/ai/execute-search

// 请求体
{
  "searchConditions": {
    "dataType": "chronic_records",
    "conditions": [...]
  }
}

// 响应
{
  "code": 200,
  "data": {
    "results": [...],
    "total": 42
  }
}
```

---

## 五、后端实现

### 5.1 AI Service 实现

```python
# health-ai-service/app/services/smart_search.py

from typing import Dict, Any, List
from app.llm.glm_client import GLMClient
from app.services.query_builder import QueryBuilder

class SmartSearchService:
    def __init__(self):
        self.glm_client = GLMClient()
        self.query_builder = QueryBuilder()
    
    async def smart_search(self, query: str, context: Dict = None) -> Dict[str, Any]:
        """
        智能搜索主入口
        """
        # 1. 使用 GLM5 解析自然语言
        search_conditions = await self.parse_query(query)
        
        # 2. 执行检索
        results = await self.execute_search(search_conditions)
        
        return {
            "searchConditions": search_conditions,
            "results": results["data"],
            "total": results["total"],
            "explanation": search_conditions.get("explanation")
        }
    
    async def parse_query(self, query: str) -> Dict[str, Any]:
        """
        使用 GLM5 解析自然语言查询
        """
        prompt = self._build_prompt(query)
        response = await self.glm_client.chat(prompt)
        
        # 解析 JSON 响应
        search_conditions = self._parse_json_response(response)
        return search_conditions
    
    async def execute_search(self, conditions: Dict[str, Any]) -> Dict[str, Any]:
        """
        执行检索
        """
        # 构建数据库查询
        query = self.query_builder.build(conditions)
        
        # 调用对应的数据服务
        data_type = conditions.get("dataType")
        if data_type == "patients":
            return await self._search_patients(query)
        elif data_type == "lab_reports":
            return await self._search_lab_reports(query)
        elif data_type == "chronic_records":
            return await self._search_chronic_records(query)
        # ... 其他数据类型
        
    def _build_prompt(self, query: str) -> str:
        """
        构建 GLM5 Prompt
        """
        return f"""
你是一个医疗数据检索助手。请将用户的自然语言描述转换为 JSON 格式的检索条件。

可检索的数据类型:
- patients: 患者基本信息
- lab_reports: 实验室检验结果
- exam_reports: 影像、超声等检查
- diagnoses: 门诊/住院诊断
- chronic_records: 慢性病管理档案
- follow_ups: 随访管理记录

可用字段:
- 时间: startDate, endDate (格式: YYYY-MM-DD)
- 患者: gender (男/女), ageMin, ageMax, name
- 疾病: diseaseName, diseaseCategory, icdCode
- 检验: examType, itemName, resultValue, abnormalFlag (H/L/N)
- 状态: status (active/stable/controlled)

操作符: eq, neq, gt, gte, lt, lte, contains, in, between

用户查询: {query}

请直接输出 JSON 格式的检索条件，包含 dataType, conditions, explanation 字段。
"""
```

### 5.2 查询构建器

```python
# health-ai-service/app/services/query_builder.py

from typing import Dict, Any

class QueryBuilder:
    """
    将检索条件 JSON 转换为数据库查询
    """
    
    def build(self, conditions: Dict[str, Any]) -> Dict[str, Any]:
        """
        构建查询
        """
        query = {
            "table": self._get_table_name(conditions["dataType"]),
            "where": [],
            "params": [],
            "order_by": None,
            "limit": 20,
            "offset": 0
        }
        
        # 处理条件
        for cond in conditions.get("conditions", []):
            where_clause, params = self._build_condition(cond)
            query["where"].append(where_clause)
            query["params"].extend(params)
        
        # 处理排序
        if "sort" in conditions:
            query["order_by"] = f"{conditions['sort']['field']} {conditions['sort']['order']}"
        
        # 处理分页
        if "pagination" in conditions:
            query["limit"] = conditions["pagination"].get("size", 20)
            query["offset"] = (conditions["pagination"].get("page", 1) - 1) * query["limit"]
        
        return query
    
    def _build_condition(self, cond: Dict[str, Any]) -> tuple:
        """
        构建单个条件
        """
        field = cond["field"]
        operator = cond["operator"]
        value = cond["value"]
        
        if operator == "eq":
            return (f"{field} = %s", [value])
        elif operator == "contains":
            return (f"{field} LIKE %s", [f"%{value}%"])
        elif operator == "gte":
            return (f"{field} >= %s", [value])
        elif operator == "lte":
            return (f"{field} <= %s", [value])
        elif operator == "in":
            placeholders = ", ".join(["%s"] * len(value))
            return (f"{field} IN ({placeholders})", value)
        # ... 其他操作符
```

---

## 六、前端交互设计

### 6.1 智能搜索组件

```vue
<!-- SmartSearch.vue -->
<template>
  <div class="smart-search">
    <!-- 搜索输入 -->
    <div class="search-input-wrapper">
      <el-input
        v-model="searchQuery"
        placeholder="输入自然语言描述，如：查找最近一个月血糖偏高的糖尿病患者"
        size="large"
        clearable
        @keyup.enter="handleSearch"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
        <template #append>
          <el-button type="primary" @click="handleSearch" :loading="loading">
            智能搜索
          </el-button>
        </template>
      </el-input>
    </div>

    <!-- 搜索建议 -->
    <div class="search-suggestions" v-if="suggestions.length">
      <div class="suggestion-title">试试这些搜索:</div>
      <el-tag
        v-for="suggestion in suggestions"
        :key="suggestion"
        @click="searchQuery = suggestion; handleSearch()"
        class="suggestion-tag"
      >
        {{ suggestion }}
      </el-tag>
    </div>

    <!-- 检索条件展示 -->
    <div class="search-conditions" v-if="searchConditions">
      <el-alert
        :title="searchConditions.explanation"
        type="info"
        show-icon
        :closable="false"
      />
    </div>

    <!-- 搜索结果 -->
    <div class="search-results" v-if="results.length">
      <div class="results-header">
        <span>找到 {{ total }} 条结果</span>
        <el-button text @click="exportResults">导出结果</el-button>
      </div>
      
      <el-table :data="results" stripe>
        <el-table-column prop="patientName" label="患者姓名" />
        <el-table-column prop="diseaseName" label="疾病" />
        <el-table-column prop="lastLabResult" label="最近检验" />
        <el-table-column prop="riskScore" label="风险评分">
          <template #default="{ row }">
            <el-progress
              :percentage="row.riskScore"
              :color="getRiskColor(row.riskScore)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button text @click="viewDetail(row)">查看详情</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-model:current-page="currentPage"
        :total="total"
        :page-size="pageSize"
        @current-change="handlePageChange"
      />
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { smartSearch } from '@/api/ai'

const searchQuery = ref('')
const loading = ref(false)
const results = ref([])
const total = ref(0)
const searchConditions = ref(null)

const suggestions = [
  '查找最近一个月血糖偏高的糖尿病患者',
  '查找高血压控制不佳的老年患者',
  '查找需要随访的慢病患者',
  '查找检验结果异常的患者'
]

async function handleSearch() {
  if (!searchQuery.value.trim()) return
  
  loading.value = true
  try {
    const res = await smartSearch({
      query: searchQuery.value
    })
    
    searchConditions.value = res.data.searchConditions
    results.value = res.data.results
    total.value = res.data.total
  } catch (error) {
    console.error('搜索失败:', error)
  } finally {
    loading.value = false
  }
}

function getRiskColor(score) {
  if (score >= 80) return '#F56C6C'
  if (score >= 60) return '#E6A23C'
  return '#67C23A'
}
</script>
```

### 6.2 搜索建议

预设的搜索建议，帮助用户快速开始：

| 类别 | 示例搜索 |
|------|----------|
| 疾病管理 | 查找最近一个月血糖偏高的糖尿病患者 |
| 随访提醒 | 查找需要随访的高血压患者 |
| 风险评估 | 查找高风险的冠心病患者 |
| 检验异常 | 查找肝功能异常的患者 |
| 年龄分组 | 查找60岁以上的慢病患者 |

---

## 七、数据流程图

```
┌──────────┐     ┌──────────┐     ┌──────────┐     ┌──────────┐
│  用户    │────>│  前端    │────>│  AI服务  │────>│  GLM5    │
│  输入    │     │  组件    │     │  API     │     │  模型    │
└──────────┘     └──────────┘     └──────────┘     └──────────┘
                                        │                │
                                        │                │
                                        ▼                ▼
                                 ┌──────────────────────────┐
                                 │    检索条件 JSON          │
                                 │    {dataType, conditions}│
                                 └──────────────────────────┘
                                        │
                                        ▼
┌──────────┐     ┌──────────┐     ┌──────────┐     ┌──────────┐
│  结果    │<────│  数据    │<────│  查询    │<────│  条件    │
│  展示    │     │  服务    │     │  构建    │     │  解析    │
└──────────┘     └──────────┘     └──────────┘     └──────────┘
```

---

## 八、性能优化

### 8.1 缓存策略

| 缓存类型 | 内容 | 过期时间 |
|----------|------|----------|
| 查询缓存 | 常见查询的检索条件 | 1 小时 |
| 结果缓存 | 热门查询的结果 | 5 分钟 |
| 字典缓存 | 数据类型、字段定义 | 24 小时 |

### 8.2 限流策略

| 限制 | 值 |
|------|------|
| 单用户每分钟请求数 | 10 次 |
| 并发请求数 | 50 |
| 结果集大小 | 最多 1000 条 |

---

## 九、安全考虑

### 9.1 权限控制

```typescript
// 根据用户角色过滤可检索的数据类型
const allowedDataTypes = {
  'admin': ['patients', 'lab_reports', 'exam_reports', 'diagnoses', 'chronic_records', 'follow_ups'],
  'doctor': ['patients', 'lab_reports', 'exam_reports', 'diagnoses', 'chronic_records'],
  'nurse': ['patients', 'chronic_records', 'follow_ups'],
  'operator': ['patients']
}
```

### 9.2 数据脱敏

```typescript
// 敏感字段脱敏
const sensitiveFields = ['idCard', 'phone', 'address']
function maskSensitiveData(data: any[]): any[] {
  return data.map(item => {
    sensitiveFields.forEach(field => {
      if (item[field]) {
        item[field] = maskField(item[field], field)
      }
    })
    return item
  })
}
```

---

## 十、测试用例

### 10.1 功能测试

| 测试项 | 输入 | 预期输出 |
|--------|------|----------|
| 疾病搜索 | 查找糖尿病患者 | dataType=chronic_records, diseaseName contains 糖尿病 |
| 时间范围 | 查找最近一个月的检验 | startDate = 今天-30天 |
| 年龄筛选 | 查找60岁以上的患者 | ageGte = 60 |
| 组合条件 | 查找血糖偏高的男性糖尿病患者 | 多条件组合 |

### 10.2 异常测试

| 测试项 | 输入 | 预期行为 |
|--------|------|----------|
| 空输入 | "" | 提示输入内容 |
| 无效输入 | "今天天气怎么样" | 提示无法解析 |
| 权限不足 | 护士查询诊断 | 返回权限错误 |

---

*文档版本: v1.0*
*最后更新: 2026-02-25*
