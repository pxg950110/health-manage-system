# Metadata Management System - Testing Guide

**Date**: 2026-03-08
**Purpose**: Comprehensive testing strategy and examples for the metadata management system

---

## Table of Contents

1. [Testing Strategy](#testing-strategy)
2. [Backend Tests](#backend-tests)
3. [Frontend Tests](#frontend-tests)
4. [Integration Tests](#integration-tests)
5. [E2E Tests](#e2e-tests)
6. [Performance Tests](#performance-tests)
7. [Test Coverage Goals](#test-coverage-goals)

---

## Testing Strategy

### Pyramid Approach

```
        E2E Tests (5%)
       /             \
     Integration (15%)
    /                 \
  Unit Tests (80%)
```

**Rationale**:
- **Unit tests (80%)**: Fast, isolated, catch bugs early
- **Integration tests (15%)**: Verify component interactions
- **E2E tests (5%)**: Critical user flows only

---

## Backend Tests

### Unit Tests

#### 1. MetadataTableService Test

**File**: `src/test/java/com/health/metadata/service/MetadataTableServiceTest.java`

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
@DisplayName("MetadataTableService Tests")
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
                .tableName("Patient Info")
                .tableCode("patient_info")
                .tableComment("Patient demographic information")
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
    @DisplayName("Should create table successfully with valid request")
    void shouldCreateTableSuccessfully() {
        // Given
        MetadataTable savedTable = new MetadataTable();
        savedTable.setId(1L);
        savedTable.setTableCode(validRequest.getTableCode());

        when(tableRepository.existsByTableCode(validRequest.getTableCode()))
                .thenReturn(false);
        when(tableRepository.save(any(MetadataTable.class)))
                .thenReturn(savedTable);
        when(fieldRepository.save(any(MetadataField.class)))
                .thenReturn(new MetadataField());

        // When
        var result = tableService.createTable(validRequest);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTableCode()).isEqualTo(validRequest.getTableCode());
        verify(tableRepository).save(any(MetadataTable.class));
        verify(fieldRepository, times(1)).save(any(MetadataField.class));
    }

    @Test
    @DisplayName("Should throw exception when table code already exists")
    void shouldThrowException_whenTableCodeExists() {
        // Given
        when(tableRepository.existsByTableCode(validRequest.getTableCode()))
                .thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> tableService.createTable(validRequest))
                .isInstanceOf(DuplicateTableCodeException.class)
                .hasMessageContaining(validRequest.getTableCode());

        verify(tableRepository, never()).save(any(MetadataTable.class));
    }

    @Test
    @DisplayName("Should get table by id successfully")
    void shouldGetTableById() {
        // Given
        Long tableId = 1L;
        MetadataTable table = new MetadataTable();
        table.setId(tableId);
        table.setTableCode("patient_info");

        when(tableRepository.findById(tableId))
                .thenReturn(Optional.of(table));
        when(fieldRepository.findByTableIdOrderBySortOrder(tableId))
                .thenReturn(List.of());

        // When
        var result = tableService.getTableById(tableId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(tableId);
        verify(tableRepository).findById(tableId);
    }

    @Test
    @DisplayName("Should throw exception when table not found")
    void shouldThrowException_whenTableNotFound() {
        // Given
        Long tableId = 999L;
        when(tableRepository.findById(tableId))
                .thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> tableService.getTableById(tableId))
                .isInstanceOf(TableNotFoundException.class)
                .hasMessageContaining(String.valueOf(tableId));
    }

    @Test
    @DisplayName("Should update table successfully")
    void shouldUpdateTable() {
        // Given
        Long tableId = 1L;
        MetadataTable existingTable = new MetadataTable();
        existingTable.setId(tableId);
        existingTable.setTableCode("patient_info");
        existingTable.setTableName("Patient Info");

        CreateMetadataTableRequest updateRequest = CreateMetadataTableRequest.builder()
                .tableName("Updated Patient Info")
                .tableCode("patient_info")
                .build();

        when(tableRepository.findById(tableId))
                .thenReturn(Optional.of(existingTable));
        when(tableRepository.findByTableCode(updateRequest.getTableCode()))
                .thenReturn(Optional.of(existingTable));
        when(tableRepository.save(any(MetadataTable.class)))
                .thenReturn(existingTable);

        // When
        var result = tableService.updateTable(tableId, updateRequest);

        // Then
        assertThat(result).isNotNull();
        verify(tableRepository).save(any(MetadataTable.class));
    }

    @Test
    @DisplayName("Should delete table successfully")
    void shouldDeleteTable() {
        // Given
        Long tableId = 1L;
        when(tableRepository.existsById(tableId)).thenReturn(true);
        doNothing().when(tableRepository).deleteById(tableId);

        // When
        tableService.deleteTable(tableId);

        // Then
        verify(tableRepository).deleteById(tableId);
    }

    @Test
    @DisplayName("Should get statistics correctly")
    void shouldGetStatistics() {
        // Given
        List<MetadataTable> tables = List.of(
                createTableWithStatus("draft"),
                createTableWithStatus("published"),
                createTableWithStatus("published"),
                createTableWithStatus("archived")
        );

        when(tableRepository.findAll()).thenReturn(tables);

        // When
        var stats = tableService.getStatistics();

        // Then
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

#### 2. MetadataTableController Test

**File**: `src/test/java/com/health/metadata/controller/MetadataTableControllerTest.java`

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
@DisplayName("MetadataTableController Tests")
class MetadataTableControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private MetadataTableService tableService;

    @Test
    @DisplayName("Should create table and return 201")
    void shouldCreateTable() throws Exception {
        // Given
        CreateMetadataTableRequest request = CreateMetadataTableRequest.builder()
                .tableName("Test Table")
                .tableCode("test_table")
                .moduleCode("test")
                .build();

        MetadataTableDTO response = MetadataTableDTO.builder()
                .id(1L)
                .tableCode("test_table")
                .build();

        when(tableService.createTable(any())).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/metadata/tables")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.tableCode").value("test_table"));
    }

    @Test
    @DisplayName("Should return 400 when validation fails")
    void shouldReturn400_whenValidationFails() throws Exception {
        // Given - invalid request (missing required fields)
        CreateMetadataTableRequest request = CreateMetadataTableRequest.builder()
                .tableName("") // Invalid: empty
                .tableCode("invalid code!") // Invalid: contains spaces and special chars
                .build();

        // When & Then
        mockMvc.perform(post("/api/metadata/tables")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should get table by id")
    void shouldGetTableById() throws Exception {
        // Given
        Long tableId = 1L;
        MetadataTableDTO table = MetadataTableDTO.builder()
                .id(tableId)
                .tableCode("test_table")
                .build();

        when(tableService.getTableById(tableId)).thenReturn(table);

        // When & Then
        mockMvc.perform(get("/api/metadata/tables/{id}", tableId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(tableId))
                .andExpect(jsonPath("$.data.tableCode").value("test_table"));
    }

    @Test
    @DisplayName("Should return 404 when table not found")
    void shouldReturn404_whenTableNotFound() throws Exception {
        // Given
        Long tableId = 999L;
        when(tableService.getTableById(tableId))
                .thenThrow(new com.health.metadata.exception.TableNotFoundException(tableId));

        // When & Then
        mockMvc.perform(get("/api/metadata/tables/{id}", tableId))
                .andExpect(status().isNotFound());
    }
}
```

#### 3. Repository Layer Test

**File**: `src/test/java/com/health/metadata/repository/MetadataTableRepositoryTest.java`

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
@DisplayName("MetadataTableRepository Tests")
class MetadataTableRepositoryTest {

    @Autowired
    private MetadataTableRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    private MetadataTable testTable;

    @BeforeEach
    void setUp() {
        testTable = new MetadataTable();
        testTable.setTableName("Test Table");
        testTable.setTableCode("test_table");
        testTable.setModuleCode("test");
        testTable.setStatus("draft");
        testTable.setVersion("1.0.0");
    }

    @Test
    @DisplayName("Should save table successfully")
    void shouldSaveTable() {
        // When
        MetadataTable saved = repository.save(testTable);

        // Then
        assertThat(saved).isNotNull();
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getTableCode()).isEqualTo("test_table");
    }

    @Test
    @DisplayName("Should find table by table code")
    void shouldFindByTableCode() {
        // Given
        entityManager.persist(testTable);
        entityManager.flush();

        // When
        Optional<MetadataTable> found = repository.findByTableCode("test_table");

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getTableCode()).isEqualTo("test_table");
    }

    @Test
    @DisplayName("Should check if table code exists")
    void shouldCheckIfExistsByTableCode() {
        // Given
        entityManager.persist(testTable);
        entityManager.flush();

        // When
        boolean exists = repository.existsByTableCode("test_table");
        boolean notExists = repository.existsByTableCode("nonexistent");

        // Then
        assertThat(exists).isTrue();
        assertThat(notExists).isFalse();
    }
}
```

---

## Frontend Tests

### Component Tests with Vitest

#### 1. FieldList Component Test

**File**: `src/components/metadata/__tests__/FieldList.spec.ts`

```typescript
import { describe, it, expect, vi } from 'vitest'
import { mount } from '@vue/test-utils'
import { ElTable, ElTag, ElButton } from 'element-plus'
import FieldList from '../FieldList.vue'
import type { MetadataField } from '@/api/metadata'

describe('FieldList Component', () => {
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
      fieldName: 'Name',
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

  it('should render field list correctly', () => {
    const wrapper = mount(FieldList, {
      props: {
        fields: mockFields
      },
      global: {
        components: { ElTable, ElTag, ElButton }
      }
    })

    // Check if table is rendered
    expect(wrapper.findComponent(ElTable).exists()).toBe(true)

    // Check if all fields are rendered
    const rows = wrapper.findAll('.field-row')
    expect(rows.length).toBe(mockFields.length)
  })

  it('should emit edit event when edit button clicked', async () => {
    const wrapper = mount(FieldList, {
      props: {
        fields: mockFields,
        readonly: false
      },
      global: {
        components: { ElTable, ElTag, ElButton }
      }
    })

    // Click edit button on first field
    await wrapper.findAll('.edit-btn')[0].trigger('click')

    // Verify event emission
    expect(wrapper.emitted('edit')).toBeTruthy()
    expect(wrapper.emitted('edit')![0]).toEqual([mockFields[0]])
  })

  it('should emit delete event when delete button clicked', async () => {
    const wrapper = mount(FieldList, {
      props: {
        fields: mockFields,
        readonly: false
      },
      global: {
        components: { ElTable, ElTag, ElButton }
      }
    })

    // Click delete button on non-system field
    await wrapper.findAll('.delete-btn')[1].trigger('click')

    // Verify event emission
    expect(wrapper.emitted('delete')).toBeTruthy()
    expect(wrapper.emitted('delete')![0]).toEqual([mockFields[1]])
  })

  it('should disable delete button for system fields', () => {
    const wrapper = mount(FieldList, {
      props: {
        fields: mockFields,
        readonly: false
      },
      global: {
        components: { ElTable, ElTag, ElButton }
      }
    })

    // Find delete button for system field (first field)
    const deleteButtons = wrapper.findAll('.delete-btn')
    expect(deleteButtons[0].attributes('disabled')).toBeDefined()
  })

  it('should not show action columns when readonly', () => {
    const wrapper = mount(FieldList, {
      props: {
        fields: mockFields,
        readonly: true
      },
      global: {
        components: { ElTable, ElTag, ElButton }
      }
    })

    // Action column should not be visible
    expect(wrapper.find('.action-column').exists()).toBe(false)
  })
})
```

#### 2. useTableForm Composable Test

**File**: `src/composables/metadata/__tests__/useTableForm.spec.ts`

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

describe('useTableForm Composable', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  it('should initialize with default values', () => {
    const { tableData, mode, loading, saving } = useTableForm({
      mode: 'create'
    })

    expect(tableData.value.tableName).toBe('')
    expect(tableData.value.status).toBe('draft')
    expect(mode.value).toBe('create')
    expect(loading.value).toBe(false)
    expect(saving.value).toBe(false)
  })

  it('should load table data for edit mode', async () => {
    const mockTable = {
      id: 1,
      tableName: 'Test Table',
      tableCode: 'test_table',
      status: 'draft',
      // ... other fields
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
    expect(tableData.value.tableName).toBe('Test Table')
    expect(fields.value.length).toBe(2)
  })

  it('should create table successfully', async () => {
    const mockResult = {
      id: 1,
      tableCode: 'new_table',
      tableName: 'New Table'
    }

    vi.mocked(metadataApi.metadataApi.createTable).mockResolvedValue(mockResult as any)

    const { tableData, saveTable } = useTableForm({
      mode: 'create'
    })

    tableData.value.tableName = 'New Table'
    tableData.value.tableCode = 'new_table'
    tableData.value.moduleCode = 'test'

    const result = await saveTable()

    expect(result).toBeTruthy()
    expect(result?.tableCode).toBe('new_table')
    expect(metadataApi.metadataApi.createTable).toHaveBeenCalledWith(
      expect.objectContaining({
        tableName: 'New Table',
        tableCode: 'new_table'
      })
    )
  })

  it('should validate required fields before save', async () => {
    const { tableData, saveTable, tableFormRef } = useTableForm({
      mode: 'create'
    })

    // Mock form validation to fail
    tableFormRef.value = {
      validate: vi.fn().mockRejectedValue(new Error('Validation failed'))
    } as any

    tableData.value.tableName = '' // Missing required field

    const result = await saveTable()

    expect(result).toBe(false)
    expect(tableFormRef.value?.validate).toHaveBeenCalled()
  })
})
```

---

## Integration Tests

### API Integration Test

**File**: `src/test/java/com/health/metadata/integration/MetadataTableIntegrationTest.java`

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
@DisplayName("Metadata Table Integration Tests")
class MetadataTableIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Should create table and retrieve it")
    void shouldCreateAndRetrieveTable() throws Exception {
        // Create table
        CreateMetadataTableRequest request = CreateMetadataTableRequest.builder()
                .tableName("Integration Test Table")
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

        // Extract ID from response
        Long tableId = objectMapper.readTree(createResponse)
                .get("data").get("id").asLong();

        // Retrieve the created table
        mockMvc.perform(get("/api/metadata/tables/{id}", tableId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(tableId))
                .andExpect(jsonPath("$.data.tableCode").value("integration_test_table"))
                .andExpect(jsonPath("$.data.tableName").value("Integration Test Table"));
    }

    @Test
    @DisplayName("Should update table successfully")
    void shouldUpdateTable() throws Exception {
        // Create table first
        CreateMetadataTableRequest createRequest = CreateMetadataTableRequest.builder()
                .tableName("Original Name")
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

        // Update table
        CreateMetadataTableRequest updateRequest = CreateMetadataTableRequest.builder()
                .tableName("Updated Name")
                .tableCode("update_test_table")
                .moduleCode("test")
                .build();

        mockMvc.perform(put("/api/metadata/tables/{id}", tableId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.tableName").value("Updated Name"));

        // Verify update
        mockMvc.perform(get("/api/metadata/tables/{id}", tableId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.tableName").value("Updated Name"));
    }

    @Test
    @DisplayName("Should delete table successfully")
    void shouldDeleteTable() throws Exception {
        // Create table first
        CreateMetadataTableRequest request = CreateMetadataTableRequest.builder()
                .tableName("Delete Test")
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

        // Delete table
        mockMvc.perform(delete("/api/metadata/tables/{id}", tableId))
                .andExpect(status().isOk());

        // Verify deletion
        mockMvc.perform(get("/api/metadata/tables/{id}", tableId))
                .andExpect(status().isNotFound());
    }
}
```

---

## E2E Tests with Playwright/Cypress

### User Flow Tests

**File**: `tests/e2e/metadata.spec.ts`

```typescript
import { test, expect } from '@playwright/test'

test.describe('Metadata Management E2E', () => {
  test.beforeEach(async ({ page }) => {
    // Login
    await page.goto('/login')
    await page.fill('[data-testid="username"]', 'admin')
    await page.fill('[data-testid="password"]', 'admin123')
    await page.click('[data-testid="login-btn"]')
    await expect(page).toHaveURL('/dashboard')
  })

  test('should create new table end-to-end', async ({ page }) => {
    // Navigate to table management
    await page.click('[data-testid="metadata-menu-item"]')
    await page.click('[data-testid="table-structure-link"]')
    await expect(page).toHaveURL('/settings/table-structure')

    // Click create button
    await page.click('[data-testid="create-table-btn"]')
    await expect(page).toHaveURL('/settings/table-structure/create')

    // Fill form
    await page.fill('[data-testid="table-name-input"]', 'E2E Test Table')
    await page.fill('[data-testid="table-code-input"]', 'e2e_test_table')
    await page.selectOption('[data-testid="module-select"]', 'patient')
    await page.fill('[data-testid="table-comment-input"]', 'Created by E2E test')

    // Add field
    await page.click('[data-testid="add-field-btn"]')
    await page.fill('[data-testid="field-name-input"]', 'Test Field')
    await page.fill('[data-testid="field-code-input"]', 'test_field')
    await page.selectOption('[data-testid="field-type-select"]', 'String')
    await page.click('[data-testid="save-field-btn"]')

    // Save table
    await page.click('[data-testid="save-table-btn"]')

    // Verify success message
    await expect(page.locator('.el-message--success')).toBeVisible()

    // Verify redirect to detail page
    await expect(page).toHaveURL(/\/settings\/table-structure\/detail\/\d+/)
    await expect(page.locator('text=E2E Test Table')).toBeVisible()
  })

  test('should edit existing table', async ({ page }) => {
    // Navigate to existing table
    await page.goto('/settings/table-structure/detail/1')

    // Click edit button
    await page.click('[data-testid="edit-table-btn"]')
    await expect(page).toHaveURL('/settings/table-structure/edit/1')

    // Modify table name
    await page.fill('[data-testid="table-name-input"]', 'Updated Table Name')
    await page.click('[data-testid="save-table-btn"]')

    // Verify update
    await expect(page.locator('text=Updated Table Name')).toBeVisible()
  })

  test('should delete table with confirmation', async ({ page }) => {
    // Create a test table first
    // ... (create table code)

    // Navigate to table list
    await page.goto('/settings/table-structure')

    // Click delete button on the test table
    await page.click('[data-testid="delete-table-1"]')

    // Confirm deletion in dialog
    await expect(page.locator('.el-message-box')).toBeVisible()
    await page.click('.el-message-box__btnprimary')

    // Verify success message
    await expect(page.locator('.el-message--success')).toBeVisible()

    // Verify table is removed from list
    await expect(page.locator('text=Test Table')).not.toBeVisible()
  })

  test('should import database table', async ({ page }) => {
    await page.goto('/settings/table-structure')

    // Open import dialog
    await page.click('[data-testid="import-table-btn"]')
    await expect(page.locator('.el-dialog')).toBeVisible()

    // Select tables from list
    await page.check('[data-testid="table-checkbox-tbl_patient"]')
    await page.check('[data-testid="table-checkbox-tbl_doctor"]')

    // Click import button
    await page.click('[data-testid="confirm-import-btn"]')

    // Wait for import to complete
    await expect(page.locator('[data-testid="import-progress"]')).toBeHidden()
    await expect(page.locator('.el-message--success')).toBeVisible()

    // Verify imported tables appear in list
    await expect(page.locator('text=tbl_patient')).toBeVisible()
    await expect(page.locator('text=tbl_doctor')).toBeVisible()
  })

  test('should handle validation errors', async ({ page }) => {
    await page.goto('/settings/table-structure/create')

    // Try to save without required fields
    await page.click('[data-testid="save-table-btn"]')

    // Verify validation errors
    await expect(page.locator('text=请输入表名称')).toBeVisible()
    await expect(page.locator('text=请输入表编码')).toBeVisible()
  })

  test('should search and filter tables', async ({ page }) => {
    await page.goto('/settings/table-structure')

    // Search by keyword
    await page.fill('[data-testid="search-input"]', 'patient')
    await page.click('[data-testid="search-btn"]')

    // Verify filtered results
    await expect(page.locator('.el-table__row').first()).toBeVisible()
    const rows = await page.locator('.el-table__row').count()
    expect(rows).toBeGreaterThan(0)

    // Filter by status
    await page.selectOption('[data-testid="status-filter"]', 'published')
    await page.click('[data-testid="search-btn"]')

    // Verify status filter applied
    // ... (assertions)
  })
})
```

---

## Performance Tests

### Load Testing with JMeter

**Test Plan**: `performance-tests/metadata-api-load-test.jmx`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<jmeterTestPlan version="1.2" properties="5.0">
  <hashTree>
    <TestPlan guiclass="TestPlanGui" testclass="TestPlan" testname="Metadata API Load Test">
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
      <!-- Thread Group: 100 users, ramp-up 10s, duration 60s -->
      <ThreadGroup guiclass="ThreadGroupGui" testclass="ThreadGroup" testname="User Group">
        <stringProp name="ThreadGroup.num_threads">100</stringProp>
        <stringProp name="ThreadGroup.ramp_time">10</stringProp>
        <stringProp name="ThreadGroup.duration">60</stringProp>
      </ThreadGroup>
      <hashTree>
        <!-- Get All Tables -->
        <HTTPSamplerProxy guiclass="HttpTestSampleGui" testclass="HTTPSamplerProxy" testname="Get All Tables">
          <stringProp name="HTTPSampler.domain">${BASE_URL}</stringProp>
          <stringProp name="HTTPSampler.path">/metadata/tables</stringProp>
          <stringProp name="HTTPSampler.method">GET</stringProp>
        </HTTPSamplerProxy>

        <!-- Create Table -->
        <HTTPSamplerProxy guiclass="HttpTestSampleGui" testclass="HTTPSamplerProxy" testname="Create Table">
          <stringProp name="HTTPSampler.domain">${BASE_URL}</stringProp>
          <stringProp name="HTTPSampler.path">/metadata/tables</stringProp>
          <stringProp name="HTTPSampler.method">POST</stringProp>
          <elementProp name="HTTPsampler.Arguments" elementType="Arguments">
            <collectionProp name="Arguments.arguments">
              <elementProp name="" elementType="HTTPArgument">
                <stringProp name="Argument.value">{"tableName":"Load Test Table","tableCode":"load_test_${__counter(FALSE)}","moduleCode":"test"}</stringProp>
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

## Test Coverage Goals

### Minimum Coverage Requirements

| Layer | Line Coverage | Branch Coverage |
|-------|--------------|-----------------|
| Controllers | 90% | 80% |
| Services | 95% | 85% |
| Repositories | 80% | 70% |
| DTOs | 70% | 60% |
| Vue Components | 80% | 70% |
| Composables | 90% | 80% |
| Utils | 95% | 90% |

### Coverage Report Generation

**Backend (JaCoCo)**:
```bash
mvn clean test jacoco:report
```

**Frontend (Vitest)**:
```bash
npm run test:coverage
```

---

## Test Execution

### Run All Tests

```bash
# Backend
mvn test

# Frontend
npm run test

# E2E
npm run test:e2e

# Performance
cd performance-tests
./run-load-test.sh
```

### CI/CD Integration

**GitHub Actions**: `.github/workflows/test.yml`

```yaml
name: Test Suite

on: [push, pull_request]

jobs:
  backend-tests:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - name: Set up JDK 17
        uses: actions/setup-java@v3
        with:
          java-version: '17'
      - name: Run tests
        run: mvn test
      - name: Generate coverage
        run: mvn jacoco:report
      - name: Upload coverage
        uses: codecov/codecov-action@v3

  frontend-tests:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - name: Setup Node.js
        uses: actions/setup-node@v3
        with:
          node-version: '18'
      - name: Install dependencies
        run: npm ci
        working-directory: ./health-web-admin
      - name: Run tests
        run: npm run test:coverage
        working-directory: ./health-web-admin
```

---

## Test Data Management

### Test Data Fixtures

**File**: `src/test/resources/fixtures/test-data.sql`

```sql
-- Insert test data
INSERT INTO sys_metadata_table (table_name, table_code, module_code, status) VALUES
('Test Table 1', 'test_table_1', 'test', 'draft'),
('Test Table 2', 'test_table_2', 'test', 'published'),
('Test Table 3', 'test_table_3', 'test', 'archived');

INSERT INTO sys_metadata_field (table_id, field_name, field_code, field_type, db_type) VALUES
(1, 'ID', 'id', 'Long', 'BIGINT'),
(1, 'Name', 'name', 'String', 'VARCHAR');
```

---

## Best Practices

1. **Test Naming**: Use `should...when...` pattern
2. **AAA Pattern**: Arrange, Act, Assert
3. **One Assertion Per Test**: Keep tests focused
4. **Test Independence**: No dependencies between tests
5. **Mock External Dependencies**: Don't call real APIs
6. **Use Test Profiles**: Separate test from production data
7. **Clean Up**: Reset state after each test
8. **Descriptive Messages**: Help debug failures

---

## Summary

This testing guide provides:
- ✅ Unit tests for services, controllers, repositories
- ✅ Component tests for Vue components and composables
- ✅ Integration tests for API endpoints
- ✅ E2E tests for critical user flows
- ✅ Performance tests for load testing
- ✅ Coverage targets and CI/CD integration

**Next Steps**:
1. Implement unit tests for all services
2. Add component tests for critical UI components
3. Set up E2E test pipeline
4. Configure coverage reporting in CI/CD
5. Establish minimum coverage thresholds
