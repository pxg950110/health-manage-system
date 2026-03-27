# 组件后台数据库管理 实施计划

> ⚠️ **已废弃 - DEPRECATED**
>
> **废弃日期**: 2026-03-28
> **废弃原因**: 历史任务清理
> **状态**: 此计划已停止执行，不再维护
>
> ---

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 将专病组件配置存储到数据库，实现动态加载和管理，替代前端硬编码的组件注册机制。

**Architecture:**
1. 后端创建组件库实体(ComponentLibrary)，存储组件的元数据和配置
2. 前端在应用初始化时从API加载组件配置，动态注册到组件系统
3. 支持组件的增删改查和状态管理

**Tech Stack:** Spring Boot JPA, Vue 3, TypeScript, Element Plus

---

## 文件结构

### 后端（新建）
- `health-parent/health-data-center/src/main/java/com/health/datacenter/component/`
  - `entity/ComponentLibrary.java` - 组件库实体
  - `repository/ComponentLibraryRepository.java` - 数据访问层
  - `service/ComponentLibraryService.java` - 业务逻辑层
  - `controller/ComponentLibraryController.java` - REST API控制器
  - `dto/ComponentLibraryDTO.java` - 数据传输对象

### 后端（修改）
- `health-parent/health-data-center/src/main/java/com/health/datacenter/component/dto/CreateComponentRequest.java` - 创建请求
- `health-parent/health-data-center/src/main/java/com/health/datacenter/component/dto/UpdateComponentRequest.java` - 更新请求

### 前端（修改）
- `frontend/web-admin/src/components/specialized/index.ts` - 修改为动态加载
- `frontend/web-admin/src/components/specialized/register.ts` - 添加远程注册功能

### 前端（新建）
- `frontend/web-admin/src/api/component-library.ts` - 组件库API
- `frontend/web-admin/src/types/component-library.ts` - 类型定义

### 数据库
- `health-parent/database/migrations/V1.0.0__create_component_library.sql` - 建表脚本

---

## Task 1: 创建数据库表结构

**Files:**
- Create: `health-parent/database/migrations/V1.0.0__create_component_library.sql`

- [ ] **Step 1: 编写建表SQL脚本**

