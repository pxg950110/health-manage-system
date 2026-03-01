package com.health.user.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.user.dto.AssignRolesRequest;
import com.health.user.dto.CreateRoleRequest;
import com.health.user.dto.RoleDTO;
import com.health.user.dto.UpdateRoleRequest;
import com.health.user.service.RoleService;
import com.health.user.service.UserService;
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

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 用户角色管理控制器API测试
 * 使用@WebMvcTest仅测试Web层，不加载完整应用上下文
 */
@WebMvcTest(controllers = UserRoleController.class,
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
@DisplayName("用户角色管理控制器API测试")
class UserRoleControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    @MockBean
    private RoleService roleService;

    private RoleDTO mockRole;

    @BeforeEach
    void setUp() {
        mockRole = new RoleDTO();
        mockRole.setId(1L);
        mockRole.setName("管理员");
        mockRole.setCode("ADMIN");
        mockRole.setDescription("系统管理员角色");
        mockRole.setIsEnabled(1);
        mockRole.setCreatedAt(LocalDateTime.now());
        mockRole.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    @DisplayName("GET /user-roles - 获取所有角色列表成功")
    void getUserRoles_Success() throws Exception {
        // Given
        List<RoleDTO> roles = Arrays.asList(mockRole);
        when(roleService.getAllRoles()).thenReturn(roles);

        // When & Then
        mockMvc.perform(get("/user-roles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].id").value(1L))
                .andExpect(jsonPath("$.data[0].name").value("管理员"))
                .andExpect(jsonPath("$.data[0].code").value("ADMIN"));

        verify(roleService).getAllRoles();
    }

    @Test
    @DisplayName("POST /user-roles/assign - 为用户分配角色成功")
    void assignRoles_Success() throws Exception {
        // Given
        AssignRolesRequest request = new AssignRolesRequest();
        request.setUserIds(Arrays.asList(1L, 2L));
        request.setRoleIds(Arrays.asList(1L));

        // When & Then
        mockMvc.perform(post("/user-roles/assign")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("角色分配成功"));

        verify(userService).assignRolesToUsers(any(AssignRolesRequest.class));
    }

    @Test
    @DisplayName("GET /user-roles/{userId} - 获取用户的角色列表成功")
    void getUserRolesByUserId_Success() throws Exception {
        // Given
        List<RoleDTO> roles = Arrays.asList(mockRole);
        when(userService.getUserRolesByUserId(1L)).thenReturn(roles);

        // When & Then
        mockMvc.perform(get("/user-roles/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].id").value(1L))
                .andExpect(jsonPath("$.data[0].name").value("管理员"));

        verify(userService).getUserRolesByUserId(1L);
    }

    @Test
    @DisplayName("DELETE /user-roles/{userId}/{roleId} - 移除用户角色成功")
    void removeUserRole_Success() throws Exception {
        // When & Then
        mockMvc.perform(delete("/user-roles/1/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("角色移除成功"));

        verify(userService).removeUserRole(1L, 1L);
    }

    @Test
    @DisplayName("POST /user-roles - 创建角色成功")
    void createRole_Success() throws Exception {
        // Given
        CreateRoleRequest request = new CreateRoleRequest();
        request.setName("医生");
        request.setCode("DOCTOR");
        request.setDescription("医生角色");

        RoleDTO newRole = new RoleDTO();
        newRole.setId(2L);
        newRole.setName("医生");
        newRole.setCode("DOCTOR");
        newRole.setDescription("医生角色");

        when(roleService.createRole(any(CreateRoleRequest.class))).thenReturn(newRole);

        // When & Then
        mockMvc.perform(post("/user-roles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("角色创建成功"))
                .andExpect(jsonPath("$.data.id").value(2L))
                .andExpect(jsonPath("$.data.name").value("医生"));

        verify(roleService).createRole(any(CreateRoleRequest.class));
    }

    @Test
    @DisplayName("PUT /user-roles/{id} - 更新角色成功")
    void updateRole_Success() throws Exception {
        // Given
        UpdateRoleRequest request = new UpdateRoleRequest();
        request.setName("高级管理员");
        request.setDescription("系统高级管理员角色");

        RoleDTO updatedRole = new RoleDTO();
        updatedRole.setId(1L);
        updatedRole.setName("高级管理员");
        updatedRole.setCode("ADMIN");
        updatedRole.setDescription("系统高级管理员角色");

        when(roleService.updateRole(eq(1L), any(UpdateRoleRequest.class))).thenReturn(updatedRole);

        // When & Then
        mockMvc.perform(put("/user-roles/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("角色更新成功"))
                .andExpect(jsonPath("$.data.name").value("高级管理员"));

        verify(roleService).updateRole(eq(1L), any(UpdateRoleRequest.class));
    }
}
