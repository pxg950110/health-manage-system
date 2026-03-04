package com.health.test.report;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 测试报告生成器
 */
@Slf4j
@Component
public class TestReportGenerator {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Map<String, TestSuite> testSuites = new ConcurrentHashMap<>();

    /**
     * 创建测试套件
     */
    public TestSuite createSuite(String suiteName) {
        TestSuite suite = new TestSuite();
        suite.setName(suiteName);
        suite.setStartTime(LocalDateTime.now());
        testSuites.put(suiteName, suite);
        return suite;
    }

    /**
     * 获取测试套件
     */
    public TestSuite getSuite(String suiteName) {
        return testSuites.get(suiteName);
    }

    /**
     * 添加测试用例结果
     */
    public void addTestCase(String suiteName, TestCase testCase) {
        TestSuite suite = testSuites.get(suiteName);
        if (suite != null) {
            suite.addTestCase(testCase);
        }
    }

    /**
     * 生成HTML报告
     */
    public String generateHtmlReport(String suiteName) throws IOException {
        TestSuite suite = testSuites.get(suiteName);
        if (suite == null) {
            throw new IllegalArgumentException("测试套件不存在: " + suiteName);
        }

        suite.setEndTime(LocalDateTime.now());

        String html = buildHtmlReport(suite);

        String reportPath = "test-results/reports/" + suiteName + "_" +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".html";

        File reportFile = new File(reportPath);
        reportFile.getParentFile().mkdirs();

        try (FileWriter writer = new FileWriter(reportFile)) {
            writer.write(html);
        }

        log.info("测试报告已生成: {}", reportFile.getAbsolutePath());
        return reportPath;
    }

    /**
     * 生成JSON报告
     */
    public String generateJsonReport(String suiteName) throws IOException {
        TestSuite suite = testSuites.get(suiteName);
        if (suite == null) {
            throw new IllegalArgumentException("测试套件不存在: " + suiteName);
        }

        suite.setEndTime(LocalDateTime.now());

        String reportPath = "test-results/reports/" + suiteName + "_" +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".json";

        File reportFile = new File(reportPath);
        reportFile.getParentFile().mkdirs();

        objectMapper.writerWithDefaultPrettyPrinter().writeValue(reportFile, suite);

        log.info("JSON测试报告已生成: {}", reportFile.getAbsolutePath());
        return reportPath;
    }

