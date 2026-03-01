package com.health.user.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.user.dto.CreateRoleRequest;
import com.health.user.dto.RoleDTO;
import com.health.user.dto.UpdateRoleRequest;
import com.health.user.service.RoleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 角色管理控制器API测试
 * 使用@WebMvcTest仅测试Web层，不加载完整应用上下文
 */
@WebMvcTest(controllers = RoleController.class,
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
@DisplayName("角色管理控制器API测试")
class RoleControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private RoleService roleService;

    private RoleDTO mockRole;

    @BeforeEach
    void setUp() {
        mockRole = new RoleDTO();
        mockRole.setId(1L);
        mockRole.setName("医生");
        mockRole.setCode("DOCTOR");
        mockRole.setDescription("医生角色");
    }

    @Test
    @DisplayName("GET /roles - 获取所有角色成功")
    void getAllRoles_Success() throws Exception {
        // Given
        List<RoleDTO> roles = Arrays.asList(mockRole);
        when(roleService.getAllRoles()).thenReturn(roles);

        // When & Then
        mockMvc.perform(get("/roles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].id").value(1L))
                .andExpect(jsonPath("$.data[0].code").value("DOCTOR"));

        verify(roleService).getAllRoles();
    }

    @Test
    @DisplayName("GET /roles/{id} - 获取角色详情成功")
    void getRoleById_Success() throws Exception {
        // Given
        when(roleService.getRoleById(1L)).thenReturn(mockRole);

        // When & Then
        mockMvc.perform(get("/roles/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1L))
                .andExpect(jsonPath("$.data.code").value("DOCTOR"));

        verify(roleService).getRoleById(1L);
    }

    @Test
    @DisplayName("POST /roles - 创建角色成功")
    void createRole_Success() throws Exception {
        // Given
        CreateRoleRequest request = new CreateRoleRequest();
        request.setName("护士");
        request.setCode("NURSE");
        request.setDescription("护士角色");

        RoleDTO newRole = new RoleDTO();
        newRole.setId(2L);
        newRole.setName("护士");
        newRole.setCode("NURSE");

        when(roleService.createRole(any(CreateRoleRequest.class))).thenReturn(newRole);

        // When & Then
        mockMvc.perform(post("/roles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("角色创建成功"))
                .andExpect(jsonPath("$.data.code").value("NURSE"));

        verify(roleService).createRole(any(CreateRoleRequest.class));
    }

    @Test
    @DisplayName("PUT /roles/{id} - 更新角色成功")
    void updateRole_Success() throws Exception {
        // Given
        UpdateRoleRequest request = new UpdateRoleRequest();
        request.setName("主任医师");
        request.setDescription("主任医师角色");

        RoleDTO updatedRole = new RoleDTO();
        updatedRole.setId(1L);
        updatedRole.setName("主任医师");
        updatedRole.setCode("DOCTOR");

        when(roleService.updateRole(eq(1L), any(UpdateRoleRequest.class))).thenReturn(updatedRole);

        // When & Then
        mockMvc.perform(put("/roles/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("角色更新成功"))
                .andExpect(jsonPath("$.data.name").value("主任医师"));

        verify(roleService).updateRole(eq(1L), any(UpdateRoleRequest.class));
    }

    @Test
    @DisplayName("DELETE /roles/{id} - 删除角色成功")
    void deleteRole_Success() throws Exception {
        // When & Then
        mockMvc.perform(delete("/roles/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("角色删除成功"));

        verify(roleService).deleteRole(1L);
    }
}
