package com.health.test.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.test.config.TestConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 测试工具类
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TestUtils {

    private final TestConfig testConfig;
    private final ObjectMapper objectMapper;

    /**
     * 生成随机手机号
     */
    public String randomPhone() {
        return "138" + String.format("%08d", (int) (Math.random() * 100000000));
    }

    /**
     * 生成随机身份证号
     */
    public String randomIdCard() {
        // 18位身份证号
        String prefix = "1101011990"; // 固定前缀
        String suffix = String.format("%08d", (int) (Math.random() * 100000000));
        return prefix + suffix;
    }

    /**
     * 生成随机姓名
     */
    public String randomName() {
        String[] familyNames = {"张", "王", "李", "赵", "刘", "陈", "杨", "黄", "周", "吴"};
        String[] givenNames = {"伟", "芳", "娜", "敏", "静", "丽", "强", "磊", "军", "洋",
                "勇", "艳", "杰", "娟", "涛", "明", "超", "秀", "霞", "平"};
        return familyNames[(int) (Math.random() * familyNames.length)] +
                givenNames[(int) (Math.random() * givenNames.length)];
    }

    /**
     * 生成随机字符串
     */
    public String randomString(int length) {
        String chars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt((int) (Math.random() * chars.length())));
        }
        return sb.toString();
    }

    /**
     * 生成随机邮箱
     */
    public String randomEmail() {
        return randomString(8) + "@test.com";
    }

    /**
     * 获取当前时间戳字符串
     */
    public String timestamp() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
    }

    /**
     * 生成唯一ID
     */
    public String uniqueId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 生成测试用户名
     */
    public String testUsername() {
        return "test_user_" + timestamp();
    }

    /**
     * 读取JSON文件
     */
    public String readJsonFile(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        return Files.readString(path);
    }

    /**
     * 写入JSON文件
     */
    public void writeJsonFile(String filePath, Object data) throws IOException {
        String json = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(data);
        Path path = Paths.get(filePath);
        Files.write(path, json.getBytes());
    }

    /**
     * 睡眠指定毫秒数
     */
    public void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * 创建测试上下文
     */
    public TestContext createContext() {
        return new TestContext();
    }

    /**
     * 测试上下文类
     */
    public static class TestContext {
        private final Map<String, Object> data = new HashMap<>();
        private final String testId = UUID.randomUUID().toString().substring(0, 8);
        private final LocalDateTime startTime = LocalDateTime.now();

        public String getTestId() {
            return testId;
        }

        public LocalDateTime getStartTime() {
            return startTime;
        }

        public void put(String key, Object value) {
            data.put(key, value);
        }

        @SuppressWarnings("unchecked")
        public <T> T get(String key) {
            return (T) data.get(key);
        }

        @SuppressWarnings("unchecked")
        public <T> T get(String key, T defaultValue) {
            return (T) data.getOrDefault(key, defaultValue);
        }

        public <T> T get(String key, Class<T> type) {
            Object value = data.get(key);
            if (value != null && type.isInstance(value)) {
                return type.cast(value);
            }
            return null;
        }

        public boolean contains(String key) {
            return data.containsKey(key);
        }

        public void remove(String key) {
            data.remove(key);
        }

        public void clear() {
            data.clear();
        }

        public Map<String, Object> getAll() {
            return new HashMap<>(data);
        }
    }
}