    /**
     * 构建HTML报告
     */
    private String buildHtmlReport(TestSuite suite) {
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>\n");
        html.append("<html lang='zh-CN'>\n");
        html.append("<head>\n");
        html.append("    <meta charset='UTF-8'>\n");
        html.append("    <meta name='viewport' content='width=device-width, initial-scale=1.0'>\n");
        html.append("    <title>测试报告 - ").append(suite.getName()).append("</title>\n");
        html.append("    <style>\n");
        html.append("        body { font-family: Arial, sans-serif; margin: 20px; background-color: #f5f5f5; }\n");
        html.append("        .container { max-width: 1200px; margin: 0 auto; background: white; padding: 20px; border-radius: 8px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }\n");
        html.append("        h1 { color: #333; border-bottom: 2px solid #4CAF50; padding-bottom: 10px; }\n");
        html.append("        .summary { display: flex; gap: 20px; margin: 20px 0; }\n");
        html.append("        .summary-card { flex: 1; padding: 15px; border-radius: 5px; text-align: center; }\n");
        html.append("        .summary-card.total { background: #2196F3; color: white; }\n");
        html.append("        .summary-card.passed { background: #4CAF50; color: white; }\n");
        html.append("        .summary-card.failed { background: #f44336; color: white; }\n");
        html.append("        .summary-card.skipped { background: #FF9800; color: white; }\n");
        html.append("        .summary-card h3 { margin: 0; font-size: 32px; }\n");
        html.append("        .summary-card p { margin: 5px 0 0 0; }\n");
        html.append("        table { width: 100%; border-collapse: collapse; margin-top: 20px; }\n");
        html.append("        th, td { padding: 12px; text-align: left; border-bottom: 1px solid #ddd; }\n");
        html.append("        th { background-color: #4CAF50; color: white; }\n");
        html.append("        tr:hover { background-color: #f5f5f5; }\n");
        html.append("        .status-passed { color: #4CAF50; font-weight: bold; }\n");
        html.append("        .status-failed { color: #f44336; font-weight: bold; }\n");
        html.append("        .status-skipped { color: #FF9800; font-weight: bold; }\n");
        html.append("        .duration { color: #666; font-size: 0.9em; }\n");
        html.append("        .error-message { background: #ffebee; padding: 10px; border-left: 4px solid #f44336; margin-top: 10px; }\n");
        html.append("    </style>\n");
        html.append("</head>\n");
        html.append("<body>\n");
        html.append("    <div class='container'>\n");
        html.append("        <h1>测试报告: ").append(suite.getName()).append("</h1>\n");
        html.append("        <p><strong>开始时间:</strong> ").append(suite.getStartTime()).append("</p>\n");
        html.append("        <p><strong>结束时间:</strong> ").append(suite.getEndTime()).append("</p>\n");
        html.append("        <p><strong>总耗时:</strong> ").append(suite.getDuration()).append(" ms</p>\n");

        html.append("        <div class='summary'>\n");
        html.append("            <div class='summary-card total'><h3>").append(suite.getTotal()).append("</h3><p>总计</p></div>\n");
        html.append("            <div class='summary-card passed'><h3>").append(suite.getPassed()).append("</h3><p>通过</p></div>\n");
        html.append("            <div class='summary-card failed'><h3>").append(suite.getFailed()).append("</h3><p>失败</p></div>\n");
        html.append("            <div class='summary-card skipped'><h3>").append(suite.getSkipped()).append("</h3><p>跳过</p></div>\n");
        html.append("        </div>\n");

        html.append("        <table>\n");
        html.append("            <thead><tr><th>用例名称</th><th>状态</th><th>耗时</th><th>错误信息</th></tr></thead>\n");
        html.append("            <tbody>\n");

        for (TestCase testCase : suite.getTestCases()) {
            html.append("                <tr>\n");
            html.append("                    <td>").append(testCase.getName()).append("</td>\n");
            html.append("                    <td class='status-").append(testCase.getStatus().toLowerCase()).append("'>")
                    .append(testCase.getStatus()).append("</td>\n");
            html.append("                    <td class='duration'>").append(testCase.getDuration()).append(" ms</td>\n");

            if (testCase.getErrorMessage() != null) {
                html.append("                    <td><div class='error-message'>")
                        .append(testCase.getErrorMessage()).append("</div></td>\n");
            } else {
                html.append("                    <td></td>\n");
            }

            html.append("                </tr>\n");
        }

        html.append("            </tbody>\n");
        html.append("        </table>\n");
        html.append("    </div>\n");
        html.append("</body>\n");
        html.append("</html>");

        return html.toString();
    }

    /**
     * 测试套件
     */
    @Data
    public static class TestSuite {
        private String name;
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private final List<TestCase> testCases = new ArrayList<>();

        public void addTestCase(TestCase testCase) {
            testCases.add(testCase);
        }

        public int getTotal() {
            return testCases.size();
        }

        public long getPassed() {
            return testCases.stream().filter(tc -> "PASSED".equals(tc.getStatus())).count();
        }

        public long getFailed() {
            return testCases.stream().filter(tc -> "FAILED".equals(tc.getStatus())).count();
        }

        public long getSkipped() {
            return testCases.stream().filter(tc -> "SKIPPED".equals(tc.getStatus())).count();
        }

        public double getPassRate() {
            int total = getTotal();
            return total > 0 ? (double) getPassed() / total * 100 : 0;
        }

        public long getDuration() {
            if (startTime != null && endTime != null) {
                return java.time.Duration.between(startTime, endTime).toMillis();
            }
            return 0;
        }
    }

    /**
     * 测试用例
     */
    @Data
    public static class TestCase {
        private String name;
        private String status; // PASSED, FAILED, SKIPPED
        private long duration; // ms
        private String errorMessage;
        private String stackTrace;
        private final Map<String, Object> metadata = new HashMap<>();

        public void addMetadata(String key, Object value) {
            metadata.put(key, value);
        }
    }
}
