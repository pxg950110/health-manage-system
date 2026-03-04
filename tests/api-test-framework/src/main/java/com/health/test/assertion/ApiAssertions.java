package com.health.test.assertion;

import com.health.test.client.HttpClient;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

/**
 * API断言工具类
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ApiAssertions {

    private final ObjectMapper objectMapper;

    /**
     * 断言响应成功
     */
    public void assertSuccess(HttpClient.HttpResponse<?> response) {
        assertNotNull(response, "响应不能为空");
        assertTrue(response.isSuccess(),
                "请求失败: statusCode=" + response.getStatusCode() + ", body=" + response.getRawBody());
    }

    /**
     * 断言响应状态码
     */
    public void assertStatusCode(HttpClient.HttpResponse<?> response, int expectedStatusCode) {
        assertNotNull(response, "响应不能为空");
        assertEquals(expectedStatusCode, response.getStatusCode(),
                "状态码不匹配: expected=" + expectedStatusCode + ", actual=" + response.getStatusCode());
    }

    /**
     * 断言响应包含数据
     */
    public void assertHasData(HttpClient.HttpResponse<?> response) {
        assertNotNull(response, "响应不能为空");
        assertNotNull(response.getData(), "响应数据不能为空");
    }

    /**
     * 断言响应字段值
     */
    public <T> void assertFieldEquals(HttpClient.HttpResponse<?> response, String fieldName, T expectedValue) {
        assertNotNull(response, "响应不能为空");
        assertHasData(response);

        try {
            String jsonBody = response.getRawBody();
            JsonNode root = objectMapper.readTree(jsonBody);
            JsonNode dataNode = root.get("data");

            if (dataNode != null && dataNode.isObject()) {
                JsonNode fieldNode = dataNode.get(fieldName);
                assertNotNull(fieldNode, "字段不存在: " + fieldName);

                if (expectedValue instanceof String) {
                    assertEquals(expectedValue, fieldNode.asText(),
                            "字段值不匹配: " + fieldName);
                } else if (expectedValue instanceof Integer) {
                    assertEquals(expectedValue, fieldNode.asInt(),
                            "字段值不匹配: " + fieldName);
                } else if (expectedValue instanceof Long) {
                    assertEquals(expectedValue, fieldNode.asLong(),
                            "字段值不匹配: " + fieldName);
                } else if (expectedValue instanceof Boolean) {
                    assertEquals(expectedValue, fieldNode.asBoolean(),
                            "字段值不匹配: " + fieldName);
                } else if (expectedValue instanceof Double) {
                    double expected = ((Double) expectedValue).doubleValue();
                    double actual = fieldNode.asDouble();
                    assertTrue(Math.abs(expected - actual) < 0.001,
                            "字段值不匹配: " + fieldName + " (期望=" + expected + ", 实际=" + actual + ")");
                }
            }
        } catch (Exception e) {
            fail("解析JSON失败: " + e.getMessage());
        }
    }

    /**
     * 断言响应时间
     */
    public void assertResponseTime(Duration actualDuration, Duration maxExpectedDuration) {
        assertTrue(actualDuration.compareTo(maxExpectedDuration) <= 0,
                "响应时间超过预期: actual=" + actualDuration.toMillis() + "ms, max=" + maxExpectedDuration.toMillis() + "ms");
    }

    /**
     * 断言响应包含字段
     */
    public void assertContainsField(HttpClient.HttpResponse<?> response, String fieldName) {
        assertNotNull(response, "响应不能为空");
        assertHasData(response);

        try {
            String jsonBody = response.getRawBody();
            JsonNode root = objectMapper.readTree(jsonBody);
            JsonNode dataNode = root.get("data");

            assertNotNull(dataNode, "响应中不存在data节点");
            assertTrue(dataNode.has(fieldName), "响应中不包含字段: " + fieldName);
        } catch (Exception e) {
            fail("解析JSON失败: " + e.getMessage());
        }
    }

    /**
     * 断言列表响应数量
     */
    public void assertListSize(HttpClient.HttpResponse<?> response, int expectedSize) {
        assertNotNull(response, "响应不能为空");
        assertHasData(response);

        try {
            String jsonBody = response.getRawBody();
            JsonNode root = objectMapper.readTree(jsonBody);
            JsonNode dataNode = root.get("data");

            assertNotNull(dataNode, "响应中不存在data节点");

            JsonNode itemsNode = dataNode.get("items");
            if (itemsNode != null && itemsNode.isArray()) {
                assertEquals(expectedSize, itemsNode.size(),
                        "列表数量不匹配: expected=" + expectedSize + ", actual=" + itemsNode.size());
            } else if (dataNode.isArray()) {
                assertEquals(expectedSize, dataNode.size(),
                        "列表数量不匹配: expected=" + expectedSize + ", actual=" + dataNode.size());
            } else {
                fail("响应数据不是列表类型");
            }
        } catch (Exception e) {
            fail("解析JSON失败: " + e.getMessage());
        }
    }

    /**
     * 断言分页信息
     */
    public void assertPagination(HttpClient.HttpResponse<?> response, int page, int size, long totalElements) {
        assertNotNull(response, "响应不能为空");

        try {
            String jsonBody = response.getRawBody();
            JsonNode root = objectMapper.readTree(jsonBody);
            JsonNode dataNode = root.get("data");

            assertNotNull(dataNode, "响应中不存在data节点");

            JsonNode pageNode = dataNode.get("page");
            assertNotNull(pageNode, "响应中不存在分页信息");

            assertEquals(page, pageNode.get("currentPage").asInt(), "当前页不匹配");
            assertEquals(size, pageNode.get("pageSize").asInt(), "页大小不匹配");
            assertEquals(totalElements, pageNode.get("totalElements").asLong(), "总记录数不匹配");
        } catch (Exception e) {
            fail("解析JSON失败: " + e.getMessage());
        }
    }

    /**
     * 断言错误消息
     */
    public void assertErrorMessage(HttpClient.HttpResponse<?> response, String expectedMessage) {
        assertNotNull(response, "响应不能为空");

        try {
            String jsonBody = response.getRawBody();
            JsonNode root = objectMapper.readTree(jsonBody);
            JsonNode messageNode = root.get("message");

            assertNotNull(messageNode, "响应中不存在message字段");
            assertTrue(messageNode.asText().contains(expectedMessage),
                    "错误消息不匹配: expected包含='" + expectedMessage + "', actual='" + messageNode.asText() + "'");
        } catch (Exception e) {
            fail("解析JSON失败: " + e.getMessage());
        }
    }

    /**
     * 断言Token格式
     */
    public void assertTokenFormat(String token) {
        assertNotNull(token, "Token不能为空");
        assertTrue(token.startsWith("eyJ"), "JWT Token格式不正确");
        String[] parts = token.split("\\.");
        assertEquals(3, parts.length, "JWT Token应该包含3个部分");
    }

    /**
     * 断言数组包含元素
     */
    public <T> void assertContains(Collection<T> collection, T element) {
        assertNotNull(collection, "集合不能为空");
        assertTrue(collection.contains(element), "集合不包含元素: " + element);
    }

    /**
     * 断言数组大小
     */
    public void assertSize(Collection<?> collection, int expectedSize) {
        assertNotNull(collection, "集合不能为空");
        assertEquals(expectedSize, collection.size(), "集合大小不匹配");
    }

    /**
     * 断言Map包含Key
     */
    public <K> void assertContainsKey(Map<K, ?> map, K key) {
        assertNotNull(map, "Map不能为空");
        assertTrue(map.containsKey(key), "Map不包含Key: " + key);
    }
}
