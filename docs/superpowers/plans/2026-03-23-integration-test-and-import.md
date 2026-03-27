# 集成测试与数据导入实施计划

> ⚠️ **已废弃 - DEPRECATED**
>
> **废弃日期**: 2026-03-28
> **废弃原因**: 历史任务清理
> **状态**: 此计划已停止执行，不再维护
>
> ---

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 完成 health-user-center 模块的集成测试，修复代码中的问题，并建立测试数据导入机制。

**Architecture:** 采用标准的 Spring Boot 测试架构，使用 H2 内存数据库进行隔离测试，使用 MockMvc 测试 Controller 层，使用 Mockito 模拟外部依赖。测试数据通过 SQL 脚本和程序化方式导入。

**Tech Stack:** Spring Boot Test, JUnit 5, Mockito, MockMvc, H2 Database, EasyExcel, OpenCSV

---

## 发现的问题

在代码分析中发现以下需要修复的问题：

1. **PatientImportServiceImpl.java:279** - `taskId` 变量未定义
2. **PatientImportServiceImpl.java:260** - `PatientExcelRow.toEntity()` 方法不存在
3. **PatientImportServiceImpl.java:248** - `Patient.RiskLevel` 枚举与 `Patient.riskLevel` String 类型不一致
4. **health-user-center 模块** - 缺少测试基础设施（test 目录、配置文件、依赖）

---

## 文件结构

### 需要创建的文件

```
health-parent/health-user-center/
├── src/test/
│   ├── java/com/health/usercenter/
│   │   ├── config/
│   │   │   └── TestSecurityConfig.java          # 测试安全配置
│   │   └── management/
│   │       ├── controller/
│   │       │   ├── PatientControllerTest.java   # 患者 Controller 测试
│   │       │   └── PatientImportControllerTest.java  # 导入 Controller 测试
│   │       └── service/
│   │           └── patientimport/
│   │               └── PatientImportServiceTest.java  # 导入服务测试
│   └── resources/
│       ├── application-test.yml                  # 测试配置
│       └── test-data/
│           └── patients.xlsx                     # 测试用 Excel 文件
```

### 需要修改的文件

```
health-parent/health-user-center/
├── pom.xml                                       # 添加测试依赖
├── src/main/java/.../dto/patientimport/
│   └── PatientExcelRow.java                      # 添加 toEntity() 方法
└── src/main/java/.../service/patientimport/impl/
    └── PatientImportServiceImpl.java             # 修复 taskId 和 RiskLevel 问题

database/test/
└── test-data-import.sql                          # 创建测试数据导入脚本
```

---

## Task 1: 添加测试依赖

**Files:**
- Modify: `health-parent/health-user-center/pom.xml`

- [ ] **Step 1: 添加测试依赖到 pom.xml**

在 `pom.xml` 的 `<dependencies>` 中添加：

```xml
<!-- Spring Boot Test -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
</dependency>

<!-- H2 Database for Testing -->
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <scope>test</scope>
</dependency>
```

- [ ] **Step 2: 验证依赖添加成功**

Run: `cd health-parent/health-user-center && mvn dependency:resolve -DincludeScope=test | grep -E "(spring-boot-starter-test|h2)"`
Expected: 显示两个依赖

- [ ] **Step 3: Commit**

```bash
git add health-parent/health-user-center/pom.xml
git commit -m "test: add test dependencies for health-user-center module"
```

---

## Task 2: 创建测试配置文件

**Files:**
- Create: `health-parent/health-user-center/src/test/resources/application-test.yml`

- [ ] **Step 1: 创建测试配置文件**

```yaml
server:
  port: 0  # 随机端口

spring:
  application:
    name: health-user-center-test

  # 禁用 Nacos
  cloud:
    nacos:
      discovery:
        enabled: false
      config:
        enabled: false
    openfeign:
      enabled: false

  # 使用 H2 内存数据库
  datasource:
    driver-class-name: org.h2.Driver
    url: jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE;MODE=PostgreSQL
    username: sa
    password:

  h2:
    console:
      enabled: false

  # JPA 配置
  jpa:
    hibernate:
      ddl-auto: create-drop
    show-sql: false
    database-platform: org.hibernate.dialect.H2Dialect
    properties:
      hibernate:
        format_sql: true

  # 禁用 Redis
  data:
    redis:
      host: localhost
      port: 6379

  # 禁用缓存
  cache:
    type: none

# 日志配置
logging:
  level:
    root: WARN
    com.health.usercenter: DEBUG
    org.springframework.test: WARN

# OpenAPI配置
springdoc:
  api-docs:
    enabled: false
  swagger-ui:
    enabled: false
```

