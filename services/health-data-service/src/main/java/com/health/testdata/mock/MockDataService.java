package com.health.testdata.mock;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Mock数据服务
 * 提供模拟的API响应数据，用于前端开发和测试
 */
@Slf4j
@RestController
@RequestMapping("/api/mock")
@CrossOrigin(origins = "*")
public class MockDataService {

    private static final String DATA_DIR = "tests/test-data/sql";
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 获取患者列表
     */
    @GetMapping("/patients")
    public Map<String, Object> getPatients(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword
    ) {
        try {
            List<Map<String, Object>> allPatients = loadMockData("01_users.sql", parsePatientData);

            // 过滤
            if (keyword != null && !keyword.isEmpty()) {
                allPatients = allPatients.stream()
                    .filter(p -> p.get("name").toString().contains(keyword) ||
                                p.get("id").toString().contains(keyword))
                    .collect(Collectors.toList());
            }

            // 分页
            int start = page * size;
            int end = Math.min(start + size, allPatients.size());
            List<Map<String, Object>> pageData = allPatients.subList(start, Math.min(end, allPatients.size()));

            Map<String, Object> response = new HashMap<>();
            response.put("code", 200);
            response.put("message", "操作成功");
            response.put("data", Map.of(
                "records", pageData,
                "total", allPatients.size(),
                "size", size,
                "current", page + 1,
                "pages", (allPatients.size() + size - 1) / size
            ));

            return response;

        } catch (Exception e) {
            log.error("获取患者列表失败", e);
            return createErrorResponse("获取患者列表失败: " + e.getMessage());
        }
    }

    /**
     * 获取患者详情
     */
    @GetMapping("/patients/{id}")
    public Map<String, Object> getPatientDetail(@PathVariable Long id) {
        try {
            List<Map<String, Object>> patients = loadMockData("01_users.sql", parsePatientData);
            Optional<Map<String, Object>> patient = patients.stream()
                .filter(p -> p.get("id").equals(id))
                .findFirst();

            if (patient.isPresent()) {
                Map<String, Object> response = new HashMap<>();
                response.put("code", 200);
                response.put("message", "操作成功");
                response.put("data", patient.get());

                // 添加关联的健康数据
                response.put("healthRecords", getMockHealthRecords(id));

                return response;
            }

            return createErrorResponse("患者不存在", 404);

        } catch (Exception e) {
            log.error("获取患者详情失败", e);
            return createErrorResponse("获取患者详情失败: " + e.getMessage());
        }
    }

    /**
     * 获取慢病患者列表
     */
    @GetMapping("/chronic")
    public Map<String, Object> getChronicPatients(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        try {
            // 模拟慢病患者数据
            List<Map<String, Object>> chronicPatients = new ArrayList<>();
            for (int i = 1; i <= 30; i++) {
                Map<String, Object> patient = new HashMap<>();
                patient.put("id", 5000 + i);
                patient.put("patient_code", "CHR" + String.format("%05d", i));
                patient.put("name", generateName());
                patient.put("chronic_type", i % 3 == 0 ? "高血压" : i % 3 == 1 ? "糖尿病" : "冠心病");
                patient.put("severity", i % 4 == 0 ? "轻度" : i % 4 == 1 ? "中度" : "重度");
                patient.put("diagnosis_date", generateRecentDate());
                patient.put("last_visit", generateRecentDate());
                chronicPatients.add(patient);
            }

            return createSuccessResponse(chronicPatients, chronicPatients.size());

        } catch (Exception e) {
            log.error("获取慢病患者列表失败", e);
            return createErrorResponse("获取慢病患者列表失败: " + e.getMessage());
        }
    }

    /**
     * 获取随访列表
     */
    @GetMapping("/followup")
    public Map<String, Object> getFollowupList(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        try {
            List<Map<String, Object>> followups = new ArrayList<>();
            for (int i = 1; i <= 25; i++) {
                Map<String, Object> followup = new HashMap<>();
                followup.put("id", 6000 + i);
                followup.put("patient_id", 1000 + i);
                followup.put("patient_name", generateName());
                followup.put("followup_type", i % 3 == 0 ? "电话随访" : i % 3 == 1 ? "门诊随访" : "上门随访");
                followup.put("scheduled_date", generateRecentDate());
                followup.put("status", i % 3 == 0 ? "待随访" : i % 3 == 1 ? "已完成" : "已逾期");
                followup.put("followup_staff", "医生" + (i % 5 + 1));
                followups.add(followup);
            }

            return createSuccessResponse(followups, followups.size());

        } catch (Exception e) {
            log.error("获取随访列表失败", e);
            return createErrorResponse("获取随访列表失败: " + e.getMessage());
        }
    }