```sql
-- 组件库表
CREATE TABLE IF NOT EXISTS component_library (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    component_code VARCHAR(100) NOT NULL UNIQUE COMMENT '组件唯一标识',
    component_name VARCHAR(200) NOT NULL COMMENT '组件显示名称',
    component_type ENUM('common', 'specialized', 'composite') NOT NULL DEFAULT 'specialized' COMMENT '组件类型',

    -- 组件路径（用于动态加载）
    component_path VARCHAR(500) COMMENT '组件文件路径',

    -- 适用疾病
    disease_codes JSON COMMENT '适用疾病代码列表',

    -- 显示配置
    icon VARCHAR(100) COMMENT '图标名称',
    description TEXT COMMENT '组件描述',
    sort_order INT DEFAULT 0 COMMENT '排序权重',

    -- 属性配置
    props_schema JSON COMMENT '组件属性配置模式',
    default_props JSON COMMENT '默认属性值',

    -- 状态管理
    status ENUM('draft', 'published', 'archived') NOT NULL DEFAULT 'published' COMMENT '状态',
    version VARCHAR(20) DEFAULT '1.0.0' COMMENT '版本号',

    -- 审计字段
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',

    INDEX idx_component_type (component_type),
    INDEX idx_status (status),
    INDEX idx_sort_order (sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='组件库配置表';

-- 插入初始数据
INSERT INTO component_library (component_code, component_name, component_type, component_path, disease_codes, icon, description, sort_order, status) VALUES
-- 通用组件
('patient-summary', '患者基本信息', 'common', '@/components/specialized/Common/PatientSummary.vue', '[]', 'User', '显示患者的基本信息和健康指标概览', 1, 'published'),

-- 高血压专病组件
('blood-pressure-monitor', '血压监测', 'specialized', '@/components/specialized/Specialized/Hypertension/BloodPressureMonitor.vue', '["HYPERTENSION"]', 'Odometer', '定期监测血压，守护心血管健康', 1, 'published'),
('blood-pressure-chart', '血压趋势图表', 'specialized', '@/components/specialized/Specialized/Hypertension/BloodPressureChart.vue', '["HYPERTENSION"]', 'TrendCharts', '血压变化趋势可视化分析', 2, 'published'),
('cardiovascular-risk', '心血管风险评估', 'specialized', '@/components/specialized/Hypertension/CardiovascularRisk.vue', '["HYPERTENSION"]', 'Warning', '评估心血管疾病风险等级', 3, 'published'),
('antihypertensive-plan', '降压方案', 'specialized', '@/components/specialized/Hypertension/AntihypertensivePlan.vue', '["HYPERTENSION"]', 'Document', '个性化降压治疗方案', 4, 'published'),

-- 糖尿病专病组件
('diabetes-monitor', '糖尿病血糖监测', 'specialized', '@/components/specialized/Specialized/DiabetesMonitor.vue', '["DIABETES"]', 'TrendCharts', '监测糖尿病患者的血糖水平、记录历史数据和趋势分析', 1, 'published'),
('blood-glucose-monitor', '血糖监测', 'specialized', '@/components/specialized/Specialized/Diabetes/BloodGlucoseMonitor.vue', '["DIABETES"]', 'Odometer', '血糖数据录入和监测', 2, 'published'),
('glucose-chart', '血糖趋势图表', 'specialized', '@/components/specialized/Specialized/Diabetes/GlucoseChart.vue', '["DIABETES"]', 'DataLine', '血糖变化趋势可视化分析', 3, 'published'),
('complication-screening', '并发症筛查', 'specialized', '@/components/specialized/Specialized/Diabetes/ComplicationScreening.vue', '["DIABETES"]', 'Search', '糖尿病并发症筛查和预防', 4, 'published'),
('diet-exercise-plan', '饮食运动计划', 'specialized', '@/components/specialized/Specialized/Diabetes/DietExercisePlan.vue', '["DIABETES"]', 'Calendar', '个性化饮食和运动方案', 5, 'published'),

-- 冠心病专病组件
('ecg-monitor', '心电图监测', 'specialized', '@/components/specialized/Specialized/CHD/ECGMonitor.vue', '["CHD"]', 'Monitor', '心电图数据监测和分析', 1, 'published'),
('ecg-chart', '心电图趋势图表', 'specialized', '@/components/specialized/Specialized/CHD/ECGChart.vue', '["CHD"]', 'TrendCharts', '心电图变化趋势分析', 2, 'published'),
('angina-assessment', '心绞痛评估', 'specialized', '@/components/specialized/Specialized/CHD/AnginaAssessment.vue', '["CHD"]', 'Warning', '心绞痛症状评估和分级', 3, 'published'),
('pci-records', 'PCI手术记录', 'specialized', '@/components/specialized/Specialized/CHD/PCIRecords.vue', '["CHD"]', 'Document', '经皮冠状动脉介入治疗记录', 4, 'published'),

-- 脑梗死专病组件
('neurological-assessment', '神经功能评估', 'specialized', '@/components/specialized/Specialized/Stroke/NeurologicalAssessment.vue', '["STROKE"]', 'Cpu', 'NIHSS、mRS、Barthel等神经功能评估', 1, 'published'),

-- 慢阻肺专病组件
('lung-function-monitor', '肺功能监测', 'specialized', '@/components/specialized/Specialized/COPD/LungFunctionMonitor.vue', '["COPD"]', 'DataAnalysis', 'FEV1、FVC等肺功能指标监测', 1, 'published'),

-- 组合组件
('disease-overview', '疾病综合概览', 'composite', '@/components/specialized/Composite/DiseaseOverview.vue', '[]', 'DataAnalysis', '综合展示疾病控制情况、风险提示和行动建议', 2, 'published');
```

- [ ] **Step 2: 执行SQL脚本**

Run: 在MySQL客户端执行上述SQL
Expected: 表创建成功，初始数据插入成功

- [ ] **Step 3: 验证表结构**

Run: `SELECT COUNT(*) FROM component_library;`
Expected: 返回 17 条记录

---

## Task 2: 创建后端实体类

**Files:**
- Create: `health-parent/health-data-center/src/main/java/com/health/datacenter/component/entity/ComponentLibrary.java`

- [ ] **Step 1: 创建实体类**

```java
package com.health.datacenter.component.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 组件库配置实体
 */
@Data
@Entity
@Table(name = "component_library")
public class ComponentLibrary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "component_code", unique = true, nullable = false, length = 100)
    private String componentCode;

    @Column(name = "component_name", nullable = false, length = 200)
    private String componentName;

    @Enumerated(EnumType.STRING)
    @Column(name = "component_type", nullable = false, length = 20)
    private ComponentType componentType;

    @Column(name = "component_path", length = 500)
    private String componentPath;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "disease_codes", columnDefinition = "JSON")
    private List<String> diseaseCodes;

    @Column(length = 100)
    private String icon;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "sort_order")
    private Integer sortOrder;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "props_schema", columnDefinition = "JSON")
    private List<PropsSchemaItem> propsSchema;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "default_props", columnDefinition = "JSON")
    private Map<String, Object> defaultProps;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ComponentStatus status = ComponentStatus.PUBLISHED;

    @Column(length = 20)
    private String version = "1.0.0";

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "created_by", length = 50)
    private String createdBy;

    @Column(name = "updated_by", length = 50)
    private String updatedBy;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (sortOrder == null) sortOrder = 0;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // 组件类型枚举
    public enum ComponentType {
        COMMON, SPECIALIZED, COMPOSITE
    }

    // 组件状态枚举
    public enum ComponentStatus {
        DRAFT, PUBLISHED, ARCHIVED
    }

    // 属性配置项
    @Data
    public static class PropsSchemaItem {
        private String name;
        private String type;
        private String label;
        private Object defaultValue;
        private Map<String, Object> validation;
        private List<String> options;
    }
}
```

