package com.health.test.tools;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 测试数据生成器
 * 生成各种类型的测试数据，包括SQL、JSON、CSV格式
 */
@Slf4j
public class DataGenerator {

    private static final Random RANDOM = new Random();
    private final ObjectMapper objectMapper = new ObjectMapper();

    // 姓氏和名字
    private static final String[] FAMILY_NAMES = {"张", "王", "李", "赵", "刘", "陈", "杨", "黄", "周", "吴", "徐", "孙", "马", "朱", "胡", "郭", "何", "高", "林", "罗"};
    private static final String[] GIVEN_NAMES = {"伟", "芳", "娜", "敏", "静", "丽", "强", "磊", "军", "洋", "勇", "艳", "杰", "娟", "涛", "明", "超", "秀", "霞", "平", "刚", "桂英", "晓明", "建国", "建华", "文静", "海燕"};

    // 地区
    private static final String[] PROVINCES = {"北京市", "上海市", "广东省", "浙江省", "江苏省", "四川省", "湖北省", "湖南省", "河南省", "山东省"};

    // 部门
    private static final String[] DEPARTMENTS = {"心内科", "内分泌科", "呼吸科", "消化科", "神经科", "肾内科", "血液科", "骨科", "外科", "儿科", "妇产科", "眼科", "耳鼻喉科", "口腔科", "皮肤科", "急诊科", "检验科", "放射科", "药剂科", "护理部"};

    // 疾病ICD编码
    private static final String[][] ICD_CODES = {
            {"I10", "原发性高血压"},
            {"I11", "高血压性心脏病"},
            {"I12", "高血压性肾脏病"},
            {"I13", "高血压性心脏和肾脏病"},
            {"E11", "2型糖尿病"},
            {"E10", "1型糖尿病"},
            {"E12", "营养不良相关性糖尿病"},
            {"I25", "冠心病"},
            {"I63", "脑梗死"},
            {"I50", "心力衰竭"},
            {"J44", "慢性阻塞性肺疾病"},
            {"N18", "慢性肾脏病"}
    };

    public static void main(String[] args) {
        DataGenerator generator = new DataGenerator();
        try {
            // 生成用户数据
            generator.generateUsers("tests/test-data/sql/01_users.sql", 100);

            // 生成患者数据
            generator.generatePatients("tests/test-data/sql/10_patients.sql", 500);

            // 生成健康数据
            generator.generateBloodPressure("tests/test-data/sql/20_blood_pressure.sql", 10000);
            generator.generateBloodGlucose("tests/test-data/sql/21_blood_glucose.sql", 8000);

            // 生成预警数据
            generator.generateAlerts("tests/test-data/sql/40_alerts.sql", 2000);

            log.info("所有测试数据生成完成！");
        } catch (Exception e) {
            log.error("生成测试数据失败", e);
        }
    }

