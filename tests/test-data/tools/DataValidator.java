package com.health.test.tools;

import lombok.extern.slf4j.Slf4j;
import java.sql.*;
import java.util.*;

/**
 * 数据验证工具
 * 用于验证测试数据的完整性、一致性和业务规则
 */
@Slf4j
public class DataValidator {

    private String url;
    private String username;
    private String password;

    public DataValidator(String url, String username, String password) {
        this.url = url;
        this.username = username;
        this.password = password;
    }

    /**
     * 验证结果
     */
    @lombok.Data
    public static class ValidationResult {
        private boolean valid;
        private String tableName;
        private String checkType;
        private String message;
        private long actualValue;
        private long expectedValue;

        public static ValidationResult pass(String tableName, String checkType) {
            ValidationResult result = new ValidationResult();
            result.setValid(true);
            result.setTableName(tableName);
            result.setCheckType(checkType);
            return result;
        }

        public static ValidationResult fail(String tableName, String checkType, String message) {
            ValidationResult result = new ValidationResult();
            result.setValid(false);
            result.setTableName(tableName);
            result.setCheckType(checkType);
            result.setMessage(message);
            return result;
        }
    }

    /**
     * 执行所有验证
     */
    public List<ValidationResult> validateAll() {
        List<ValidationResult> results = new ArrayList<>();

        try (Connection conn = getConnection()) {
            // 验证用户数据
            results.addAll(validateUsers(conn));

            // 验证患者数据
            results.addAll(validatePatients(conn));

            // 验证健康数据
            results.addAll(validateHealthData(conn));

            // 验证预警数据
            results.addAll(validateAlerts(conn));

        } catch (Exception e) {
            log.error("验证过程出错", e);
            results.add(ValidationResult.fail("SYSTEM", "CONNECTION", e.getMessage()));
        }

        return results;
    }

    /**
     * 验证用户数据
     */
    private List<ValidationResult> validateUsers(Connection conn) throws SQLException {
        List<ValidationResult> results = new ArrayList<>();

        // 检查用户数量
        long count = executeCountQuery(conn, "SELECT COUNT(*) FROM sys_user");
        if (count < 100) {
            results.add(ValidationResult.fail("sys_user", "COUNT", "用户数量不足: " + count));
        } else {
            results.add(ValidationResult.pass("sys_user", "COUNT"));
        }

        // 检查管理员用户
        long adminCount = executeCountQuery(conn, "SELECT COUNT(*) FROM sys_user WHERE username = 'admin'");
        if (adminCount == 0) {
            results.add(ValidationResult.fail("sys_user", "ADMIN_USER", "缺少管理员用户"));
        } else {
            results.add(ValidationResult.pass("sys_user", "ADMIN_USER"));
        }

        // 检查用户状态分布
        long activeCount = executeCountQuery(conn, "SELECT COUNT(*) FROM sys_user WHERE status = 1");
        long totalCount = executeCountQuery(conn, "SELECT COUNT(*) FROM sys_user");
        double activeRate = (double) activeCount / totalCount;
        if (activeRate < 0.5) {
            results.add(ValidationResult.fail("sys_user", "STATUS_RATE", "启用用户比例过低: " + activeRate));
        } else {
            results.add(ValidationResult.pass("sys_user", "STATUS_RATE"));
        }

        return results;
    }

    /**
     * 验证患者数据
     */
    private List<ValidationResult> validatePatients(Connection conn) throws SQLException {
        List<ValidationResult> results = new ArrayList<>();

        // 检查患者数量
        long count = executeCountQuery(conn, "SELECT COUNT(*) FROM patient");
        if (count < 500) {
            results.add(ValidationResult.fail("patient", "COUNT", "患者数量不足: " + count));
        } else {
            results.add(ValidationResult.pass("patient", "COUNT"));
        }

        // 检查性别分布
        long maleCount = executeCountQuery(conn, "SELECT COUNT(*) FROM patient WHERE gender = 0");
        long femaleCount = executeCountQuery(conn, "SELECT COUNT(*) FROM patient WHERE gender = 1");
        long total = maleCount + femaleCount;

        if (total == 0) {
            results.add(ValidationResult.fail("patient", "GENDER", "患者性别数据缺失"));
        } else {
            double maleRatio = (double) maleCount / total;
            if (maleRatio < 0.3 || maleRatio > 0.7) {
                results.add(ValidationResult.fail("patient", "GENDER", "性别比例不合理: 男" + (maleRatio * 100) + "%"));
            } else {
                results.add(ValidationResult.pass("patient", "GENDER"));
            }
        }

        // 检查年龄分布
        long childCount = executeCountQuery(conn, "SELECT COUNT(*) FROM patient WHERE EXTRACT(YEAR FROM AGE(birth_date)) < 18");
        long adultCount = executeCountQuery(conn, "SELECT COUNT(*) FROM patient WHERE EXTRACT(YEAR FROM AGE(birth_date)) BETWEEN 18 AND 60");
        long seniorCount = executeCountQuery(conn, "SELECT COUNT(*) FROM patient WHERE EXTRACT(YEAR FROM AGE(birth_date)) > 60");

        if (childCount == 0 && adultCount == 0 && seniorCount == 0) {
            results.add(ValidationResult.fail("patient", "AGE", "患者年龄数据异常"));
        } else {
            results.add(ValidationResult.pass("patient", "AGE"));
        }

        // 检查手机号格式
        long invalidPhoneCount = executeCountQuery(conn,
                "SELECT COUNT(*) FROM patient WHERE phone !~ '^1[3-9][0-9]{9}$'");
        if (invalidPhoneCount > 0) {
            results.add(ValidationResult.fail("patient", "PHONE_FORMAT", "存在格式错误的手机号: " + invalidPhoneCount + "条"));
        } else {
            results.add(ValidationResult.pass("patient", "PHONE_FORMAT"));
        }

        return results;
    }

