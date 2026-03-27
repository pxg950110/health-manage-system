# 疾病健康管理系统 - 测试方案设计

> ⚠️ **已废弃 - DEPRECATED**
>
> **废弃日期**: 2026-03-28
> **废弃原因**: 历史任务清理
> **状态**: 此计划已停止执行，不再维护
>
> ---

## 文档信息

| 项目     | 内容                            |
| -------- | ------------------------------- |
| 文档版本 | v1.0                            |
| 创建日期 | 2026-02-23                      |
| 创建人   | 测试工程师                      |
| 项目名称 | 疾病健康管理系统 (Health Management System) |

---

## 目录

- [1. 测试概述](#1-测试概述)
- [2. 测试策略](#2-测试策略)
- [3. 测试工具选型](#3-测试工具选型)
- [4. 测试用例编写规范](#4-测试用例编写规范)
- [5. 测试用例设计](#5-测试用例设计)
- [6. 质量检查清单](#6-质量检查清单)
- [7. 测试环境](#7-测试环境)
- [8. 缺陷管理流程](#8-缺陷管理流程)
- [9. 测试报告模板](#9-测试报告模板)

---

## 1. 测试概述

### 1.1 测试目标

确保疾病健康管理系统在以下方面满足质量要求：

| 质量维度 | 目标描述 |
| -------- | -------- |
| 功能正确性 | 所有业务功能按需求规格正确执行 |
| 系统稳定性 | 系统在预期负载下稳定运行 |
| 数据完整性 | 数据操作正确，无数据丢失或损坏 |
| 安全性 | 用户认证授权、数据访问控制有效 |
| 性能 | 响应时间、并发处理满足性能指标 |
| 兼容性 | 支持主流浏览器和移动设备 |

### 1.2 测试范围

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                              测试范围                                        │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│  ┌─────────────────────┐  ┌─────────────────────┐  ┌─────────────────────┐ │
│  │    Python 后端       │  │    Java 微服务       │  │       前端          │ │
│  │  • FastAPI 接口      │  │  • Gateway 网关      │  │  • Vue 3 页面       │ │
│  │  • SQLAlchemy ORM   │  │  • Auth 认证服务     │  │  • Element Plus    │ │
│  │  • AI 服务集成       │  │  • User 用户服务     │  │  • 路由/状态管理    │ │
│  │                     │  │  • Data 数据服务     │  │                     │ │
│  │                     │  │  • Questionnaire     │  │                     │ │
│  │                     │  │  • Management        │  │                     │ │
│  └─────────────────────┘  └─────────────────────┘  └─────────────────────┘ │
│                                                                             │
│  ┌─────────────────────┐  ┌─────────────────────┐  ┌─────────────────────┐ │
│  │      移动端          │  │      数据库          │  │      集成测试       │ │
│  │  • UniApp 页面       │  │  • PostgreSQL       │  │  • 服务间调用       │ │
│  │  • 跨平台兼容        │  │  • SQLite (测试)    │  │  • API 网关         │ │
│  │                     │  │  • Redis            │  │  • 消息队列         │ │
│  └─────────────────────┘  └─────────────────────┘  └─────────────────────┘ │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
```

### 1.3 测试类型分布

| 测试类型 | 占比 | 主要目标 |
| -------- | ---- | -------- |
| 单元测试 | 60% | 函数/方法级别的逻辑验证 |
| 集成测试 | 25% | 模块间、服务间交互验证 |
| E2E测试 | 15% | 用户场景端到端验证 |

---

## 2. 测试策略

### 2.1 测试金字塔

```
                    △
                   ╱ ╲
                  ╱ E2E ╲           15% - 端到端测试
                 ╱ 测试  ╲          (用户场景、关键路径)
                ╱─────────╲
               ╱           ╲
              ╱  集成测试    ╲      25% - 集成测试
             ╱   (API/服务)   ╲     (接口、数据库、服务调用)
            ╱───────────────────╲
           ╱                     ╲
          ╱       单元测试         ╲   60% - 单元测试
         ╱    (函数/方法/组件)      ╲  (业务逻辑、工具函数)
        ╱───────────────────────────╲
```

### 2.2 单元测试策略

#### 2.2.1 Python 后端单元测试

**测试范围：**
- API 路由处理逻辑
- Service 层业务逻辑
- Model 数据模型验证
- 工具函数和辅助方法

**测试原则：**
```python
# ✅ 好的单元测试示例
def test_create_user_with_valid_data(db_session):
    """测试使用有效数据创建用户"""
    user_data = {
        "username": "testuser",
        "email": "test@example.com",
        "password": "SecurePass123!"
    }
    
    response = client.post("/api/users", json=user_data)
    
    assert response.status_code == 201
    assert response.json()["username"] == "testuser"
    assert "password" not in response.json()  # 密码不应返回

# ❌ 不好的单元测试示例
def test_user_stuff():
    """测试用户相关内容"""  # 描述不明确
    result = do_something()  # 测试内容不清晰
    assert result  # 断言不够具体
```

**Mock 策略：**
```python
# 外部服务调用需要 Mock
from unittest.mock import patch, MagicMock

@patch('app.services.ai_service.anthropic_client')
def test_ai_health_analysis(mock_client, db_session):
    """测试AI健康分析（Mock外部API调用）"""
    mock_client.messages.create.return_value = MagicMock(
        content=[MagicMock(text='{"risk_level": "低风险"}')]
    )
    
    result = ai_service.analyze_health_data(sample_health_data)
    
    assert result["risk_level"] == "低风险"
    mock_client.messages.create.assert_called_once()
```

#### 2.2.2 Java 微服务单元测试

**测试范围：**
- Controller 层 API 处理
- Service 层业务逻辑
- Repository 层数据访问
- Entity 实体类验证

**测试原则：**
```java
// ✅ 好的单元测试示例
@ExtendWith(MockitoExtension.class)
class PatientServiceTest {
    
    @Mock
    private PatientRepository patientRepository;
    
    @InjectMocks
    private PatientServiceImpl patientService;
    
    @Test
    @DisplayName("创建患者 - 有效数据应成功")
    void createPatient_WithValidData_ShouldSucceed() {
        // Given
        PatientCreateDTO dto = new PatientCreateDTO();
        dto.setName("张三");
        dto.setIdCard("110101199001011234");
        
        Patient savedPatient = new Patient();
        savedPatient.setId(1L);
        savedPatient.setName(dto.getName());
        
        when(patientRepository.save(any(Patient.class))).thenReturn(savedPatient);
        
        // When
        Patient result = patientService.createPatient(dto);
        
        // Then
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("张三");
        verify(patientRepository).save(any(Patient.class));
    }
}
```

#### 2.2.3 前端单元测试

**测试范围：**
- 组件渲染和行为
- Store 状态管理
- 工具函数
- API 调用封装

**测试原则：**
```typescript
// ✅ Vue 组件测试示例
describe('PatientInfoCard', () => {
  it('应正确显示患者基本信息', () => {
    const patient = {
      id: 1,
      name: '张三',
      gender: '男',
      age: 45,
      phone: '13800138000'
    }
    
    const wrapper = mount(PatientInfoCard, {
      props: { patient }
    })
    
    expect(wrapper.find('.patient-name').text()).toBe('张三')
    expect(wrapper.find('.patient-gender').text()).toBe('男')
    expect(wrapper.find('.patient-phone').text()).toBe('13800138000')
  })
  
  it('点击编辑按钮应触发 edit 事件', async () => {
    const wrapper = mount(PatientInfoCard, {
      props: { patient: mockPatient }
    })
    
    await wrapper.find('.edit-btn').trigger('click')
    
    expect(wrapper.emitted('edit')).toBeTruthy()
    expect(wrapper.emitted('edit')[0]).toEqual([mockPatient.id])
  })
})
```

### 2.3 集成测试策略

#### 2.3.1 API 集成测试

**测试范围：**
- 完整的请求-响应流程
- 数据库事务正确性
- 认证授权流程
- 服务间调用

**测试示例：**
```python
class TestPatientAPIIntegration:
    """患者管理 API 集成测试"""
    
    def test_create_and_retrieve_patient(self, client, auth_headers):
        """测试创建患者后能够正确查询"""
        # 创建患者
        create_data = {
            "name": "李四",
            "gender": "女",
            "birth_date": "1985-05-15",
            "phone": "13900139000",
            "id_card": "110101198505150123"
        }
        
        create_response = client.post(
            "/api/patients",
            json=create_data,
            headers=auth_headers
        )
        assert create_response.status_code == 201
        patient_id = create_response.json()["id"]
        
        # 查询患者
        get_response = client.get(
            f"/api/patients/{patient_id}",
            headers=auth_headers
        )
        assert get_response.status_code == 200
        assert get_response.json()["name"] == "李四"
    
    def test_patient_with_chronic_disease(self, client, auth_headers):
        """测试患者关联慢病档案"""
        # 1. 创建患者
        # 2. 创建慢病档案
        # 3. 验证关联关系
        pass
```

#### 2.3.2 微服务集成测试

**测试范围：**
- Spring Cloud Gateway 路由
- Nacos 服务发现
- OpenFeign 服务调用
- 分布式事务

**测试配置：**
```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class ServiceIntegrationTest {
    
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15");
    
    @Container
    static GenericContainer<?> redis = new GenericContainer<>("redis:7");
    
    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.redis.host", redis::getHost);
    }
    
    @Test
    void userServiceShouldCallAuthServiceForValidation() {
        // 测试服务间调用
    }
}
```

#### 2.3.3 数据库集成测试

**测试要点：**
- 使用内存数据库 (SQLite) 或 Testcontainers
- 每个测试独立事务，测试后回滚
- 验证数据完整性和约束

### 2.4 E2E 测试策略

#### 2.4.1 关键用户场景

| 场景ID | 场景名称 | 优先级 | 描述 |
| ------ | -------- | ------ | ---- |
| E2E-001 | 用户登录流程 | P0 | 登录、token管理、登出 |
| E2E-002 | 患者管理流程 | P0 | 新增患者、编辑、查看详情 |
| E2E-003 | 慢病管理流程 | P0 | 创建慢病档案、制定随访计划 |
| E2E-004 | 随访执行流程 | P0 | 执行随访、记录结果、异常提醒 |
| E2E-005 | 问卷管理流程 | P1 | 创建问卷、填写问卷、查看统计 |
| E2E-006 | AI分析流程 | P1 | 发起分析、查看结果 |
| E2E-007 | 数据统计流程 | P1 | 查看统计报表、导出数据 |

#### 2.4.2 E2E 测试示例 (Playwright)

```typescript
// tests/e2e/patient-management.spec.ts
import { test, expect } from '@playwright/test'

test.describe('患者管理流程', () => {
  test.beforeEach(async ({ page }) => {
    // 登录
    await page.goto('/login')
    await page.fill('[name="username"]', 'testuser')
    await page.fill('[name="password"]', 'TestPass123!')
    await page.click('button[type="submit"]')
    await expect(page).toHaveURL('/dashboard')
  })
  
  test('应能成功创建新患者', async ({ page }) => {
    // 导航到患者管理页面
    await page.click('text=患者管理')
    await expect(page).toHaveURL('/patients')
    
    // 点击新增按钮
    await page.click('button:has-text("新增患者")')
    
    // 填写表单
    await page.fill('[name="name"]', '测试患者')
    await page.fill('[name="phone"]', '13800138000')
    await page.selectOption('[name="gender"]', 'male')
    await page.fill('[name="birthDate"]', '1990-01-01')
    
    // 提交表单
    await page.click('button:has-text("保存")')
    
    // 验证成功消息
    await expect(page.locator('.el-message--success')).toBeVisible()
    
    // 验证患者出现在列表中
    await expect(page.locator('text=测试患者')).toBeVisible()
  })
  
  test('应能查看患者详情并执行随访', async ({ page }) => {
    // 点击患者
    await page.click('text=张三')
    
    // 验证详情页
    await expect(page.locator('.patient-detail')).toBeVisible()
    
    // 执行随访
    await page.click('button:has-text("新建随访")')
    await page.fill('[name="content"]', '随访测试内容')
    await page.click('button:has-text("提交")')
    
    // 验证随访记录
    await expect(page.locator('text=随访测试内容')).toBeVisible()
  })
})
```

---

## 3. 测试工具选型

### 3.1 工具矩阵

| 测试类型 | Python 后端 | Java 微服务 | 前端 (Vue 3) | 移动端 (UniApp) |
| -------- | ----------- | ----------- | ------------ | --------------- |
| **单元测试** | pytest + pytest-asyncio | JUnit 5 + Mockito | Vitest + Vue Test Utils | Vitest |
| **集成测试** | pytest + httpx + Testcontainers | Spring Boot Test + Testcontainers | Vitest + MSW | - |
| **E2E测试** | Playwright (Python) | Playwright (Java) | Playwright | Appium / HBuilderX |
| **API测试** | Postman / httpx | RestAssured | - | - |
| **性能测试** | Locust | JMeter | k6 | - |
| **覆盖率** | pytest-cov | JaCoCo | vitest coverage | - |
| **Mock** | unittest.mock | Mockito | MSW | - |

### 3.2 工具配置

#### 3.2.1 Python 测试配置

```ini
# backend/pytest.ini
[pytest]
asyncio_mode = auto
testpaths = tests
python_files = test_*.py
python_classes = Test*
python_functions = test_*
addopts = 
    -v 
    --tb=short 
    --strict-markers
    --cov=app
    --cov-report=html
    --cov-report=term-missing
    --cov-fail-under=80
markers =
    unit: 单元测试
    integration: 集成测试
    slow: 慢速测试
    ai: AI相关测试（需要API密钥）
```

```txt
# backend/requirements-test.txt
pytest==7.4.4
pytest-asyncio==0.23.3
pytest-cov==4.1.0
pytest-mock==3.12.0
httpx==0.26.0
faker==22.0.0
freezegun==1.4.0
```

#### 3.2.2 Java 测试配置

```xml
<!-- services/pom.xml 添加测试依赖 -->
<dependencies>
    <!-- JUnit 5 -->
    <dependency>
        <groupId>org.junit.jupiter</groupId>
        <artifactId>junit-jupiter</artifactId>
        <scope>test</scope>
    </dependency>
    
    <!-- Mockito -->
    <dependency>
        <groupId>org.mockito</groupId>
        <artifactId>mockito-core</artifactId>
        <scope>test</scope>
    </dependency>
    
    <!-- Testcontainers -->
    <dependency>
        <groupId>org.testcontainers</groupId>
        <artifactId>testcontainers</artifactId>
        <version>1.19.3</version>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>org.testcontainers</groupId>
        <artifactId>postgresql</artifactId>
        <version>1.19.3</version>
        <scope>test</scope>
    </dependency>
    
    <!-- RestAssured for API testing -->
    <dependency>
        <groupId>io.rest-assured</groupId>
        <artifactId>rest-assured</artifactId>
        <version>5.4.0</version>
        <scope>test</scope>
    </dependency>
</dependencies>

<!-- JaCoCo 覆盖率插件 -->
<plugins>
    <plugin>
        <groupId>org.jacoco</groupId>
        <artifactId>jacoco-maven-plugin</artifactId>
        <version>0.8.11</version>
        <executions>
            <execution>
                <goals>
                    <goal>prepare-agent</goal>
                </goals>
            </execution>
            <execution>
                <id>report</id>
                <phase>test</phase>
                <goals>
                    <goal>report</goal>
                </goals>
            </execution>
            <execution>
                <id>check</id>
                <goals>
                    <goal>check</goal>
                </goals>
                <configuration>
                    <rules>
                        <rule>
                            <element>BUNDLE</element>
                            <limits>
                                <limit>
                                    <counter>LINE</counter>
                                    <value>COVEREDRATIO</value>
                                    <minimum>0.80</minimum>
                                </limit>
                            </limits>
                        </rule>
                    </rules>
                </configuration>
            </execution>
        </executions>
    </plugin>
</plugins>
```

#### 3.2.3 前端测试配置

```typescript
// frontend/vitest.config.ts
import { defineConfig } from 'vitest/config'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath } from 'node:url'

export default defineConfig({
  plugins: [vue()],
  test: {
    globals: true,
    environment: 'jsdom',
    include: ['tests/**/*.{test,spec}.{js,ts}'],
    coverage: {
      provider: 'v8',
      reporter: ['text', 'json', 'html'],
      exclude: [
        'node_modules/',
        'tests/',
        '**/*.d.ts',
        '**/*.config.*'
      ],
      lines: 80,
      functions: 80,
      branches: 70,
      statements: 80
    },
    setupFiles: ['./tests/setup.ts']
  },
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  }
})
```

```typescript
// frontend/tests/setup.ts
import { config } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import ElementPlus from 'element-plus'

// 全局配置
config.global.plugins = [ElementPlus]

// 每个测试前重置 Pinia
beforeEach(() => {
  setActivePinia(createPinia())
})

// Mock window.matchMedia
Object.defineProperty(window, 'matchMedia', {
  writable: true,
  value: vi.fn().mockImplementation(query => ({
    matches: false,
    media: query,
    onchange: null,
    addListener: vi.fn(),
    removeListener: vi.fn(),
    addEventListener: vi.fn(),
    removeEventListener: vi.fn(),
    dispatchEvent: vi.fn(),
  })),
})
```

```json
// frontend/package.json 添加测试脚本
{
  "scripts": {
    "test": "vitest",
    "test:run": "vitest run",
    "test:coverage": "vitest run --coverage",
    "test:ui": "vitest --ui",
    "test:e2e": "playwright test",
    "test:e2e:ui": "playwright test --ui"
  },
  "devDependencies": {
    "@vue/test-utils": "^2.4.4",
    "@playwright/test": "^1.41.0",
    "vitest": "^1.2.0",
    "jsdom": "^24.0.0",
    "msw": "^2.1.0",
    "faker": "^22.0.0"
  }
}
```

#### 3.2.4 E2E 测试配置 (Playwright)

```typescript
// tests/playwright.config.ts
import { defineConfig, devices } from '@playwright/test'

export default defineConfig({
  testDir: './e2e',
  fullyParallel: true,
  forbidOnly: !!process.env.CI,
  retries: process.env.CI ? 2 : 0,
  workers: process.env.CI ? 1 : undefined,
  reporter: [
    ['html'],
    ['junit', { outputFile: 'test-results/junit.xml' }]
  ],
  
  use: {
    baseURL: 'http://localhost:5173',
    trace: 'on-first-retry',
    screenshot: 'only-on-failure',
    video: 'on-first-retry',
  },

  projects: [
    {
      name: 'chromium',
      use: { ...devices['Desktop Chrome'] },
    },
    {
      name: 'firefox',
      use: { ...devices['Desktop Firefox'] },
    },
    {
      name: 'webkit',
      use: { ...devices['Desktop Safari'] },
    },
    {
      name: 'Mobile Chrome',
      use: { ...devices['Pixel 5'] },
    },
  ],

  webServer: {
    command: 'npm run dev',
    url: 'http://localhost:5173',
    reuseExistingServer: !process.env.CI,
  },
})
```

---

## 4. 测试用例编写规范

### 4.1 命名规范

#### 4.1.1 测试文件命名

| 测试类型 | 命名格式 | 示例 |
| -------- | -------- | ---- |
| Python 单元测试 | `test_{模块名}.py` | `test_patient_service.py` |
| Python 集成测试 | `test_{模块名}_integration.py` | `test_patient_api_integration.py` |
| Java 单元测试 | `{类名}Test.java` | `PatientServiceTest.java` |
| Java 集成测试 | `{类名}IntegrationTest.java` | `PatientControllerIntegrationTest.java` |
| 前端组件测试 | `{组件名}.spec.ts` | `PatientInfoCard.spec.ts` |
| E2E测试 | `{功能模块}.spec.ts` | `patient-management.spec.ts` |

#### 4.1.2 测试方法命名

**Python (pytest):**
```python
# 格式: test_{方法名}_{测试场景}_{预期结果}
def test_create_patient_with_duplicate_idcard_should_fail():
    """使用重复身份证号创建患者应失败"""
    pass

def test_get_patient_by_id_when_exists_should_return_patient():
    """根据ID获取存在的患者应返回患者信息"""
    pass
```

**Java (JUnit 5):**
```java
// 格式: {方法名}_{条件}_{预期行为}
@Test
@DisplayName("创建患者 - 当身份证号重复时 - 应抛出异常")
void createPatient_WhenIdCardDuplicate_ShouldThrowException() {
    // ...
}

@Test
@DisplayName("获取患者 - 当患者存在时 - 应返回患者信息")
void getPatient_WhenExists_ShouldReturnPatient() {
    // ...
}
```

**前端 (Vitest):**
```typescript
// 格式: describe(组件/模块名) + it('应{预期行为}')
describe('PatientInfoCard', () => {
  it('应正确渲染患者姓名', () => {})
  it('应在点击编辑时触发 edit 事件', () => {})
  it('当患者为空时应显示占位符', () => {})
})
```

### 4.2 测试结构规范 (AAA模式)

```python
def test_update_patient_status(db_session, test_patient):
    """测试更新患者状态"""
    # Arrange (准备)
    patient_id = test_patient.id
    new_status = "active"
    update_data = {"status": new_status}
    
    # Act (执行)
    response = client.patch(
        f"/api/patients/{patient_id}",
        json=update_data,
        headers=auth_headers
    )
    
    # Assert (断言)
    assert response.status_code == 200
    assert response.json()["status"] == new_status
    
    # 验证数据库状态
    db_session.refresh(test_patient)
    assert test_patient.status == new_status
```

### 4.3 测试数据管理

#### 4.3.1 测试数据工厂

```python
# tests/factories/patient_factory.py
from factory import Factory, Faker, SubFactory
from app.models.patient import Patient

class PatientFactory(Factory):
    class Meta:
        model = Patient
    
    name = Faker('name', locale='zh_CN')
    gender = Faker('random_element', elements=['男', '女'])
    phone = Faker('phone_number', locale='zh_CN')
    id_card = Faker('ssn', locale='zh_CN')
    birth_date = Faker('date_of_birth', minimum_age=18, maximum_age=90)
    
    @classmethod
    def create_with_chronic_disease(cls, disease_name="高血压"):
        patient = cls.create()
        ChronicDiseaseFactory.create(patient=patient, name=disease_name)
        return patient

# 使用
def test_patient_with_chronic_disease(db_session):
    patient = PatientFactory.create_with_chronic_disease("糖尿病")
    assert len(patient.chronic_diseases) == 1
```

#### 4.3.2 测试固件 (Fixtures)

```python
# tests/conftest.py
import pytest
from factory import create_batch

@pytest.fixture
def sample_patients(db_session):
    """创建样本患者数据"""
    patients = PatientFactory.create_batch(10)
    yield patients
    # 清理由 db_session 自动处理

@pytest.fixture
def patient_with_full_data(db_session):
    """创建包含完整数据的患者"""
    patient = PatientFactory.create()
    ExamRecordFactory.create_batch(3, patient=patient)
    ChronicDiseaseFactory.create(patient=patient)
    FollowUpFactory.create_batch(2, patient=patient)
    return patient

@pytest.fixture
def mock_ai_service():
    """Mock AI服务"""
    with patch('app.services.ai_service.Anthropic') as mock:
        mock.return_value.messages.create.return_value = {
            "content": [{"text": '{"risk_level": "低风险"}'}]
        }
        yield mock
```

### 4.4 断言规范

```python
# ✅ 好的断言
assert response.status_code == 201, f"预期状态码201，实际{response.status_code}"
assert patient.name == "张三", "患者姓名应为张三"
assert len(patients) == 10, "应返回10条记录"

# ❌ 不好的断言
assert response  # 断言不明确
assert patient  # 没有验证具体内容
if patient.name != "张三":
    raise AssertionError("错误")  # 应使用 assert
```

### 4.5 测试隔离原则

1. **数据库隔离**: 每个测试使用独立事务，测试结束后回滚
2. **状态隔离**: 不依赖其他测试的执行结果
3. **环境隔离**: 不依赖外部服务的真实状态
4. **时间隔离**: 时间相关测试使用 freezegun 固定时间

```python
from freezegun import freeze_time

@freeze_time("2026-02-23 10:00:00")
def test_create_follow_up_with_current_time(db_session):
    """测试随访记录时间"""
    follow_up = FollowUpFactory.create()
    assert follow_up.created_at.strftime("%Y-%m-%d %H:%M:%S") == "2026-02-23 10:00:00"
```

---

## 5. 测试用例设计

### 5.1 Python 后端测试用例

#### 5.1.1 患者管理模块

| 用例ID | 测试场景 | 输入条件 | 预期结果 | 优先级 |
| ------ | -------- | -------- | -------- | ------ |
| UT-PY-PM-001 | 创建患者-有效数据 | 完整患者信息 | 返回201，创建成功 | P0 |
| UT-PY-PM-002 | 创建患者-身份证重复 | 已存在的身份证号 | 返回409，提示重复 | P0 |
| UT-PY-PM-003 | 创建患者-手机号格式错误 | 错误的手机号格式 | 返回422，验证失败 | P1 |
| UT-PY-PM-004 | 更新患者-部分字段 | 仅更新手机号 | 返回200，更新成功 | P1 |
| UT-PY-PM-005 | 删除患者-存在关联数据 | 患者有随访记录 | 返回400，禁止删除 | P0 |
| UT-PY-PM-006 | 查询患者-分页查询 | page=1, size=10 | 返回10条记录及总数 | P1 |
| UT-PY-PM-007 | 查询患者-条件筛选 | 按姓名模糊查询 | 返回匹配的记录 | P1 |
| UT-PY-PM-008 | 查询患者-排序 | 按创建时间降序 | 返回正确排序结果 | P2 |

#### 5.1.2 认证授权模块

| 用例ID | 测试场景 | 输入条件 | 预期结果 | 优先级 |
| ------ | -------- | -------- | -------- | ------ |
| UT-PY-AUTH-001 | 登录-正确凭证 | 有效用户名密码 | 返回200，包含token | P0 |
| UT-PY-AUTH-002 | 登录-错误密码 | 错误的密码 | 返回401，登录失败 | P0 |
| UT-PY-AUTH-003 | 登录-用户不存在 | 不存在的用户名 | 返回401，登录失败 | P0 |
| UT-PY-AUTH-004 | Token验证-有效token | 有效的Bearer Token | 返回用户信息 | P0 |
| UT-PY-AUTH-005 | Token验证-过期token | 过期的token | 返回401，token过期 | P0 |
| UT-PY-AUTH-006 | 权限验证-无权限 | 普通用户访问管理接口 | 返回403，权限不足 | P0 |

#### 5.1.3 AI服务模块

| 用例ID | 测试场景 | 输入条件 | 预期结果 | 优先级 |
| ------ | -------- | -------- | -------- | ------ |
| UT-PY-AI-001 | 健康风险评估-正常数据 | 健康指标在正常范围 | 返回低风险评级 | P0 |
| UT-PY-AI-002 | 健康风险评估-异常数据 | 多项指标异常 | 返回高风险评级及建议 | P0 |
| UT-PY-AI-003 | AI对话-有效问题 | 健康咨询问题 | 返回合理回复 | P1 |
| UT-PY-AI-004 | AI服务-速率限制 | 短时间内多次调用 | 触发速率限制 | P1 |
| UT-PY-AI-005 | AI服务-API异常 | Mock API异常 | 优雅降级，返回错误信息 | P1 |

### 5.2 Java 微服务测试用例

#### 5.2.1 网关服务 (health-gateway)

| 用例ID | 测试场景 | 输入条件 | 预期结果 | 优先级 |
| ------ | -------- | -------- | -------- | ------ |
| UT-JA-GW-001 | 路由转发-正确路径 | /api/user/** | 正确转发到user-service | P0 |
| UT-JA-GW-002 | 路由转发-不存在的路径 | /api/unknown/** | 返回404 | P1 |
| UT-JA-GW-003 | Token验证-有效token | 请求携带有效token | 通过验证，转发请求 | P0 |
| UT-JA-GW-004 | Token验证-无效token | 请求携带无效token | 返回401 | P0 |
| UT-JA-GW-005 | 限流配置-超限请求 | 短时间大量请求 | 返回429，限流生效 | P1 |

#### 5.2.2 用户服务 (health-user-service)

| 用例ID | 测试场景 | 输入条件 | 预期结果 | 优先级 |
| ------ | -------- | -------- | -------- | ------ |
| UT-JA-US-001 | 用户注册-有效数据 | 完整注册信息 | 注册成功，返回用户ID | P0 |
| UT-JA-US-002 | 用户注册-用户名重复 | 已存在的用户名 | 返回409，注册失败 | P0 |
| UT-JA-US-003 | 用户信息更新-有效数据 | 部分更新字段 | 更新成功 | P1 |
| UT-JA-US-004 | 用户查询-分页 | 分页参数 | 正确分页结果 | P1 |
| UT-JA-US-005 | 密码重置-有效token | 重置token和新密码 | 密码更新成功 | P0 |

#### 5.2.3 数据服务 (health-data-service)

| 用例ID | 测试场景 | 输入条件 | 预期结果 | 优先级 |
| ------ | -------- | -------- | -------- | ------ |
| UT-JA-DS-001 | 体检数据导入-有效文件 | 标准格式CSV | 导入成功，返回统计 | P0 |
| UT-JA-DS-002 | 体检数据导入-格式错误 | 错误格式文件 | 返回400，导入失败 | P1 |
| UT-JA-DS-003 | 统计查询-时间范围 | 起止日期 | 返回正确的统计数据 | P0 |
| UT-JA-DS-004 | 数据导出-Excel格式 | 导出请求 | 返回Excel文件 | P1 |

### 5.3 前端测试用例

#### 5.3.1 组件测试

| 用例ID | 组件名称 | 测试场景 | 预期行为 | 优先级 |
| ------ | -------- | -------- | -------- | ------ |
| UT-FE-CMP-001 | PatientInfoCard | 正常渲染 | 显示患者基本信息 | P0 |
| UT-FE-CMP-002 | PatientInfoCard | 点击编辑 | 触发edit事件 | P0 |
| UT-FE-CMP-003 | PatientInfoCard | 空数据处理 | 显示占位符 | P1 |
| UT-FE-CMP-004 | SearchBar | 输入搜索 | 触发search事件 | P0 |
| UT-FE-CMP-005 | DataTable | 加载状态 | 显示loading | P1 |
| UT-FE-CMP-006 | DataTable | 空数据 | 显示空状态 | P1 |
| UT-FE-CMP-007 | FormDialog | 提交表单 | 触发submit事件 | P0 |
| UT-FE-CMP-008 | FollowUpTimeline | 渲染时间线 | 按时间顺序显示 | P0 |

#### 5.3.2 Store 测试

| 用例ID | Store名称 | 测试场景 | 预期行为 | 优先级 |
| ------ | --------- | -------- | -------- | ------ |
| UT-FE-STR-001 | useUserStore | 登录成功 | 正确设置用户信息 | P0 |
| UT-FE-STR-002 | useUserStore | 登出 | 清除用户信息 | P0 |
| UT-FE-STR-003 | usePatientStore | 获取患者列表 | 正确设置patients | P0 |
| UT-FE-STR-004 | usePatientStore | 分页加载 | 正确追加数据 | P1 |

### 5.4 E2E 测试用例

| 用例ID | 测试场景 | 操作步骤 | 预期结果 | 优先级 |
| ------ | -------- | -------- | -------- | ------ |
| E2E-001 | 用户登录完整流程 | 1.访问登录页 2.输入凭证 3.点击登录 | 跳转到仪表盘 | P0 |
| E2E-002 | 患者管理-新增患者 | 1.进入患者列表 2.点击新增 3.填写表单 4.保存 | 患者出现在列表 | P0 |
| E2E-003 | 患者管理-编辑患者 | 1.选择患者 2.点击编辑 3.修改信息 4.保存 | 信息更新成功 | P0 |
| E2E-004 | 患者管理-删除患者 | 1.选择患者 2.点击删除 3.确认 | 患者从列表移除 | P1 |
| E2E-005 | 随访执行流程 | 1.选择患者 2.创建随访 3.填写记录 4.提交 | 随访记录保存 | P0 |
| E2E-006 | 问卷填写流程 | 1.选择问卷 2.回答问题 3.提交 | 问卷提交成功 | P1 |
| E2E-007 | AI分析流程 | 1.选择患者 2.发起分析 3.查看结果 | 显示分析报告 | P1 |
| E2E-008 | 数据统计查看 | 1.进入统计页面 2.选择时间范围 3.查看报表 | 正确显示统计图表 | P2 |

---

## 6. 质量检查清单

### 6.1 代码质量检查

#### 6.1.1 Python 代码检查

```bash
# 使用工具: flake8, black, isort, mypy

# 代码风格检查
flake8 app/ tests/ --max-line-length=100 --ignore=E501,W503

# 代码格式化
black app/ tests/ --line-length=100

# 导入排序
isort app/ tests/

# 类型检查
mypy app/ --ignore-missing-imports
```

**检查清单：**
- [ ] 所有函数都有类型注解
- [ ] 代码风格符合 PEP 8
- [ ] 无未使用的导入
- [ ] 无循环导入
- [ ] 复杂函数有文档字符串

#### 6.1.2 Java 代码检查

```xml
<!-- 使用 SpotBugs 和 Checkstyle -->
<plugin>
    <groupId>com.github.spotbugs</groupId>
    <artifactId>spotbugs-maven-plugin</artifactId>
    <version>4.8.3</version>
</plugin>
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-checkstyle-plugin</artifactId>
    <version>3.3.1</version>
</plugin>
```

**检查清单：**
- [ ] 无空指针异常风险
- [ ] 资源正确关闭 (try-with-resources)
- [ ] 异常正确处理和记录
- [ ] SQL注入防护
- [ ] 敏感信息不在日志中

#### 6.1.3 前端代码检查

```bash
# 使用 ESLint 和 Prettier
npm run lint
npm run format
```

**检查清单：**
- [ ] 无 console.log 残留
- [ ] 无未使用的变量
- [ ] 组件正确清理副作用
- [ ] 无内存泄漏风险
- [ ] TypeScript 无 any 类型滥用

### 6.2 测试覆盖率要求

| 模块类型 | 行覆盖率 | 分支覆盖率 | 函数覆盖率 |
| -------- | -------- | ---------- | ---------- |
| Python 后端 | ≥ 80% | ≥ 70% | ≥ 85% |
| Java 微服务 | ≥ 80% | ≥ 70% | ≥ 85% |
| 前端组件 | ≥ 75% | ≥ 65% | ≥ 80% |
| 工具函数 | ≥ 90% | ≥ 85% | ≥ 95% |

### 6.3 测试质量检查清单

#### 6.3.1 测试设计检查

- [ ] 所有P0功能都有测试用例
- [ ] 测试覆盖正常路径和异常路径
- [ ] 边界条件有测试覆盖
- [ ] 测试之间相互独立
- [ ] 测试数据使用工厂模式创建
- [ ] Mock使用恰当，不过度Mock

#### 6.3.2 测试代码检查

- [ ] 测试命名清晰描述测试意图
- [ ] 每个测试只验证一个场景
- [ ] 断言足够具体
- [ ] 无硬编码的等待时间
- [ ] 测试可重复执行
- [ ] 测试执行时间合理（单元测试<100ms）

#### 6.3.3 集成测试检查

- [ ] 使用独立测试数据库
- [ ] 测试后数据正确清理
- [ ] 外部服务使用Mock或Testcontainers
- [ ] 测试配置与生产配置分离

### 6.4 安全测试检查

- [ ] SQL注入测试
- [ ] XSS攻击测试
- [ ] CSRF保护验证
- [ ] 认证授权测试
- [ ] 敏感数据加密验证
- [ ] API速率限制测试

### 6.5 性能测试检查

- [ ] API响应时间 < 500ms (P95)
- [ ] 页面首屏加载 < 3s
- [ ] 支持100并发用户
- [ ] 数据库查询优化（无N+1问题）
- [ ] 资源正确释放

### 6.6 发布前检查清单

```markdown
## 发布前质量门禁

### 代码质量
- [ ] 所有代码通过 Lint 检查
- [ ] 无新增的技术债务
- [ ] 代码已 Code Review

### 测试质量
- [ ] 单元测试覆盖率达标
- [ ] 集成测试通过
- [ ] E2E测试通过
- [ ] 无未解决的 Bug

### 安全检查
- [ ] 无安全漏洞警告
- [ ] 敏感配置已排除
- [ ] 权限验证完整

### 性能检查
- [ ] 性能测试通过
- [ ] 无性能退化

### 文档检查
- [ ] API文档更新
- [ ] 变更日志更新
- [ ] 部署文档更新
```

---

## 7. 测试环境

### 7.1 环境配置

| 环境名称 | 用途 | 数据库 | 配置 |
| -------- | ---- | ------ | ---- |
| 开发环境 | 开发自测 | SQLite / 本地PostgreSQL | DEBUG模式 |
| 测试环境 | CI/CD测试 | PostgreSQL (Testcontainers) | 测试配置 |
| 预发布环境 | 发布前验证 | PostgreSQL | 生产配置 |
| 生产环境 | 正式运行 | PostgreSQL | 生产配置 |

### 7.2 CI/CD 测试流程

```yaml
# .github/workflows/test.yml
name: Test Pipeline

on:
  push:
    branches: [main, develop]
  pull_request:
    branches: [main]

jobs:
  backend-python:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-python@v5
        with:
          python-version: '3.11'
      - name: Install dependencies
        run: |
          cd backend
          pip install -r requirements.txt
          pip install -r requirements-test.txt
      - name: Run tests
        run: |
          cd backend
          pytest --cov=app --cov-report=xml --cov-fail-under=80
      - name: Upload coverage
        uses: codecov/codecov-action@v3
        with:
          files: ./backend/coverage.xml

  backend-java:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          java-version: '17'
          distribution: 'temurin'
      - name: Run tests
        run: |
          cd services
          mvn test jacoco:report
      - name: Upload coverage
        uses: codecov/codecov-action@v3

  frontend:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-node@v4
        with:
          node-version: '20'
      - name: Install dependencies
        run: |
          cd frontend
          npm ci
      - name: Run tests
        run: |
          cd frontend
          npm run test:coverage
      - name: Upload coverage
        uses: codecov/codecov-action@v3

  e2e:
    runs-on: ubuntu-latest
    needs: [backend-python, frontend]
    steps:
      - uses: actions/checkout@v4
      - name: Run E2E tests
        run: |
          npm run test:e2e
      - uses: actions/upload-artifact@v4
        if: always()
        with:
          name: playwright-report
          path: playwright-report/
```

---

## 8. 缺陷管理流程

### 8.1 缺陷等级定义

| 等级 | 名称 | 描述 | 响应时间 | 修复时限 |
| ---- | ---- | ---- | -------- | -------- |
| P0 | 紧急 | 系统崩溃、数据丢失、安全漏洞 | 15分钟 | 4小时 |
| P1 | 严重 | 核心功能无法使用 | 1小时 | 24小时 |
| P2 | 一般 | 功能异常但有变通方案 | 4小时 | 3天 |
| P3 | 轻微 | UI问题、文案错误 | 1天 | 1周 |
| P4 | 建议 | 优化建议 | 3天 | 下版本 |

### 8.2 缺陷报告模板

```markdown
## 缺陷标题
[模块名] 简短描述问题

## 环境信息
- 操作系统: 
- 浏览器/版本: 
- 系统版本: 

## 重现步骤
1. 
2. 
3. 

## 预期结果


## 实际结果


## 附件
- 截图
- 日志
- 测试数据

## 影响范围


## 建议优先级
```

---

## 9. 测试报告模板

### 9.1 日报模板

```markdown
# 测试日报

## 基本信息
- 日期: 
- 测试人员: 
- 测试环境: 

## 测试进度
| 模块 | 计划用例数 | 执行数 | 通过数 | 失败数 | 阻塞数 |
| ---- | ---------- | ------ | ------ | ------ | ------ |
|      |            |        |        |        |        |

## 缺陷统计
- 新增: 
- 已修复: 
- 待验证: 
- 未解决: 

## 主要问题


## 明日计划

```

### 9.2 测试总结报告

```markdown
# 测试总结报告

## 1. 测试概述
- 测试版本: 
- 测试周期: 
- 测试人员: 

## 2. 测试范围


## 3. 测试结果
### 3.1 测试用例执行情况
- 总用例数: 
- 执行率: 
- 通过率: 

### 3.2 覆盖率统计
- 代码覆盖率: 
- 功能覆盖率: 

### 3.3 缺陷统计
| 等级 | 新增 | 已修复 | 遗留 |
| ---- | ---- | ------ | ---- |
| P0   |      |        |      |
| P1   |      |        |      |
| P2   |      |        |      |
| P3   |      |        |      |

## 4. 质量评估
### 4.1 功能质量


### 4.2 性能质量


### 4.3 安全质量


## 5. 风险与建议


## 6. 发布建议
- [ ] 可以发布
- [ ] 有条件发布（条件：）
- [ ] 不建议发布（原因：）
```

---

## 附录

### A. 测试命令速查

```bash
# Python 后端
cd backend
pytest                           # 运行所有测试
pytest tests/test_patient.py     # 运行指定文件
pytest -k "create"               # 运行匹配的测试
pytest -m "not slow"             # 排除慢速测试
pytest --cov=app --cov-report=html  # 生成覆盖率报告

# Java 微服务
cd services
mvn test                         # 运行所有测试
mvn test -Dtest=PatientServiceTest  # 运行指定测试
mvn verify                       # 运行所有验证（含集成测试）
mvn jacoco:report                # 生成覆盖率报告

# 前端
cd frontend
npm run test                     # 运行测试（监听模式）
npm run test:run                 # 运行一次测试
npm run test:coverage            # 生成覆盖率报告
npm run test:e2e                 # 运行E2E测试

# E2E 测试
npx playwright test              # 运行所有E2E测试
npx playwright test --ui         # 使用UI模式
npx playwright test --debug      # 调试模式
```

### B. 相关文档

- [PRD 产品需求文档](./PRD.md)
- [API测试指南](./api-test-guide.md)
- [开发计划](./development-plan.md)
- [任务清单](./TASK_LIST.md)

---

**文档版本历史**

| 版本 | 日期 | 变更内容 | 作者 |
| ---- | ---- | -------- | ---- |
| v1.0 | 2026-02-23 | 初始版本 | 测试工程师 |