    /**
     * 生成用户数据SQL
     */
    public void generateUsers(String outputPath, int count) throws IOException {
        StringBuilder sql = new StringBuilder();
        sql.append("-- 用户测试数据\n");
        sql.append("-- 生成时间: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\n\n");
        sql.append("INSERT INTO sys_user (id, username, password, real_name, phone, email, department_id, status, create_time) VALUES\n");

        for (int i = 0; i < count; i++) {
            long id = 1000L + i;
            String username = "test_user_" + i;
            String password = "$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi"; // BCrypt加密的123456
            String realName = generateName();
            String phone = generatePhone();
            String email = generateEmail(realName);
            long departmentId = 1L + RANDOM.nextInt(20);
            int status = i == 0 ? 1 : (RANDOM.nextInt(10) == 0 ? 0 : 1); // 90%启用
            LocalDateTime createTime = randomDateTime(LocalDateTime.now().minusYears(2), LocalDateTime.now());

            if (i > 0) sql.append(",\n");
            sql.append(String.format("(%d, '%s', '%s', '%s', '%s', '%s', %d, %d, '%s')",
                    id, username, password, realName, phone, email, departmentId, status,
                    createTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))));
        }

        sql.append(";\n\n");

        // 插入超级管理员
        sql.append("-- 超级管理员\n");
        sql.append("INSERT INTO sys_user (id, username, password, real_name, phone, email, department_id, status, create_time) VALUES\n");
        sql.append(String.format("(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '系统管理员', '13800000001', 'admin@health.com', 1, 1, '%s');\n",
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))));

        writeFile(outputPath, sql.toString());
        log.info("用户数据生成完成: {}", outputPath);
    }

    /**
     * 生成患者数据SQL
     */
    public void generatePatients(String outputPath, int count) throws IOException {
        StringBuilder sql = new StringBuilder();
        sql.append("-- 患者测试数据\n");
        sql.append("-- 生成时间: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\n\n");
        sql.append("INSERT INTO patient (id, name, gender, birth_date, phone, id_card, address, status, create_time) VALUES\n");

        for (int i = 0; i < count; i++) {
            long id = 10000L + i;
            String name = generateName();
            int gender = RANDOM.nextInt(2); // 0=男, 1=女
            LocalDate birthDate = randomBirthDate();
            String phone = generatePhone();
            String idCard = generateIdCard(birthDate, gender);
            String address = generateAddress();
            int status = RANDOM.nextInt(4); // 0=正常, 1=档案关闭, 2=转出, 3=死亡
            LocalDateTime createTime = randomDateTime(LocalDateTime.now().minusYears(1), LocalDateTime.now());

            if (i > 0) sql.append(",\n");
            sql.append(String.format("(%d, '%s', %d, '%s', '%s', '%s', '%s', %d, '%s')",
                    id, name, gender, birthDate.format(DateTimeFormatter.ISO_LOCAL_DATE),
                    phone, idCard, address, status,
                    createTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))));
        }

        sql.append(";\n");
        writeFile(outputPath, sql.toString());
        log.info("患者数据生成完成: {}", outputPath);
    }

    /**
     * 生成血压监测数据SQL
     */
    public void generateBloodPressure(String outputPath, int count) throws IOException {
        StringBuilder sql = new StringBuilder();
        sql.append("-- 血压监测数据\n");
        sql.append("-- 生成时间: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\n\n");
        sql.append("INSERT INTO health_record_blood_pressure (id, patient_id, systolic, diastolic, heart_rate, measure_time, create_time) VALUES\n");

        // 500个患者，每人约20条记录
        int patientCount = 500;
        int recordsPerPatient = count / patientCount;

        for (int p = 0; p < patientCount; p++) {
            long patientId = 10000L + p;
            // 确定该患者是否有高血压
            boolean hasHypertension = RANDOM.nextInt(10) < 3; // 30%有高血压

            for (int i = 0; i < recordsPerPatient; i++) {
                long id = (long) p * recordsPerPatient + i + 1;

                int systolic, diastolic, heartRate;
                if (hasHypertension) {
                    // 高血压患者: 收缩压140-180, 舒张压90-110
                    systolic = 140 + RANDOM.nextInt(40);
                    diastolic = 90 + RANDOM.nextInt(20);
                } else {
                    // 正常血压: 收缩压90-139, 舒张压60-89
                    systolic = 90 + RANDOM.nextInt(50);
                    diastolic = 60 + RANDOM.nextInt(30);
                }
                heartRate = 60 + RANDOM.nextInt(40); // 60-100

                LocalDateTime measureTime = randomDateTime(
                        LocalDateTime.now().minusMonths(6),
                        LocalDateTime.now()
                );

                if (id > 1) sql.append(",\n");
                sql.append(String.format("(%d, %d, %d, %d, %d, '%s', '%s')",
                        id, patientId, systolic, diastolic, heartRate,
                        measureTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                        measureTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))));
            }
        }

        sql.append(";\n");
        writeFile(outputPath, sql.toString());
        log.info("血压数据生成完成: {}", outputPath);
    }

    /**
     * 生成血糖监测数据SQL
     */
    public void generateBloodGlucose(String outputPath, int count) throws IOException {
        StringBuilder sql = new StringBuilder();
        sql.append("-- 血糖监测数据\n");
        sql.append("-- 生成时间: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\n\n");
        sql.append("INSERT INTO health_record_blood_glucose (id, patient_id, glucose_value, measure_type, measure_time, create_time) VALUES\n");

        int patientCount = 400;
        int recordsPerPatient = count / patientCount;

        for (int p = 0; p < patientCount; p++) {
            long patientId = 10000L + p;
            boolean hasDiabetes = RANDOM.nextInt(10) < 2; // 20%有糖尿病

            for (int i = 0; i < recordsPerPatient; i++) {
                long id = (long) p * recordsPerPatient + i + 1;

                double glucose;
                int measureType;
                if (hasDiabetes) {
                    glucose = 6.0 + RANDOM.nextDouble() * 8.0; // 6.0-14.0
                } else {
                    glucose = 3.5 + RANDOM.nextDouble() * 5.0; // 3.5-8.5
                }
                measureType = RANDOM.nextInt(3); // 0=空腹, 1=餐后2h, 2=随机

                LocalDateTime measureTime = randomDateTime(
                        LocalDateTime.now().minusMonths(6),
                        LocalDateTime.now()
                );

                if (id > 1) sql.append(",\n");
                sql.append(String.format("(%d, %d, %.2f, %d, '%s', '%s')",
                        id, patientId, glucose, measureType,
                        measureTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                        measureTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))));
            }
        }

        sql.append(";\n");
        writeFile(outputPath, sql.toString());
        log.info("血糖数据生成完成: {}", outputPath);
    }

    /**
     * 生成预警数据SQL
     */
    public void generateAlerts(String outputPath, int count) throws IOException {
        StringBuilder sql = new StringBuilder();
        sql.append("-- 预警测试数据\n");
        sql.append("-- 生成时间: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\n\n");
        sql.append("INSERT INTO health_alert (id, patient_id, alert_type, severity, status, title, description, current_value, reference_range, create_time) VALUES\n");

        String[] alertTypes = {"BLOOD_PRESSURE", "BLOOD_GLUCOSE", "MEDICATION_COMPLIANCE", "HEART_RATE", "MISSING_CHECKUP"};
        String[] severities = {"LOW", "MEDIUM", "HIGH", "CRITICAL"};
        String[] statuses = {"PENDING", "PROCESSING", "RESOLVED", "DISMISSED"};

        for (int i = 0; i < count; i++) {
            long id = 1000L + i;
            long patientId = 10000L + RANDOM.nextInt(500);
            String alertType = alertTypes[RANDOM.nextInt(alertTypes.length)];

            // 按级别分布
            String severity;
            int r = RANDOM.nextInt(100);
            if (r < 30) severity = "LOW";        // 30%
            else if (r < 65) severity = "MEDIUM"; // 35%
            else if (r < 90) severity = "HIGH";   // 25%
            else severity = "CRITICAL";            // 10%

            String status = statuses[RANDOM.nextInt(statuses.length)];
            String title = generateAlertTitle(alertType, severity);
            String description = generateAlertDescription(alertType);
            String currentValue = generateCurrentValue(alertType);
            String referenceRange = generateReferenceRange(alertType);

            LocalDateTime createTime = randomDateTime(
                    LocalDateTime.now().minusMonths(6),
                    LocalDateTime.now()
            );

            if (i > 0) sql.append(",\n");
            sql.append(String.format("(%d, %d, '%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s')",
                    id, patientId, alertType, severity, status, title, description, currentValue, referenceRange,
                    createTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))));
        }

        sql.append(";\n");
        writeFile(outputPath, sql.toString());
        log.info("预警数据生成完成: {}", outputPath);
    }

    // ==================== 辅助方法 ====================

    private String generateName() {
        return FAMILY_NAMES[RANDOM.nextInt(FAMILY_NAMES.length)] +
                GIVEN_NAMES[RANDOM.nextInt(GIVEN_NAMES.length)];
    }

    private String generatePhone() {
        String[] prefixes = {"138", "139", "150", "151", "152", "186", "187", "188", "189"};
        String prefix = prefixes[RANDOM.nextInt(prefixes.length)];
        return prefix + String.format("%08d", RANDOM.nextInt(100000000));
    }

    private String generateEmail(String name) {
        String pinyin = "test"; // 简化处理
        return pinyin + RANDOM.nextInt(1000) + "@test.com";
    }

    private String generateIdCard(LocalDate birthDate, int gender) {
        // 简化生成18位身份证
        String areaCode = String.format("%06d", RANDOM.nextInt(900000) + 100000);
        String birth = birthDate.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String sequence = String.format("%03d", RANDOM.nextInt(1000));
        int parity = gender % 2; // 奇数男，偶数女
        return areaCode + birth + sequence + parity;
    }

    private String generateAddress() {
        String province = PROVINCES[RANDOM.nextInt(PROVINCES.length)];
        String detail = RANDOM.nextInt(900) + 1 + "号";
        return province + "某市某区" + detail;
    }

    private LocalDate randomBirthDate() {
        int age = 20 + RANDOM.nextInt(80); // 20-100岁
        return LocalDate.now().minusYears(age);
    }

    private LocalDateTime randomDateTime(LocalDateTime start, LocalDateTime end) {
        long diff = java.time.Duration.between(start, end).toSeconds();
        return start.plusSeconds(RANDOM.nextInt((int) diff));
    }

    private String generateAlertTitle(String alertType, String severity) {
        switch (alertType) {
            case "BLOOD_PRESSURE":
                return "血压" + getSeverityText(severity) + "异常";
            case "BLOOD_GLUCOSE":
                return "血糖" + getSeverityText(severity) + "异常";
            case "MEDICATION_COMPLIANCE":
                return "用药依从性" + getSeverityText(severity);
            default:
                return "健康指标" + getSeverityText(severity) + "异常";
        }
    }

    private String getSeverityText(String severity) {
        switch (severity) {
            case "LOW": return "轻度";
            case "MEDIUM": return "中度";
            case "HIGH": return "重度";
            case "CRITICAL": return "危急";
            default: return "";
        }
    }

    private String generateAlertDescription(String alertType) {
        switch (alertType) {
            case "BLOOD_PRESSURE":
                return "最近一次测量血压值超出正常范围，建议及时复查";
            case "BLOOD_GLUCOSE":
                return "血糖值异常，请遵医嘱调整饮食和用药";
            case "MEDICATION_COMPLIANCE":
                return "最近用药依从性较低，请按时服药";
            default:
                return "健康指标异常，请关注";
        }
    }

    private String generateCurrentValue(String alertType) {
        switch (alertType) {
            case "BLOOD_PRESSURE":
                return (140 + RANDOM.nextInt(40)) + "/" + (90 + RANDOM.nextInt(20));
            case "BLOOD_GLUCOSE":
                return String.format("%.1f", 6.0 + RANDOM.nextDouble() * 6.0);
            default:
                return "异常";
        }
    }

    private String generateReferenceRange(String alertType) {
        switch (alertType) {
            case "BLOOD_PRESSURE":
                return "90-140/60-90 mmHg";
            case "BLOOD_GLUCOSE":
                return "空腹:3.9-6.1 mmol/L, 餐后2h:<7.8 mmol/L";
            default:
                return "正常范围";
        }
    }

    private void writeFile(String path, String content) throws IOException {
        java.nio.file.Files.createDirectories(java.nio.file.Paths.get(path).getParent());
        java.nio.file.Files.write(java.nio.file.Paths.get(path), content.getBytes());
    }
}
