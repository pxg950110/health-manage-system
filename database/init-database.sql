-- 创建数据库和用户
-- 如果数据库不存在则创建

-- 检查数据库是否存在，不存在则创建
SELECT 'CREATE DATABASE postgres'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'postgres')\gexec

-- 授予 postgres 用户所有权限
GRANT ALL PRIVILEGES ON DATABASE postgres TO postgres;

-- 输出结果
SELECT 'Database postgres is ready' AS status;
