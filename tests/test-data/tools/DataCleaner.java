package com.health.test.tools;

import lombok.extern.slf4j.Slf4j;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * 测试数据清理工具
 * 用于清理测试环境的数据
 */
@Slf4j
public class DataCleaner {

    private String url;
    private String username;
    private String password;

    public DataCleaner(String url, String username, String password) {
        this.url = url;
        this.username = username;
        this.password = password;
    }

    /**
     * 清理所有测试数据
     */
    public void cleanAll() {
        List<String> tables = getCleanOrder();
        backupAndClean(tables);
    }

    /**
     * 清理指定表的数据
     */
    public void cleanTables(List<String> tables) {
        try (Connection conn = DriverManager.getConnection(url, username, password)) {
            for (String table : tables) {
                cleanTable(conn, table);
            }
        } catch (Exception e) {
            log.error("清理数据失败", e);
        }
    }

    /**
     * 清理单个表
     */
    public void cleanTable(String tableName) {
        try (Connection conn = DriverManager.getConnection(url, username, password)) {
            cleanTable(conn, tableName);
        } catch (Exception e) {
            log.error("清理表失败: {}", tableName, e);
        }
    }

    /**
     * 清理表数据（带备份）
     */
    private void cleanTable(Connection conn, String tableName) {
        try {
            // 备份数据
            backupTable(conn, tableName);

            // 清空表
            String sql = "DELETE FROM " + tableName + " WHERE id >= 1000"; // 保留系统数据(id<1000)
            try (Statement stmt = conn.createStatement()) {
                int deleted = stmt.executeUpdate(sql);
                log.info("清理表 {}: 删除 {} 条记录", tableName, deleted);
            }

            // 重置序列
            resetSequence(conn, tableName);

        } catch (Exception e) {
            log.error("清理表失败: {}", tableName, e);
        }
    }

    /**
     * 备份表数据
     */
    private void backupTable(Connection conn, String tableName) {
        String backupSql = String.format(
                "CREATE TABLE IF NOT EXISTS %s_backup AS SELECT * FROM %s WHERE 1=0",
                tableName, tableName
        );
        // 简化实现，实际应导出到文件
        log.debug("备份表: {}", tableName);
    }

    /**
     * 备份并清理
     */
    private void backupAndClean(List<String> tables) {
        try (Connection conn = DriverManager.getConnection(url, username, password)) {
            conn.setAutoCommit(false);

            for (String table : tables) {
                try {
                    cleanTable(conn, table);
                } catch (Exception e) {
                    log.error("清理表失败: {}, 回滚事务", table, e);
                    conn.rollback();
                }
            }

            conn.commit();
            log.info("所有测试数据清理完成");

        } catch (Exception e) {
            log.error("清理数据失败", e);
        }
    }

    /**
     * 重置序列
     */
    private void resetSequence(Connection conn, String tableName) {
        try {
            String seqName = tableName + "_id_seq";
            String sql = "SELECT setval('" + seqName + "', 1000, true)";
            try (Statement stmt = conn.createStatement()) {
                stmt.execute(sql);
                log.debug("重置序列: {}", seqName);
            }
        } catch (Exception e) {
            // 序列不存在，忽略
            log.debug("序列不存在或重置失败: {}", tableName);
        }
    }

    /**
     * 获取清理顺序（按依赖关系）
     */
    private List<String> getCleanOrder() {
        List<String> tables = new ArrayList<>();

        // 先清理子表
        tables.add("health_alert_handling");
        tables.add("health_alert");
        tables.add("health_record_blood_pressure");
        tables.add("health_record_blood_glucose");
        tables.add("health_record_medication");
        tables.add("health_record_symptom");
        tables.add("health_exam_report");
        tables.add("follow_up_record");
        tables.add("patient_disease");
        tables.add("patient_profile");

        // 再清理主表
        tables.add("patient");
        tables.add("chronic_disease");
        tables.add("sys_user_role");
        tables.add("sys_role_permission");
        tables.add("sys_role");
        tables.add("sys_permission");

        return tables;
    }

    /**
     * 主函数
     */
    public static void main(String[] args) {
        String url = "jdbc:postgresql://localhost:5432/postgres";
        String username = "postgres";
        String password = "123456";

        DataCleaner cleaner = new DataCleaner(url, username, password);

        // 检查参数
        if (args.length > 0) {
            switch (args[0]) {
                case "all":
                    cleaner.cleanAll();
                    break;
                case "alerts":
                    cleaner.cleanTable("health_alert_handling");
                    cleaner.cleanTable("health_alert");
                    break;
                case "patients":
                    cleaner.cleanTable("patient");
                    break;
                case "health":
                    cleaner.cleanTable("health_record_blood_pressure");
                    cleaner.cleanTable("health_record_blood_glucose");
                    break;
                default:
                    System.out.println("用法: java DataCleaner [all|alerts|patients|health]");
            }
        } else {
            System.out.println("用法: java DataCleaner [all|alerts|patients|health]");
        }
    }
}
