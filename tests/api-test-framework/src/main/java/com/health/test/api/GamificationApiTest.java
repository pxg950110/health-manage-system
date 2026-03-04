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
 * 激励服务API测试
 * 测试积分、签到、徽章、任务、排行榜、奖励兑换等功能
 */
@Slf4j
@SpringBootTest
@RequiredArgsConstructor
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class GamificationApiTest {

    @Autowired
    private HttpClient httpClient;

    @Autowired
    private ApiAssertions assertions;

    @Autowired
    private TestUtils testUtils;

    @Autowired
    private TestConfig testConfig;

    private static String testToken;
    private static Long testPatientId = 10001L;
    private static Long testBadgeId;
    private static Long testTaskId;
    private static Long testRewardId;
    private static TestUtils.TestContext testContext;

    @BeforeAll
    static void setUp(TestUtils testUtils) {
        testContext = testUtils.createContext();
        log.info("===== 激励服务API测试开始 =====");
    }

    @AfterAll
    static void tearDown() {
        log.info("===== 激励服务API测试结束 =====");
    }

    // ==================== 积分接口测试 ====================

    @Test
    @Order(1)
    @DisplayName("TEST-API-001-06-01-01: 获取用户积分信息")
    void testGetUserPoints() {
        // Given
        loginIfNeeded();
        String url = testConfig.getGamificationServiceUrl() + "/api/gamification/points/" + testPatientId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertContainsField(response, "points");
        assertions.assertContainsField(response, "level");

        log.info("获取用户积分信息成功");
    }

    @Test
    @Order(2)
    @DisplayName("TEST-API-001-06-01-02: 获取积分交易记录")
    void testGetPointsTransactions() {
        // Given
        loginIfNeeded();
        String url = testConfig.getGamificationServiceUrl() + "/api/gamification/points/" + testPatientId + "/transactions";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取积分交易记录成功");
    }

    // ==================== 签到接口测试 ====================

    @Test
    @Order(3)
    @DisplayName("TEST-API-001-06-02-01: 用户签到")
    void testCheckIn() {
        // Given
        loginIfNeeded();
        String url = testConfig.getGamificationServiceUrl() + "/api/gamification/check-in/" + testPatientId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, null, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertContainsField(response, "success");

        log.info("用户签到成功");
    }

    @Test
    @Order(4)
    @DisplayName("TEST-API-001-06-02-02: 获取签到状态")
    void testGetCheckInStatus() {
        // Given
        loginIfNeeded();
        String url = testConfig.getGamificationServiceUrl() + "/api/gamification/check-in/" + testPatientId + "/status";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertContainsField(response, "checkedToday");
        assertions.assertContainsField(response, "consecutiveDays");

        log.info("获取签到状态成功");
    }

    // ==================== 徽章接口测试 ====================

    @Test
    @Order(5)
    @DisplayName("TEST-API-001-06-03-01: 获取所有徽章")
    void testGetAllBadges() {
        // Given
        loginIfNeeded();
        String url = testConfig.getGamificationServiceUrl() + "/api/gamification/badges";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取所有徽章成功");
    }

    @Test
    @Order(6)
    @DisplayName("TEST-API-001-06-03-02: 获取用户徽章")
    void testGetUserBadges() {
        // Given
        loginIfNeeded();
        String url = testConfig.getGamificationServiceUrl() + "/api/gamification/badges/" + testPatientId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取用户徽章成功");
    }

    @Test
    @Order(7)
    @DisplayName("TEST-API-001-06-03-03: 颁发徽章")
    void testAwardBadge() {
        // Given
        loginIfNeeded();
        String url = testConfig.getGamificationServiceUrl() + "/api/gamification/badges/" + testPatientId + "/award/1";

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, null, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("颁发徽章成功");
    }

    // ==================== 任务接口测试 ====================

    @Test
    @Order(8)
    @DisplayName("TEST-API-001-06-04-01: 获取每日任务")
    void testGetDailyTasks() {
        // Given
        loginIfNeeded();
        String url = testConfig.getGamificationServiceUrl() + "/api/gamification/tasks/daily";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取每日任务成功");
    }

    @Test
    @Order(9)
    @DisplayName("TEST-API-001-06-04-02: 获取用户任务进度")
    void testGetUserTasks() {
        // Given
        loginIfNeeded();
        String url = testConfig.getGamificationServiceUrl() + "/api/gamification/tasks/" + testPatientId;

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取用户任务进度成功");
    }

    @Test
    @Order(10)
    @DisplayName("TEST-API-001-06-04-03: 更新任务进度")
    void testUpdateTaskProgress() {
        // Given
        loginIfNeeded();
        String url = testConfig.getGamificationServiceUrl() + "/api/gamification/tasks/" + testPatientId + "/1/progress";

        Map<String, Object> progressData = new HashMap<>();
        progressData.put("currentValue", 50);

        // When
        HttpClient.HttpResponse<?> response = httpClient.put(url, testToken, progressData, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("更新任务进度成功");
    }

    @Test
    @Order(11)
    @DisplayName("TEST-API-001-06-04-04: 领取任务奖励")
    void testClaimTaskReward() {
        // Given
        loginIfNeeded();
        String url = testConfig.getGamificationServiceUrl() + "/api/gamification/tasks/" + testPatientId + "/1/claim";

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, null, Map.class);

        // Then
        // 可能返回400如果任务未完成
        assertTrue(response.getStatusCode() == 200 || response.getStatusCode() == 400);

        log.info("领取任务奖励响应: statusCode={}", response.getStatusCode());
    }

    // ==================== 排行榜接口测试 ====================

    @Test
    @Order(12)
    @DisplayName("TEST-API-001-06-05-01: 获取排行榜")
    void testGetLeaderboard() {
        // Given
        loginIfNeeded();
        String url = testConfig.getGamificationServiceUrl() + "/api/gamification/leaderboard?type=POINTS&period=ALL_TIME&limit=100";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取排行榜成功");
    }

    @Test
    @Order(13)
    @DisplayName("TEST-API-001-06-05-02: 获取用户排名")
    void testGetUserRank() {
        // Given
        loginIfNeeded();
        String url = testConfig.getGamificationServiceUrl() + "/api/gamification/leaderboard/" + testPatientId + "/rank?type=POINTS";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);
        assertions.assertContainsField(response, "rank");

        log.info("获取用户排名成功");
    }

    // ==================== 奖励兑换接口测试 ====================

    @Test
    @Order(14)
    @DisplayName("TEST-API-001-06-06-01: 获取可兑换奖励")
    void testGetAvailableRewards() {
        // Given
        loginIfNeeded();
        String url = testConfig.getGamificationServiceUrl() + "/api/gamification/rewards";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取可兑换奖励成功");
    }

    @Test
    @Order(15)
    @DisplayName("TEST-API-001-06-06-02: 兑换奖励")
    void testRedeemReward() {
        // Given
        loginIfNeeded();
        String url = testConfig.getGamificationServiceUrl() + "/api/gamification/rewards/" + testPatientId + "/redeem/1";

        Map<String, Object> redeemRequest = new HashMap<>();
        redeemRequest.put("quantity", 1);

        // When
        HttpClient.HttpResponse<?> response = httpClient.post(url, testToken, redeemRequest, Map.class);

        // Then
        // 可能返回400如果积分不足
        assertTrue(response.getStatusCode() == 200 || response.getStatusCode() == 400);

        log.info("兑换奖励响应: statusCode={}", response.getStatusCode());
    }

    @Test
    @Order(16)
    @DisplayName("TEST-API-001-06-06-03: 获取兑换记录")
    void testGetUserRedemptions() {
        // Given
        loginIfNeeded();
        String url = testConfig.getGamificationServiceUrl() + "/api/gamification/rewards/" + testPatientId + "/history";

        // When
        HttpClient.HttpResponse<?> response = httpClient.get(url, testToken, Map.class);

        // Then
        assertions.assertSuccess(response);

        log.info("获取兑换记录成功");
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
