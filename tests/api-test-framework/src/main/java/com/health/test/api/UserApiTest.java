package com.health.test.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.test.assertion.ApiAssertions;
import com.health.test.client.HttpClient;
import com.health.test.config.TestConfig;
import com.health.test.utils.TestUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 用户服务API测试
 * 测试用户、员工、角色、权限、部门管理等功能
 */
@Slf4j
@SpringBootTest
@RequiredArgsConstructor
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UserApiTest {

    @Autowired
    private HttpClient httpClient;

    @Autowired
    private ApiAssertions assertions;

    @Autowired
    private TestUtils testUtils;

    @Autowired
    private TestConfig testConfig;

    private static String testToken;
    private static Long testUserId;
    private static Long testStaffId;
    private static Long testRoleId;
    private static Long testDepartmentId;
    private static TestUtils.TestContext testContext;

    @BeforeAll
    static void setUp(TestUtils testUtils) {
        testContext = testUtils.createContext();
        log.info("===== 用户服务API测试开始 =====");
    }

    @AfterAll
    static void tearDown() {
        log.info("===== 用户服务API测试结束 =====");
    }

    // ==================== 用户管理接口测试 ====================

    @Test
    @Order(1)
    @DisplayName("TEST-API-001-05-01-01: 获取当前用户资料")
    void testGetCurrentUserProfile() {
        // Given
        loginIfNeeded();
        String url = testConfig.getUserServiceUrl() + "/user/profile";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertContainsField(response, "userId");
        assertions.assertContainsField(response, "username");

        log.info("获取当前用户资料成功");
    }

    @Test
    @Order(2)
    @DisplayName("TEST-API-001-05-01-02: 获取指定用户资料")
    void testGetUserProfileById() {
        // Given
        loginIfNeeded();
        String url = testConfig.getUserServiceUrl() + "/user/profile/1";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        // 可能返回404如果用户不存在
        assertTrue(response.getStatusCode() == 200 || response.getStatusCode() == 404);

        log.info("获取指定用户资料响应: statusCode={}", response.getStatusCode());
    }

    @Test
    @Order(3)
    @DisplayName("TEST-API-001-05-01-03: 更新当前用户资料")
    void testUpdateCurrentUserProfile() {
        // Given
        loginIfNeeded();
        String url = testConfig.getUserServiceUrl() + "/user/profile";

        Map<String, Object> updateData = new HashMap<>();
        updateData.put("realName", "测试用户更新");
        updateData.put("phone", "13800138001");
        updateData.put("email", "test@example.com");

        // When
        HttpClient.HttpResponse<?> response = httpClient.put(url, testToken, updateData, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("更新当前用户资料成功");
    }

    @Test
    @Order(4)
    @DisplayName("TEST-API-001-05-01-04: 更新用户偏好设置")
    void testUpdateCurrentUserPreferences() {
        // Given
        loginIfNeeded();
        String url = testConfig.getUserServiceUrl() + "/user/preferences";

        Map<String, Object> preferences = new HashMap<>();
        preferences.put("language", "zh-CN");
        preferences.put("theme", "light");
        preferences.put("notificationEnabled", true);

        // When
        HttpClient.HttpResponse<?> response = httpClient.put(url, testToken, preferences, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("更新用户偏好设置成功");
    }

    // ==================== 员工管理接口测试 ====================

    @Test
    @Order(5)
    @DisplayName("TEST-API-001-05-02-01: 获取所有员工")
    void testGetAllStaff() {
        // Given
        loginIfNeeded();
        String url = testConfig.getUserServiceUrl() + "/staff";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取所有员工成功");
    }

    @Test
    @Order(6)
    @DisplayName("TEST-API-001-05-02-02: 获取在职员工")
    void testGetActiveStaff() {
        // Given
        loginIfNeeded();
        String url = testConfig.getUserServiceUrl() + "/staff/active";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取在职员工成功");
    }

    @Test
    @Order(7)
    @DisplayName("TEST-API-001-05-02-03: 分页查询员工")
    void testGetStaffPage() {
        // Given
        loginIfNeeded();
        String url = testConfig.getUserServiceUrl() + "/staff/page?page=0&size=20";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("分页查询员工成功");
    }

    @Test
    @Order(8)
    @DisplayName("TEST-API-001-05-02-04: 根据ID获取员工")
    void testGetStaffById() {
        // Given
        loginIfNeeded();
        String url = testConfig.getUserServiceUrl() + "/staff/1";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        // 可能返回404如果员工不存在
        assertTrue(response.getStatusCode() == 200 || response.getStatusCode() == 404);

        log.info("根据ID获取员工响应: statusCode={}", response.getStatusCode());
    }

    @Test
    @Order(9)
    @DisplayName("TEST-API-001-05-02-05: 根据科室获取员工")
    void testGetStaffByDepartment() {
        // Given
        loginIfNeeded();
        String url = testConfig.getUserServiceUrl() + "/staff/department/1";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("根据科室获取员工成功");
    }

    // ==================== 角色管理接口测试 ====================

    @Test
    @Order(10)
    @DisplayName("TEST-API-001-05-03-01: 获取所有角色")
    void testGetAllRoles() {
        // Given
        loginIfNeeded();
        String url = testConfig.getUserServiceUrl() + "/roles";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取所有角色成功");
    }

    @Test
    @Order(11)
    @DisplayName("TEST-API-001-05-03-02: 根据ID获取角色")
    void testGetRoleById() {
        // Given
        loginIfNeeded();
        String url = testConfig.getUserServiceUrl() + "/roles/1";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        // 可能返回404如果角色不存在
        assertTrue(response.getStatusCode() == 200 || response.getStatusCode() == 404);

        log.info("根据ID获取角色响应: statusCode={}", response.getStatusCode());
    }

    @Test
    @Order(12)
    @DisplayName("TEST-API-001-05-03-03: 创建角色")
    void testCreateRole() {
        // Given
        loginIfNeeded();
        String url = testConfig.getUserServiceUrl() + "/roles";

        Map<String, Object> roleData = new HashMap<>();
        roleData.put("roleName", "测试角色" + testUtils.timestamp());
        roleData.put("roleCode", "TEST_ROLE_" + testUtils.timestamp());
        roleData.put("description", "测试角色描述");
        roleData.put("status", "ACTIVE");

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, roleData, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertContainsField(response, "id");

        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) response.getData();
        testRoleId = ((Number) data.get("id")).longValue();
        testContext.put("roleId", testRoleId);

        log.info("创建角色成功, ID: {}", testRoleId);
    }

    // ==================== 权限管理接口测试 ====================

    @Test
    @Order(13)
    @DisplayName("TEST-API-001-05-04-01: 获取所有权限")
    void testGetAllPermissions() {
        // Given
        loginIfNeeded();
        String url = testConfig.getUserServiceUrl() + "/permissions";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取所有权限成功");
    }

    @Test
    @Order(14)
    @DisplayName("TEST-API-001-05-04-02: 根据资源类型获取权限")
    void testGetPermissionsByResourceType() {
        // Given
        loginIfNeeded();
        String url = testConfig.getUserServiceUrl() + "/permissions/resource/api";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("根据资源类型获取权限成功");
    }

    // ==================== 科室管理接口测试 ====================

    @Test
    @Order(15)
    @DisplayName("TEST-API-001-05-05-01: 获取所有科室")
    void testGetAllDepartments() {
        // Given
        loginIfNeeded();
        String url = testConfig.getUserServiceUrl() + "/departments";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取所有科室成功");
    }

    @Test
    @Order(16)
    @DisplayName("TEST-API-001-05-05-02: 获取启用的科室")
    void testGetEnabledDepartments() {
        // Given
        loginIfNeeded();
        String url = testConfig.getUserServiceUrl() + "/departments/enabled";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取启用的科室成功");
    }

    @Test
    @Order(17)
    @DisplayName("TEST-API-001-05-05-03: 分页查询科室")
    void testGetDepartmentsPage() {
        // Given
        loginIfNeeded();
        String url = testConfig.getUserServiceUrl() + "/departments/page?page=0&size=20";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("分页查询科室成功");
    }

    @Test
    @Order(18)
    @DisplayName("TEST-API-001-05-05-04: 根据ID获取科室")
    void testGetDepartmentById() {
        // Given
        loginIfNeeded();
        String url = testConfig.getUserServiceUrl() + "/departments/1";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        // 可能返回404如果科室不存在
        assertTrue(response.getStatusCode() == 200 || response.getStatusCode() == 404);

        log.info("根据ID获取科室响应: statusCode={}", response.getStatusCode());
    }

    @Test
    @Order(19)
    @DisplayName("TEST-API-001-05-05-05: 根据类型获取科室")
    void testGetDepartmentsByType() {
        // Given
        loginIfNeeded();
        String url = testConfig.getUserServiceUrl() + "/departments/type/CLINICAL";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("根据类型获取科室成功");
    }

    @Test
    @Order(20)
    @DisplayName("TEST-API-001-05-05-06: 获取子科室")
    void testGetSubDepartments() {
        // Given
        loginIfNeeded();
        String url = testConfig.getUserServiceUrl() + "/departments/1/children";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取子科室成功");
    }

    // ==================== 辅助方法 ====================

    private void loginIfNeeded() {
        if (testToken == null) {
            String url = testConfig.getAuthServiceUrl() + "/auth/login";
            Map<String, Object> loginData = new HashMap<>();
            loginData.put("username", testConfig.getTestUsername());
            loginData.put("password", testConfig.getTestPassword());

            HttpClient.HttpResponse<?> response = httpClient.post(url, loginData, Map.class);

            if (response.isSuccess()) {
                @SuppressWarnings("unchecked")
                Map<String, Object> data = (Map<String, Object>) response.getData();
                testToken = (String) data.get("token");
                testContext.put("token", testToken);
                log.info("登录成功");
            }
        }
    }
}
