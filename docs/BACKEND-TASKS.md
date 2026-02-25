# 后端开发任务清单

## 开发信息

| 项目 | 内容 |
|------|------|
| 开发者 | 后端工程师 |
| 开始日期 | 2026-02-25 |
| 框架 | Spring Boot 3.2 |
| Java | JDK 17 |

---

## 一、开发环境

### 1.1 本地环境

| 工具 | 版本 |
|------|------|
| JDK | 17+ |
| Maven | 3.8+ |
| IDE | IntelliJ IDEA |

### 1.2 启动命令

```bash
cd health-parent

# 启动单个服务
mvn spring-boot:run -pl health-gateway -D "spring-boot.run.profiles=local"
mvn spring-boot:run -pl health-auth-service -D "spring-boot.run.profiles=local"
mvn spring-boot:run -pl health-data-service -D "spring-boot.run.profiles=local"
mvn spring-boot:run -pl health-management-service -D "spring-boot.run.profiles=local"
mvn spring-boot:run -pl health-questionnaire-service -D "spring-boot.run.profiles=local"
```

### 1.3 服务端口

| 服务 | 端口 |
|------|------|
| Gateway | 9100 |
| Auth Service | 9101 |
| Data Service | 9103 |
| Questionnaire Service | 9104 |
| AI Service | 9105 |
| Management Service | 9106 |

---

## 二、开发任务

### 2.1 高优先级

#### 任务 1: Management Service 启动问题修复

**问题**: Repository 属性名与实体不匹配

**修复文件**:
- `health-management-service/src/main/java/com/health/management/repository/*.java`

**操作步骤**:
1. 使用 IDEA 启动 Management Service
2. 查看启动错误日志
3. 修复 Repository 方法名
4. 重新启动验证

---

#### 任务 2: 患者管理 API 完善

**Controller**: `PatientController.java`

**待完善接口**:

| 接口 | 方法 | 说明 | 状态 |
|------|------|------|------|
| `/api/management/patients` | GET | 患者列表 | ✅ 已实现 |
| `/api/management/patients/{id}` | GET | 患者详情 | ⏳ 待验证 |
| `/api/management/patients` | POST | 新增患者 | ⏳ 待实现 |
| `/api/management/patients/{id}` | PUT | 更新患者 | ⏳ 待实现 |
| `/api/management/patients/{id}` | DELETE | 删除患者 | ⏳ 待实现 |

**代码示例**:
```java
@RestController
@RequestMapping("/api/management/patients")
public class PatientController {
    
    @GetMapping
    public Result<PageResult<Patient>> list(
        @RequestParam(defaultValue = "1") Integer page,
        @RequestParam(defaultValue = "20") Integer size,
        @RequestParam(required = false) String keyword) {
        // 实现
    }
    
    @GetMapping("/{id}")
    public Result<Patient> detail(@PathVariable Long id) {
        // 实现
    }
    
    @PostMapping
    public Result<Patient> create(@RequestBody @Valid PatientDTO dto) {
        // 实现
    }
    
    @PutMapping("/{id}")
    public Result<Patient> update(@PathVariable Long id, @RequestBody @Valid PatientDTO dto) {
        // 实现
    }
}
```

---

#### 任务 3: 慢病管理 API 完善

**Controller**: `ChronicDiseaseRecordController.java`

**待完善接口**:

| 接口 | 方法 | 说明 | 状态 |
|------|------|------|------|
| `/api/management/chronic-records` | GET | 慢病档案列表 | ✅ 已实现 |
| `/api/management/chronic-records/{id}` | GET | 慢病档案详情 | ⏳ 待验证 |
| `/api/management/chronic-records` | POST | 新增档案 | ⏳ 待实现 |
| `/api/management/chronic-records/{id}` | PUT | 更新档案 | ⏳ 待实现 |

---

### 2.2 中优先级

#### 任务 4: 检验趋势 API 开发

**Controller**: `CdrLabReportController.java`

**新增接口**:
```java
@GetMapping("/api/cdr/lab-trend")
public Result<LabTrendVO> getLabTrend(
    @RequestParam String empi,
    @RequestParam String itemCode,
    @RequestParam(required = false) LocalDate startDate,
    @RequestParam(required = false) LocalDate endDate) {
    // 实现
}
```

