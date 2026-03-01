package com.health.user.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.user.dto.CreatePermissionRequest;
import com.health.user.dto.UpdatePermissionRequest;
import com.health.user.entity.Permission;
import com.health.user.service.PermissionService;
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
 * 权限管理控制器API测试
 * 使用@WebMvcTest仅测试Web层，不加载完整应用上下文
 */
@WebMvcTest(controllers = PermissionController.class,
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
@DisplayName("权限管理控制器API测试")
class PermissionControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PermissionService permissionService;

    private Permission mockPermission;

    @BeforeEach
    void setUp() {
        mockPermission = new Permission();
        mockPermission.setId(1L);
        mockPermission.setCode("patient:read");
        mockPermission.setName("患者查看");
        mockPermission.setResourceType("api");
        mockPermission.setResourcePath("/api/patients/**");
        mockPermission.setDescription("查看患者信息");
    }

    @Test
    @DisplayName("GET /permissions - 获取所有权限成功")
    void getAllPermissions_Success() throws Exception {
        // Given
        List<Permission> permissions = Arrays.asList(mockPermission);
        when(permissionService.getAllPermissions()).thenReturn(permissions);

        // When & Then
        mockMvc.perform(get("/permissions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].id").value(1L))
                .andExpect(jsonPath("$.data[0].code").value("patient:read"));

        verify(permissionService).getAllPermissions();
    }

    @Test
    @DisplayName("GET /permissions/{id} - 获取权限详情成功")
    void getPermissionById_Success() throws Exception {
        // Given
        when(permissionService.getPermissionById(1L)).thenReturn(mockPermission);

        // When & Then
        mockMvc.perform(get("/permissions/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1L))
                .andExpect(jsonPath("$.data.code").value("patient:read"));

        verify(permissionService).getPermissionById(1L);
    }

    @Test
    @DisplayName("GET /permissions/code/{code} - 根据编码获取权限成功")
    void getPermissionByCode_Success() throws Exception {
        // Given
        when(permissionService.getPermissionByCode("patient:read")).thenReturn(mockPermission);

        // When & Then
        mockMvc.perform(get("/permissions/code/patient:read"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.code").value("patient:read"));

        verify(permissionService).getPermissionByCode("patient:read");
    }

    @Test
    @DisplayName("GET /permissions/resource/{type} - 根据资源类型获取权限成功")
    void getPermissionsByResourceType_Success() throws Exception {
        // Given
        List<Permission> permissions = Arrays.asList(mockPermission);
        when(permissionService.getPermissionsByResourceType("api")).thenReturn(permissions);

        // When & Then
        mockMvc.perform(get("/permissions/resource/api"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].resourceType").value("api"));

        verify(permissionService).getPermissionsByResourceType("api");
    }

    @Test
    @DisplayName("POST /permissions - 创建权限成功")
    void createPermission_Success() throws Exception {
        // Given
        CreatePermissionRequest request = new CreatePermissionRequest();
        request.setCode("patient:write");
        request.setName("患者编辑");
        request.setResourceType("api");
        request.setResourcePath("/api/patients/**");
        request.setDescription("编辑患者信息");

        Permission newPermission = new Permission();
        newPermission.setId(2L);
        newPermission.setCode("patient:write");
        newPermission.setName("患者编辑");

        when(permissionService.createPermission(any(CreatePermissionRequest.class))).thenReturn(newPermission);

        // When & Then
        mockMvc.perform(post("/permissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("权限创建成功"))
                .andExpect(jsonPath("$.data.code").value("patient:write"));

        verify(permissionService).createPermission(any(CreatePermissionRequest.class));
    }

    @Test
    @DisplayName("PUT /permissions/{id} - 更新权限成功")
    void updatePermission_Success() throws Exception {
        // Given
        UpdatePermissionRequest request = new UpdatePermissionRequest();
        request.setName("患者查看权限");
        request.setDescription("查看患者信息的权限");

        Permission updatedPermission = new Permission();
        updatedPermission.setId(1L);
        updatedPermission.setCode("patient:read");
        updatedPermission.setName("患者查看权限");
        updatedPermission.setDescription("查看患者信息的权限");

        when(permissionService.updatePermission(eq(1L), any(UpdatePermissionRequest.class))).thenReturn(updatedPermission);

        // When & Then
        mockMvc.perform(put("/permissions/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("权限更新成功"))
                .andExpect(jsonPath("$.data.name").value("患者查看权限"));

        verify(permissionService).updatePermission(eq(1L), any(UpdatePermissionRequest.class));
    }

    @Test
    @DisplayName("DELETE /permissions/{id} - 删除权限成功")
    void deletePermission_Success() throws Exception {
        // When & Then
        mockMvc.perform(delete("/permissions/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("权限删除成功"));

        verify(permissionService).deletePermission(1L);
    }
}
