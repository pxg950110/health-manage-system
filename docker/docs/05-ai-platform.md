# AI平台部署文档

## 概述

本文档描述健康管理系统的AI平台Docker部署步骤。

## 架构说明

```
┌─────────────────────────────────────────────────────────────┐
│                        AI Platform                            │
├─────────────────────────────────────────────────────────────┤
│                                                               │
│  ┌─────────────────────────────────────────────────────┐    │
│  │              Model Serving Layer                       │    │
│  │  ┌──────────────────────────────────────────────┐   │    │
│  │  │      TensorFlow Serving (Port: 8500/8501)     │   │    │
│  │  │      - 健康预测模型                           │   │    │
│  │  │      - 风险评估模型                           │   │    │
│  │  │      - 推荐算法模型                           │   │    │
│  │  └──────────────────────────────────────────────┘   │    │
│  └─────────────────────────────────────────────────────┘    │
│                          │                                   │
│  ┌─────────────────────────────────────────────────────┐    │
│  │              Experiment Tracking                     │    │
│  │  ┌──────────────────────────────────────────────┐   │    │
│  │  │         MLflow (Port: 5000)                  │   │    │
│  │  │         - 实验追踪                             │   │    │
│  │  │         - 模型管理                             │   │    │
│  │  │         - 项目管理                             │   │    │
│  │  └──────────────────────────────────────────────┘   │    │
│  └─────────────────────────────────────────────────────┘    │
│                          │                                   │
│  ┌─────────────────────────────────────────────────────┐    │
│  │               Storage Layer                          │    │
│  │  ┌────────────┐  ┌────────────┐  ┌────────────┐    │    │
│  │  │ PostgreSQL │  │   MinIO    │  │   Redis    │    │    │
│  │  │ (Metadata) │  │ (Artifacts) │  │  (Cache)   │    │    │
│  │  │  :5432     │  │  :9000     │  │  :6379     │    │    │
│  │  └────────────┘  └────────────┘  └────────────┘    │    │
│  └─────────────────────────────────────────────────────┘    │
│                          │                                   │
│  ┌─────────────────────────────────────────────────────┐    │
│  │             Development Tools                        │    │
│  │  ┌──────────────────────────────────────────────┐   │    │
│  │  │     Jupyter Notebook (Port: 8888)           │   │    │
│  │  └──────────────────────────────────────────────┘   │    │
│  └─────────────────────────────────────────────────────┘    │
│                                                               │
└─────────────────────────────────────────────────────────────┘
```

## 组件说明

| 组件 | 版本 | 端口 | 说明 |
|------|------|------|------|
| TensorFlow Serving | 2.14.0 | 8500/8501 | 模型服务 |
| MLflow | 2.10.0 | 5000 | 实验追踪 |
| PostgreSQL | 16 | 5432 | 元数据存储 |
| MinIO | latest | 9000/9001 | 对象存储 |
| Redis | 7.2 | 6379 | 缓存 |
| Jupyter | latest | 8888 | 开发环境 |

## 部署步骤

### 1. 创建模型目录

```bash
mkdir -p models/health-model/1
mkdir -p notebooks
mkdir -p datasets
```

### 2. 准备模型

```bash
# 将训练好的模型放入对应目录
cp /path/to/your-model/* models/health-model/1/
```

### 3. 启动AI平台

```bash
cd docker
docker compose -f docker-compose-ai.yml up -d
```

### 4. 初始化MLflow

```bash
# 创建MLflow存储桶
docker exec -it minio mc alias set local http://localhost:9000 admin admin123
docker exec -it minio mc mb local/mlflow
docker exec -it minio mc mb local/models
docker exec -it minio mc mb local/datasets
```

### 5. 验证部署

```bash
# 检查TensorFlow Serving
curl http://localhost:8501/v1/models/health-model

# 检查MLflow
curl http://localhost:5000/health

# 检查MinIO
curl http://localhost:9000/minio/health/live
```

## 访问地址

| 服务 | URL | 凭据 |
|------|-----|------|
| MLflow UI | http://localhost:5000 | - |
| TensorFlow Serving | http://localhost:8501 | - |
| Jupyter | http://localhost:8888 | - |
| MinIO Console | http://localhost:9001 | admin/admin123 |
| PostgreSQL | localhost:5432 | mlflow/mlflow123 |

## API使用示例

### TensorFlow Serving

```bash
# 模型预测
curl -X POST http://localhost:8501/v1/models/health-model:predict \
  -H 'Content-Type: application/json' \
  -d '{
    "instances": [
      {
        "age": 45,
        "blood_pressure": 120,
        "blood_glucose": 5.8,
        "heart_rate": 72
      }
    ]
  }'
```

### MLflow

```python
import mlflow

# 设置追踪
mlflow.set_tracking_uri("http://localhost:5000")
mlflow.set_experiment("health-prediction")

# 记录实验
with mlflow.start_run():
    mlflow.log_param("learning_rate", 0.01)
    mlflow.log_metric("accuracy", 0.95)
    mlflow.log_model(model, "model")
```

## 模型管理

### 注册模型

```bash
# 使用MLflow CLI
docker exec -it mlflow mlflow models create -n "health-model" -s "Production"
```

### 部署模型

```bash
# 更新TensorFlow Serving模型版本
docker exec -it tensorflow-serving \
  curl -X PUT http://localhost:8501/v1/models/health-model/reload
```

## 监控和维护

### 日志查看

```bash
# TensorFlow Serving
docker logs tensorflow-serving

# MLflow
docker logs mlflow

# MinIO
docker logs minio
```

### 备份恢复

```bash
# 备份数据
docker exec mlflow-postgres pg_dump -U mlflow mlflow > mlflow_backup.sql

# 恢复数据
cat mlflow_backup.sql | docker exec -i mlflow-postgres psql -U mlflow mlflow
```

## 下一步

AI平台部署完成后:
1. 准备训练数据
2. 训练健康预测模型
3. 部署模型到TensorFlow Serving
4. 创建API接口调用模型服务