- [ ] **Step 2: 创建测试目录结构**

Run: `mkdir -p health-parent/health-user-center/src/test/java/com/health/usercenter/config && mkdir -p health-parent/health-user-center/src/test/java/com/health/usercenter/management/controller && mkdir -p health-parent/health-user-center/src/test/java/com/health/usercenter/management/service/patientimport && mkdir -p health-parent/health-user-center/src/test/resources/test-data`
Expected: 目录创建成功

- [ ] **Step 3: Commit**

```bash
git add health-parent/health-user-center/src/test/
git commit -m "test: add test configuration for health-user-center module"
```

---

## Task 3: 修复 PatientExcelRow - 添加 toEntity 方法

**Files:**
- Modify: `health-parent/health-user-center/src/main/java/com/health/usercenter/management/dto/patientimport/PatientExcelRow.java`

- [ ] **Step 1: 添加 toEntity 方法**

在 `PatientExcelRow.java` 中添加：

```java
/**
 * 将 Excel 行数据转换为 Patient 实体
 * @param patient 目标患者实体（用于更新或新建）
 * @return 填充数据的 Patient 实体
 */
public Patient toEntity(Patient patient) {
    if (this.name != null && !this.name.trim().isEmpty()) {
        patient.setName(this.name.trim());
    }
    if (this.gender != null) {
        patient.setGender(this.gender);
    }
    if (this.birthDate != null && !this.birthDate.isEmpty()) {
        patient.setBirthDate(parseBirthDate());
    }
    if (this.phone != null) {
        patient.setPhone(this.phone);
    }
    if (this.idCard != null) {
        patient.setIdCard(this.idCard);
    }
    if (this.bloodType != null) {
        patient.setBloodType(this.bloodType);
    }
    if (this.address != null) {
        patient.setAddress(this.address);
    }
    if (this.emergencyContact != null) {
        patient.setEmergencyContact(this.emergencyContact);
    }
    if (this.emergencyPhone != null) {
        patient.setEmergencyPhone(this.emergencyPhone);
    }
    if (this.riskLevel != null) {
        patient.setRiskLevel(mapRiskLevel());
    }
    return patient;
}
```

- [ ] **Step 2: 验证编译**

Run: `cd health-parent/health-user-center && mvn compile -q`
Expected: BUILD SUCCESS

- [ ] **Step 3: Commit**

```bash
git add health-parent/health-user-center/src/main/java/com/health/usercenter/management/dto/patientimport/PatientExcelRow.java
git commit -m "fix: add toEntity method to PatientExcelRow"
```

---

## Task 4: 修复 PatientImportServiceImpl 中的 Bug

**Files:**
- Modify: `health-parent/health-user-center/src/main/java/com/health/usercenter/management/service/patientimport/impl/PatientImportServiceImpl.java`

- [ ] **Step 1: 修复 validateOnly 方法中的 taskId 未定义问题**

将第 277-288 行：

```java
@Override
public PatientImportProgressDTO validateOnly(MultipartFile file, PatientImportRequest request) {
    PatientImportProgressDTO progress = PatientImportProgressDTO.builder()
            .taskId(taskId)  // Bug: taskId 未定义
            ...
```

修改为：

```java
@Override
public PatientImportProgressDTO validateOnly(MultipartFile file, PatientImportRequest request) {
    String taskId = generateTaskId();  // 修复：添加 taskId 生成
    PatientImportProgressDTO progress = PatientImportProgressDTO.builder()
            .taskId(taskId)
            ...
```

- [ ] **Step 2: 修复 updateExistingPatient 方法中的 RiskLevel 类型问题**

将第 247-252 行：

```java
if (row.getRiskLevel() != null) {
    try {
        patient.setRiskLevel(Patient.RiskLevel.valueOf(row.getRiskLevel().toUpperCase()));
    } catch (IllegalArgumentException e) {
        log.warn("无效的风险等级: {}", row.getRiskLevel());
    }
}
```

修改为：

```java
if (row.getRiskLevel() != null) {
    patient.setRiskLevel(row.mapRiskLevel());
}
```

- [ ] **Step 3: 修复 createNewPatient 方法中的 status 设置**

将第 259-264 行：

