# 全页面Bug修复 + 测试数据构建 实施计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 修复全页面点击测试发现的P0/P1前端和后端Bug，并构建缺失的测试数据

**Architecture:** 前端Bug集中在性别映射、分页索引、统计计算、日期格式化；后端Bug集中在API缺失、认证透传、查询过滤。修复后通过浏览器逐页验证。

**Tech Stack:** Vue 3 + TypeScript (前端), Java Spring Boot (后端), MySQL (数据)

**Spec Document:** `docs/test-reports/2026-03-29-full-page-click-test.md`

---

## File Structure

### 前端修改文件

| 文件 | 职责 | 操作 |
|------|------|------|
| `frontend/web-admin/src/views/patient/index.vue` | 患者列表 | 修改：性别映射 |
| `frontend/web-admin/src/views/patient/detail.vue` | 患者详情 | 修改：性别映射 |
| `frontend/web-admin/src/views/special-disease/records/index.vue` | 专病档案列表 | 修改：分页索引 |
| `frontend/web-admin/src/views/special-disease/index.vue` | 专病管理中心 | 修改：病种患者数 |
| `frontend/web-admin/src/views/special-disease/components/DiseaseTypeGrid.vue` | 病种网格 | 修改：患者数来源 |
| `frontend/web-admin/src/views/special-disease/disease/components/DiseaseOverview.vue` | 病种概览 | 修改：统计计算 |
| `frontend/web-admin/src/views/followup/index.vue` | 随访管理 | 修改：日期格式化 |

### 后端修改文件

| 文件 | 职责 | 操作 |
|------|------|------|
| `health-parent/health-user-center/.../controller/SpecialDiseaseController.java` | 专病控制器 | 修改：添加diseaseCode参数 |
| `health-parent/health-user-center/.../service/impl/SpecialDiseaseServiceImpl.java` | 专病服务 | 修改：添加diseaseCode过滤 |
| `health-parent/health-user-center/.../service/impl/PatientServiceImpl.java` | 患者服务 | 修改：统计补充inManagement等 |
| `health-parent/health-user-center/.../repository/PatientRepository.java` | 患者仓储 | 修改：添加统计查询方法 |

---

## Phase 1: 前端P1 Bug修复 (Tasks 1-7)

### Task 1: 修复患者列表性别显示

**Files:**
- Modify: `frontend/web-admin/src/views/patient/index.vue`

- [ ] **Step 1: 找到性别列渲染代码并修复**

找到性别列（约第86行附近）：

```vue
// 修改前：
{{ row.gender === 'male' ? $t('common.male') : row.gender === 'female' ? $t('common.female') : '-' }}

// 修改后：
{{ row.gender === '男' ? $t('common.male') : row.gender === '女' ? $t('common.female') : '-' }}
```

同时检查管理状态列和专病标签列是否正确渲染 `row.status` 和 `row.tags`。如果有空值保护不足，添加默认值。

- [ ] **Step 2: 验证浏览器中性别列显示正常**

访问 `http://localhost:3000/patient`，确认性别列显示"男"/"女"而非"-"。

- [ ] **Step 3: Commit**

```bash
git add frontend/web-admin/src/views/patient/index.vue
git commit -m "fix(patient): correct gender mapping from Chinese values in list view"
```

---

### Task 2: 修复患者详情性别显示

**Files:**
- Modify: `frontend/web-admin/src/views/patient/detail.vue`

- [ ] **Step 1: 找到头部性别渲染代码并修复**

找到头部性别显示（约第28行附近）：

```vue
// 修改前：
{{ patient.gender === 'male' ? $t('common.male') : $t('common.female') }}

// 修改后：
{{ patient.gender === '男' ? $t('common.male') : patient.gender === '女' ? $t('common.female') : patient.gender || '-' }}
```

注意：原代码只有male/female两个分支，缺少空值处理。

- [ ] **Step 2: 验证张建国显示"男"**

访问 `http://localhost:3000/patient/1307`，确认头部显示男性图标+文字而非"女"。

- [ ] **Step 3: Commit**

