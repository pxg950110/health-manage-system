# 元数据管理系统 - 测试指南

**日期**: 2026-03-08
**目的**: 元数据管理系统的全面测试策略和示例

---

## 目录

1. [测试策略](#测试策略)
2. [后端测试](#后端测试)
3. [前端测试](#前端测试)
4. [集成测试](#集成测试)
5. [端到端测试](#端到端测试)
6. [性能测试](#性能测试)
7. [测试覆盖率目标](#测试覆盖率目标)

---

## 测试策略

### 金字塔方法

```
        E2E测试 (5%)
       /             \
     集成测试 (15%)
    /                 \
  单元测试 (80%)
```

**原理**:
- **单元测试 (80%)**: 快速、隔离、早期捕获错误
- **集成测试 (15%)**: 验证组件交互
- **E2E测试 (5%)**: 仅关键用户流程

---

## 后端测试

### 单元测试

#### 1. MetadataTableService测试

**文件**: `src/test/java/com/health/metadata/service/MetadataTableServiceTest.java`

```java
package com.health.metadata.service;

import com.health.metadata.dto.CreateMetadataTableRequest;
import com.health.metadata.dto.CreateMetadataFieldRequest;
import com.health.metadata.entity.MetadataTable;
import com.health.metadata.entity.MetadataField;
import com.health.metadata.exception.DuplicateTableCodeException;
import com.health.metadata.exception.TableNotFoundException;
import com.health.metadata.repository.MetadataTableRepository;
import com.health.metadata.repository.MetadataFieldRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("MetadataTableService测试")
class MetadataTableServiceTest {

    @Mock
    private MetadataTableRepository tableRepository;

    @Mock
    private MetadataFieldRepository fieldRepository;

    @InjectMocks
    private MetadataTableService tableService;

    private CreateMetadataTableRequest validRequest;

    @BeforeEach
    void setUp() {
        validRequest = CreateMetadataTableRequest.builder()
                .tableName("患者信息")
                .tableCode("patient_info")
                .tableComment("患者人口统计信息")
                .moduleCode("patient")
                .dbTableName("tbl_patient_info")
                .status("draft")
                .version("1.0.0")
                .isLogical(true)
                .fields(List.of(
                        CreateMetadataFieldRequest.builder()
                                .fieldName("ID")
                                .fieldCode("id")
                                .fieldType("Long")
                                .dbType("BIGINT")
                                .isPrimaryKey(true)
                                .isNullable(false)
                                .sortOrder(1)
                                .build()
                ))
                .build();
    }

    @Test
    @DisplayName("应使用有效请求成功创建表")
    void shouldCreateTableSuccessfully() {
        // 给定
        MetadataTable savedTable = new MetadataTable();
        savedTable.setId(1L);
        savedTable.setTableCode(validRequest.getTableCode());

        when(tableRepository.existsByTableCode(validRequest.getTableCode()))
                .thenReturn(false);
        when(tableRepository.save(any(MetadataTable.class)))
                .thenReturn(savedTable);
        when(fieldRepository.save(any(MetadataField.class)))
                .thenReturn(new MetadataField());

        // 当
        var result = tableService.createTable(validRequest);

        // 则
        assertThat(result).isNotNull();
        assertThat(result.getTableCode()).isEqualTo(validRequest.getTableCode());
        verify(tableRepository).save(any(MetadataTable.class));
        verify(fieldRepository, times(1)).save(any(MetadataField.class));
    }

    @Test
    @DisplayName("当表代码已存在时应抛出异常")
    void shouldThrowException_whenTableCodeExists() {
        // 给定
        when(tableRepository.existsByTableCode(validRequest.getTableCode()))
                .thenReturn(true);

        // 当和则
        assertThatThrownBy(() -> tableService.createTable(validRequest))
                .isInstanceOf(DuplicateTableCodeException.class)
                .hasMessageContaining(validRequest.getTableCode());

        verify(tableRepository, never()).save(any(MetadataTable.class));
    }

    @Test
    @DisplayName("应成功通过id获取表")
    void shouldGetTableById() {
        // 给定
        Long tableId = 1L;
        MetadataTable table = new MetadataTable();
        table.setId(tableId);
        table.setTableCode("patient_info");

        when(tableRepository.findById(tableId))
                .thenReturn(Optional.of(table));
        when(fieldRepository.findByTableIdOrderBySortOrder(tableId))
                .thenReturn(List.of());

        // 当
        var result = tableService.getTableById(tableId);

        // 则
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(tableId);
        verify(tableRepository).findById(tableId);
    }

    @Test
    @DisplayName("当表未找到时应抛出异常")
    void shouldThrowException_whenTableNotFound() {
        // 给定
        Long tableId = 999L;
        when(tableRepository.findById(tableId))
                .thenReturn(Optional.empty());

        // 当和则
        assertThatThrownBy(() -> tableService.getTableById(tableId))
                .isInstanceOf(TableNotFoundException.class)
                .hasMessageContaining(String.valueOf(tableId));
    }

    @Test
    @DisplayName("应成功更新表")
    void shouldUpdateTable() {
        // 给定
        Long tableId = 1L;
        MetadataTable existingTable = new MetadataTable();
        existingTable.setId(tableId);
        existingTable.setTableCode("patient_info");
        existingTable.setTableName("患者信息");

        CreateMetadataTableRequest updateRequest = CreateMetadataTableRequest.builder()
                .tableName("更新的患者信息")
                .tableCode("patient_info")
                .build();

        when(tableRepository.findById(tableId))
                .thenReturn(Optional.of(existingTable));
        when(tableRepository.findByTableCode(updateRequest.getTableCode()))
                .thenReturn(Optional.of(existingTable));
        when(tableRepository.save(any(MetadataTable.class)))
                .thenReturn(existingTable);

        // 当
        var result = tableService.updateTable(tableId, updateRequest);

        // 则
        assertThat(result).isNotNull();
        verify(tableRepository).save(any(MetadataTable.class));
    }

    @Test
    @DisplayName("应成功删除表")
    void shouldDeleteTable() {
        // 给定
        Long tableId = 1L;
        when(tableRepository.existsById(tableId)).thenReturn(true);
        doNothing().when(tableRepository).deleteById(tableId);

        // 当
        tableService.deleteTable(tableId);

        // 则
        verify(tableRepository).deleteById(tableId);
    }

    @Test
    @DisplayName("应正确获取统计信息")
    void shouldGetStatistics() {
        // 给定
        List<MetadataTable> tables = List.of(
                createTableWithStatus("draft"),
                createTableWithStatus("published"),
                createTableWithStatus("published"),
                createTableWithStatus("archived")
        );

        when(tableRepository.findAll()).thenReturn(tables);

        // 当
        var stats = tableService.getStatistics();

        // 则
        assertThat(stats.getTotal()).isEqualTo(4);
        assertThat(stats.getDraft()).isEqualTo(1);
        assertThat(stats.getPublished()).isEqualTo(2);
        assertThat(stats.getArchived()).isEqualTo(1);
    }

    private MetadataTable createTableWithStatus(String status) {
        MetadataTable table = new MetadataTable();
        table.setStatus(status);
        return table;
    }
}
```

#### 2. MetadataTableController测试

**文件**: `src/test/java/com/health/metadata/controller/MetadataTableControllerTest.java`

```java
package com.health.metadata.controller;

import com.health.metadata.dto.CreateMetadataTableRequest;
import com.health.metadata.dto.MetadataTableDTO;
import com.health.metadata.service.MetadataTableService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MetadataTableController.class)
@DisplayName("MetadataTableController测试")
class MetadataTableControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private MetadataTableService tableService;

    @Test
    @DisplayName("应创建表并返回201")
    void shouldCreateTable() throws Exception {
        // 给定
        CreateMetadataTableRequest request = CreateMetadataTableRequest.builder()
                .tableName("测试表")
                .tableCode("test_table")
                .moduleCode("test")
                .build();

        MetadataTableDTO response = MetadataTableDTO.builder()
                .id(1L)
                .tableCode("test_table")
                .build();

        when(tableService.createTable(any())).thenReturn(response);

        // 当和则
        mockMvc.perform(post("/api/metadata/tables")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.tableCode").value("test_table"));
    }

    @Test
    @DisplayName("验证失败时应返回400")
    void shouldReturn400_whenValidationFails() throws Exception {
        // 给定 - 无效请求（缺少必填字段）
        CreateMetadataTableRequest request = CreateMetadataTableRequest.builder()
                .tableName("") // 无效：为空
                .tableCode("无效代码！") // 无效：包含空格和特殊字符
                .build();

        // 当和则
        mockMvc.perform(post("/api/metadata/tables")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("应通过id获取表")
    void shouldGetTableById() throws Exception {
        // 给定
        Long tableId = 1L;
        MetadataTableDTO table = MetadataTableDTO.builder()
                .id(tableId)
                .tableCode("test_table")
                .build();

        when(tableService.getTableById(tableId)).thenReturn(table);

        // 当和则
        mockMvc.perform(get("/api/metadata/tables/{id}", tableId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(tableId))
                .andExpect(jsonPath("$.data.tableCode").value("test_table"));
    }

    @Test
    @DisplayName("表未找到时应返回404")
    void shouldReturn404_whenTableNotFound() throws Exception {
        // 给定
        Long tableId = 999L;
        when(tableService.getTableById(tableId))
                .thenThrow(new com.health.metadata.exception.TableNotFoundException(tableId));

        // 当和则
        mockMvc.perform(get("/api/metadata/tables/{id}", tableId))
                .andExpect(status().isNotFound());
    }
}
```

#### 3. Repository层测试

**文件**: `src/test/java/com/health/metadata/repository/MetadataTableRepositoryTest.java`

```java
package com.health.metadata.repository;

import com.health.metadata.entity.MetadataTable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("MetadataTableRepository测试")
class MetadataTableRepositoryTest {

    @Autowired
    private MetadataTableRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    private MetadataTable testTable;

    @BeforeEach
    void setUp() {
        testTable = new MetadataTable();
        testTable.setTableName("测试表");
        testTable.setTableCode("test_table");
        testTable.setModuleCode("test");
        testTable.setStatus("draft");
        testTable.setVersion("1.0.0");
    }

    @Test
    @DisplayName("应成功保存表")
    void shouldSaveTable() {
        // 当
        MetadataTable saved = repository.save(testTable);

        // 则
        assertThat(saved).isNotNull();
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getTableCode()).isEqualTo("test_table");
    }

    @Test
    @DisplayName("应通过表代码查找表")
    void shouldFindByTableCode() {
        // 给定
        entityManager.persist(testTable);
        entityManager.flush();

        // 当
        Optional<MetadataTable> found = repository.findByTableCode("test_table");

        // 则
        assertThat(found).isPresent();
        assertThat(found.get().getTableCode()).isEqualTo("test_table");
    }

    @Test
    @DisplayName("应检查表代码是否存在")
    void shouldCheckIfExistsByTableCode() {
        // 给定
        entityManager.persist(testTable);
        entityManager.flush();

        // 当
        boolean exists = repository.existsByTableCode("test_table");
        boolean notExists = repository.existsByTableCode("nonexistent");

        // 则
        assertThat(exists).isTrue();
        assertThat(notExists).isFalse();
    }
}
```

---

## 前端测试

### 使用Vitest的组件测试

#### 1. FieldList组件测试

**文件**: `src/components/metadata/__tests__/FieldList.spec.ts`

```typescript
import { describe, it, expect, vi } from 'vitest'
import { mount } from '@vue/test-utils'
import { ElTable, ElTag, ElButton } from 'element-plus'
import FieldList from '../FieldList.vue'
import type { MetadataField } from '@/api/metadata'

describe('FieldList组件', () => {
  const mockFields: MetadataField[] = [
    {
      id: 1,
      tableId: 1,
      fieldName: 'ID',
      fieldCode: 'id',
      fieldType: 'Long',
      dbType: 'BIGINT',
      isNullable: false,
      isPrimaryKey: true,
      isUnique: true,
      sortOrder: 1,
      isSystem: true,
      createdAt: '2026-03-08',
      updatedAt: '2026-03-08'
    },
    {
      id: 2,
      tableId: 1,
      fieldName: '姓名',
      fieldCode: 'name',
      fieldType: 'String',
      dbType: 'VARCHAR',
      dbLength: 255,
      isNullable: false,
      isPrimaryKey: false,
      isUnique: false,
      sortOrder: 2,
      isSystem: false,
      createdAt: '2026-03-08',
      updatedAt: '2026-03-08'
    }
  ]

  it('应正确渲染字段列表', () => {
    const wrapper = mount(FieldList, {
      props: {
        fields: mockFields
      },
      global: {
        components: { ElTable, ElTag, ElButton }
      }
    })

    // 检查表格是否已渲染
    expect(wrapper.findComponent(ElTable).exists()).toBe(true)

    // 检查所有字段是否已渲染
    const rows = wrapper.findAll('.field-row')
    expect(rows.length).toBe(mockFields.length)
  })

  it('点击编辑按钮时应发出编辑事件', async () => {
    const wrapper = mount(FieldList, {
      props: {
        fields: mockFields,
        readonly: false
      },
      global: {
        components: { ElTable, ElTag, ElButton }
      }
    })

    // 点击第一个字段的编辑按钮
    await wrapper.findAll('.edit-btn')[0].trigger('click')

    // 验证事件发出
    expect(wrapper.emitted('edit')).toBeTruthy()
    expect(wrapper.emitted('edit')![0]).toEqual([mockFields[0]])
  })

  it('点击删除按钮时应发出删除事件', async () => {
    const wrapper = mount(FieldList, {
      props: {
        fields: mockFields,
        readonly: false
      },
      global: {
        components: { ElTable, ElTag, ElButton }
      }
    })

    // 点击非系统字段的删除按钮
    await wrapper.findAll('.delete-btn')[1].trigger('click')

    // 验证事件发出
    expect(wrapper.emitted('delete')).toBeTruthy()
    expect(wrapper.emitted('delete')![0]).toEqual([mockFields[1]])
  })

  it('系统字段的删除按钮应被禁用', () => {
    const wrapper = mount(FieldList, {
      props: {
        fields: mockFields,
        readonly: false
      },
      global: {
        components: { ElTable, ElTag, ElButton }
      }
    })

    // 查找系统字段（第一个字段）的删除按钮
    const deleteButtons = wrapper.findAll('.delete-btn')
    expect(deleteButtons[0].attributes('disabled')).toBeDefined()
  })

  it('只读模式不应显示操作列', () => {
    const wrapper = mount(FieldList, {
      props: {
        fields: mockFields,
        readonly: true
      },
      global: {
        components: { ElTable, ElTag, ElButton }
      }
    })

    // 操作列不应可见
    expect(wrapper.find('.action-column').exists()).toBe(false)
  })
})
```

#### 2. useTableForm组合式API测试

**文件**: `src/composables/metadata/__tests__/useTableForm.spec.ts`

```typescript
import { describe, it, expect, vi, beforeEach } from 'vitest'
import { useTableForm } from '../useTableForm'
import { ref } from 'vue'
import * as metadataApi from '@/api/metadata'

vi.mock('@/api/metadata', () => ({
  metadataApi: {
    getTable: vi.fn(),
    getFields: vi.fn(),
    createTable: vi.fn(),
    updateTable: vi.fn()
  }
}))

describe('useTableForm组合式API', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  it('应使用默认值初始化', () => {
    const { tableData, mode, loading, saving } = useTableForm({
      mode: 'create'
    })

    expect(tableData.value.tableName).toBe('')
    expect(tableData.value.status).toBe('draft')
    expect(mode.value).toBe('create')
    expect(loading.value).toBe(false)
    expect(saving.value).toBe(false)
  })

  it('编辑模式应加载表数据', async () => {
    const mockTable = {
      id: 1,
      tableName: '测试表',
      tableCode: 'test_table',
      status: 'draft',
      // ... 其他字段
    }

    const mockFields = [
      { id: 1, fieldCode: 'id', fieldType: 'Long' },
      { id: 2, fieldCode: 'name', fieldType: 'String' }
    ]

    vi.mocked(metadataApi.metadataApi.getTable).mockResolvedValue(mockTable as any)
    vi.mocked(metadataApi.metadataApi.getFields).mockResolvedValue(mockFields as any)

    const { loadTableData, tableData, fields } = useTableForm({
      tableId: 1,
      mode: 'edit'
    })

    await loadTableData()

    expect(tableData.value.id).toBe(1)
    expect(tableData.value.tableName).toBe('测试表')
    expect(fields.value.length).toBe(2)
  })

  it('应成功创建表', async () => {
    const mockResult = {
      id: 1,
      tableCode: 'new_table',
      tableName: '新表'
    }

    vi.mocked(metadataApi.metadataApi.createTable).mockResolvedValue(mockResult as any)

    const { tableData, saveTable } = useTableForm({
      mode: 'create'
    })

    tableData.value.tableName = '新表'
    tableData.value.tableCode = 'new_table'
    tableData.value.moduleCode = 'test'

    const result = await saveTable()

    expect(result).toBeTruthy()
    expect(result?.tableCode).toBe('new_table')
    expect(metadataApi.metadataApi.createTable).toHaveBeenCalledWith(
      expect.objectContaining({
        tableName: '新表',
        tableCode: 'new_table'
      })
    )
  })

  it('保存前应验证必填字段', async () => {
    const { tableData, saveTable, tableFormRef } = useTableForm({
      mode: 'create'
    })

    // 模拟表单验证失败
    tableFormRef.value = {
      validate: vi.fn().mockRejectedValue(new Error('验证失败'))
    } as any

    tableData.value.tableName = '' // 缺少必填字段

    const result = await saveTable()

    expect(result).toBe(false)
    expect(tableFormRef.value?.validate).toHaveBeenCalled()
  })
})
```

---

## 集成测试

### API集成测试

**文件**: `src/test/java/com/health/metadata/integration/MetadataTableIntegrationTest.java`

```java
package com.health.metadata.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.metadata.dto.CreateMetadataTableRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("元数据表集成测试")
class MetadataTableIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("应创建表并检索它")
    void shouldCreateAndRetrieveTable() throws Exception {
        // 创建表
        CreateMetadataTableRequest request = CreateMetadataTableRequest.builder()
                .tableName("集成测试表")
                .tableCode("integration_test_table")
                .moduleCode("test")
                .dbTableName("tbl_integration_test")
                .status("draft")
                .version("1.0.0")
                .isLogical(true)
                .build();

        String createResponse = mockMvc.perform(post("/api/metadata/tables")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.tableCode").value("integration_test_table"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        // 从响应中提取ID
        Long tableId = objectMapper.readTree(createResponse)
                .get("data").get("id").asLong();

        // 检索创建的表
        mockMvc.perform(get("/api/metadata/tables/{id}", tableId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(tableId))
                .andExpect(jsonPath("$.data.tableCode").value("integration_test_table"))
                .andExpect(jsonPath("$.data.tableName").value("集成测试表"));
    }

    @Test
    @DisplayName("应成功更新表")
    void shouldUpdateTable() throws Exception {
        // 首先创建表
        CreateMetadataTableRequest createRequest = CreateMetadataTableRequest.builder()
                .tableName("原始名称")
                .tableCode("update_test_table")
                .moduleCode("test")
                .build();

        String createResponse = mockMvc.perform(post("/api/metadata/tables")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long tableId = objectMapper.readTree(createResponse)
                .get("data").get("id").asLong();

        // 更新表
        CreateMetadataTableRequest updateRequest = CreateMetadataTableRequest.builder()
                .tableName("更新名称")
                .tableCode("update_test_table")
                .moduleCode("test")
                .build();

        mockMvc.perform(put("/api/metadata/tables/{id}", tableId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.tableName").value("更新名称"));

        // 验证更新
        mockMvc.perform(get("/api/metadata/tables/{id}", tableId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.tableName").value("更新名称"));
    }

    @Test
    @DisplayName("应成功删除表")
    void shouldDeleteTable() throws Exception {
        // 首先创建表
        CreateMetadataTableRequest request = CreateMetadataTableRequest.builder()
                .tableName("删除测试")
                .tableCode("delete_test_table")
                .moduleCode("test")
                .build();

        String createResponse = mockMvc.perform(post("/api/metadata/tables")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long tableId = objectMapper.readTree(createResponse)
                .get("data").get("id").asLong();

        // 删除表
        mockMvc.perform(delete("/api/metadata/tables/{id}", tableId))
                .andExpect(status().isOk());

        // 验证删除
        mockMvc.perform(get("/api/metadata/tables/{id}", tableId))
                .andExpect(status().isNotFound());
    }
}
```

---

## 使用Playwright/Cypress的端到端测试

### 用户流程测试

**文件**: `tests/e2e/metadata.spec.ts`

```typescript
import { test, expect } from '@playwright/test'

test.describe('元数据管理E2E', () => {
  test.beforeEach(async ({ page }) => {
    // 登录
    await page.goto('/login')
    await page.fill('[data-testid="username"]', 'admin')
    await page.fill('[data-testid="password"]', 'admin123')
    await page.click('[data-testid="login-btn"]')
    await expect(page).toHaveURL('/dashboard')
  })

  test('应端到端创建新表', async ({ page }) => {
    // 导航到表管理
    await page.click('[data-testid="metadata-menu-item"]')
    await page.click('[data-testid="table-structure-link"]')
    await expect(page).toHaveURL('/settings/table-structure')

    // 点击创建按钮
    await page.click('[data-testid="create-table-btn"]')
    await expect(page).toHaveURL('/settings/table-structure/create')

    // 填写表单
    await page.fill('[data-testid="table-name-input"]', 'E2E测试表')
    await page.fill('[data-testid="table-code-input"]', 'e2e_test_table')
    await page.selectOption('[data-testid="module-select"]', 'patient')
    await page.fill('[data-testid="table-comment-input"]', '由E2E测试创建')

    // 添加字段
    await page.click('[data-testid="add-field-btn"]')
    await page.fill('[data-testid="field-name-input"]', '测试字段')
    await page.fill('[data-testid="field-code-input"]', 'test_field')
    await page.selectOption('[data-testid="field-type-select"]', 'String')
    await page.click('[data-testid="save-field-btn"]')

    // 保存表
    await page.click('[data-testid="save-table-btn"]')

    // 验证成功消息
    await expect(page.locator('.el-message--success')).toBeVisible()

    // 验证重定向到详情页
    await expect(page).toHaveURL(/\/settings\/table-structure\/detail\/\d+/)
    await expect(page.locator('text=E2E测试表')).toBeVisible()
  })

  test('应编辑现有表', async ({ page }) => {
    // 导航到现有表
    await page.goto('/settings/table-structure/detail/1')

    // 点击编辑按钮
    await page.click('[data-testid="edit-table-btn"]')
    await expect(page).toHaveURL('/settings/table-structure/edit/1')

    // 修改表名
    await page.fill('[data-testid="table-name-input"]', '更新的表名')
    await page.click('[data-testid="save-table-btn"]')

    // 验证更新
    await expect(page.locator('text=更新的表名')).toBeVisible()
  })

  test('应确认删除表', async ({ page }) => {
    // 首先创建一个测试表
    // ... (创建表代码)

    // 导航到表列表
    await page.goto('/settings/table-structure')

    // 点击测试表的删除按钮
    await page.click('[data-testid="delete-table-1"]')

    // 在对话框中确认删除
    await expect(page.locator('.el-message-box')).toBeVisible()
    await page.click('.el-message-box__btnprimary')

    // 验证成功消息
    await expect(page.locator('.el-message--success')).toBeVisible()

    // 验证表已从列表中移除
    await expect(page.locator('text=测试表')).not.toBeVisible()
  })

  test('应导入数据库表', async ({ page }) => {
    await page.goto('/settings/table-structure')

    // 打开导入对话框
    await page.click('[data-testid="import-table-btn"]')
    await expect(page.locator('.el-dialog')).toBeVisible()

    // 从列表中选择表
    await page.check('[data-testid="table-checkbox-tbl_patient"]')
    await page.check('[data-testid="table-checkbox-tbl_doctor"]')

    // 点击导入按钮
    await page.click('[data-testid="confirm-import-btn"]')

    // 等待导入完成
    await expect(page.locator('[data-testid="import-progress"]')).toBeHidden()
    await expect(page.locator('.el-message--success')).toBeVisible()

    // 验证导入的表出现在列表中
    await expect(page.locator('text=tbl_patient')).toBeVisible()
    await expect(page.locator('text=tbl_doctor')).toBeVisible()
  })

  test('应处理验证错误', async ({ page }) => {
    await page.goto('/settings/table-structure/create')

    // 尝试保存没有必填字段
    await page.click('[data-testid="save-table-btn"]')

    // 验证验证错误
    await expect(page.locator('text=请输入表名称')).toBeVisible()
    await expect(page.locator('text=请输入表编码')).toBeVisible()
  })

  test('应搜索和过滤表', async ({ page }) => {
    await page.goto('/settings/table-structure')

    // 按关键词搜索
    await page.fill('[data-testid="search-input"]', 'patient')
    await page.click('[data-testid="search-btn"]')

    // 验证过滤结果
    await expect(page.locator('.el-table__row').first()).toBeVisible()
    const rows = await page.locator('.el-table__row').count()
    expect(rows).toBeGreaterThan(0)

    // 按状态过滤
    await page.selectOption('[data-testid="status-filter"]', 'published')
    await page.click('[data-testid="search-btn"]')

    // 验证状态过滤器已应用
    // ... (断言)
  })
})
```

---

## 性能测试

### 使用JMeter进行负载测试

**测试计划**: `performance-tests/metadata-api-load-test.jmx`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<jmeterTestPlan version="1.2" properties="5.0">
  <hashTree>
    <TestPlan guiclass="TestPlanGui" testclass="TestPlan" testname="元数据API负载测试">
      <elementProp name="TestPlan.user_defined_variables" elementType="Arguments">
        <collectionProp name="Arguments.arguments">
          <elementProp name="BASE_URL" elementType="Argument">
            <stringProp name="Argument.name">BASE_URL</stringProp>
            <stringProp name="Argument.value">http://localhost:8089/api</stringProp>
          </elementProp>
        </collectionProp>
      </elementProp>
    </TestPlan>
    <hashTree>
      <!-- 线程组：100个用户，10秒启动时间，持续时间60秒 -->
      <ThreadGroup guiclass="ThreadGroupGui" testclass="ThreadGroup" testname="用户组">
        <stringProp name="ThreadGroup.num_threads">100</stringProp>
        <stringProp name="ThreadGroup.ramp_time">10</stringProp>
        <stringProp name="ThreadGroup.duration">60</stringProp>
      </ThreadGroup>
      <hashTree>
        <!-- 获取所有表 -->
        <HTTPSamplerProxy guiclass="HttpTestSampleGui" testclass="HTTPSamplerProxy" testname="获取所有表">
          <stringProp name="HTTPSampler.domain">${BASE_URL}</stringProp>
          <stringProp name="HTTPSampler.path">/metadata/tables</stringProp>
          <stringProp name="HTTPSampler.method">GET</stringProp>
        </HTTPSamplerProxy>

        <!-- 创建表 -->
        <HTTPSamplerProxy guiclass="HttpTestSampleGui" testclass="HTTPSamplerProxy" testname="创建表">
          <stringProp name="HTTPSampler.domain">${BASE_URL}</stringProp>
          <stringProp name="HTTPSampler.path">/metadata/tables</stringProp>
          <stringProp name="HTTPSampler.method">POST</stringProp>
          <elementProp name="HTTPsampler.Arguments" elementType="Arguments">
            <collectionProp name="Arguments.arguments">
              <elementProp name="" elementType="HTTPArgument">
                <stringProp name="Argument.value">{"tableName":"负载测试表","tableCode":"load_test_${__counter(FALSE)}","moduleCode":"test"}</stringProp>
                <stringProp name="Argument.metadata">true</stringProp>
              </elementProp>
            </collectionProp>
          </elementProp>
        </HTTPSamplerProxy>
      </hashTree>
    </hashTree>
  </hashTree>
</jmeterTestPlan>
```

---

## 测试覆盖率目标

### 最低覆盖率要求

| 层次 | 行覆盖率 | 分支覆盖率 |
|------|----------|------------|
| 控制器 | 90% | 80% |
| 服务 | 95% | 85% |
| 仓库 | 80% | 70% |
| DTO | 70% | 60% |
| Vue组件 | 80% | 70% |
| 组合式API | 90% | 80% |
| 工具类 | 95% | 90% |

### 覆盖率报告生成

**后端 (JaCoCo)**:
```bash
mvn clean test jacoco:report
```

**前端 (Vitest)**:
```bash
npm run test:coverage
```

---

## 测试执行

### 运行所有测试

```bash
# 后端
mvn test

# 前端
npm run test

# E2E
npm run test:e2e

# 性能
cd performance-tests
./run-load-test.sh
```

### CI/CD集成

**GitHub Actions**: `.github/workflows/test.yml`

```yaml
name: 测试套件

on: [push, pull_request]

jobs:
  后端测试:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - name: 设置JDK 17
        uses: actions/setup-java@v3
        with:
          java-version: '17'
      - name: 运行测试
        run: mvn test
      - name: 生成覆盖率
        run: mvn jacoco:report
      - name: 上传覆盖率
        uses: codecov/codecov-action@v3

  前端测试:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - name: 设置Node.js
        uses: actions/setup-node@v3
        with:
          node-version: '18'
      - name: 安装依赖
        run: npm ci
        working-directory: ./health-web-admin
      - name: 运行测试
        run: npm run test:coverage
        working-directory: ./health-web-admin
```

---

## 测试数据管理

### 测试数据固件

**文件**: `src/test/resources/fixtures/test-data.sql`

```sql
-- 插入测试数据
INSERT INTO sys_metadata_table (table_name, table_code, module_code, status) VALUES
('测试表1', 'test_table_1', 'test', 'draft'),
('测试表2', 'test_table_2', 'test', 'published'),
('测试表3', 'test_table_3', 'test', 'archived');

INSERT INTO sys_metadata_field (table_id, field_name, field_code, field_type, db_type) VALUES
(1, 'ID', 'id', 'Long', 'BIGINT'),
(1, '姓名', 'name', 'String', 'VARCHAR');
```

---

## 最佳实践

1. **测试命名**: 使用`should...when...`模式
2. **AAA模式**: 安排、执行、断言
3. **每个测试一个断言**: 保持测试专注
4. **测试独立性**: 测试间无依赖
5. **模拟外部依赖**: 不调用真实API
6. **使用测试配置文件**: 将测试与生产数据分离
7. **清理**: 每个测试后重置状态
8. **描述性消息**: 帮助调试失败

---

## 总结

本测试指南提供：
- ✅ 服务、控制器、仓库的单元测试
- ✅ Vue组件和组合式API的组件测试
- ✅ API端点的集成测试
- ✅ 关键用户流程的E2E测试
- ✅ 负载测试的性能测试
- ✅ 覆盖率目标和CI/CD集成

**下一步**:
1. 为所有服务实现单元测试
2. 为关键UI组件添加组件测试
3. 设置E2E测试管道
4. 在CI/CD中配置覆盖率报告
5. 建立最低覆盖率阈值