```java
private void createNewPatient(PatientExcelRow row) {
    Patient patient = row.toEntity(new Patient());
    patient.setPatientNo(patientService.generatePatientNo());
    patient.setStatus(Patient.PatientStatus.ACTIVE);  // Bug: status 是 String 类型
    patientRepository.save(patient);
}
```

修改为：

```java
private void createNewPatient(PatientExcelRow row) {
    Patient patient = row.toEntity(new Patient());
    patient.setPatientNo(patientService.generatePatientNo());
    patient.setStatus(Patient.PatientStatus.ACTIVE.getCode());  // 修复：使用 getCode()
    patientRepository.save(patient);
}
```

- [ ] **Step 4: 验证编译**

Run: `cd health-parent/health-user-center && mvn compile -q`
Expected: BUILD SUCCESS

- [ ] **Step 5: Commit**

```bash
git add health-parent/health-user-center/src/main/java/com/health/usercenter/management/service/patientimport/impl/PatientImportServiceImpl.java
git commit -m "fix: resolve taskId undefined and RiskLevel type issues in PatientImportServiceImpl"
```

---

## Task 5: 创建测试安全配置

**Files:**
- Create: `health-parent/health-user-center/src/test/java/com/health/usercenter/config/TestSecurityConfig.java`

- [ ] **Step 1: 创建测试安全配置类**

```java
package com.health.usercenter.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.context.annotation.Bean;

/**
 * 测试环境安全配置
 * 禁用安全过滤以便进行 API 测试
 */
@TestConfiguration
@EnableWebSecurity
public class TestSecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        return http.build();
    }

    @Bean
    public WebSecurityCustomizer webSecurityCustomizer() {
        return (web) -> web.ignoring().requestMatchers("/**");
    }
}
```

- [ ] **Step 2: 验证编译**

Run: `cd health-parent/health-user-center && mvn test-compile -q`
Expected: BUILD SUCCESS

- [ ] **Step 3: Commit**

```bash
git add health-parent/health-user-center/src/test/java/com/health/usercenter/config/TestSecurityConfig.java
git commit -m "test: add test security configuration"
```

---

## Task 6: 创建 PatientImportService 测试

**Files:**
- Create: `health-parent/health-user-center/src/test/java/com/health/usercenter/management/service/patientimport/PatientImportServiceTest.java`

- [ ] **Step 1: 创建服务测试类**

