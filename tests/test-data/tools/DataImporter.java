package com.health.test.tools;

import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * 测试数据导入工具
 * 将生成的SQL文件导入到数据库
 */
@Slf4j
public class DataImporter {

    private String url;
    private String username;
    private String password;

    public DataImporter(String url, String username, String password) {
        this.url = url;
        this.username = username;
        this.password = password;
    }

    /**
     * 导入单个SQL文件
     */
    public int importSqlFile(String filePath) {
        log.info("开始导入SQL文件: {}", filePath);

        try (Connection conn = DriverManager.getConnection(url, username, password)) {
            conn.setAutoCommit(false);

            String sqlContent = readFile(filePath);
            List<String> statements = parseSqlStatements(sqlContent);

            int count = 0;
            for (String statement : statements) {
                if (statement.trim().isEmpty() || statement.trim().startsWith("--")) {
                    continue;
                }

                try (Statement stmt = conn.createStatement()) {
                    int affected = stmt.executeUpdate(statement);
                    count += affected;
                    log.debug("执行SQL: {}, 影响 {} 行", statement.substring(0, Math.min(50, statement.length())), affected);
                } catch (Exception e) {
                    log.error("执行SQL失败: {}", statement.substring(0, Math.min(100, statement.length())), e);
                    conn.rollback();
                    throw e;
                }
            }

            conn.commit();
            log.info("导入完成: {}, 共影响 {} 行", filePath, count);
            return count;

        } catch (Exception e) {
            log.error("导入SQL文件失败: {}", filePath, e);
            return 0;
        }
    }

    /**
     * 导入目录下所有SQL文件
     */
    public int importSqlDirectory(String directoryPath) {
        log.info("开始导入目录: {}", directoryPath);

        int totalCount = 0;
        List<Path> sqlFiles = listSqlFiles(directoryPath);

        for (Path sqlFile : sqlFiles) {
            totalCount += importSqlFile(sqlFile.toString());
        }

        log.info("目录导入完成: {}, 共影响 {} 行", directoryPath, totalCount);
        return totalCount;
    }

    /**
     * 导入指定SQL文件列表
     */
    public int importFiles(List<String> filePaths) {
        log.info("开始导入 {} 个SQL文件", filePaths.size());

        int totalCount = 0;
        for (String filePath : filePaths) {
            totalCount += importSqlFile(filePath);
        }

        log.info("批量导入完成, 共影响 {} 行", totalCount);
        return totalCount;
    }

    /**
     * 列出目录下所有SQL文件
     */
    private List<Path> listSqlFiles(String directoryPath) {
        List<Path> sqlFiles = new ArrayList<>();

        try {
            Files.walk(Paths.get(directoryPath))
                    .filter(path -> path.toString().endsWith(".sql"))
                    .filter(path -> !path.toString().contains("backup")) // 跳过备份文件
                    .sorted()
                    .forEach(sqlFiles::add);
        } catch (IOException e) {
            log.error("列出SQL文件失败: {}", directoryPath, e);
        }

        return sqlFiles;
    }

    /**
     * 读取文件内容
     */
    private String readFile(String filePath) throws IOException {
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
        }
        return content.toString();
    }

    /**
     * 解析SQL语句
     */
    private List<String> parseSqlStatements(String sqlContent) {
        List<String> statements = new ArrayList<>();
        StringBuilder currentStatement = new StringBuilder();

        String[] lines = sqlContent.split("\n");
        for (String line : lines) {
            String trimmedLine = line.trim();

            // 跳过注释和空行
            if (trimmedLine.isEmpty() || trimmedLine.startsWith("--")) {
                continue;
            }

            currentStatement.append(line).append("\n");

            // 检查是否是语句结束
            if (trimmedLine.endsWith(";")) {
                statements.add(currentStatement.toString().replaceFirst(";$", ""));
                currentStatement = new StringBuilder();
            }
        }

        // 添加最后一个语句
        if (currentStatement.length() > 0) {
            String stmt = currentStatement.toString().trim();
            if (stmt.endsWith(";")) {
                stmt = stmt.substring(0, stmt.length() - 1);
            }
            if (!stmt.isEmpty()) {
                statements.add(stmt);
            }
        }

        return statements;
    }

    /**
     * 显示导入进度
     */
    public void importWithProgress(String filePath, ProgressCallback callback) {
        callback.onStart(filePath);

        try {
            String sqlContent = readFile(filePath);
            int totalStatements = countSqlStatements(sqlContent);

            try (Connection conn = DriverManager.getConnection(url, username, password)) {
                conn.setAutoCommit(false);

                List<String> statements = parseSqlStatements(sqlContent);
                for (int i = 0; i < statements.size(); i++) {
                    String statement = statements.get(i);
                    if (statement.trim().isEmpty() || statement.trim().startsWith("--")) {
                        continue;
                    }

                    try (Statement stmt = conn.createStatement()) {
                        stmt.executeUpdate(statement);
                        callback.onProgress(i + 1, totalStatements);
                    }
                }

                conn.commit();
            }

            callback.onComplete(filePath);
        } catch (Exception e) {
            callback.onError(filePath, e);
        }
    }

    /**
     * 统计SQL语句数量
     */
    private int countSqlStatements(String sqlContent) {
        int count = 0;
        for (char c : sqlContent.toCharArray()) {
            if (c == ';') {
                count++;
            }
        }
        return count;
    }

    /**
     * 进度回调接口
     */
    public interface ProgressCallback {
        void onStart(String filePath);

        void onProgress(int current, int total);

        void onComplete(String filePath);

        void onError(String filePath, Exception e);
    }

    /**
     * 主函数
     */
    public static void main(String[] args) {
        String url = "jdbc:postgresql://localhost:5432/postgres";
        String username = "postgres";
        String password = "123456";
        String dataPath = "tests/test-data/sql";

        DataImporter importer = new DataImporter(url, username, password);

        // 解析参数
        for (String arg : args) {
            if (arg.startsWith("--url=")) {
                url = arg.substring(6);
            } else if (arg.startsWith("--user=")) {
                username = arg.substring(7);
            } else if (arg.startsWith("--password=")) {
                password = arg.substring(11);
            } else if (arg.startsWith("--path=")) {
                dataPath = arg.substring(7);
            }
        }

        // 显示导入进度
        ProgressCallback callback = new ProgressCallback() {
            @Override
            public void onStart(String filePath) {
                System.out.println("开始导入: " + filePath);
            }

            @Override
            public void onProgress(int current, int total) {
                if (total > 0 && current % 100 == 0) {
                    double percent = (double) current / total * 100;
                    System.out.printf("进度: %d/%d (%.1f%%)\n", current, total, percent);
                }
            }

            @Override
            public void onComplete(String filePath) {
                System.out.println("导入完成: " + filePath);
            }

            @Override
            public void onError(String filePath, Exception e) {
                System.err.println("导入失败: " + filePath);
                e.printStackTrace();
            }
        };

        // 导入单个文件或整个目录
        if (args.length > 0 && args[0].endsWith(".sql")) {
            importer.importWithProgress(args[0], callback);
        } else {
            importer.importSqlDirectory(dataPath);
        }
    }
}
