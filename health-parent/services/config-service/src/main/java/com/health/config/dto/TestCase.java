package com.health.config.dto;

import lombok.Data;

/**
 * 测试用例DTO
 */
@Data
public class TestCase {
    /**
     * 测试用例ID
     */
    private Long id;

    /**
     * 测试用例名称
     */
    private String name;

    /**
     * 输入数据
     */
    private String input;

    /**
     * 期望输出
     */
    private String expectedOutput;

    /**
     * 变量数据(JSON格式)
     */
    private String variables;
}