```java
package com.health.usercenter.management.service.patientimport;

import com.health.usercenter.management.dto.patientimport.*;
import com.health.usercenter.management.entity.Patient;
import com.health.usercenter.management.repository.PatientRepository;
import com.health.usercenter.management.service.PatientService;
import org.junit.jupiter.api.*;
import org.mockito.*;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 患者导入服务测试
 */
@DisplayName("患者导入服务测试")
class PatientImportServiceTest {

    @Mock
    private PatientService patientService;

    @Mock
    private PatientRepository patientRepository;

    @InjectMocks
    private PatientImportServiceImpl importService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        when(patientService.generatePatientNo()).thenReturn("P20240001");
    }

    @Test
    @DisplayName("导入Excel文件 - 成功")
    void importExcel_Success() {
        // Given
        String excelContent = "患者编号,姓名,性别,出生日期,手机号,身份证号,血型,地址,紧急联系人,紧急联系电话,风险等级,标签\n" +
                "P001,张三,男,1990-01-15,13800138000,110101199001150011,A,北京市朝阳区,李四,13900139000,低,";
        MockMultipartFile file = new MockMultipartFile(
                "file", "patients.csv", "text/csv", excelContent.getBytes(StandardCharsets.UTF_8));

        PatientImportRequest request = new PatientImportRequest();
        request.setFileType("csv");
        request.setSkipErrors(true);
        request.setUpdateExisting(false);
        request.setMatchField("idCard");

        when(patientRepository.findByIdCard(anyString())).thenReturn(Optional.empty());
        when(patientRepository.save(any(Patient.class))).thenAnswer(invocation -> {
            Patient p = invocation.getArgument(0);
            p.setId(1L);
            return p;
        });

        // When
        String taskId = importService.importAsync(file, request);

        // Then
        assertNotNull(taskId);
        assertFalse(taskId.isEmpty());
    }

    @Test
    @DisplayName("获取导入进度 - 存在的任务")
    void getImportProgress_ExistingTask() throws InterruptedException {
        // Given
        String csvContent = "患者编号,姓名\nP001,测试患者\n";
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.csv", "text/csv", csvContent.getBytes(StandardCharsets.UTF_8));

        PatientImportRequest request = new PatientImportRequest();
        request.setFileType("csv");
        request.setSkipErrors(true);
        request.setMatchField("idCard");

        when(patientRepository.findByIdCard(anyString())).thenReturn(Optional.empty());
        when(patientRepository.save(any(Patient.class))).thenAnswer(invocation -> {
            Patient p = invocation.getArgument(0);
            p.setId(1L);
            return p;
        });

        String taskId = importService.importAsync(file, request);

        // 等待异步处理
        Thread.sleep(500);

        // When
        PatientImportProgressDTO progress = importService.getImportProgress(taskId);

        // Then
        assertNotNull(progress);
        assertEquals(taskId, progress.getTaskId());
    }

    @Test
    @DisplayName("获取导入进度 - 不存在的任务")
    void getImportProgress_NonExistingTask() {
        // When
        PatientImportProgressDTO progress = importService.getImportProgress("non-existing-id");

        // Then
        assertNull(progress);
    }

    @Test
    @DisplayName("仅验证数据 - 验证手机号格式")
    void validateOnly_InvalidPhone() {
        // Given
        String csvContent = "患者编号,姓名,手机号\nP001,测试患者,invalid-phone\n";
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.csv", "text/csv", csvContent.getBytes(StandardCharsets.UTF_8));

        PatientImportRequest request = new PatientImportRequest();
        request.setFileType("csv");
        request.setSkipErrors(false);
        request.setMatchField("idCard");

        // When
        PatientImportProgressDTO result = importService.validateOnly(file, request);

        // Then
        assertNotNull(result);
        assertEquals("completed", result.getStatus());
        assertTrue(result.getFailed() > 0);
        assertFalse(result.getErrors().isEmpty());
    }

    @Test
    @DisplayName("获取导入模板URL")
    void getImportTemplateUrl() {
        // When
        String url = importService.getImportTemplateUrl();

        // Then
        assertNotNull(url);
        assertTrue(url.contains("template"));
    }
}
```

- [ ] **Step 2: 运行测试**

Run: `cd health-parent/health-user-center && mvn test -Dtest=PatientImportServiceTest -q`
Expected: Tests run: 5, Failures: 0, Errors: 0

- [ ] **Step 3: Commit**

```bash
git add health-parent/health-user-center/src/test/java/com/health/usercenter/management/service/patientimport/PatientImportServiceTest.java
git commit -m "test: add PatientImportService unit tests"
```

---

## Task 7: 创建 PatientController 测试

**Files:**
- Create: `health-parent/health-user-center/src/test/java/com/health/usercenter/management/controller/PatientControllerTest.java`

- [ ] **Step 1: 创建 Controller 测试类**

