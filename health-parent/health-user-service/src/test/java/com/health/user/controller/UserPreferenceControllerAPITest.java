package com.health.user.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.common.context.UserContext;
import com.health.user.dto.ThemeDTO;
import com.health.user.dto.UserPreferenceDTO;
import com.health.user.service.UserPreferenceService;
import org.junit.jupiter.api.AfterEach;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 用户偏好设置控制器API测试
 * 使用@WebMvcTest仅测试Web层，不加载完整应用上下文
 */
@WebMvcTest(controllers = UserPreferenceController.class,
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
@DisplayName("用户偏好设置控制器API测试")
class UserPreferenceControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserPreferenceService userPreferenceService;

    private UserPreferenceDTO mockPreference;
    private ThemeDTO mockTheme;

    @BeforeEach
    void setUp() {
        // 设置测试用户上下文
        UserContext.set(new UserContext.UserInfo(1L, "testuser"));

        mockPreference = new UserPreferenceDTO();
        mockPreference.setId(1L);
        mockPreference.setUserId(1L);
        mockPreference.setPreferenceType("theme");
        mockPreference.setPreferenceData("{\"mode\":\"dark\"}");
        mockPreference.setCreatedAt(LocalDateTime.now().toString());
        mockPreference.setUpdatedAt(LocalDateTime.now().toString());

        mockTheme = new ThemeDTO();
        mockTheme.setMode("dark");
        mockTheme.setPrimaryColor("#1890ff");
        mockTheme.setFontSize("medium");
    }

    @AfterEach
    void tearDown() {
        // 清理用户上下文
        UserContext.clear();
    }

    @Test
    @DisplayName("GET /user/preferences - 获取用户所有偏好设置成功")
    void getUserPreferences_Success() throws Exception {
        // Given
        List<UserPreferenceDTO> preferences = Arrays.asList(mockPreference);
        when(userPreferenceService.getUserPreferences(1L)).thenReturn(preferences);

        // When & Then
        mockMvc.perform(get("/user/preferences"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("获取偏好成功"))
                .andExpect(jsonPath("$.data[0].preferenceType").value("theme"));

        verify(userPreferenceService).getUserPreferences(1L);
    }

    @Test
    @DisplayName("POST /user/preferences - 更新用户偏好成功")
    void updateUserPreferences_Success() throws Exception {
        // Given
        UserPreferenceDTO request = new UserPreferenceDTO();
        request.setPreferenceType("notification");
        request.setPreferenceData("{\"emailEnabled\":true}");

        UserPreferenceDTO updatedPreference = new UserPreferenceDTO();
        updatedPreference.setId(2L);
        updatedPreference.setPreferenceType("notification");
        updatedPreference.setPreferenceData("{\"emailEnabled\":true}");

        when(userPreferenceService.saveUserPreference(eq(1L), eq("notification"), any())).thenReturn(updatedPreference);

        // When & Then
        mockMvc.perform(post("/user/preferences")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("更新偏好成功"))
                .andExpect(jsonPath("$.data.preferenceType").value("notification"));

        verify(userPreferenceService).saveUserPreference(eq(1L), eq("notification"), any());
    }

    @Test
    @DisplayName("POST /user/preferences/reset/{preferenceType} - 重置偏好设置成功")
    void resetToDefaults_Success() throws Exception {
        // When & Then
        mockMvc.perform(post("/user/preferences/reset/theme"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("重置成功"));

        verify(userPreferenceService).deleteUserPreference(1L, "theme");
    }

    @Test
    @DisplayName("GET /user/preferences/theme - 获取主题设置成功")
    void getThemeSettings_Success() throws Exception {
        // Given
        when(userPreferenceService.getThemePreference(1L)).thenReturn(mockTheme);

        // When & Then
        mockMvc.perform(get("/user/preferences/theme"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("获取主题成功"))
                .andExpect(jsonPath("$.data.mode").value("dark"))
                .andExpect(jsonPath("$.data.primaryColor").value("#1890ff"));

        verify(userPreferenceService).getThemePreference(1L);
    }

    @Test
    @DisplayName("POST /user/preferences/theme - 更新主题设置成功")
    void updateThemeSettings_Success() throws Exception {
        // Given
        ThemeDTO request = new ThemeDTO();
        request.setMode("light");
        request.setPrimaryColor("#52c41a");
        request.setFontSize("large");

        UserPreferenceDTO updatedPreference = new UserPreferenceDTO();
        updatedPreference.setId(1L);
        updatedPreference.setPreferenceType("theme");

        when(userPreferenceService.saveUserPreference(eq(1L), eq("theme"), any())).thenReturn(updatedPreference);

        // When & Then
        mockMvc.perform(post("/user/preferences/theme")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("更新主题成功"));

        verify(userPreferenceService).saveUserPreference(eq(1L), eq("theme"), any());
    }

    @Test
    @DisplayName("GET /user/preferences/notification - 获取通知设置成功")
    void getNotificationSettings_Success() throws Exception {
        // Given
        UserPreferenceDTO notificationPreference = new UserPreferenceDTO();
        notificationPreference.setId(1L);
        notificationPreference.setUserId(1L);
        notificationPreference.setPreferenceType("notification");
        notificationPreference.setPreferenceData("{\"emailEnabled\":true}");
        notificationPreference.setCreatedAt(LocalDateTime.now().toString());
        notificationPreference.setUpdatedAt(LocalDateTime.now().toString());
        when(userPreferenceService.getUserPreference(1L, "notification")).thenReturn(notificationPreference);

        // When & Then
        mockMvc.perform(get("/user/preferences/notification"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("获取通知设置成功"))
                .andExpect(jsonPath("$.data.preferenceType").value("notification"));

        verify(userPreferenceService).getUserPreference(1L, "notification");
    }

    @Test
    @DisplayName("POST /user/preferences/notification - 更新通知设置成功")
    void updateNotificationSettings_Success() throws Exception {
        // Given
        Map<String, Object> request = new HashMap<>();
        request.put("emailEnabled", true);
        request.put("smsEnabled", false);

        UserPreferenceDTO updatedPreference = new UserPreferenceDTO();
        updatedPreference.setId(1L);
        updatedPreference.setPreferenceType("notification");

        when(userPreferenceService.saveUserPreference(eq(1L), eq("notification"), any())).thenReturn(updatedPreference);

        // When & Then
        mockMvc.perform(post("/user/preferences/notification")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("更新通知设置成功"));

        verify(userPreferenceService).saveUserPreference(eq(1L), eq("notification"), any());
    }

    @Test
    @DisplayName("GET /user/preferences/privacy - 获取隐私设置成功")
    void getPrivacySettings_Success() throws Exception {
        // Given
        UserPreferenceDTO privacyPreference = new UserPreferenceDTO();
        privacyPreference.setId(1L);
        privacyPreference.setUserId(1L);
        privacyPreference.setPreferenceType("privacy");
        privacyPreference.setPreferenceData("{\"profileVisible\":true}");
        privacyPreference.setCreatedAt(LocalDateTime.now().toString());
        privacyPreference.setUpdatedAt(LocalDateTime.now().toString());
        when(userPreferenceService.getUserPreference(1L, "privacy")).thenReturn(privacyPreference);

        // When & Then
        mockMvc.perform(get("/user/preferences/privacy"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("获取隐私设置成功"))
                .andExpect(jsonPath("$.data.preferenceType").value("privacy"));

        verify(userPreferenceService).getUserPreference(1L, "privacy");
    }

    @Test
    @DisplayName("POST /user/preferences/privacy - 更新隐私设置成功")
    void updatePrivacySettings_Success() throws Exception {
        // Given
        Map<String, Object> request = new HashMap<>();
        request.put("profileVisible", true);
        request.put("dataSharingEnabled", false);

        UserPreferenceDTO updatedPreference = new UserPreferenceDTO();
        updatedPreference.setId(1L);
        updatedPreference.setPreferenceType("privacy");

        when(userPreferenceService.saveUserPreference(eq(1L), eq("privacy"), any())).thenReturn(updatedPreference);

        // When & Then
        mockMvc.perform(post("/user/preferences/privacy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("更新隐私设置成功"));

        verify(userPreferenceService).saveUserPreference(eq(1L), eq("privacy"), any());
    }

    @Test
    @DisplayName("GET /user/preferences/system - 获取系统设置成功")
    void getSystemSettings_Success() throws Exception {
        // Given
        UserPreferenceDTO systemPreference = new UserPreferenceDTO();
        systemPreference.setId(1L);
        systemPreference.setUserId(1L);
        systemPreference.setPreferenceType("system");
        systemPreference.setPreferenceData("{\"language\":\"zh-CN\"}");
        systemPreference.setCreatedAt(LocalDateTime.now().toString());
        systemPreference.setUpdatedAt(LocalDateTime.now().toString());
        when(userPreferenceService.getUserPreference(1L, "system")).thenReturn(systemPreference);

        // When & Then
        mockMvc.perform(get("/user/preferences/system"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("获取系统设置成功"))
                .andExpect(jsonPath("$.data.preferenceType").value("system"));

        verify(userPreferenceService).getUserPreference(1L, "system");
    }

    @Test
    @DisplayName("POST /user/preferences/system - 更新系统设置成功")
    void updateSystemSettings_Success() throws Exception {
        // Given
        Map<String, Object> request = new HashMap<>();
        request.put("language", "zh-CN");
        request.put("timezone", "Asia/Shanghai");

        UserPreferenceDTO updatedPreference = new UserPreferenceDTO();
        updatedPreference.setId(1L);
        updatedPreference.setPreferenceType("system");

        when(userPreferenceService.saveUserPreference(eq(1L), eq("system"), any())).thenReturn(updatedPreference);

        // When & Then
        mockMvc.perform(post("/user/preferences/system")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("更新系统设置成功"));

        verify(userPreferenceService).saveUserPreference(eq(1L), eq("system"), any());
    }
}
