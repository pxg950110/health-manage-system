package com.health.user.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.user.dto.UpdatePreferencesRequest;
import com.health.user.dto.UpdateProfileRequest;
import com.health.user.dto.UserProfileDTO;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 用户控制器API测试
 * 使用@WebMvcTest仅测试Web层，不加载完整应用上下文
 */
@WebMvcTest(controllers = UserController.class,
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
@DisplayName("用户控制器API测试")
class UserControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    private UserProfileDTO mockUserProfile;

    @BeforeEach
    void setUp() {
        mockUserProfile = new UserProfileDTO();
        mockUserProfile.setId(1L);
        mockUserProfile.setUsername("testuser");
        mockUserProfile.setEmail("test@example.com");
        mockUserProfile.setAvatarUrl("https://example.com/avatar.jpg");
        mockUserProfile.setIsActive(true);
    }

    @Test
    @DisplayName("GET /user/profile - 获取当前用户资料成功")
    void getCurrentUserProfile_Success() throws Exception {
        // Given
        when(userService.getCurrentUserProfile()).thenReturn(mockUserProfile);

        // When & Then
        mockMvc.perform(get("/user/profile"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1L))
                .andExpect(jsonPath("$.data.username").value("testuser"))
                .andExpect(jsonPath("$.data.email").value("test@example.com"));

        verify(userService).getCurrentUserProfile();
    }

    @Test
    @DisplayName("GET /user/profile/{userId} - 获取指定用户资料成功")
    void getUserProfile_Success() throws Exception {
        // Given
        when(userService.getUserProfile(1L)).thenReturn(mockUserProfile);

        // When & Then
        mockMvc.perform(get("/user/profile/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1L))
                .andExpect(jsonPath("$.data.username").value("testuser"));

        verify(userService).getUserProfile(1L);
    }

    @Test
    @DisplayName("PUT /user/profile - 更新用户资料成功")
    void updateCurrentUserProfile_Success() throws Exception {
        // Given
        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setEmail("newemail@example.com");
        request.setPreferences("{\"theme\":\"light\"}");

        UserProfileDTO updatedProfile = new UserProfileDTO();
        updatedProfile.setId(1L);
        updatedProfile.setEmail("newemail@example.com");

        when(userService.updateCurrentUserProfile(any(UpdateProfileRequest.class))).thenReturn(updatedProfile);

        // When & Then
        mockMvc.perform(put("/user/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("资料更新成功"))
                .andExpect(jsonPath("$.data.email").value("newemail@example.com"));

        verify(userService).updateCurrentUserProfile(any(UpdateProfileRequest.class));
    }

    @Test
    @DisplayName("PUT /user/preferences - 更新用户偏好设置成功")
    void updateCurrentUserPreferences_Success() throws Exception {
        // Given
        UpdatePreferencesRequest request = new UpdatePreferencesRequest();
        request.setPreferences("{\"language\":\"zh-CN\",\"timezone\":\"Asia/Shanghai\"}");

        // When & Then
        mockMvc.perform(put("/user/preferences")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("偏好设置更新成功"));

        verify(userService).updateCurrentUserPreferences(any(UpdatePreferencesRequest.class));
    }

    @Test
    @DisplayName("GET /user/health - 健康检查")
    void health() throws Exception {
        // When & Then
        mockMvc.perform(get("/user/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value("OK"));
    }
}