- [ ] **Step 2: 验证编译**

Run: `cd health-parent && mvn compile -pl health-data-center -q`
Expected: BUILD SUCCESS

- [ ] **Step 3: Commit**

```bash
git add health-parent/health-data-center/src/main/java/com/health/datacenter/component/entity/ComponentLibrary.java
git commit -m "feat(component): add ComponentLibrary entity

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## Task 3: 创建数据访问层

**Files:**
- Create: `health-parent/health-data-center/src/main/java/com/health/datacenter/component/repository/ComponentLibraryRepository.java`

- [ ] **Step 1: 创建Repository接口**

```java
package com.health.datacenter.component.repository;

import com.health.datacenter.component.entity.ComponentLibrary;
import com.health.datacenter.component.entity.ComponentLibrary.ComponentStatus;
import com.health.datacenter.component.entity.ComponentLibrary.ComponentType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ComponentLibraryRepository extends JpaRepository<ComponentLibrary, Long> {

    Optional<ComponentLibrary> findByComponentCode(String componentCode);

    List<ComponentLibrary> findByStatus(ComponentStatus status);

    List<ComponentLibrary> findByComponentType(ComponentType componentType);

    List<ComponentLibrary> findByStatusOrderBySortOrderAsc(ComponentStatus status);

    @Query("SELECT c FROM ComponentLibrary c WHERE :diseaseCode MEMBER OF c.diseaseCodes AND c.status = :status ORDER BY c.sortOrder ASC")
    List<ComponentLibrary> findByDiseaseCodeAndStatus(@Param("diseaseCode") String diseaseCode, @Param("status") ComponentStatus status);

    @Query("SELECT c FROM ComponentLibrary c WHERE (c.diseaseCodes IS NULL OR c.diseaseCodes IS EMPTY OR :diseaseCode MEMBER OF c.diseaseCodes) AND c.status = :status ORDER BY c.sortOrder ASC")
    List<ComponentLibrary> findAvailableForDisease(@Param("diseaseCode") String diseaseCode, @Param("status") ComponentStatus status);

    @Query("SELECT DISTINCT c.componentType FROM ComponentLibrary c WHERE c.status = 'PUBLISHED'")
    List<ComponentType> findAllPublishedTypes();

    Page<ComponentLibrary> findByStatusAndComponentType(ComponentStatus status, ComponentType componentType, Pageable pageable);

    boolean existsByComponentCode(String componentCode);
}
```

- [ ] **Step 2: 验证编译**

Run: `cd health-parent && mvn compile -pl health-data-center -q`
Expected: BUILD SUCCESS

- [ ] **Step 3: Commit**

```bash
git add health-parent/health-data-center/src/main/java/com/health/datacenter/component/repository/ComponentLibraryRepository.java
git commit -m "feat(component): add ComponentLibraryRepository

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## Task 4: 创建DTO类

**Files:**
- Create: `health-parent/health-data-center/src/main/java/com/health/datacenter/component/dto/ComponentLibraryDTO.java`
- Create: `health-parent/health-data-center/src/main/java/com/health/datacenter/component/dto/CreateComponentRequest.java`
- Create: `health-parent/health-data-center/src/main/java/com/health/datacenter/component/dto/UpdateComponentRequest.java`

- [ ] **Step 1: 创建ComponentLibraryDTO**

```java
package com.health.datacenter.component.dto;

import com.health.datacenter.component.entity.ComponentLibrary.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
public class ComponentLibraryDTO {
    private Long id;
    private String componentCode;
    private String componentName;
    private ComponentType componentType;
    private String componentPath;
    private List<String> diseaseCodes;
    private String icon;
    private String description;
    private Integer sortOrder;
    private List<PropsSchemaItem> propsSchema;
    private Map<String, Object> defaultProps;
    private ComponentStatus status;
    private String version;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

- [ ] **Step 2: 创建CreateComponentRequest**

```java
package com.health.datacenter.component.dto;

import com.health.datacenter.component.entity.ComponentLibrary.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class CreateComponentRequest {
    @NotBlank(message = "组件代码不能为空")
    private String componentCode;

    @NotBlank(message = "组件名称不能为空")
    private String componentName;

    @NotNull(message = "组件类型不能为空")
    private ComponentType componentType;

    private String componentPath;
    private List<String> diseaseCodes;
    private String icon;
    private String description;
    private Integer sortOrder;
    private List<PropsSchemaItem> propsSchema;
    private Map<String, Object> defaultProps;
}
```

- [ ] **Step 3: 创建UpdateComponentRequest**

```java
package com.health.datacenter.component.dto;

