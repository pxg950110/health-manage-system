#!/usr/bin/env python3
"""
MySQL SQL 转 PostgreSQL 并导入数据库
处理 MySQL 特有语法: AUTO_INCREMENT, @变量, 反引号等
"""
import re
import subprocess
import os

# 密码哈希
PASSWORD_HASH = "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy"

def convert_mysql_to_postgresql(sql_content):
    """转换 MySQL SQL 为 PostgreSQL 兼容格式"""
    # 移除 SET @variable 语句，记录变量值
    variables = {}
    lines = sql_content.split('\n')
    converted_lines = []

    for line in lines:
        # 跳过注释行（保留）
        if line.strip().startswith('--'):
            converted_lines.append(line)
            continue

        # 处理 SET @variable 语句
        set_match = re.match(r"SET\s+@(\w+)\s*=\s*['\"]?(.+?)['\"]?;", line)
        if set_match:
            var_name = set_match.group(1)
            var_value = set_match.group(2).strip("'\"")
            variables[var_name] = var_value
            continue

        # 替换变量引用
        for var_name, var_value in variables.items():
            line = line.replace(f'@{var_name}', var_value)

        # 处理 AUTO_INCREMENT
        line = re.sub(r'AUTO_INCREMENT\s*=\s*(\d+)', r'', line)

        # 处理反引号
        line = line.replace('`', '"')

        # 处理 MySQL 特有函数
        line = line.replace('NOW()', 'CURRENT_TIMESTAMP')

        # 处理 UNIX_TIMESTAMP
        line = re.sub(r'UNIX_TIMESTAMP\(\)', 'EXTRACT(EPOCH FROM CURRENT_TIMESTAMP)', line)

        # 处理 ENUM 类型定义（仅用于 CREATE TABLE）
        line = re.sub(r'ENUM\((.*?)\)', r'VARCHAR(50)', line)

        # 处理 TINYINT
        line = line.replace('TINYINT', 'SMALLINT')

        # 处理 BIT(1)
        line = line.replace('BIT(1)', 'BOOLEAN')

        # 处理 ENGINE=InnoDB
        line = re.sub(r'ENGINE\s*=\s*\w+', '', line)
        line = re.sub(r'CHARSET\s*=\s*\w+', '', line)

        # 处理 CONCAT 单引号问题
        line = line.replace("CONCAT('',", "CONCAT('',")
        line = line.replace(",'')", ",'')")

        converted_lines.append(line)

    return '\n'.join(converted_lines)

def execute_sql_file(sql_file_path, db_name="health_db", db_user="postgres"):
    """执行 SQL 文件"""
    # 读取 SQL 文件
    with open(sql_file_path, 'r', encoding='utf-8') as f:
        sql_content = f.read()

    # 转换
    converted_sql = convert_mysql_to_postgresql(sql_content)

    # 写入临时文件
    temp_file = sql_file_path + '.pg.sql'
    with open(temp_file, 'w', encoding='utf-8') as f:
        f.write(converted_sql)

    # 通过 docker exec 执行
    container_name = "health_postgres"

    # 将文件复制到容器
    copy_cmd = f"docker cp {temp_file} {container_name}:/tmp/import.sql"
    subprocess.run(copy_cmd, shell=True)

    # 执行 SQL
    exec_cmd = f"docker exec {container_name} psql -U {db_user} -d {db_name} -f /tmp/import.sql"
    result = subprocess.run(exec_cmd, shell=True, capture_output=True, text=True)

    # 清理
    os.remove(temp_file)
    subprocess.run(f"docker exec {container_name} rm /tmp/import.sql", shell=True)

    return result

def main():
    import sys
    import io
    # 设置输出编码为 UTF-8
    sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')

    sql_dir = r"E:\appData\health-manager-system\tests\test-data\sql"

    # 按顺序导入 SQL 文件
    sql_files = [
        # 基础数据
        "01_departments.sql",
        "02_roles.sql",
        "03_permissions.sql",
        "04_role_permissions.sql",
        "05_staff.sql",
        "06_users.sql",
        "07_user_roles.sql",
        # 患者数据
        "10_patients.sql",
        "11_chronic_diseases.sql",
        "12_follow_ups.sql",
        "13_patient_profiles.sql",
        # 健康数据
        "20_blood_pressure.sql",
        "21_blood_glucose.sql",
        "22_medications.sql",
        "23_health_exams.sql",
        "24_symptoms.sql",
        # CDR 数据
        "30_diagnoses.sql",
        "31_lab_reports.sql",
        "32_exam_reports.sql",
        "33_prescriptions.sql",
        "34_empi_links.sql",
        # 预警数据
        "40_alerts.sql",
        "41_alert_rules.sql",
        "42_alert_handlings.sql",
        "43_edge_alerts.sql",
        # 知识库
        "50_knowledge_items.sql",
        "51_knowledge_categories.sql",
        "52_qa_records.sql",
        "53_knowledge_graph.sql",
        # 激励系统
        "60_points_records.sql",
        "61_badges.sql",
        "62_user_badges.sql",
        "63_tasks.sql",
        "64_task_completions.sql",
        # 问卷
        "70_questionnaires.sql",
        "71_questions.sql",
        "72_questionnaire_responses.sql",
    ]

    for sql_file in sql_files:
        file_path = os.path.join(sql_dir, sql_file)
        if os.path.exists(file_path):
            print(f"Importing {sql_file}...")
            result = execute_sql_file(file_path)
            if result.returncode == 0:
                print(f"  [OK] {sql_file}")
            else:
                print(f"  [FAILED] {sql_file}:")
                print(result.stderr)
        else:
            print(f"  [NOT FOUND] {sql_file}")

if __name__ == "__main__":
    main()
