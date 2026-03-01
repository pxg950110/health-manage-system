package com.health.alert;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * 预警服务应用启动测试
 */
@SpringBootTest
@ActiveProfiles("test")
@Disabled("Disabled - requires external dependencies (Redis, Kafka)")
class AlertServiceApplicationTests {

    @Test
    void contextLoads() {
        // 测试Spring上下文是否正常加载
    }
}