```bash
git add frontend/web-admin/src/views/patient/detail.vue
git commit -m "fix(patient): correct gender display in detail header"
```

---

### Task 3: 修复专病档案分页索引

**Files:**
- Modify: `frontend/web-admin/src/views/special-disease/records/index.vue`

- [ ] **Step 1: 找到API调用中的page参数并修复**

找到搜索方法中传给API的page参数（约第412行附近）：

```typescript
// 修改前：
params.page = searchParams.page

// 修改后（后端0-indexed，前端1-indexed）：
params.page = searchParams.page - 1
```

同时在分页组件的 `current-change` 事件处理中确保同步：
```typescript
// 确保handleCurrentChange中searchParams.page的赋值正确
function handleCurrentChange(val: number) {
  searchParams.page = val  // val是1-indexed的页码
  loadRecords()
}
```

- [ ] **Step 2: 验证专病档案列表显示数据**

访问 `http://localhost:3000/special-disease/records`，确认显示5条专病档案记录而非"暂无数据"。

- [ ] **Step 3: Commit**

```bash
git add frontend/web-admin/src/views/special-disease/records/index.vue
git commit -m "fix(special-disease): correct page index from 1-based to 0-based for records API"
```

---

### Task 4: 修复专病管理中心病种患者数显示

**Files:**
- Modify: `frontend/web-admin/src/views/special-disease/components/DiseaseTypeGrid.vue`
- Modify: `frontend/web-admin/src/views/special-disease/index.vue`

- [ ] **Step 1: 修改DiseaseTypeGrid.vue患者数来源**

当前代码使用 `statistics?.byDiseaseType?.[type.diseaseCode]`，但后端API返回的statistics中没有byDiseaseType字段。

修改为从records数据中按diseaseCode统计：

```vue
<!-- 修改后：从prop传入的records中统计 -->
{{ recordsByType[type.diseaseCode]?.length || 0 }}
```

更新Props：
```typescript
const props = defineProps<{
  diseaseTypes: SpecialDiseaseType[]
  records: any[]  // 新增：传入所有档案记录
}>()

const recordsByType = computed(() => {
  const map: Record<string, any[]> = {}
  for (const r of props.records || []) {
    const code = r.diseaseCode
    if (!map[code]) map[code] = []
    map[code].push(r)
  }
  return map
})
```

- [ ] **Step 2: 修改index.vue传入records数据**

在专病管理中心页面中，加载records数据并传给DiseaseTypeGrid：

```vue
<DiseaseTypeGrid
  :disease-types="diseaseTypes"
  :records="allRecords"
  @select="handleDiseaseSelect"
/>
```

添加records加载逻辑：
```typescript
const allRecords = ref<any[]>([])

async function loadAllRecords() {
  try {
    const res = await specialDiseaseApi.getRecords({ size: 1000, page: 0 })
    allRecords.value = (res.data as any)?.content || []
  } catch (e) {
    console.error('Failed to load records:', e)
  }
}
```

- [ ] **Step 3: 验证病种卡片显示正确患者数**

访问 `http://localhost:3000/special-disease`，确认：
- 2型糖尿病 → 1 患者
- 原发性高血压 → 1 患者
- 冠心病 → 1 患者
- 脑卒中 → 1 患者
- 慢阻肺 → 1 患者

- [ ] **Step 4: Commit**

```bash
git add frontend/web-admin/src/views/special-disease/components/DiseaseTypeGrid.vue frontend/web-admin/src/views/special-disease/index.vue
git commit -m "fix(special-disease): show correct patient count per disease type"
```

---

### Task 5: 修复病种详情概览统计

**Files:**
- Modify: `frontend/web-admin/src/views/special-disease/disease/components/DiseaseOverview.vue`

- [ ] **Step 1: 修改统计卡片计算逻辑**

当前代码直接取statistics API的数据（全部返回0），应改为从records中按diseaseCode过滤后统计：

