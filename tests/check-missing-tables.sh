#!/bin/bash
# 检查数据库中缺失的表

echo "=== 实体类定义的表 ==="
cd health-parent/health-management-service
find src/main/java -name "*.java" -path "*/entity/*" -exec grep -h "@Table" {} \; | grep -oP 'name = "\K[^"]+' | sort -u > /tmp/entity_tables.txt
cat /tmp/entity_tables.txt

echo ""
echo "=== 数据库中已存在的表 ==="
docker exec health_postgres psql -U postgres -d postgres -c "\dt" | grep -E "^\s+public\|" | awk '{print $2}' | sort > /tmp/db_tables.txt
cat /tmp/db_tables.txt

echo ""
echo "=== 缺失的表 ==="
comm -23 /tmp/entity_tables.txt /tmp/db_tables.txt
