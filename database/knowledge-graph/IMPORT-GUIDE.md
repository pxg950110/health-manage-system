# 知识图谱数据导入指南

## 📊 数据概览

**节点统计**:
- 疾病节点: 10个
- 药物节点: 6个
- 症状节点: 8个
- 检查节点: 5个
- 指标节点: 8个
- **总计**: 37个节点

**关系统计**:
- 疾病-症状关系: 8个
- 疾病-药物关系: 7个
- 疾病-检查关系: 5个
- 检查-指标关系: 8个
- 疾病-疾病关系: 5个
- 药物-症状关系: 4个
- **总计**: 37个关系

---

## 🚀 导入方法

### 方法1: 使用Neo4j浏览器（推荐）

1. **打开Neo4j浏览器**
   ```
   http://localhost:7474
   ```

2. **登录认证**
   - 用户名: `neo4j`
   - 密码: `health123`

3. **执行导入脚本**
   - 复制 `import-knowledge.cypher` 文件中的内容
   - 粘贴到Neo4j浏览器的查询框中
   - 点击执行按钮（或按Ctrl+Enter）

4. **验证导入结果**
   ```cypher
   // 查询节点统计
   MATCH (n) 
   RETURN labels(n)[0] as type, count(n) as count
   ORDER BY count DESC;
   
   // 查询关系统计
   MATCH ()-[r]->() 
   RETURN type(r) as relationship, count(r) as count
   ORDER BY count DESC;
   ```

---

### 方法2: 使用cypher-shell命令行

```bash
# 连接到Neo4j
cypher-shell -u neo4j -p health123

# 执行导入脚本
:param file => "E:/appData/health-manager-system/database/knowledge-graph/import-knowledge.cypher";
```

---

### 方法3: 分批导入（如果遇到超时）

如果一次性导入超时，可以分批执行：

#### 批次1: 创建疾病节点
```cypher
CREATE (d1:Disease {code: 'I10', name: '高血压', category: '心血管疾病', description: '血液在血管中流动时对血管壁造成的压力值持续高于正常值的疾病', severity: '中度', isChronic: true, isInfectious: false, commonSymptoms: '头痛、头晕、耳鸣、心悸', treatment: '药物治疗、生活方式干预', prevention: '低盐饮食、适量运动、控制体重', complications: '心脏病、脑卒中、肾病'});

CREATE (d2:Disease {code: 'I25', name: '冠心病', category: '心血管疾病', description: '冠状动脉粥样硬化性心脏病', severity: '重度', isChronic: true, isInfectious: false, commonSymptoms: '胸痛、胸闷、心悸、气短', treatment: '药物治疗、介入治疗', prevention: '控制血压、血脂、血糖', complications: '心肌梗死、心力衰竭'});

CREATE (d3:Disease {code: 'E11', name: '2型糖尿病', category: '代谢疾病', description: '胰岛素抵抗和胰岛素分泌不足导致的血糖升高', severity: '中度', isChronic: true, isInfectious: false, commonSymptoms: '多饮、多尿、多食、体重下降', treatment: '口服降糖药、胰岛素', prevention: '控制体重、健康饮食', complications: '糖尿病足、肾病'});
```

#### 批次2: 创建药物节点
```cypher
CREATE (m1:Medication {code: 'M001', genericName: '氨氯地平', brandName: '络活喜', category: '降压药', dosageForm: '片剂', description: '钙离子拮抗剂', indications: '高血压、冠心病', dosage: '5-10mg，每日1次', isPrescription: true});

CREATE (m2:Medication {code: 'M002', genericName: '缬沙坦', brandName: '代文', category: '降压药', dosageForm: '胶囊', description: '血管紧张素II受体拮抗剂', indications: '高血压、心力衰竭', dosage: '80-160mg，每日1次', isPrescription: true});

CREATE (m3:Medication {code: 'M003', genericName: '二甲双胍', brandName: '格华止', category: '降糖药', dosageForm: '片剂', description: '双胍类降糖药', indications: '2型糖尿病', dosage: '500-2000mg，分2-3次', isPrescription: true});
```

#### 批次3: 创建关系
```cypher
MATCH (d:Disease {code: 'I10'}), (m:Medication {code: 'M001'}) 
CREATE (d)-[:TREATED_BY {efficacy: 'high'}]->(m);

MATCH (d:Disease {code: 'I10'}), (m:Medication {code: 'M002'}) 
CREATE (d)-[:TREATED_BY {efficacy: 'high'}]->(m);

MATCH (d:Disease {code: 'E11'}), (m:Medication {code: 'M003'}) 
CREATE (d)-[:TREATED_BY {efficacy: 'high'}]->(m);
```

---

## ✅ 验证导入结果

### 查询所有节点
```cypher
MATCH (n) 
RETURN labels(n)[0] as type, count(n) as count
ORDER BY count DESC;
```

**预期结果**:
```
type           | count
---------------|------
Disease        | 10
Symptom        | 8
Indicator      | 8
Medication     | 6
Examination    | 5
```

### 查询所有关系
```cypher
MATCH ()-[r]->() 
RETURN type(r) as relationship, count(r) as count
ORDER BY count DESC;
```

**预期结果**:
```
relationship          | count
----------------------|------
CAUSES_SYMPTOM        | 8
TREATED_BY            | 7
REQUIRES_EXAMINATION  | 5
RELATED_TO            | 5
MEASURES              | 8
RELIEVES              | 4
```