```typescript
// 基于records计算统计
const diseaseRecords = computed(() => {
  return (props.records || []).filter((r: any) => r.diseaseCode === props.diseaseCode)
})

const stats = computed(() => {
  const records = diseaseRecords.value
  return {
    total: records.length,
    active: records.filter((r: any) => r.status === 'active').length,
    highRisk: records.filter((r: any) => ['high', 'very_high'].includes(r.riskLevel)).length,
    pendingFollowUp: records.filter((r: any) => {
      if (!r.nextFollowUp) return false
      return new Date(r.nextFollowUp) <= new Date()
    }).length
  }
})
```

- [ ] **Step 2: 验证概览统计正确**

访问 `http://localhost:3000/special-disease/disease/DIABETES`，确认统计卡片显示：管理患者1, 活跃管理1, 高危1, 待随访0。

- [ ] **Step 3: Commit**

```bash
git add frontend/web-admin/src/views/special-disease/disease/components/DiseaseOverview.vue
git commit -m "fix(special-disease): compute disease overview stats from filtered records"
```

---

### Task 6: 修复随访日期格式

**Files:**
- Modify: `frontend/web-admin/src/views/followup/index.vue`

- [ ] **Step 1: 添加日期格式化函数**

在script中添加formatDate工具函数：

```typescript
function formatDate(dateStr: string): string {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  if (isNaN(date.getTime())) return dateStr
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}
```

- [ ] **Step 2: 修改日期列使用template渲染**

将随访日期列从简单prop改为template：

```vue
<!-- 修改前 -->
<el-table-column prop="followUpDate" :label="$t('followup.followUpDate')" width="120" />

<!-- 修改后 -->
<el-table-column prop="followUpDate" :label="$t('followup.followUpDate')" width="120">
  <template #default="{ row }">
    {{ formatDate(row.followUpDate) }}
  </template>
</el-table-column>
```

- [ ] **Step 3: 验证日期显示**

访问 `http://localhost:3000/followup`，确认日期列显示"2026-03-16"而非"2026-03-16T00:00:00"。

- [ ] **Step 4: Commit**

```bash
git add frontend/web-admin/src/views/followup/index.vue
git commit -m "fix(followup): format ISO date strings to readable format"
```

---

### Task 7: 修复随访统计卡片缺失值

**Files:**
- Modify: `frontend/web-admin/src/views/followup/index.vue`

- [ ] **Step 1: 检查统计卡片的数据绑定**

当前统计API返回 `{ total: 500, completionRate: 100, completed: 500 }`，缺少"已安排"和"已逾期"字段。

方案A（前端）：从搜索结果中统计
```typescript
const scheduledCount = computed(() => {
  // 已安排 = 总数 - 已完成
  return statistics.value?.total ? statistics.value.total - (statistics.value?.completed || 0) : 0
})
const overdueCount = computed(() => {
  return statistics.value?.overdue || 0
})
```

方案B（后端）：在statistics API中添加 `scheduled` 和 `overdue` 字段。

优先用方案A，无后端改动。

- [ ] **Step 2: 修改模板中对应卡片的数据源**

将"已安排"和"已逾期"卡片的数字绑定到计算属性。

- [ ] **Step 3: 验证卡片显示**

- [ ] **Step 4: Commit**

```bash
git add frontend/web-admin/src/views/followup/index.vue
git commit -m "fix(followup): add computed scheduled/overdue counts for stat cards"
```

---

## Phase 2: 后端P0 Bug修复 (Tasks 8-11)

### Task 8: 修复专病搜索diseaseCode过滤

**Files:**
- Modify: `health-parent/health-user-center/src/main/java/com/health/usercenter/management/controller/SpecialDiseaseController.java`
- Modify: `health-parent/health-user-center/src/main/java/com/health/usercenter/management/service/impl/SpecialDiseaseServiceImpl.java`

- [ ] **Step 1: 在Controller中添加diseaseCode参数**

```java
// SpecialDiseaseController.java - search方法中添加:
@Parameter(description = "专病编码") @RequestParam(required = false) String diseaseCode,
```

并传递到service调用。

- [ ] **Step 2: 在Service的Specification中添加diseaseCode过滤**

