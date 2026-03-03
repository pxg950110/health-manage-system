# 测试环境搭建指南

## 环境概述

| 环境 | 地址 | 用途 |
|------|------|------|
| 测试环境 | http://test.health-system.com | 功能测试 |
| 性能环境 | http://perf.health-system.com | 性能测试 |
| UAT环境 | http://uat.health-system.com | 用户验收测试 |

---

## 一、测试工具安装

### 1.1 JMeter 安装 (性能测试)

```bash
# 下载 JMeter 5.6.3
wget https://downloads.apache.org//jmeter/binaries/apache-jmeter-5.6.3.tgz

# 解压
tar -xzf apache-jmeter-5.6.3.tgz

# 启动
cd apache-jmeter-5.6.3/bin
./jmeter

# Windows 用户
# 下载 .zip 文件并解压，运行 jmeter.bat
```

**插件安装**:
```
JMeter Plugins -> Available Plugins
- PerfMon Metrics Collector
- 3 Basic Graphs
- Custom Thread Groups
```

### 1.2 Postman 安装 (API测试)

**下载地址**: https://www.postman.com/downloads/

**安装后配置**:
1. 导入环境变量: `Health System Test Env.postman_environment.json`
2. 导入集合: `Health System.postman_collection.json`
3. 配置自动鉴权Token

### 1.3 Selenium 安装 (UI自动化)

```bash
# Python 环境
pip install selenium==4.16.0
pip install webdriver-manager==4.0.1

# Chrome Driver (自动下载)
# webdriver-manager 会自动管理

# 验证安装
python -c "from selenium import webdriver; from webdriver_manager.chrome import ChromeDriverManager; driver = webdriver.Chrome(ChromeDriverManager().install()); print('Selenium 安装成功')"
```

### 1.4 Newman 安装 (Postman CLI)

```bash
# 全局安装 Newman
npm install -g newman

# 安装HTML报告插件
npm install -g newman-reporter-html

# 验证安装
newman --version
```

---

## 二、测试数据库配置

### 2.1 测试数据库连接信息

| 配置项 | 值 |
|--------|-----|
| 数据库类型 | PostgreSQL 15 |
| 主机 | test-db.health-system.com |
| 端口 | 5432 |
| 数据库名 | health_test |
| 用户名 | test_user |
| 密码 | test123456 |

### 2.2 初始化测试数据

```sql
-- 创建测试数据库
CREATE DATABASE health_test;

-- 创建测试用户
CREATE USER test_user WITH PASSWORD 'test123456';
GRANT ALL PRIVILEGES ON DATABASE health_test TO test_user;

-- 初始化测试数据
\c health_test

-- 测试患者数据
INSERT INTO patients (id, name, age, gender, phone) VALUES
('TEST001', '测试患者A', 45, 'M', '13800000001'),
('TEST002', '测试患者B', 52, 'F', '13800000002'),
('TEST003', '测试患者C', 38, 'M', '13800000003');

-- 测试健康数据
INSERT INTO health_data (patient_id, systolic_bp, diastolic_bp, glucose, heart_rate, measure_time) VALUES
('TEST001', 140, 90, 7.5, 75, '2024-01-15 08:00:00'),
('TEST001', 135, 85, 6.8, 72, '2024-01-16 08:00:00'),
('TEST002', 160, 100, 11.2, 88, '2024-01-15 09:00:00'),
('TEST003', 120, 80, 5.5, 70, '2024-01-15 10:00:00');
```

### 2.3 数据清理脚本

```sql
-- 清理测试数据（每次测试后执行）
DELETE FROM health_data WHERE patient_id LIKE 'TEST%';
DELETE FROM patients WHERE id LIKE 'TEST%';

-- 重置序列
ALTER SEQUENCE patients_id_seq RESTART WITH 1;
```

---

## 三、Jenkins 测试任务配置

### 3.1 Jenkins 任务配置

**任务名称**: `Health-System-Auto-Test`

**构建触发器**:
- 定时构建: `H 2 * * *` (每天凌晨2点)
- 轮询SCM: `H/5 * * * *` (每5分钟检查)

**构建步骤**:

```groovy
pipeline {
    agent any

    environment {
        TEST_ENV = 'test'
        DB_HOST = 'test-db.health-system.com'
    }

    stages {
        stage('代码检出') {
            steps {
                git branch: 'develop', url: 'https://github.com/health-system/backend.git'
            }
        }

        stage('单元测试') {
            steps {
                sh 'mvn clean test -DskipTests=false'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('API测试') {
            steps {
                sh '''
                    cd postman
                    newman run HealthSystem.postman_collection.json \\
                        -e test-environment.json \\
                        --reporters cli,htmlextra \\
                        --reporter-htmlextra-export ./reports/
                '''
            }
        }

        stage('UI测试') {
            steps {
                sh 'mvn verify -DskipUnitTests=true -Dtest=SeleniumTest'
            }
        }

        stage('性能测试') {
            steps {
                sh '''
                    jmeter -n -t jmeter/HealthSystem-Performance-Test.jmx \\
                        -l results.jtl \\
                        -e -o report/
                '''
            }
        }
    }

    post {
        always {
            allure includeProperties: false, jdk: '', results: [[path: 'target/allure-results']]
        }
        failure {
            emailext subject: '测试失败: Health-System',
                 body: '构建 #${env.BUILD_NUMBER} 测试失败',
                 to: 'qa-team@health-system.com'
        }
    }
}
```

### 3.2 Allure 测试报告配置

