package com.health.user.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.user.dto.CreateStaffRequest;
import com.health.user.dto.StaffDTO;
import com.health.user.dto.UpdateStaffRequest;
import com.health.user.service.StaffService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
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
 * 员工管理控制器API测试
 * 使用@WebMvcTest仅测试Web层，不加载完整应用上下文
 */
@WebMvcTest(controllers = StaffController.class,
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
@DisplayName("员工管理控制器API测试")
class StaffControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private StaffService staffService;

    private StaffDTO mockStaff;

    @BeforeEach
    void setUp() {
        mockStaff = new StaffDTO();
        mockStaff.setId(1L);
        mockStaff.setEmployeeNo("EMP001");
        mockStaff.setName("张医生");
        mockStaff.setDepartmentId(1L);
        mockStaff.setDepartmentName("内科");
        mockStaff.setPosition("主治医师");
        mockStaff.setTitle("副主任医师");
        mockStaff.setPhone("13800138001");
        mockStaff.setEmail("zhang@example.com");
        mockStaff.setGender("男");
        mockStaff.setIsActive(1);
        mockStaff.setIsSystem(0);
        mockStaff.setCreatedAt(LocalDateTime.now());
        mockStaff.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    @DisplayName("POST /staff - 创建员工成功")
    void createStaff_Success() throws Exception {
        // Given
        CreateStaffRequest request = new CreateStaffRequest();
        request.setEmployeeNo("EMP002");
        request.setName("李医生");
        request.setDepartmentId(1L);
        request.setPosition("住院医师");
        request.setPhone("13900139000");
        request.setEmail("li@example.com");
        request.setGender("女");
        request.setIsActive(1);

        StaffDTO newStaff = new StaffDTO();
        newStaff.setId(2L);
        newStaff.setEmployeeNo("EMP002");
        newStaff.setName("李医生");

        when(staffService.createStaff(any(CreateStaffRequest.class))).thenReturn(newStaff);

        // When & Then
        mockMvc.perform(post("/staff")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("员工创建成功"))
                .andExpect(jsonPath("$.data.id").value(2L))
                .andExpect(jsonPath("$.data.name").value("李医生"));

        verify(staffService).createStaff(any(CreateStaffRequest.class));
    }

    @Test
    @DisplayName("GET /staff - 获取所有员工列表成功")
    void getAllStaff_Success() throws Exception {
        // Given
        List<StaffDTO> staffList = Arrays.asList(mockStaff);
        when(staffService.getAllStaff()).thenReturn(staffList);

        // When & Then
        mockMvc.perform(get("/staff"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].id").value(1L))
                .andExpect(jsonPath("$.data[0].name").value("张医生"));

        verify(staffService).getAllStaff();
    }

    @Test
    @DisplayName("GET /staff/active - 获取在职员工列表成功")
    void getActiveStaff_Success() throws Exception {
        // Given
        List<StaffDTO> staffList = Arrays.asList(mockStaff);
        when(staffService.getActiveStaff()).thenReturn(staffList);

        // When & Then
        mockMvc.perform(get("/staff/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].isActive").value(1));

        verify(staffService).getActiveStaff();
    }

    @Test
    @DisplayName("GET /staff/page - 分页查询员工成功")
    void getStaffPage_Success() throws Exception {
        // Given
        Page<StaffDTO> page = new PageImpl<>(Arrays.asList(mockStaff));
        when(staffService.getStaff(any())).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/staff/page?page=0&size=20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.content[0].id").value(1L));

        verify(staffService).getStaff(any());
    }

    @Test
    @DisplayName("GET /staff/{id} - 获取员工详情成功")
    void getStaffById_Success() throws Exception {
        // Given
        when(staffService.getStaffById(1L)).thenReturn(mockStaff);

        // When & Then
        mockMvc.perform(get("/staff/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1L))
                .andExpect(jsonPath("$.data.name").value("张医生"));

        verify(staffService).getStaffById(1L);
    }

    @Test
    @DisplayName("GET /staff/department/{departmentId} - 按科室获取员工成功")
    void getStaffByDepartment_Success() throws Exception {
        // Given
        List<StaffDTO> staffList = Arrays.asList(mockStaff);
        when(staffService.getStaffByDepartment(1L)).thenReturn(staffList);

        // When & Then
        mockMvc.perform(get("/staff/department/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].departmentId").value(1L));

        verify(staffService).getStaffByDepartment(1L);
    }

    @Test
    @DisplayName("GET /staff/department/{departmentId}/active - 按科室获取在职员工成功")
    void getActiveStaffByDepartment_Success() throws Exception {
        // Given
        List<StaffDTO> staffList = Arrays.asList(mockStaff);
        when(staffService.getActiveStaffByDepartment(1L)).thenReturn(staffList);

        // When & Then
        mockMvc.perform(get("/staff/department/1/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].departmentId").value(1L))
                .andExpect(jsonPath("$.data[0].isActive").value(1));

        verify(staffService).getActiveStaffByDepartment(1L);
    }

    @Test
    @DisplayName("PUT /staff/{id} - 更新员工成功")
    void updateStaff_Success() throws Exception {
        // Given
        UpdateStaffRequest request = new UpdateStaffRequest();
        request.setPosition("主任医师");
        request.setPhone("13800138888");

        StaffDTO updatedStaff = new StaffDTO();
        updatedStaff.setId(1L);
        updatedStaff.setName("张医生");
        updatedStaff.setPosition("主任医师");

        when(staffService.updateStaff(eq(1L), any(UpdateStaffRequest.class))).thenReturn(updatedStaff);

        // When & Then
        mockMvc.perform(put("/staff/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("员工更新成功"))
                .andExpect(jsonPath("$.data.position").value("主任医师"));

        verify(staffService).updateStaff(eq(1L), any(UpdateStaffRequest.class));
    }

    @Test
    @DisplayName("DELETE /staff/{id} - 删除员工成功")
    void deleteStaff_Success() throws Exception {
        // When & Then
        mockMvc.perform(delete("/staff/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("员工删除成功"));

        verify(staffService).deleteStaff(1L);
    }
}