    /**
     * 获取问卷列表
     */
    @GetMapping("/questionnaire")
    public Map<String, Object> getQuestionnaireList(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        try {
            List<Map<String, Object>> questionnaires = new ArrayList<>();
            String[] categories = {"健康评估", "慢病筛查", "满意度调查"};
            String[] types = {"scale", "scale", "survey"};

            for (int i = 0; i < 15; i++) {
                Map<String, Object> q = new HashMap<>();
                q.put("id", 2000 + i);
                q.put("questionnaire_code", "Q" + categories[i % 3].substring(0, 1).toUpperCase() + (i + 1));
                q.put("title", categories[i % 3] + "问卷" + (i / 3 + 1));
                q.put("category", categories[i % 3]);
                q.put("question_type", types[i % 3]);
                q.put("total_questions", 10 + i * 5);
                q.put("is_active", true);
                questionnaires.add(q);
            }

            return createSuccessResponse(questionnaires, questionnaires.size());

        } catch (Exception e) {
            log.error("获取问卷列表失败", e);
            return createErrorResponse("获取问卷列表失败: " + e.getMessage());
        }
    }

    /**
     * 获取激励数据
     */
    @GetMapping("/gamification/points")
    public Map<String, Object> getGamificationPoints(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        try {
            List<Map<String, Object>> records = new ArrayList<>();
            for (int i = 0; i < 50; i++) {
                Map<String, Object> record = new HashMap<>();
                record.put("id", 8000 + i);
                record.put("user_id", 1);
                record.put("points", i % 2 == 0 ? 10 : -5);
                record.put("source", i % 2 == 0 ? "measurement" : "task");
                record.put("description", i % 2 == 0 ? "完成测量" : "兑换奖励");
                record.put("created_at", generateDateTime());
                records.add(record);
            }

            return createSuccessResponse(records, records.size());

        } catch (Exception e) {
            log.error("获取积分记录失败", e);
            return createErrorResponse("获取积分记录失败: " + e.getMessage());
        }
    }

    /**
     * 获取仪表板数据
     */
    @GetMapping("/dashboard")
    public Map<String, Object> getDashboardData() {
        try {
            Map<String, Object> dashboard = new HashMap<>();
            dashboard.put("overview_stats", Map.of(
                "totalPatients", 313,
                "todayNew", 12,
                "pendingFollowUp", 28,
                "highRisk", 48
            ));

            // 待办事项
            List<Map<String, Object>> todoList = new ArrayList<>();
            todoList.add(Map.of(
                "id", 1, "type", "followup", "title", "待完成随访",
                "description", "今日需完成随访任务", "count", 5, "path", "/followup",
                "icon", "Calendar", "urgent", false
            ));
            todoList.add(Map.of(
                "id", 2, "type", "questionnaire", "title", "待处理问卷",
                "description", "患者提交的待审核问卷", "count", 3, "path", "/questionnaire",
                "icon", "Document", "urgent", false
            ));
            dashboard.put("todo_list", todoList);

            // 健康预警
            List<Map<String, Object>> alerts = new ArrayList<>();
            alerts.add(Map.of(
                "id", 1, "patient_id", 1001, "patient_name", "张三",
                "message", "血压持续偏高，建议随访", "level", "high", "time", "10分钟前"
            ));
            alerts.add(Map.of(
                "id", 2, "patient_id", 1002, "patient_name", "李四",
                "message", "血糖检测值异常", "level", "medium", "time", "30分钟前"
            ));
            dashboard.put("health_alerts", alerts);

            // 最近活动
            List<Map<String, Object>> activities = new ArrayList<>();
            activities.add(Map.of(
                "id", 1, "user", "管理员", "action", "新增患者",
                "target", "张三", "time", "2024-01-15 10:30", "type", "primary"
            ));
            dashboard.put("recent_activities", activities);

            dashboard.put("chronic_disease_stats", Map.of(
                "hypertension", 45,
                "diabetes", 38,
                "coronary", 28,
                "copd", 15
            ));

            return createSuccessResponse(dashboard);

        } catch (Exception e) {
            log.error("获取仪表板数据失败", e);
            return createErrorResponse("获取仪表板数据失败: " + e.getMessage());
        }
    }

    // ==================== 健康数据 ====================