```java
package com.health.usercenter.management.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.usercenter.management.dto.patientimport.PatientImportProgressDTO;
import com.health.usercenter.management.dto.patientimport.PatientImportRequest;
import com.health.usercenter.management.service.PatientService;
import com.health.usercenter.management.service.patientimport.PatientImportService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 患者 Controller API 测试
 */
@WebMvcTest(controllers = PatientController.class,
    excludeAutoConfiguration = {
        org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration.class,
        org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration.class
    })
@ActiveProfiles("test")
@TestPropertySource(properties = {
    "spring.cloud.nacos.config.import-check.enabled=false",
    "spring.cloud.nacos.discovery.enabled=false",
    "spring.cloud.nacos.config.enabled=false",
    "spring.cloud.openfeign.enabled=false"
})
@DisplayName("患者 Controller API 测试")
class PatientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PatientService patientService;

    @MockBean
    private PatientImportService patientImportService;

    @Test
    @DisplayName("POST /management/patients/import - 导入患者成功")
    void importPatients_Success() throws Exception {
        // Given
        String csvContent = "患者编号,姓名,性别\nP001,测试患者,男\n";
        MockMultipartFile file = new MockMultipartFile(
                "file", "patients.csv", "text/csv", csvContent.getBytes(StandardCharsets.UTF_8));

        String taskId = "test-task-id-123";
        when(patientImportService.importAsync(any(), any(PatientImportRequest.class))).thenReturn(taskId);

        // When & Then
        mockMvc.perform(multipart("/management/patients/import")
                        .file(file)
                        .param("fileType", "csv")
                        .param("skipErrors", "true")
                        .param("updateExisting", "false")
                        .param("matchField", "idCard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(taskId));
    }

    @Test
    @DisplayName("GET /management/patients/import/progress/{taskId} - 获取导入进度")
    void getImportProgress_Success() throws Exception {
        // Given
        String taskId = "test-task-id-123";
        PatientImportProgressDTO progress = PatientImportProgressDTO.builder()
                .taskId(taskId)
                .status("completed")
                .total(10)
                .processed(10)
                .success(10)
                .failed(0)
                .percentage(100)
                .startTime(LocalDateTime.now().minusMinutes(1))
                .endTime(LocalDateTime.now())
                .errors(new ArrayList<>())
                .build();

        when(patientImportService.getImportProgress(taskId)).thenReturn(progress);

        // When & Then
        mockMvc.perform(get("/management/patients/import/progress/{taskId}", taskId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.taskId").value(taskId))
                .andExpect(jsonPath("$.data.status").value("completed"))
                .andExpect(jsonPath("$.data.percentage").value(100));
    }

    @Test
    @DisplayName("GET /management/patients/import/template - 获取导入模板")
    void getImportTemplate_Success() throws Exception {
        // Given
        String templateUrl = "/templates/patient_import_template.xlsx";
        when(patientImportService.getImportTemplateUrl()).thenReturn(templateUrl);

        // When & Then
        mockMvc.perform(get("/management/patients/import/template"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(templateUrl));
    }

    @Test
    @DisplayName("POST /management/patients/import/validate - 仅验证数据")
    void validateOnly_Success() throws Exception {
        // Given
        String csvContent = "患者编号,姓名,性别\nP001,测试患者,男\n";
        MockMultipartFile file = new MockMultipartFile(
                "file", "patients.csv", "text/csv", csvContent.getBytes(StandardCharsets.UTF_8));

        PatientImportProgressDTO validationResult = PatientImportProgressDTO.builder()
                .taskId("validation-task-id")
                .status("completed")
                .total(1)
                .processed(1)
                .success(1)
                .failed(0)
                .percentage(100)
                .startTime(LocalDateTime.now())
                .endTime(LocalDateTime.now())
                .errors(new ArrayList<>())
                .build();

        when(patientImportService.validateOnly(any(), any(PatientImportRequest.class))).thenReturn(validationResult);

        // When & Then
        mockMvc.perform(multipart("/management/patients/import/validate")
                        .file(file)
                        .param("fileType", "csv")
                        .param("matchField", "idCard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.status").value("completed"));
    }
}
```

- [ ] **Step 2: 运行测试**

Run: `cd health-parent/health-user-center && mvn test -Dtest=PatientControllerTest -q`
Expected: Tests run: 4, Failures: 0, Errors: 0

- [ ] **Step 3: Commit**

```bash
git add health-parent/health-user-center/src/test/java/com/health/usercenter/management/controller/PatientControllerTest.java
git commit -m "test: add PatientController API tests"
```

---

## Task 8: 创建测试数据文件

**Files:**
- Create: `health-parent/health-user-center/src/test/resources/test-data/patients.csv`

- [ ] **Step 1: 创建 CSV 测试数据文件**

```csv
患者编号,姓名,性别,出生日期,手机号,身份证号,血型,地址,紧急联系人,紧急联系电话,风险等级,标签
P20240001,张三,男,1985-03-15,13800138001,110101198503150011,A,北京市朝阳区建国路88号,张父,13900139001,低,高血压;糖尿病
P20240002,李四,女,1990-07-22,13800138002,110101199007220022,B,北京市海淀区中关村大街1号,李母,13900139002,中,冠心病
P20240003,王五,男,1978-11-08,13800138003,110101197811080033,O,北京市西城区金融街10号,王妻,13900139003,高,脑卒中
P20240004,赵六,女,1995-01-30,13800138004,110101199501300044,AB,北京市东城区王府井大街5号,赵兄,13900139004,低,
P20240005,钱七,男,1982-06-18,13800138005,110101198206180055,A,北京市丰台区南三环西路16号,钱姐,13900139005,中,慢性肾病
```

- [ ] **Step 2: Commit**

```bash
git add health-parent/health-user-center/src/test/resources/test-data/
git commit -m "test: add test data files for patient import"
```

---

## Task 9: 创建测试数据导入 SQL 脚本

**Files:**
- Create: `database/test/test-data-import.sql`