```xml
<!-- pom.xml 配置 -->
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-surefire-plugin</artifactId>
    <version>3.0.0-M9</version>
    <configuration>
        <argLine>-Dfile.encoding=UTF-8</argLine>
        <systemPropertyVariables>
            <allure.results.directory>${project.build.directory}/allure-results</allure.results.directory>
        </systemPropertyVariables>
    </configuration>
</plugin>

<plugin>
    <groupId>io.qameta.allure</groupId>
    <artifactId>allure-maven</artifactId>
    <version>2.22.2</version>
    <configuration>
        <reportVersion>2.22.2</allure.reportVersion>
    </configuration>
</plugin>
```

---

## 四、测试环境变量配置

### 4.1 Postman 环境变量

```json
{
  "name": "Health System Test",
  "values": [
    {
      "key": "base_url",
      "value": "http://test.health-system.com/api",
      "enabled": true
    },
    {
      "key": "auth_token",
      "value": "{{auth_token}}",
      "enabled": true
    },
    {
      "key": "test_patient_id",
      "value": "TEST001",
      "enabled": true
    },
    {
      "key": "timeout",
      "value": "30000",
      "enabled": true
    }
  ]
}
```

### 4.2 Selenium WebDriver 配置

```java
// WebDriverConfig.java
@Configuration
public class WebDriverConfig {

    @Value("${test.browser:chrome}")
    private String browser;

    @Value("${test.headless:true}")
    private boolean headless;

    @Bean
    public WebDriver webDriver() {
        WebDriver driver;

        ChromeOptions options = new ChromeOptions();
        if (headless) {
            options.addArguments("--headless");
        }
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        options.addArguments("--window-size=1920,1080");

        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));

        return driver;
    }
}
```

---

## 五、测试数据准备

### 5.1 测试数据生成脚本

```python
# generate_test_data.py
import random
from datetime import datetime, timedelta

def generate_patients(count=100):
    """生成测试患者数据"""
    patients = []
    for i in range(1, count + 1):
        patient = {
            "id": f"TEST{i:04d}",
            "name": f"测试患者{i}",
            "age": random.randint(30, 80),
            "gender": random.choice(["M", "F"]),
            "phone": f"138{random.randint(10000000, 99999999)}",
            "risk_level": random.choice(["LOW", "MEDIUM", "HIGH"])
        }
        patients.append(patient)
    return patients

def generate_health_data(patient_id, days=30):
    """生成健康数据"""
    data = []
    base_date = datetime.now() - timedelta(days=days)

    for day in range(days):
        measure_time = base_date + timedelta(days=day)

        data.append({
            "patient_id": patient_id,
            "systolic_bp": random.randint(100, 180),
            "diastolic_bp": random.randint(60, 120),
            "glucose": round(random.uniform(4.0, 15.0), 1),
            "heart_rate": random.randint(60, 100),
            "weight": round(random.uniform(50, 100), 1),
            "measure_time": measure_time.strftime("%Y-%m-%d %H:%M:%S")
        })

    return data
```

---

## 六、测试环境验证

### 6.1 环境验证清单

| 检查项 | 验证方法 | 预期结果 |
|--------|----------|----------|
| 数据库连接 | psql -h test-db -U test_user | 连接成功 |
| API服务 | curl http://test.health-system.com/actuator/health | {"status":"UP"} |
| 前端页面 | 访问 http://test.health-system.com | 登录页面正常 |
| Kafka连接 | kafka-topics.sh --list | Topic列表正常 |
| Redis连接 | redis-cli -h test-redis ping | PONG |

### 6.2 验证脚本

```bash
#!/bin/bash
# verify_test_env.sh

echo "验证测试环境..."

# 验证数据库
echo "1. 验证数据库..."
PGPASSWORD=test123456 psql -h test-db.health-system.com -U test_user -d health_test -c "SELECT 1"

# 验证API
echo "2. 验证API..."
curl -s http://test.health-system.com/actuator/health | jq .

# 验证Redis
echo "3. 验证Redis..."
redis-cli -h test-redis.health-system.com -a test123 ping

# 验证Kafka
echo "4. 验证Kafka..."
kafka-topics.sh --bootstrap-server test-kafka.health-system.com:9092 --list

echo "环境验证完成!"
```

---

## 七、测试环境维护

### 7.1 日常维护任务

| 任务 | 频率 | 负责人 |
|------|------|--------|
| 数据库备份 | 每日 | DBA |
| 测试数据清理 | 每周 | 测试工程师 |
| 环境配置同步 | 每次部署后 | DevOps |
| 测试报告归档 | 每周 | 测试工程师 |

### 7.2 环境恢复流程

1. **数据库恢复**
   ```bash
   psql -h test-db -U test_user -d health_test < backup/health_test_backup.sql
   ```

2. **服务重启**
   ```bash
   docker-compose -f docker-compose.test.yml restart
   ```

3. **配置重载**
   ```bash
   # 重新加载环境变量
   source test_env.sh
   ```

---

## 八、附录

### 8.1 相关文档

- [JMeter用户手册](https://jmeter.apache.org/usermanual/index.html)
- [Postman文档](https://learning.postman.com/)
- [Selenium文档](https://www.selenium.dev/documentation/)
- [Allure报告](https://docs.qameta.io/allure/)

### 8.2 联系方式

| 角色 | 姓名 | 邮箱 | 企业微信 |
|------|------|------|----------|
| 测试负责人 | 测试工程师A | qa-a@health-system.com | @test-a |
| 性能测试 | 测试工程师B | qa-b@health-system.com | @test-b |
| DevOps | 运维工程师 | ops@health-system.com | @ops |