import com.health.datacenter.component.entity.ComponentLibrary.*;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class UpdateComponentRequest {
    private String componentName;
    private ComponentType componentType;
    private String componentPath;
    private List<String> diseaseCodes;
    private String icon;
    private String description;
    private Integer sortOrder;
    private List<PropsSchemaItem> propsSchema;
    private Map<String, Object> defaultProps;
    private ComponentStatus status;
}
```

- [ ] **Step 4: 验证编译**

Run: `cd health-parent && mvn compile -pl health-data-center -q`
Expected: BUILD SUCCESS

- [ ] **Step 5: Commit**

```bash
git add health-parent/health-data-center/src/main/java/com/health/datacenter/component/dto/
git commit -m "feat(component): add ComponentLibrary DTOs

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## Task 5: 创建Service层

**Files:**
- Create: `health-parent/health-data-center/src/main/java/com/health/datacenter/component/service/ComponentLibraryService.java`

- [ ] **Step 1: 创建Service类**

```java
package com.health.datacenter.component.service;

import com.health.datacenter.component.dto.ComponentLibraryDTO;
import com.health.datacenter.component.dto.CreateComponentRequest;
import com.health.datacenter.component.dto.UpdateComponentRequest;
import com.health.datacenter.component.entity.ComponentLibrary;
import com.health.datacenter.component.entity.ComponentLibrary.ComponentStatus;
import com.health.datacenter.component.entity.ComponentLibrary.ComponentType;
import com.health.datacenter.component.repository.ComponentLibraryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ComponentLibraryService {

    private final ComponentLibraryRepository repository;

    // 获取所有已发布的组件
    public List<ComponentLibraryDTO> getAllPublished() {
        return repository.findByStatusOrderBySortOrderAsc(ComponentStatus.PUBLISHED)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // 根据疾病代码获取可用组件
    public List<ComponentLibraryDTO> getComponentsForDisease(String diseaseCode) {
        return repository.findAvailableForDisease(diseaseCode, ComponentStatus.PUBLISHED)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // 根据类型获取组件
    public List<ComponentLibraryDTO> getByType(ComponentType type) {
        return repository.findByComponentType(type)
                .stream()
                .filter(c -> c.getStatus() == ComponentStatus.PUBLISHED)
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // 分页查询
    public Page<ComponentLibraryDTO> search(int page, int size, ComponentType type, ComponentStatus status) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("sortOrder").ascending());
        Page<ComponentLibrary> result;

        if (type != null && status != null) {
            result = repository.findByStatusAndComponentType(status, type, pageRequest);
        } else if (status != null) {
            result = repository.findByStatus(status, pageRequest);
        } else {
            result = repository.findAll(pageRequest);
        }

        return result.map(this::toDTO);
    }

    // 根据ID获取详情
    public ComponentLibraryDTO getById(Long id) {
        return repository.findById(id)
                .map(this::toDTO)
                .orElseThrow(() -> new RuntimeException("组件不存在: " + id));
    }

    // 根据代码获取详情
    public ComponentLibraryDTO getByCode(String code) {
        return repository.findByComponentCode(code)
                .map(this::toDTO)
                .orElseThrow(() -> new RuntimeException("组件不存在: " + code));
    }

    // 创建组件
    @Transactional
    public ComponentLibraryDTO create(CreateComponentRequest request) {
        if (repository.existsByComponentCode(request.getComponentCode())) {
            throw new RuntimeException("组件代码已存在: " + request.getComponentCode());
        }

        ComponentLibrary entity = new ComponentLibrary();
        entity.setComponentCode(request.getComponentCode());
        entity.setComponentName(request.getComponentName());
        entity.setComponentType(request.getComponentType());
        entity.setComponentPath(request.getComponentPath());
        entity.setDiseaseCodes(request.getDiseaseCodes());
        entity.setIcon(request.getIcon());
        entity.setDescription(request.getDescription());
        entity.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0);
        entity.setPropsSchema(request.getPropsSchema());
        entity.setDefaultProps(request.getDefaultProps());
        entity.setStatus(ComponentStatus.PUBLISHED);

        return toDTO(repository.save(entity));
    }

    // 更新组件
    @Transactional
    public ComponentLibraryDTO update(Long id, UpdateComponentRequest request) {
        ComponentLibrary entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("组件不存在: " + id));

        if (request.getComponentName() != null) {
            entity.setComponentName(request.getComponentName());
        }
        if (request.getComponentType() != null) {
            entity.setComponentType(request.getComponentType());
        }
        if (request.getComponentPath() != null) {
            entity.setComponentPath(request.getComponentPath());
        }
        if (request.getDiseaseCodes() != null) {
            entity.setDiseaseCodes(request.getDiseaseCodes());
        }
        if (request.getIcon() != null) {
            entity.setIcon(request.getIcon());
        }
        if (request.getDescription() != null) {
            entity.setDescription(request.getDescription());
        }
        if (request.getSortOrder() != null) {
            entity.setSortOrder(request.getSortOrder());
        }
        if (request.getPropsSchema() != null) {
            entity.setPropsSchema(request.getPropsSchema());
        }
        if (request.getDefaultProps() != null) {
            entity.setDefaultProps(request.getDefaultProps());
        }
        if (request.getStatus() != null) {
            entity.setStatus(request.getStatus());
        }

        return toDTO(repository.save(entity));
    }

    // 删除组件
    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("组件不存在: " + id);
        }
        repository.deleteById(id);
    }

    // 更新状态
    @Transactional
    public ComponentLibraryDTO updateStatus(Long id, ComponentStatus status) {
        ComponentLibrary entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("组件不存在: " + id));
        entity.setStatus(status);
        return toDTO(repository.save(entity));
    }

    // 获取统计信息
    public ComponentStats getStats() {
        List<ComponentLibrary> all = repository.findAll();
        ComponentStats stats = new ComponentStats();
        stats.setTotal((long) all.size());
        stats.setCommon(all.stream().filter(c -> c.getComponentType() == ComponentType.COMMON).count());
        stats.setSpecialized(all.stream().filter(c -> c.getComponentType() == ComponentType.SPECIALIZED).count());
        stats.setComposite(all.stream().filter(c -> c.getComponentType() == ComponentType.COMPOSITE).count());
        stats.setPublished(all.stream().filter(c -> c.getStatus() == ComponentStatus.PUBLISHED).count());
        return stats;
    }

    // 转换为DTO
    private ComponentLibraryDTO toDTO(ComponentLibrary entity) {
        ComponentLibraryDTO dto = new ComponentLibraryDTO();
        dto.setId(entity.getId());
        dto.setComponentCode(entity.getComponentCode());
        dto.setComponentName(entity.getComponentName());
        dto.setComponentType(entity.getComponentType());
        dto.setComponentPath(entity.getComponentPath());
        dto.setDiseaseCodes(entity.getDiseaseCodes());
        dto.setIcon(entity.getIcon());
        dto.setDescription(entity.getDescription());
        dto.setSortOrder(entity.getSortOrder());
        dto.setPropsSchema(entity.getPropsSchema());
        dto.setDefaultProps(entity.getDefaultProps());
        dto.setStatus(entity.getStatus());
        dto.setVersion(entity.getVersion());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        return dto;
    }

    @lombok.Data
    public static class ComponentStats {
        private Long total;
        private Long common;
        private Long specialized;
        private Long composite;
        private Long published;
    }
}
```