```java
// SpecialDiseaseServiceImpl.java - search方法中添加:
if (diseaseCode != null && !diseaseCode.trim().isEmpty()) {
    predicates.add(cb.equal(root.get("diseaseCode"), diseaseCode.trim()));
}
```

- [ ] **Step 3: 重启user-center服务并验证**

```bash
# 重启8082端口服务
curl -s "http://localhost:8080/api/management/special-disease/search?diseaseCode=DIABETES&size=1000" -H "Authorization: Bearer <token>" | python -m json.tool | head -5
```

Expected: 只返回diseaseCode=DIABETES的记录。

- [ ] **Step 4: Commit**

```bash
git add health-parent/health-user-center/src/main/java/com/health/usercenter/management/
git commit -m "fix(special-disease): add diseaseCode filter in search API"
```

---

### Task 9: 修复患者统计缺失字段

**Files:**
- Modify: `health-parent/health-user-center/src/main/java/com/health/usercenter/management/service/impl/PatientServiceImpl.java`
- Modify: `health-parent/health-user-center/src/main/java/com/health/usercenter/management/repository/PatientRepository.java`

- [ ] **Step 1: 在PatientRepository中添加统计查询**

```java
// PatientRepository.java
long countByStatus(String status);

@Query("SELECT COUNT(p) FROM Patient p WHERE p.status = 'active' AND p.tags IS NOT NULL")
long countInManagement();

@Query("SELECT COUNT(p) FROM Patient p WHERE p.status = 'active' AND (p.tags IS NULL OR p.tags = '')")
long countNotManaged();
```

注意：根据实际数据库字段调整查询。如果tags字段不是判断"是否纳入管理"的依据，使用其他字段（如specialDiseaseRecords关联）。

- [ ] **Step 2: 修改PatientServiceImpl统计方法**

```java
public Map<String, Long> getPatientStatistics() {
    Map<String, Long> stats = new HashMap<>();
    stats.put("total", patientRepository.count());

    // 在管理中的患者：有关联专病档案的
    long inManagement = specialDiseaseRecordRepository.countDistinctPatientId();
    stats.put("inManagement", inManagement);

    // 未纳入管理的 = 总数 - 在管理中
    stats.put("notManaged", Math.max(0, patientRepository.count() - inManagement));

    // 待随访（下次随访日期已过的）
    long pendingFollowUp = specialDiseaseRecordRepository.countByNextFollowUpBefore(new Date());
    stats.put("pendingFollowUp", pendingFollowUp);

    return stats;
}
```

- [ ] **Step 3: 重启服务并验证**

```bash
curl -s "http://localhost:8080/api/management/patients/statistics" -H "Authorization: Bearer <token>"
```

Expected: `{"inManagement": 5, "notManaged": 95, "pendingFollowUp": 1, "total": 100}`

- [ ] **Step 4: Commit**

```bash
git add health-parent/health-user-center/src/main/java/com/health/usercenter/management/
git commit -m "fix(patient): add inManagement/notManaged/pendingFollowUp to statistics"
```

---

### Task 10: 修复配置中心概览API缺失

**Files:**
- Create or Modify: 配置中心相关Controller

- [ ] **Step 1: 定位或创建配置中心概览Controller**

如果配置中心模块在 health-user-center 中：

```java
@RestController
@RequestMapping("/api/config-center/dashboard")
public class ConfigCenterDashboardController {

    @GetMapping("/stats")
    public Result<ConfigCenterStats> getStats() {
        ConfigCenterStats stats = new ConfigCenterStats();
        stats.setDictionaryCount(dictionaryRepository.count());
        stats.setGuidelineCount(guidelineRepository.count());
        stats.setChronicDiseaseConfigCount(chronicDiseaseConfigRepository.count());
        stats.setPendingReviewCount(configChangeRepository.countByStatus("pending"));
        return Result.success(stats);
    }

    @GetMapping("/recent-changes")
    public Result<List<ConfigChange>> getRecentChanges(@RequestParam(defaultValue = "8") int limit) {
        return Result.success(configChangeRepository.findTop10ByOrderByCreatedAtDesc());
    }
}
```