- [ ] **Step 1: 创建测试数据导入脚本**

```sql
-- =============================================
-- 测试数据导入脚本
-- 用于集成测试和开发环境
-- =============================================

-- 清理现有测试数据（按依赖顺序删除）
DELETE FROM patient_tags WHERE patient_id IN (SELECT id FROM patients WHERE patient_no LIKE 'TEST%');
DELETE FROM chronic_disease_records WHERE patient_id IN (SELECT id FROM patients WHERE patient_no LIKE 'TEST%');
DELETE FROM follow_up_records WHERE patient_id IN (SELECT id FROM patients WHERE patient_no LIKE 'TEST%');
DELETE FROM health_exam WHERE patient_id IN (SELECT id FROM patients WHERE patient_no LIKE 'TEST%');
DELETE FROM empi_master WHERE patient_id IN (SELECT id FROM patients WHERE patient_no LIKE 'TEST%');
DELETE FROM patients WHERE patient_no LIKE 'TEST%';

-- 插入测试患者数据
INSERT INTO patients (patient_no, name, id_card, gender, birth_date, phone, address, blood_type, emergency_contact_name, emergency_contact_phone, status, risk_level, created_at, updated_at) VALUES
('TEST001', '测试患者01', '110101199001010001', '男', '1990-01-01', '13800000001', '北京市朝阳区测试路1号', 'A', '测试联系人01', '13900000001', 'active', 'low', NOW(), NOW()),
('TEST002', '测试患者02', '110101199002020002', '女', '1990-02-02', '13800000002', '北京市海淀区测试路2号', 'B', '测试联系人02', '13900000002', 'active', 'medium', NOW(), NOW()),
('TEST003', '测试患者03', '110101199003030003', '男', '1990-03-03', '13800000003', '北京市西城区测试路3号', 'O', '测试联系人03', '13900000003', 'active', 'high', NOW(), NOW()),
('TEST004', '测试患者04', '110101199004040004', '女', '1990-04-04', '13800000004', '北京市东城区测试路4号', 'AB', '测试联系人04', '13900000004', 'active', 'low', NOW(), NOW()),
('TEST005', '测试患者05', '110101199005050005', '男', '1990-05-05', '13800000005', '北京市丰台区测试路5号', 'A', '测试联系人05', '13900000005', 'active', 'critical', NOW(), NOW());

-- 创建 EMPI 主索引
INSERT INTO empi_master (patient_id, empi_id, created_at, updated_at)
SELECT id, 'EMPI' || patient_no, NOW(), NOW()
FROM patients
WHERE patient_no LIKE 'TEST%';

-- 验证数据
SELECT '===== 测试数据导入完成 =====' AS summary;
SELECT COUNT(*) AS patient_count FROM patients WHERE patient_no LIKE 'TEST%';
SELECT COUNT(*) AS empi_count FROM empi_master WHERE patient_id IN (SELECT id FROM patients WHERE patient_no LIKE 'TEST%');
```

- [ ] **Step 2: Commit**

```bash
git add database/test/test-data-import.sql
git commit -m "test: add test data import SQL script"
```

---

## Task 10: 运行完整测试套件

**Files:**
- None (验证任务)

- [ ] **Step 1: 运行所有测试**

Run: `cd health-parent/health-user-center && mvn test -q`
Expected: BUILD SUCCESS, all tests pass

- [ ] **Step 2: 生成测试报告**

Run: `cd health-parent/health-user-center && mvn surefire-report:report -q`
Expected: 生成 target/site/surefire-report.html

- [ ] **Step 3: 验证测试覆盖率（可选）**

Run: `cd health-parent/health-user-center && mvn jacoco:report -q`
Expected: 生成 target/site/jacoco/index.html

---

## 验证清单

- [ ] 所有测试通过 (`mvn test`)
- [ ] 代码编译无错误 (`mvn compile`)
- [ ] PatientImportServiceImpl 中的 Bug 已修复
- [ ] PatientExcelRow.toEntity() 方法可用
- [ ] 测试配置文件正确设置
- [ ] 测试数据文件可读取
- [ ] SQL 导入脚本可执行

---

## 执行后清理

完成所有任务后，运行以下命令确保项目状态正确：

```bash
# 运行完整构建
cd health-parent && mvn clean install -DskipTests=false

# 检查代码风格（如果配置了）
mvn checkstyle:check

# 生成最终测试报告
cd health-user-center && mvn surefire-report:report
```
