-- ============================================================================
-- 数据库初始化脚本
-- 01-init-database.sql
-- ============================================================================
-- 此脚本在 PostgreSQL 容器首次启动时自动执行
-- ============================================================================

-- 设置客户端编码
SET client_encoding = 'UTF8';

-- ============================================================================
-- 1. 创建数据库
-- ============================================================================

-- 创建主数据库（如果不存在）
SELECT 'CREATE DATABASE postgres'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'postgres')\gexec

-- 创建 Nacos 数据库
CREATE DATABASE IF NOT EXISTS nacos;

-- 创建健康管理系统数据库（备用）
-- CREATE DATABASE IF NOT EXISTS health_dev;

-- ============================================================================
-- 2. 授权
-- ============================================================================

-- 授予 postgres 用户所有权限
GRANT ALL PRIVILEGES ON DATABASE nacos TO postgres;
-- GRANT ALL PRIVILEGES ON DATABASE health_dev TO postgres;

-- 授予 public schema 权限
GRANT ALL ON SCHEMA public TO postgres;
GRANT ALL ON SCHEMA public TO public;

-- ============================================================================
-- 3. 创建扩展（可选）
-- ============================================================================

-- UUID 支持
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- 全文搜索支持
CREATE EXTENSION IF NOT EXISTS "pg_trgm";

-- ============================================================================
-- 4. 输出结果
-- ============================================================================

\echo '================================================'
\echo '数据库初始化完成'
\echo '================================================'
\echo '已创建数据库:'
\echo '  - postgres (主数据库)'
\echo '  - nacos (Nacos 配置中心)'
\echo ''
\echo '连接信息:'
\echo '  Host: localhost'
\echo '  Port: 5432'
\echo '  User: postgres'
\echo '  Password: 123456'
\echo '================================================'