- [ ] **Step 2: 验证编译**

Run: `cd health-parent && mvn compile -pl health-data-center -q`
Expected: BUILD SUCCESS

- [ ] **Step 3: Commit**

```bash
git add health-parent/health-data-center/src/main/java/com/health/datacenter/component/service/ComponentLibraryService.java
git commit -m "feat(component): add ComponentLibraryService

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## Task 6: 创建Controller

**Files:**
- Create: `health-parent/health-data-center/src/main/java/com/health/datacenter/component/controller/ComponentLibraryController.java`

- [ ] **Step 1: 创建Controller类**

```java
package com.health.datacenter.component.controller;

import com.health.common.dto.Result;
import com.health.datacenter.component.dto.ComponentLibraryDTO;
import com.health.datacenter.component.dto.CreateComponentRequest;
import com.health.datacenter.component.dto.UpdateComponentRequest;
import com.health.datacenter.component.entity.ComponentLibrary.ComponentStatus;
import com.health.datacenter.component.entity.ComponentLibrary.ComponentType;
import com.health.datacenter.component.service.ComponentLibraryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "组件库管理", description = "组件库配置管理接口")
@RestController
@RequestMapping("/chronic-disease-config/component-library")
@RequiredArgsConstructor
public class ComponentLibraryController {

    private final ComponentLibraryService service;

    @Operation(summary = "获取所有已发布组件", description = "前端初始化时调用，获取所有可用的组件配置")
    @GetMapping("/published")
    public Result<List<ComponentLibraryDTO>> getAllPublished() {
        return Result.success(service.getAllPublished());
    }

    @Operation(summary = "根据疾病获取组件", description = "获取适用于指定疾病的所有组件")
    @GetMapping("/disease/{diseaseCode}")
    public Result<List<ComponentLibraryDTO>> getByDisease(
            @Parameter(description = "疾病代码") @PathVariable String diseaseCode) {
        return Result.success(service.getComponentsForDisease(diseaseCode));
    }

    @Operation(summary = "根据类型获取组件", description = "获取指定类型的所有组件")
    @GetMapping("/type/{type}")
    public Result<List<ComponentLibraryDTO>> getByType(
            @Parameter(description = "组件类型") @PathVariable ComponentType type) {
        return Result.success(service.getByType(type));
    }

