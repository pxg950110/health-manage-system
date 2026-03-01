package com.health.user.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.user.dto.CreateDepartmentRequest;
import com.health.user.dto.DepartmentDTO;
import com.health.user.dto.UpdateDepartmentRequest;
import com.health.user.service.DepartmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 科室管理控制器API测试
 * 使用@WebMvcTest仅测试Web层，不加载完整应用上下文
 */
@WebMvcTest(controllers = DepartmentController.class,
    excludeAutoConfiguration = {
        org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration.class,
        org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration.class,
        org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration.class
    })
@ActiveProfiles("test")
@TestPropertySource(properties = {
    "spring.cloud.nacos.config.import-check.enabled=false",
    "spring.cloud.nacos.discovery.enabled=false",
    "spring.cloud.nacos.config.enabled=false",
    "spring.cloud.openfeign.enabled=false"
})
@DisplayName("科室管理控制器API测试")
class DepartmentControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private DepartmentService departmentService;

    private DepartmentDTO mockDepartment;

    @BeforeEach
    void setUp() {
        mockDepartment = new DepartmentDTO();
        mockDepartment.setId(1L);
        mockDepartment.setName("内科");
        mockDepartment.setCode("DEPT001");
        mockDepartment.setParentId(null);
        mockDepartment.setType("CLINICAL");
        mockDepartment.setDescription("临床内科科室");
        mockDepartment.setSortOrder(1);
        mockDepartment.setIsEnabled(1);
        mockDepartment.setIsSystem(0);
        mockDepartment.setCreatedAt(LocalDateTime.now());
        mockDepartment.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    @DisplayName("POST /departments - 创建科室成功")
    void createDepartment_Success() throws Exception {
        // Given
        CreateDepartmentRequest request = new CreateDepartmentRequest();
        request.setName("外科");
        request.setCode("DEPT002");
        request.setType("CLINICAL");
        request.setDescription("临床外科科室");
        request.setSortOrder(2);
        request.setIsEnabled(1);

        DepartmentDTO newDepartment = new DepartmentDTO();
        newDepartment.setId(2L);
        newDepartment.setName("外科");
        newDepartment.setCode("DEPT002");

        when(departmentService.createDepartment(any(CreateDepartmentRequest.class))).thenReturn(newDepartment);

        // When & Then
        mockMvc.perform(post("/departments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("科室创建成功"))
                .andExpect(jsonPath("$.data.id").value(2L))
                .andExpect(jsonPath("$.data.name").value("外科"));

        verify(departmentService).createDepartment(any(CreateDepartmentRequest.class));
    }

    @Test
    @DisplayName("GET /departments - 获取所有科室列表成功")
    void getAllDepartments_Success() throws Exception {
        // Given
        List<DepartmentDTO> departments = Arrays.asList(mockDepartment);
        when(departmentService.getAllDepartments()).thenReturn(departments);

        // When & Then
        mockMvc.perform(get("/departments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].id").value(1L))
                .andExpect(jsonPath("$.data[0].name").value("内科"));

        verify(departmentService).getAllDepartments();
    }

    @Test
    @DisplayName("GET /departments/enabled - 获取启用的科室列表成功")
    void getEnabledDepartments_Success() throws Exception {
        // Given
        List<DepartmentDTO> departments = Arrays.asList(mockDepartment);
        when(departmentService.getEnabledDepartments()).thenReturn(departments);

        // When & Then
        mockMvc.perform(get("/departments/enabled"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].isEnabled").value(1));

        verify(departmentService).getEnabledDepartments();
    }

    @Test
    @DisplayName("GET /departments/page - 分页查询科室成功")
    void getDepartmentsPage_Success() throws Exception {
        // Given
        Page<DepartmentDTO> page = new PageImpl<>(Arrays.asList(mockDepartment));
        when(departmentService.getDepartments(any())).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/departments/page?page=0&size=20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.content[0].id").value(1L));

        verify(departmentService).getDepartments(any());
    }

    @Test
    @DisplayName("GET /departments/{id} - 获取科室详情成功")
    void getDepartmentById_Success() throws Exception {
        // Given
        when(departmentService.getDepartmentById(1L)).thenReturn(mockDepartment);

        // When & Then
        mockMvc.perform(get("/departments/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1L))
                .andExpect(jsonPath("$.data.name").value("内科"));

        verify(departmentService).getDepartmentById(1L);
    }

    @Test
    @DisplayName("GET /departments/{id}/children - 获取子科室列表成功")
    void getSubDepartments_Success() throws Exception {
        // Given
        DepartmentDTO subDept = new DepartmentDTO();
        subDept.setId(2L);
        subDept.setName("心血管内科");
        subDept.setParentId(1L);

        List<DepartmentDTO> subDepartments = Arrays.asList(subDept);
        when(departmentService.getSubDepartments(1L)).thenReturn(subDepartments);

        // When & Then
        mockMvc.perform(get("/departments/1/children"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].parentId").value(1L))
                .andExpect(jsonPath("$.data[0].name").value("心血管内科"));

        verify(departmentService).getSubDepartments(1L);
    }

    @Test
    @DisplayName("GET /departments/type/{type} - 按类型获取科室成功")
    void getDepartmentsByType_Success() throws Exception {
        // Given
        List<DepartmentDTO> departments = Arrays.asList(mockDepartment);
        when(departmentService.getDepartmentsByType("CLINICAL")).thenReturn(departments);

        // When & Then
        mockMvc.perform(get("/departments/type/CLINICAL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].type").value("CLINICAL"));

        verify(departmentService).getDepartmentsByType("CLINICAL");
    }

    @Test
    @DisplayName("PUT /departments/{id} - 更新科室成功")
    void updateDepartment_Success() throws Exception {
        // Given
        UpdateDepartmentRequest request = new UpdateDepartmentRequest();
        request.setName("内科（更新）");
        request.setDescription("临床内科科室（更新）");

        DepartmentDTO updatedDepartment = new DepartmentDTO();
        updatedDepartment.setId(1L);
        updatedDepartment.setName("内科（更新）");
        updatedDepartment.setCode("DEPT001");

        when(departmentService.updateDepartment(eq(1L), any(UpdateDepartmentRequest.class))).thenReturn(updatedDepartment);

        // When & Then
        mockMvc.perform(put("/departments/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("科室更新成功"))
                .andExpect(jsonPath("$.data.name").value("内科（更新）"));

        verify(departmentService).updateDepartment(eq(1L), any(UpdateDepartmentRequest.class));
    }

    @Test
    @DisplayName("DELETE /departments/{id} - 删除科室成功")
    void deleteDepartment_Success() throws Exception {
        // When & Then
        mockMvc.perform(delete("/departments/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("科室删除成功"));

        verify(departmentService).deleteDepartment(1L);
    }
}