- [ ] **Step 2: 创建DTO和Repository（如不存在）**

- [ ] **Step 3: 重启服务并验证**

访问 `http://localhost:3000/config-center/dashboard`，确认不再有"服务暂时不可用"提示。

- [ ] **Step 4: Commit**

```bash
git add health-parent/
git commit -m "feat(config-center): implement dashboard stats and recent-changes APIs"
```

---

### Task 11: 修复问卷填写记录认证透传

**Files:**
- Modify: 问卷服务相关Controller/拦截器

- [ ] **Step 1: 定位问卷填写API的认证问题**

检查 `/api/questionnaire/fills` 请求链路：
1. Gateway → 是否正确转发Authorization header
2. QuestionnaireController → 是否从SecurityContext获取用户
3. UserContext → 是否在filter/interceptor中正确设置

- [ ] **Step 2: 修复认证透传**

常见原因：
- Gateway路由未配置该路径的token转发
- UserContext的Filter未匹配该URL pattern
- Service间调用时未传递认证头

根据实际代码调整。

- [ ] **Step 3: 验证问卷填写记录正常加载**

- [ ] **Step 4: Commit**

```bash
git add health-parent/
git commit -m "fix(questionnaire): fix auth propagation for fills API"
```

---

## Phase 3: 测试数据构建 (Tasks 12-14)

### Task 12: 构建基础配置数据（字典/术语/科室/员工）

**Files:**
- Create: SQL script or use existing data seeder

- [ ] **Step 1: 构建科室数据**

```sql
INSERT INTO department (name, code, type, parent_id, status, sort_order) VALUES
('心内科', 'CARD-01', 'clinical', NULL, 1, 1),
('内分泌科', 'ENDO-01', 'clinical', NULL, 1, 2),
('神经内科', 'NEUR-01', 'clinical', NULL, 1, 3),
('呼吸内科', 'RESP-01', 'clinical', NULL, 1, 4),
('全科医学科', 'GP-01', 'clinical', NULL, 1, 5),
('老年医学科', 'GER-01', 'clinical', NULL, 1, 6),
('信息科', 'IT-01', 'admin', NULL, 1, 1),
('医务科', 'MED-01', 'admin', NULL, 1, 2);
```

- [ ] **Step 2: 构建员工数据**

关联科室，创建医生/护士/管理员角色。每个科室至少1名医生+1名护士。

- [ ] **Step 3: 构建数据字典**

```sql
-- ICD-10常见编码
INSERT INTO dictionary (name, code, type, status) VALUES
('ICD-10疾病编码', 'ICD10', 'standard', 'published'),
('药品分类字典', 'DRUG_CATEGORY', 'standard', 'published'),
('手术操作字典', 'OPERATION', 'standard', 'published'),
('检验项目字典', 'LAB_ITEM', 'business', 'published');
```

- [ ] **Step 4: 构建术语数据**

至少3个术语分类（诊断、检验、药物），每个分类5-10条术语。

- [ ] **Step 5: 验证数据在配置中心页面正常显示**

- [ ] **Step 6: Commit**

```bash
git add docs/sql/
git commit -m "data: add seed data for departments, staff, dictionaries, terminology"
```

---

### Task 13: 构建CDR和健康档案数据

**Files:**
- Create: SQL script

- [ ] **Step 1: 为现有患者创建检验报告**

为100个患者中随机30个创建检验记录（血糖、血脂、肝肾功能等），每个患者2-5条。

- [ ] **Step 2: 创建检查报告**

为20个患者创建检查报告（心电图、CT、超声等）。

- [ ] **Step 3: 创建诊断记录**

为每个专病患者创建诊断记录，关联对应疾病。

- [ ] **Step 4: 创建处方记录**

为50个患者创建处方记录。

- [ ] **Step 5: 创建住院记录**

为10个患者创建住院记录。

- [ ] **Step 6: 验证CDR数据中心显示正确数据**

访问 `http://localhost:3000/cdr`，确认统计卡片非零。

- [ ] **Step 7: Commit**

