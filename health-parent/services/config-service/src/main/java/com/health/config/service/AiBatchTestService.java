package com.health.config.service;

import com.health.config.dto.BatchTestRequest;
import com.health.config.dto.BatchTestResult;
import com.health.config.dto.TestCase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * AI模型批量测试服务
 */
@Slf4j
@Service
public class AiBatchTestService {

    private final ExecutorService executorService = Executors.newFixedThreadPool(5);
    private final AiModelService aiModelService;
    private final PromptTemplateService promptTemplateService;

    public AiBatchTestService(AiModelService aiModelService, PromptTemplateService promptTemplateService) {
        this.aiModelService = aiModelService;
        this.promptTemplateService = promptTemplateService;
    }

    /**
     * 执行批量测试
     */
    public BatchTestResult executeBatchTest(BatchTestRequest request) {
        log.info("开始批量测试，模型ID: {}, 测试用例数: {}", request.getModelId(), request.getTestCases().size());

        BatchTestResult result = new BatchTestResult();
        result.setModelId(request.getModelId());
        result.setStartTime(new Date());
        result.setTotalCases(request.getTestCases().size());

        List<CompletableFuture<BatchTestResult.TestCaseResult>> futures = new ArrayList<>();

        for (TestCase testCase : request.getTestCases()) {
            CompletableFuture<BatchTestResult.TestCaseResult> future = CompletableFuture.supplyAsync(() -> {
                return executeTestCase(request.getModelId(), testCase);
            }, executorService);
            futures.add(future);
        }

        // 等待所有测试完成
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        // 收集结果
        List<BatchTestResult.TestCaseResult> caseResults = futures.stream()
            .map(CompletableFuture::join)
            .collect(Collectors.toList());

        result.setCaseResults(caseResults);
        result.setEndTime(new Date());
        
        // 统计结果
        long successCount = caseResults.stream().filter(BatchTestResult.TestCaseResult::isSuccess).count();
        result.setSuccessCount((int) successCount);
        result.setFailedCount(result.getTotalCases() - (int) successCount);
        
        // 计算平均响应时间
        double avgResponseTime = caseResults.stream()
            .mapToInt(BatchTestResult.TestCaseResult::getResponseTime)
            .average()
            .orElse(0);
        result.setAvgResponseTime(avgResponseTime);

        // 计算总Token数
        int totalTokens = caseResults.stream()
            .mapToInt(BatchTestResult.TestCaseResult::getTotalTokens)
            .sum();
        result.setTotalTokens(totalTokens);

        // 计算总成本
        double totalCost = caseResults.stream()
            .mapToDouble(BatchTestResult.TestCaseResult::getCost)
            .sum();
        result.setTotalCost(totalCost);

        log.info("批量测试完成，成功: {}, 失败: {}", result.getSuccessCount(), result.getFailedCount());

        return result;
    }

    /**
     * 执行单个测试用例
     */
    private BatchTestResult.TestCaseResult executeTestCase(Long modelId, TestCase testCase) {
        BatchTestResult.TestCaseResult result = new BatchTestResult.TestCaseResult();
        result.setTestCaseId(testCase.getId());
        result.setTestCaseName(testCase.getName());
        result.setInput(testCase.getInput());

        long startTime = System.currentTimeMillis();

        try {
            // TODO: 实际调用AI模型
            // 这里模拟测试
            Thread.sleep(500 + (long) (Math.random() * 1500));

            // 模拟响应
            String output = "这是针对输入 '" + testCase.getInput() + "' 的AI响应结果";
            
            result.setOutput(output);
            result.setSuccess(true);
            result.setInputTokens(100 + (int) (Math.random() * 50));
            result.setOutputTokens(200 + (int) (Math.random() * 100));
            result.setTotalTokens(result.getInputTokens() + result.getOutputTokens());
            result.setCost(result.getTotalTokens() * 0.00001);

        } catch (Exception e) {
            log.error("测试用例执行失败: {}", testCase.getName(), e);
            result.setSuccess(false);
            result.setErrorMessage(e.getMessage());
        }

        long endTime = System.currentTimeMillis();
        result.setResponseTime((int) (endTime - startTime));

        return result;
    }

    /**
     * 从CSV导入测试用例
     */
    public List<TestCase> importTestCasesFromCsv(String csvContent) {
        List<TestCase> testCases = new ArrayList<>();
        
        String[] lines = csvContent.split("\n");
        
        for (int i = 1; i < lines.length; i++) { // 跳过标题行
            String line = lines[i].trim();
            if (line.isEmpty()) continue;
            
            String[] parts = line.split(",");
            if (parts.length >= 2) {
                TestCase testCase = new TestCase();
                testCase.setId((long) i);
                testCase.setName(parts[0].trim());
                testCase.setInput(parts[1].trim());
                
                if (parts.length >= 3) {
                    testCase.setExpectedOutput(parts[2].trim());
                }
                
                testCases.add(testCase);
            }
        }
        
        return testCases;
    }

    /**
     * 导出测试结果到CSV
     */
    public String exportResultsToCsv(BatchTestResult result) {
        StringBuilder csv = new StringBuilder();
        
        // 标题行
        csv.append("测试用例ID,测试用例名称,输入,输出,是否成功,响应时间(ms),Token数,成本($),错误信息\n");
        
        // 数据行
        for (BatchTestResult.TestCaseResult caseResult : result.getCaseResults()) {
            csv.append(caseResult.getTestCaseId()).append(",");
            csv.append("\"").append(caseResult.getTestCaseName()).append("\",");
            csv.append("\"").append(caseResult.getInput()).append("\",");
            csv.append("\"").append(caseResult.getOutput() != null ? caseResult.getOutput() : "").append("\",");
            csv.append(caseResult.isSuccess() ? "成功" : "失败").append(",");
            csv.append(caseResult.getResponseTime()).append(",");
            csv.append(caseResult.getTotalTokens()).append(",");
            csv.append(String.format("%.6f", caseResult.getCost())).append(",");
            csv.append("\"").append(caseResult.getErrorMessage() != null ? caseResult.getErrorMessage() : "").append("\"\n");
        }
        
        return csv.toString();
    }

    /**
     * 生成测试报告
     */
    public String generateTestReport(BatchTestResult result) {
        StringBuilder report = new StringBuilder();
        
        report.append("# AI模型批量测试报告\n\n");
        report.append("## 测试概要\n");
        report.append("- 模型ID: ").append(result.getModelId()).append("\n");
        report.append("- 测试时间: ").append(result.getStartTime()).append("\n");
        report.append("- 总用例数: ").append(result.getTotalCases()).append("\n");
        report.append("- 成功数: ").append(result.getSuccessCount()).append("\n");
        report.append("- 失败数: ").append(result.getFailedCount()).append("\n");
        report.append("- 成功率: ").append(String.format("%.2f%%", 
            (double) result.getSuccessCount() / result.getTotalCases() * 100)).append("\n");
        report.append("- 平均响应时间: ").append(String.format("%.2f", result.getAvgResponseTime())).append("ms\n");
        report.append("- 总Token数: ").append(result.getTotalTokens()).append("\n");
        report.append("- 总成本: $").append(String.format("%.4f", result.getTotalCost())).append("\n");
        
        report.append("\n## 失败用例\n");
        for (BatchTestResult.TestCaseResult caseResult : result.getCaseResults()) {
            if (!caseResult.isSuccess()) {
                report.append("- ").append(caseResult.getTestCaseName())
                    .append(": ").append(caseResult.getErrorMessage()).append("\n");
            }
        }
        
        return report.toString();
    }
}