    /**
     * 验证健康数据
     */
    private List<ValidationResult> validateHealthData(Connection conn) throws SQLException {
        List<ValidationResult> results = new ArrayList<>();

        // 检查血压数据
        long bpCount = executeCountQuery(conn, "SELECT COUNT(*) FROM health_record_blood_pressure");
        if (bpCount < 5000) {
            results.add(ValidationResult.fail("health_record_blood_pressure", "COUNT", "血压数据不足: " + bpCount));
        } else {
            results.add(ValidationResult.pass("health_record_blood_pressure", "COUNT"));
        }

        // 检查血糖数据
        long bgCount = executeCountQuery(conn, "SELECT COUNT(*) FROM health_record_blood_glucose");
        if (bgCount < 5000) {
            results.add(ValidationResult.fail("health_record_blood_glucose", "COUNT", "血糖数据不足: " + bgCount));
        } else {
            results.add(ValidationResult.pass("health_record_blood_glucose", "COUNT"));
        }

        // 检查血压值范围合理性
        long abnormalBpCount = executeCountQuery(conn,
                "SELECT COUNT(*) FROM health_record_blood_pressure WHERE systolic < 50 OR systolic > 300 OR diastolic < 30 OR diastolic > 200");
        if (abnormalBpCount > 0) {
            results.add(ValidationResult.fail("health_record_blood_pressure", "VALUE_RANGE", "存在异常血压值: " + abnormalBpCount + "条"));
        } else {
            results.add(ValidationResult.pass("health_record_blood_pressure", "VALUE_RANGE"));
        }

        // 检查血糖值范围合理性
        long abnormalBgCount = executeCountQuery(conn,
                "SELECT COUNT(*) FROM health_record_blood_glucose WHERE glucose_value < 1 OR glucose_value > 30");
        if (abnormalBgCount > 0) {
            results.add(ValidationResult.fail("health_record_blood_glucose", "VALUE_RANGE", "存在异常血糖值: " + abnormalBgCount + "条"));
        } else {
            results.add(ValidationResult.pass("health_record_blood_glucose", "VALUE_RANGE"));
        }

        return results;
    }

    /**
     * 验证预警数据
     */
    private List<ValidationResult> validateAlerts(Connection conn) throws SQLException {
        List<ValidationResult> results = new ArrayList<>();

        // 检查预警数量
        long count = executeCountQuery(conn, "SELECT COUNT(*) FROM health_alert");
        if (count < 1000) {
            results.add(ValidationResult.fail("health_alert", "COUNT", "预警数据不足: " + count));
        } else {
            results.add(ValidationResult.pass("health_alert", "COUNT"));
        }

        // 检查预警级别分布
        long criticalCount = executeCountQuery(conn, "SELECT COUNT(*) FROM health_alert WHERE severity = 'CRITICAL'");
        if (criticalCount == 0) {
            results.add(ValidationResult.fail("health_alert", "CRITICAL_COUNT", "缺少危急级别预警"));
        } else {
            results.add(ValidationResult.pass("health_alert", "CRITICAL_COUNT"));
        }

        // 检查预警类型
        String[] alertTypes = {"BLOOD_PRESSURE", "BLOOD_GLUCOSE", "MEDICATION_COMPLIANCE"};
        for (String type : alertTypes) {
            long typeCount = executeCountQuery(conn,
                    "SELECT COUNT(*) FROM health_alert WHERE alert_type = '" + type + "'");
            if (typeCount == 0) {
                results.add(ValidationResult.fail("health_alert", "ALERT_TYPE", "缺少类型: " + type));
            }
        }

        return results;
    }

    /**
     * 执行计数查询
     */
    private long executeCountQuery(Connection conn, String sql) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getLong(1);
            }
        }
        return 0;
    }

    /**
     * 获取数据库连接
     */
    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    /**
     * 打印验证报告
     */
    public void printReport(List<ValidationResult> results) {
        System.out.println("\n==================== 数据验证报告 ====================");
        System.out.println("验证时间: " + java.time.LocalDateTime.now());
        System.out.println("总验证项: " + results.size());

        long passed = results.stream().filter(ValidationResult::isValid).count();
        long failed = results.size() - passed;

        System.out.println("通过: " + passed);
        System.out.println("失败: " + failed);
        System.out.println("通过率: " + String.format("%.2f%%", (double) passed / results.size() * 100));
        System.out.println("=====================================================\n");

        if (failed > 0) {
            System.out.println("【失败项详情】");
            results.stream()
                    .filter(r -> !r.isValid())
                    .forEach(r -> System.out.println(String.format("- [%s] %s: %s",
                            r.getTableName(), r.getCheckType(), r.getMessage())));
            System.out.println();
        }
    }
}
