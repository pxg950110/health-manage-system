#!/bin/bash

# ============================================================================
# 疾病数据中心数据库初始化脚本
# ============================================================================

# 数据库连接配置
DB_HOST="${DB_HOST:-host.docker.internal}"
DB_PORT="${DB_PORT:-5432}"
DB_NAME="${DB_NAME:-postgres}"
DB_USER="${DB_USER:-postgres}"
DB_PASSWORD="${DB_PASSWORD:-}"

echo "========================================="
echo "疾病数据中心数据库初始化"
echo "========================================="
echo ""
echo "数据库配置:"
echo "  Host: $DB_HOST:$DB_PORT"
echo "  Database: $DB_NAME"
echo "  User: $DB_USER"
echo ""

# 检查PostgreSQL是否运行
echo "检查数据库连接..."
if ! pg_isready -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" 2>/dev/null; then
    echo "错误: 无法连接到PostgreSQL数据库"
    echo "请确保PostgreSQL正在运行并且连接配置正确"
    exit 1
fi
echo "数据库连接成功！"
echo ""

# ============================================================================
# 1. 执行表结构脚本
# ============================================================================
echo "========================================="
echo "步骤 1/8: 创建表结构"
echo "========================================="
psql -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -d "$DB_NAME" -f disease-data-center-schema.sql
if [ $? -eq 0 ]; then
    echo "✓ 表结构创建成功"
else
    echo "✗ 表结构创建失败"
    exit 1
fi
echo ""

# ============================================================================
# 2. 扩展疾病类型数据
# ============================================================================
echo "========================================="
echo "步骤 2/8: 扩展疾病类型数据 (新增15种疾病)"
echo "========================================="
psql -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -d "$DB_NAME" -f data/disease-types-extended-data.sql
if [ $? -eq 0 ]; then
    echo "✓ 疾病类型数据插入成功"
else
    echo "✗ 疾病类型数据插入失败"
fi
echo ""

# ============================================================================
# 3. 插入症状库数据
# ============================================================================
echo "========================================="
echo "步骤 3/8: 插入症状库数据 (200+条症状)"
echo "========================================="
psql -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -d "$DB_NAME" -f data/symptoms-data.sql
if [ $? -eq 0 ]; then
    echo "✓ 症状库数据插入成功"
else
    echo "✗ 症状库数据插入失败"
fi
echo ""

# ============================================================================
# 4. 插入药品库数据
# ============================================================================
echo "========================================="
echo "步骤 4/8: 插入药品库数据 (100+种药品)"
echo "========================================="
psql -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -d "$DB_NAME" -f data/medications-data.sql
if [ $? -eq 0 ]; then
    echo "✓ 药品库数据插入成功"
else
    echo "✗ 药品库数据插入失败"
fi
echo ""

# ============================================================================
# 5. 插入检查项目库数据
# ============================================================================
echo "========================================="
echo "步骤 5/8: 插入检查项目库数据 (80+项检查)"
echo "========================================="
psql -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -d "$DB_NAME" -f data/lab-tests-data.sql
if [ $? -eq 0 ]; then
    echo "✓ 检查项目库数据插入成功"
else
    echo "✗ 检查项目库数据插入失败"
fi
echo ""

# ============================================================================
# 6. 插入健康指标标准数据
# ============================================================================
echo "========================================="
echo "步骤 6/8: 插入健康指标标准数据 (26项指标)"
echo "========================================="
psql -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -d "$DB_NAME" -f data/health-indicator-standards-data.sql
if [ $? -eq 0 ]; then
    echo "✓ 健康指标标准数据插入成功"
else
    echo "✗ 健康指标标准数据插入失败"
fi
echo ""

# ============================================================================
# 7. 插入疾病关系数据
# ============================================================================
echo "========================================="
echo "步骤 7/8: 插入疾病关系数据 (药品、检查、并发症)"
echo "========================================="
psql -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -d "$DB_NAME" -f data/disease-relations-data.sql
if [ $? -eq 0 ]; then
    echo "✓ 疾病关系数据插入成功"
else
    echo "✗ 疾病关系数据插入失败"
fi
echo ""

# ============================================================================
# 8. 验证数据
# ============================================================================
echo "========================================="
echo "步骤 8/8: 验证数据"
echo "========================================="
echo "统计数据库中的数据..."
echo ""

# 统计疾病类型
DISEASE_COUNT=$(psql -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -d "$DB_NAME" -t -c "SELECT COUNT(*) FROM disease_types;")
echo "  疾病类型: $DISEASE_COUNT 种"

# 统计症状
SYMPTOM_COUNT=$(psql -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -d "$DB_NAME" -t -c "SELECT COUNT(*) FROM symptoms;")
echo "  症状: $SYMPTOM_COUNT 条"

# 统计药品
MEDICATION_COUNT=$(psql -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -d "$DB_NAME" -t -c "SELECT COUNT(*) FROM medications;")
echo "  药品: $MEDICATION_COUNT 种"

# 统计检查项目
LABTEST_COUNT=$(psql -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -d "$DB_NAME" -t -c "SELECT COUNT(*) FROM lab_tests;")
echo "  检查项目: $LABTEST_COUNT 项"

# 统计健康指标
INDICATOR_COUNT=$(psql -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -d "$DB_NAME" -t -c "SELECT COUNT(*) FROM health_indicator_standards;")
echo "  健康指标标准: $INDICATOR_COUNT 项"

# 统计疾病-药品关系
DISEASE_MED_COUNT=$(psql -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -d "$DB_NAME" -t -c "SELECT COUNT(*) FROM disease_medications;")
echo "  疾病-药品关系: $DISEASE_MED_COUNT 条"

# 统计疾病-检查关系
DISEASE_LAB_COUNT=$(psql -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -d "$DB_NAME" -t -c "SELECT COUNT(*) FROM disease_lab_tests;")
echo "  疾病-检查关系: $DISEASE_LAB_COUNT 条"

echo ""
echo "========================================="
echo "数据库初始化完成！"
echo "========================================="
echo ""
echo "下一步："
echo "1. 启动health-service服务"
echo "2. 访问Swagger UI: http://localhost:8083/swagger-ui.html"
echo "3. 测试疾病数据中心相关API"
echo ""

# 返回成功状态
exit 0
