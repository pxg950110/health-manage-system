package com.health.alert;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * 预警服务应用启动测试
 */
@SpringBootTest
@ActiveProfiles("test")
class AlertServiceApplicationTests {

    @Test
    void contextLoads() {
        // 测试Spring上下文是否正常加载
    }
}