    @Operation(summary = "分页查询组件", description = "支持按类型和状态筛选")
    @GetMapping("/search")
    public Result<Page<ComponentLibraryDTO>> search(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "组件类型") @RequestParam(required = false) ComponentType type,
            @Parameter(description = "状态") @RequestParam(required = false) ComponentStatus status) {
        return Result.success(service.search(page, size, type, status));
    }

    @Operation(summary = "获取组件详情", description = "根据ID获取组件详情")
    @GetMapping("/{id}")
    public Result<ComponentLibraryDTO> getById(
            @Parameter(description = "组件ID") @PathVariable Long id) {
        return Result.success(service.getById(id));
    }

    @Operation(summary = "根据代码获取组件", description = "根据组件代码获取详情")
    @GetMapping("/code/{code}")
    public Result<ComponentLibraryDTO> getByCode(
            @Parameter(description = "组件代码") @PathVariable String code) {
        return Result.success(service.getByCode(code));
    }

    @Operation(summary = "创建组件", description = "创建新的组件配置")
    @PostMapping
    public Result<ComponentLibraryDTO> create(@Valid @RequestBody CreateComponentRequest request) {
        return Result.success(service.create(request));
    }

    @Operation(summary = "更新组件", description = "更新组件配置信息")
    @PutMapping("/{id}")
    public Result<ComponentLibraryDTO> update(
            @Parameter(description = "组件ID") @PathVariable Long id,
            @RequestBody UpdateComponentRequest request) {
        return Result.success(service.update(id, request));
    }

    @Operation(summary = "删除组件", description = "删除指定的组件配置")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @Parameter(description = "组件ID") @PathVariable Long id) {
        service.delete(id);
        return Result.success();
    }

    @Operation(summary = "更新组件状态", description = "更新组件的发布状态")
    @PatchMapping("/{id}/status")
    public Result<ComponentLibraryDTO> updateStatus(
            @Parameter(description = "组件ID") @PathVariable Long id,
            @Parameter(description = "状态") @RequestParam ComponentStatus status) {
        return Result.success(service.updateStatus(id, status));
    }

    @Operation(summary = "获取统计信息", description = "获取组件库统计数据")
    @GetMapping("/statistics")
    public Result<ComponentLibraryService.ComponentStats> getStatistics() {
        return Result.success(service.getStats());
    }
}
```

- [ ] **Step 2: 验证编译**

Run: `cd health-parent && mvn compile -pl health-data-center -q`
Expected: BUILD SUCCESS

- [ ] **Step 3: Commit**

```bash
git add health-parent/health-data-center/src/main/java/com/health/datacenter/component/controller/ComponentLibraryController.java
git commit -m "feat(component): add ComponentLibraryController

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## Task 7: 创建前端类型定义

**Files:**
- Create: `frontend/web-admin/src/types/component-library.ts`

- [ ] **Step 1: 创建类型定义文件**

```typescript
/**
 * 组件库类型定义
 */

/** 组件类型 */
export type ComponentType = 'common' | 'specialized' | 'composite'

/** 组件状态 */
export type ComponentStatus = 'draft' | 'published' | 'archived'

/** 属性配置项 */
export interface PropsSchemaItem {
  name: string
  type: 'string' | 'number' | 'boolean' | 'select'
  label: string
  defaultValue?: any
  validation?: {
    min?: number
    max?: number
    required?: boolean
  }
  options?: string[]
}

/** 组件库配置 */
export interface ComponentLibrary {
  id: number
  componentCode: string
  componentName: string
  componentType: ComponentType
  componentPath: string
  diseaseCodes: string[]
  icon: string
  description: string
  sortOrder: number
  propsSchema: PropsSchemaItem[]
  defaultProps: Record<string, any>
  status: ComponentStatus
  version: string
  createdAt: string
  updatedAt: string
}

/** 创建组件请求 */
export interface CreateComponentRequest {
  componentCode: string
  componentName: string
  componentType: ComponentType
  componentPath?: string
  diseaseCodes?: string[]
  icon?: string
  description?: string
  sortOrder?: number
  propsSchema?: PropsSchemaItem[]
  defaultProps?: Record<string, any>
}

/** 更新组件请求 */
export interface UpdateComponentRequest {
  componentName?: string
  componentType?: ComponentType
  componentPath?: string
  diseaseCodes?: string[]
  icon?: string
  description?: string
  sortOrder?: number
  propsSchema?: PropsSchemaItem[]
  defaultProps?: Record<string, any>
  status?: ComponentStatus
}

/** 组件统计 */
export interface ComponentStats {
  total: number
  common: number
  specialized: number
  composite: number
  published: number
}
```

- [ ] **Step 2: 验证文件创建**

Run: `ls -la frontend/web-admin/src/types/component-library.ts`
Expected: 文件存在

- [ ] **Step 3: Commit**

```bash
git add frontend/web-admin/src/types/component-library.ts
git commit -m "feat(frontend): add component-library types

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## Task 8: 创建前端API

**Files:**
- Create: `frontend/web-admin/src/api/component-library-api.ts`

- [ ] **Step 1: 创建API文件**

```typescript
/**
 * 组件库管理 API
 */

import request from '@/utils/request'
import type {
  ComponentLibrary,
  CreateComponentRequest,
  UpdateComponentRequest,
  ComponentStats,
  ComponentType,
  ComponentStatus
} from '@/types/component-library'

const BASE_URL = '/chronic-disease-config/component-library'

/**
 * 获取所有已发布组件
 * 前端初始化时调用，获取所有可用的组件配置
 */
export function getPublishedComponents() {
  return request<ComponentLibrary[]>({
    url: `${BASE_URL}/published`,
    method: 'GET'
  })
}