**返回结构**:
```java
@Data
public class LabTrendVO {
    private String itemCode;
    private String itemName;
    private String unit;
    private Double referenceMin;
    private Double referenceMax;
    private List<TrendDataPoint> data;
}

@Data
public class TrendDataPoint {
    private LocalDate date;
    private Double value;
    private String abnormalFlag;
    private Long reportId;
}
```

---

#### 任务 5: 智能搜索 API 对接

**Controller**: `SmartSearchController.java` (AI Service)

**接口**:
```java
@PostMapping("/api/ai/smart-search")
public Result<SmartSearchResult> smartSearch(@RequestBody SmartSearchRequest request) {
    // 1. 调用 GLM5 解析自然语言
    SearchConditions conditions = glm5Service.parseQuery(request.getQuery());
    
    // 2. 执行检索
    List<?> results = searchService.executeSearch(conditions);
    
    // 3. 返回结果
    return Result.ok(new SmartSearchResult(conditions, results));
}
```

---

#### 任务 6: Repository 单元测试

**测试文件**: `*RepositoryTest.java`

**示例**:
```java
@DataJpaTest
class PatientRepositoryTest {
    
    @Autowired
    private PatientRepository patientRepository;
    
    @Test
    void findByPatientNo_shouldReturnPatient() {
        // given
        Patient patient = new Patient();
        patient.setPatientNo("P000001");
        patient.setName("测试患者");
        patientRepository.save(patient);
        
        // when
        Optional<Patient> found = patientRepository.findByPatientNo("P000001");
        
        // then
        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("测试患者");
    }
}
```

---

### 2.3 低优先级

#### 任务 7: API 文档完善

- 完善 Swagger 注解
- 添加接口示例
- 添加返回值说明

#### 任务 8: 统一异常处理

```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(BusinessException.class)
    public Result<?> handleBusinessException(BusinessException e) {
        return Result.fail(e.getCode(), e.getMessage());
    }
    
    @ExceptionHandler(Exception.class)
    public Result<?> handleException(Exception e) {
        log.error("系统异常", e);
        return Result.fail(500, "系统异常");
    }
}
```

---

## 三、命名规范

### 3.1 实体字段

| 含义 | 命名 | 类型 |
|------|------|------|
| 患者ID | `patientId` | Long |
| EMPI | `empiId` | String |
| 科室编码 | `deptCode` | String |
| 科室名称 | `deptName` | String |
| 员工类型 | `employmentType` | String |
| 启用状态 | `isActive` | Boolean |
| 记录状态 | `status` | Integer |

### 3.2 Repository 方法

```java
// 正确命名
List<Patient> findByPatientIdOrderByCreatedAtDesc(Long patientId);
Patient findByPatientNo(String patientNo);

// 错误命名 (属性名不匹配)
// List<Patient> findByEmpiIdOrderByCreatedAtDesc(Long empiId);
```

---

## 四、数据库连接

### 4.1 配置

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/postgres
    username: postgres
    password: 123456
    driver-class-name: org.postgresql.Driver
```

### 4.2 常用 SQL

```sql
-- 查看患者数据
SELECT * FROM patients LIMIT 10;

-- 查看检验报告
SELECT * FROM cdr_lab_report LIMIT 10;

-- 查看慢病档案
SELECT * FROM chronic_disease_records LIMIT 10;
```

---

## 五、开发进度

| 任务 | 状态 | 进度 |
|------|------|------|
| Management Service 修复 | ⏳ 进行中 | 50% |
| 患者管理 API | ⏳ 待验证 | 60% |
| 慢病管理 API | ⏳ 待验证 | 60% |
| 检验趋势 API | ⏳ 待开始 | 0% |
| 智能搜索对接 | ⏳ 待开始 | 0% |
| Repository 测试 | ⏳ 待开始 | 0% |
| API 文档 | ⏳ 待开始 | 30% |
| 异常处理 | ⏳ 待开始 | 20% |

---

## 六、Git 提交规范

```
feat: 新功能
fix: 修复bug
docs: 文档更新
style: 代码格式
refactor: 重构
test: 测试
chore: 构建/工具
```

**示例**:
```
feat(management): 添加患者新增接口
fix(repository): 修复 PatientRepository 属性名不匹配
docs(api): 完善 PatientController 接口文档
```

---

*文档版本: v1.0*
*创建日期: 2026-02-25*