    @GetMapping("/health/records/{patientId}")
    public Map<String, Object> getHealthRecords(
            @PathVariable Long patientId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        try {
            List<Map<String, Object>> records = new ArrayList<>();
            for (int i = 0; i < 20; i++) {
                Map<String, Object> record = new HashMap<>();
                record.put("id", 3000 + i);
                record.put("patient_id", patientId);
                record.put("record_date", generateRecentDate());
                record.put("systolic_bp", 90 + RANDOM.nextInt(100));
                record.put("diastolic_bp", 60 + RANDOM.nextInt(50));
                record.put("heart_rate", 60 + RANDOM.nextInt(60));
                record.put("created_at", generateDateTime());
                records.add(record);
            }

            return createSuccessResponse(records, records.size());

        } catch (Exception e) {
            log.error("获取健康记录失败", e);
            return createErrorResponse("获取健康记录失败: " + e.getMessage());
        }
    }

    // ==================== CDR数据 ====================

    @GetMapping("/cdr/diagnosis")
    public Map<String, Object> getDiagnosisRecords(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        try {
            List<Map<String, Object>> diagnoses = new ArrayList<>();
            String[] diseases = {"原发性高血压", "2型糖尿病", "冠心病", "脑卒中", "慢阻肺"};
            String[] codes = {"I10", "E11", "I21", "I64", "J44"};

            for (int i = 0; i < 50; i++) {
                Map<String, Object> d = new HashMap<>();
                d.put("id", 7000 + i);
                d.put("patient_id", 1000 + (i % 100) + 1);
                d.put("diagnosis_code", codes[i % codes.length]);
                d.put("diagnosis_name", diseases[i % diseases.length]);
                d.put("diagnosis_date", generateRecentDate());
                diagnoses.add(d);
            }

            return createSuccessResponse(diagnoses, diagnoses.size());

        } catch (Exception e) {
            log.error("获取诊断记录失败", e);
            return createErrorResponse("获取诊断记录失败: " + e.getMessage());
        }
    }

    // ==================== 工具方法 ====================

    private Map<String, Object> createSuccessResponse(Object data) {
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "操作成功");
        response.put("data", data);
        response.put("timestamp", System.currentTimeMillis());
        return response;
    }

    private Map<String, Object> createSuccessResponse(List<?> data, int total) {
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "操作成功");
        response.put("data", Map.of(
            "records", data,
            "total", total,
            "size", data.size(),
            "current", 1,
            "pages", (total + data.size() - 1) / data.size()
        ));
        response.put("timestamp", System.currentTimeMillis());
        return response;
    }

    private Map<String, Object> createErrorResponse(String message) {
        return createErrorResponse(message, 500);
    }

    private Map<String, Object> createErrorResponse(String message, int code) {
        Map<String, Object> response = new HashMap<>();
        response.put("code", code);
        response.put("message", message);
        response.put("data", null);
        response.put("timestamp", System.currentTimeMillis());
        return response;
    }

    private List<Map<String, Object>> loadMockData(String filename, DataParser parser) {
        try {
            Path filePath = Paths.get(DATA_DIR, filename);
            if (!Files.exists(filePath)) {
                return new ArrayList<>();
            }

            List<String> lines = Files.readAllLines(filePath);
            return parser.parse(lines);
        } catch (Exception e) {
            log.error("加载Mock数据失败: {}", filename, e);
            return new ArrayList<>();
        }
    }

    private List<Map<String, Object>> getMockHealthRecords(Long patientId) {
        List<Map<String, Object>> records = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            Map<String, Object> record = new HashMap<>();
            record.put("id", 3000 + i);
            record.put("record_date", generateRecentDate());
            record.put("systolic_bp", 90 + RANDOM.nextInt(100));
            record.put("diastolic_bp", 60 + RANDOM.nextInt(50));
            record.put("heart_rate", 60 + RANDOM.nextInt(60));
            records.add(record);
        }
        return records;
    }

    // 数据解析器接口
    private interface DataParser {
        List<Map<String, Object>> parse(List<String> lines);
    }

    private final DataParser parsePatientData = lines -> {
        List<Map<String, Object>> patients = new ArrayList<>();
        for (String line : lines) {
            if (line.contains("INSERT INTO") || line.trim().isEmpty()) continue;
            // 简化的解析逻辑
            Map<String, Object> patient = new HashMap<>();
            patient.put("id", 1001 + patients.size());
            patient.put("name", generateName());
            patient.put("gender", RANDOM.nextBoolean() ? "男" : "女");
            patients.add(patient);
        }
        return patients;
    };

    // ==================== 数据生成器 ====================

    private static final Random RANDOM = new Random();
    private static final String[] NAMES = {"王伟", "李芳", "张敏", "刘静", "陈强", "杨磊", "赵艳", "周勇"};

    private String generateName() {
        return NAMES[RANDOM.nextInt(NAMES.length)];
    }

    private String generateRecentDate() {
        int daysAgo = RANDOM.nextInt(30);
        return java.time.LocalDateTime.now().minusDays(daysAgo)
            .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    private String generateDateTime() {
        return java.time.LocalDateTime.now()
            .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
}