/**
 * 根据疾病代码获取可用组件
 */
export function getComponentsByDisease(diseaseCode: string) {
  return request<ComponentLibrary[]>({
    url: `${BASE_URL}/disease/${diseaseCode}`,
    method: 'GET'
  })
}

/**
 * 根据类型获取组件
 */
export function getComponentsByType(type: ComponentType) {
  return request<ComponentLibrary[]>({
    url: `${BASE_URL}/type/${type}`,
    method: 'GET'
  })
}

/**
 * 分页查询组件
 */
export function searchComponents(params: {
  page?: number
  size?: number
  type?: ComponentType
  status?: ComponentStatus
}) {
  return request<{
    content: ComponentLibrary[]
    totalElements: number
    totalPages: number
    number: number
  }>({
    url: `${BASE_URL}/search`,
    method: 'GET',
    params
  })
}

/**
 * 获取组件详情
 */
export function getComponentById(id: number) {
  return request<ComponentLibrary>({
    url: `${BASE_URL}/${id}`,
    method: 'GET'
  })
}

/**
 * 根据代码获取组件
 */
export function getComponentByCode(code: string) {
  return request<ComponentLibrary>({
    url: `${BASE_URL}/code/${code}`,
    method: 'GET'
  })
}

/**
 * 创建组件
 */
export function createComponent(data: CreateComponentRequest) {
  return request<ComponentLibrary>({
    url: BASE_URL,
    method: 'POST',
    data
  })
}

/**
 * 更新组件
 */
export function updateComponent(id: number, data: UpdateComponentRequest) {
  return request<ComponentLibrary>({
    url: `${BASE_URL}/${id}`,
    method: 'PUT',
    data
  })
}

/**
 * 删除组件
 */
export function deleteComponent(id: number) {
  return request<void>({
    url: `${BASE_URL}/${id}`,
    method: 'DELETE'
  })
}

/**
 * 更新组件状态
 */
export function updateComponentStatus(id: number, status: ComponentStatus) {
  return request<ComponentLibrary>({
    url: `${BASE_URL}/${id}/status`,
    method: 'PATCH',
    params: { status }
  })
}

/**
 * 获取统计信息
 */
export function getComponentStats() {
  return request<ComponentStats>({
    url: `${BASE_URL}/statistics`,
    method: 'GET'
  })
}

export default {
  getPublishedComponents,
  getComponentsByDisease,
  getComponentsByType,
  searchComponents,
  getComponentById,
  getComponentByCode,
  createComponent,
  updateComponent,
  deleteComponent,
  updateComponentStatus,
  getComponentStats
}
```

- [ ] **Step 2: 验证文件创建**

Run: `ls -la frontend/web-admin/src/api/component-library-api.ts`
Expected: 文件存在

- [ ] **Step 3: Commit**

```bash
git add frontend/web-admin/src/api/component-library-api.ts
git commit -m "feat(frontend): add component-library API

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## Task 9: 修改前端组件注册机制

**Files:**
- Modify: `frontend/web-admin/src/components/specialized/register.ts`
- Modify: `frontend/web-admin/src/components/specialized/index.ts`

- [ ] **Step 1: 在register.ts中添加远程注册功能**

在 `register.ts` 文件末尾添加以下代码：

```typescript
/**
 * 从远程配置注册组件
 * @param configs 远程组件配置列表
 * @param componentLoader 组件加载器函数
 * @returns 成功注册的数量
 */
export async function registerFromRemote(
  configs: Array<{
    componentCode: string
    componentName: string
    componentPath: string
    componentType: 'common' | 'specialized' | 'composite'
    diseaseCodes: string[]
    icon: string
    description: string
    sortOrder: number
    defaultProps: Record<string, any>
  }>,
  componentLoader: (path: string) => Promise<any>
): Promise<number> {
  let successCount = 0

  for (const config of configs) {
    try {
      // 动态加载组件
      const component = await componentLoader(config.componentPath)

      if (component && component.default) {
        registerComponent({
          component_code: config.componentCode,
          component_name: config.componentName,
          component: component.default,
          diseases: config.diseaseCodes,
          type: config.componentType as ComponentType,
          icon: config.icon,
          description: config.description,
          order: config.sortOrder,
          props: config.defaultProps,
          enabled: true
        })
        successCount++
      }
    } catch (error) {
      console.warn(`[ComponentRegistry] 加载组件失败: ${config.componentCode}`, error)
    }
  }

  return successCount
}

/**
 * 清除所有组件并重新初始化
 */
export function resetRegistry(): void {
  clearAllComponents()
  console.log('[ComponentRegistry] 组件注册表已重置')
}
```

- [ ] **Step 2: 修改index.ts支持远程加载**

在 `index.ts` 中添加远程初始化函数：