```bash
git add docs/sql/
git commit -m "data: add seed CDR data - lab reports, exams, diagnoses, prescriptions"
```

---

### Task 14: 构建专病指标和问卷数据

**Files:**
- Create: SQL script

- [ ] **Step 1: 为每个专病患者创建指标历史**

按病种配置的核心指标，为每个患者创建3-6个月的指标数据：

- DIABETES患者: FBG(空腹血糖) x 30天, HBA1C x 3月, PBG x 20天, BMI x 6月
- HYPERTENSION患者: SBP/DBP x 30天, HEART_RATE x 30天
- CHD患者: LDL/TC/TG x 6月
- STROKE患者: SBP x 30天, NIHSS x 3月
- COPD患者: FEV1/FEV1_FVC x 3月, CAT_SCORE x 3月

- [ ] **Step 2: 创建问卷模板**

3个问卷模板：糖尿病风险评估、高血压风险评估、通用健康问卷。

- [ ] **Step 3: 创建问卷填写记录**

为患者创建填写记录，关联问卷模板，部分已完成、部分待分析。

- [ ] **Step 4: 创建随访模板**

2个随访模板：糖尿病随访、高血压随访。

- [ ] **Step 5: 验证病种详情指标趋势图**

访问 `http://localhost:3000/special-disease/disease/DIABETES`，确认ECharts折线图显示趋势数据。

- [ ] **Step 6: Commit**

```bash
git add docs/sql/
git commit -m "data: add seed indicator history, questionnaire templates, follow-up templates"
```

---

## Phase 4: 最终验证 (Task 15)

### Task 15: 全页面回归测试

- [ ] **Step 1: 仪表板** - 所有API 200，数据非空
- [ ] **Step 2: 患者列表** - 性别显示正确，统计卡片有值
- [ ] **Step 3: 患者详情** - 性别正确，随访/健康档案有数据
- [ ] **Step 4: 专病管理中心** - 病种卡片有患者数
- [ ] **Step 5: 专病档案列表** - 5条数据正常显示
- [ ] **Step 6: 病种详情** - DIABETES只显示糖尿病患者，指标图表有数据
- [ ] **Step 7: 随访管理** - 日期格式正确，统计卡片有值
- [ ] **Step 8: 问卷管理** - 无500错误，模板和填写记录有数据
- [ ] **Step 9: CDR数据中心** - 统计卡片非零
- [ ] **Step 10: 配置中心概览** - 无500错误
- [ ] **Step 11: 配置中心子页面** - 数据字典、术语、科室、员工有数据
- [ ] **Step 12: 构建前端确认无编译错误**

```bash
cd frontend/web-admin && npx vite build --mode development 2>&1 | tail -5
```

- [ ] **Step 13: Final commit**

```bash
git add -A
git commit -m "test: full page regression test - all bugs verified fixed"
```

---

## 验收清单

### 前端Bug修复验收
- [ ] 患者列表性别显示"男"/"女"而非"-"
- [ ] 患者详情张建国显示"男"而非"女"
- [ ] 专病档案列表显示5条记录而非"暂无数据"
- [ ] 专病管理中心每个病种显示正确患者数
- [ ] 病种详情概览统计正确（非全0）
- [ ] 随访日期格式为"2026-03-16"而非ISO原始格式
- [ ] 随访统计"已安排"/"已逾期"有值

### 后端Bug修复验收
- [ ] `GET /api/management/special-disease/search?diseaseCode=DIABETES` 只返回糖尿病记录
- [ ] `GET /api/management/patients/statistics` 返回正确的inManagement/notManaged
- [ ] `GET /api/config-center/dashboard/stats` 返回200而非500
- [ ] `GET /api/questionnaire/fills` 返回200而非500

### 测试数据验收
- [ ] 数据字典 ≥ 3条
- [ ] 术语 ≥ 3分类15条
- [ ] 科室 ≥ 6个
- [ ] 员工 ≥ 10人
- [ ] CDR检验/检查/诊断/处方各 ≥ 10条
- [ ] 专病指标历史，每个病种 ≥ 30个数据点
- [ ] 问卷模板 ≥ 2个