### 查询疾病及其治疗药物
```cypher
MATCH (d:Disease)-[r:TREATED_BY]->(m:Medication)
RETURN d.name as 疾病, m.genericName as 药物, r.efficacy as 疗效
ORDER BY d.name;
```

### 查询疾病及其症状
```cypher
MATCH (d:Disease)-[r:CAUSES_SYMPTOM]->(s:Symptom)
RETURN d.name as 疾病, s.name as 症状, r.probability as 概率
ORDER BY d.name, r.probability DESC;
```

### 查询检查项目及其指标
```cypher
MATCH (e:Examination)-[:MEASURES]->(i:Indicator)
RETURN e.name as 检查项目, collect(i.name) as 指标列表;
```

---

## 📊 知识图谱可视化

### 查询疾病关联图
```cypher
MATCH path = (d1:Disease)-[r:RELATED_TO]->(d2:Disease)
RETURN path;
```

### 查询完整的疾病知识链
```cypher
MATCH path = (d:Disease {code: 'I10'})-[*1..3]-(n)
RETURN path
LIMIT 50;
```

### 查询药物及其治疗的疾病
```cypher
MATCH (m:Medication)<-[r:TREATED_BY]-(d:Disease)
RETURN m.genericName as 药物, collect(d.name) as 治疗疾病, count(d) as 疾病数
ORDER BY 疾病数 DESC;
```

---

## 🎯 示例查询

### 查询高血压的完整信息
```cypher
MATCH (d:Disease {code: 'I10'})
OPTIONAL MATCH (d)-[:CAUSES_SYMPTOM]->(s:Symptom)
OPTIONAL MATCH (d)-[:TREATED_BY]->(m:Medication)
OPTIONAL MATCH (d)-[:REQUIRES_EXAMINATION]->(e:Examination)
OPTIONAL MATCH (d)-[:RELATED_TO]->(related:Disease)
RETURN d.name as 疾病名称,
       d.description as 描述,
       collect(DISTINCT s.name) as 症状,
       collect(DISTINCT m.genericName) as 治疗药物,
       collect(DISTINCT e.name) as 检查项目,
       collect(DISTINCT related.name) as 相关疾病;
```

### 查询糖尿病的治疗方案
```cypher
MATCH (d:Disease {code: 'E11'})-[:TREATED_BY]->(m:Medication)
RETURN m.genericName as 药物名称,
       m.brandName as 商品名,
       m.dosage as 用法用量,
       m.description as 说明;
```

### 查询所有慢性病
```cypher
MATCH (d:Disease {isChronic: true})
RETURN d.name as 慢性病名称, d.category as 类别, d.severity as 严重程度
ORDER BY d.category, d.severity DESC;
```

---

## 🔧 故障排查

### 如果导入失败

1. **检查Neo4j连接**
   ```cypher
   :server status
   ```

2. **清空数据库（谨慎使用）**
   ```cypher
   MATCH (n) DETACH DELETE n;
   ```

3. **检查节点是否存在**
   ```cypher
   MATCH (n:Disease) RETURN count(n);
   ```

4. **查看错误日志**
   - Neo4j日志位置: `/var/log/neo4j/`
   - 或在Docker中: `docker logs health_neo4j`

---

## 📝 导入后配置

### 创建索引（提高查询性能）

```cypher
CREATE INDEX disease_code_index FOR (d:Disease) ON (d.code);
CREATE INDEX disease_name_index FOR (d:Disease) ON (d.name);
CREATE INDEX medication_code_index FOR (m:Medication) ON (m.code);
CREATE INDEX medication_generic_name_index FOR (m:Medication) ON (m.genericName);
```

### 创建约束（确保数据唯一性）

```cypher
CREATE CONSTRAINT disease_code_unique FOR (d:Disease) REQUIRE d.code IS UNIQUE;
CREATE CONSTRAINT medication_code_unique FOR (m:Medication) REQUIRE m.code IS UNIQUE;
```

---

## ✅ 导入完成检查清单

- [ ] 打开Neo4j浏览器 (http://localhost:7474)
- [ ] 使用正确的凭据登录 (neo4j/health123)
- [ ] 执行导入脚本
- [ ] 验证节点数量 (应为37个)
- [ ] 验证关系数量 (应为37个)
- [ ] 运行示例查询验证数据
- [ ] 创建索引提高性能
- [ ] 测试知识图谱服务API

---

## 🎉 导入成功后

1. **测试知识图谱API**
   ```bash
   curl http://localhost:8087/api/knowledge/diseases
   ```

2. **查询疾病知识**
   ```bash
   curl http://localhost:8087/api/knowledge/diseases/I10
   ```

3. **查询药物知识**
   ```bash
   curl http://localhost:8087/api/knowledge/medications/M001
   ```

4. **智能问答**
   ```bash
   curl -X POST http://localhost:8087/api/knowledge/qa \
     -H "Content-Type: application/json" \
     -d '{"question": "高血压应该吃什么药？"}'
   ```

---

**导入脚本位置**: `E:\appData\health-manager-system\database\knowledge-graph\import-knowledge.cypher`

**Neo4j浏览器**: http://localhost:7474

**知识图谱服务**: http://localhost:8087

---

*导入完成后，知识图谱系统即可投入使用！* 🎊