```typescript
import { getPublishedComponents } from '@/api/component-library-api'

// ... 保留现有代码 ...

/**
 * 从远程API初始化组件注册
 * 优先使用远程配置，失败时回退到本地配置
 */
export async function initSpecializedComponentsFromRemote(): Promise<void> {
  console.log('[SpecializedComponents] 开始从远程加载组件配置...')

  try {
    const response = await getPublishedComponents()
    const remoteConfigs = response.data || []

    if (remoteConfigs.length > 0) {
      // 清除现有注册
      clearAllComponents()

      // 动态导入组件的映射
      const componentModules = import.meta.glob('./**/*.vue')

      let registeredCount = 0

      for (const config of remoteConfigs) {
        try {
          // 转换路径格式
          const vuePath = config.componentPath
            .replace('@/', './')
            .replace('.vue', '') + '.vue'

          if (componentModules[vuePath]) {
            const module = await componentModules[vuePath]()

            registerComponent({
              component_code: config.componentCode,
              component_name: config.componentName,
              component: module.default,
              diseases: config.diseaseCodes || [],
              type: config.componentType as ComponentType,
              icon: config.icon,
              description: config.description,
              order: config.sortOrder,
              props: config.defaultProps,
              enabled: true
            })
            registeredCount++
          } else {
            console.warn(`[SpecializedComponents] 组件路径不存在: ${vuePath}`)
          }
        } catch (error) {
          console.warn(`[SpecializedComponents] 注册组件失败: ${config.componentCode}`, error)
        }
      }

      console.log(`[SpecializedComponents] 远程组件注册完成: ${registeredCount} 个`)
    } else {
      // 回退到本地配置
      console.log('[SpecializedComponents] 远程配置为空，使用本地配置')
      initSpecializedComponents()
    }
  } catch (error) {
    console.error('[SpecializedComponents] 远程加载失败，回退到本地配置', error)
    initSpecializedComponents()
  }
}

// 导出新的初始化函数
export { initSpecializedComponentsFromRemote }
```

- [ ] **Step 3: 验证编译**

Run: `cd frontend/web-admin && npx vite build --mode development 2>&1 | tail -20`
Expected: 构建成功

- [ ] **Step 4: Commit**

```bash
git add frontend/web-admin/src/components/specialized/register.ts
git add frontend/web-admin/src/components/specialized/index.ts
git commit -m "feat(frontend): add remote component registration

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## Task 10: 修改前端初始化入口

**Files:**
- Modify: `frontend/web-admin/src/main.ts`

- [ ] **Step 1: 查看当前main.ts结构**

Run: `cat frontend/web-admin/src/main.ts`
Expected: 显示当前main.ts内容

- [ ] **Step 2: 修改main.ts集成远程初始化**

在main.ts中，找到现有的 `initSpecializedComponents()` 调用，替换为：

```typescript
import { initSpecializedComponentsFromRemote } from '@/components/specialized'

// ... 在应用挂载前 ...

// 初始化专病组件（优先从远程加载）
initSpecializedComponentsFromRemote()
  .then(() => {
    console.log('[App] 专病组件初始化完成')
  })
  .catch((error) => {
    console.error('[App] 专病组件初始化失败:', error)
  })

// app.mount('#app')
```

- [ ] **Step 3: 验证编译**

Run: `cd frontend/web-admin && npx vite build --mode development 2>&1 | tail -20`
Expected: 构建成功

- [ ] **Step 4: Commit**

```bash
git add frontend/web-admin/src/main.ts
git commit -m "feat(frontend): integrate remote component initialization in main.ts

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## Task 11: 集成测试

**Files:**
- Verify: 后端服务启动
- Verify: 前端应用启动

- [ ] **Step 1: 启动后端服务**

Run: `cd health-parent && mvn spring-boot:run -pl health-data-center`
Expected: 服务启动成功，端口8083

- [ ] **Step 2: 测试API接口**

Run: `curl http://localhost:8083/chronic-disease-config/component-library/published`
Expected: 返回组件列表JSON

- [ ] **Step 3: 测试按疾病查询**

Run: `curl http://localhost:8083/chronic-disease-config/component-library/disease/HYPERTENSION`
Expected: 返回高血压相关组件

- [ ] **Step 4: 测试前端集成**

启动前端应用，打开控制台，查看组件注册日志
Expected: 显示 "远程组件注册完成: X 个"

- [ ] **Step 5: 最终提交**

```bash
git add -A
git commit -m "feat: complete component database management integration

- Add ComponentLibrary entity and repository
- Add ComponentLibraryService and Controller
- Add frontend types and API
- Add remote component registration support
- Add database migration script

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## 完成标准

- [ ] 数据库表创建成功，包含17条初始数据
- [ ] 后端API全部可用：
  - GET `/chronic-disease-config/component-library/published`
  - GET `/chronic-disease-config/component-library/disease/{diseaseCode}`
  - GET `/chronic-disease-config/component-library/type/{type}`
  - POST `/chronic-disease-config/component-library`
  - PUT `/chronic-disease-config/component-library/{id}`
  - DELETE `/chronic-disease-config/component-library/{id}`
  - PATCH `/chronic-disease-config/component-library/{id}/status`
- [ ] 前端能从API加载组件配置
- [ ] 前端能动态注册组件
- [ ] API失败时能回退到本地配置
