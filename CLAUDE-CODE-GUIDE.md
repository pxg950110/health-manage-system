# Claude Code 项目级使用指南

## 🎯 快速开始

Claude Code CLI已安装在您的系统中，可以直接在项目目录下使用。

### 基本用法

```powershell
# 1. 切换到项目目录
cd E:\appData\health-manager-system

# 2. 使用Claude Code
claude [选项] "您的提示词"
```

---

## 💡 支持的选项

### 非交互模式（推荐）

```powershell
# 使用 --print 进行非交互式输出
claude --print "分析PatientController.java"

# 使用 --from-pr 从项目根目录执行
claude --from-pr --print "优化项目结构"
```

### 交互模式

```powershell
# 直接运行进入交互模式
claude

# 然后输入您的提示词
```

---

## 🔧 配置API密钥（项目级）

### 方法1：项目环境变量

在项目根目录创建 `.env` 文件：

```bash
# 文件：E:\appData\health-manager-system\.env
ANTHROPIC_API_KEY=your-api-key-here
```

### 方法2：PowerShell会话变量

```powershell
# 在项目目录下设置（仅当前会话有效）
cd E:\appData\health-manager-system
$env:ANTHROPIC_API_KEY="your-api-key-here"

# 然后使用Claude Code
claude --print "分析代码"
```

### 方法3：项目配置文件

创建项目级配置：

```json
// 文件：E:\appData\health-manager-system\.claude-config.json
{
  "api_key": "your-api-key-here",
  "model": "claude-3-5-sonnet-20241022",
  "max_tokens": 4096
}
```

---

## 📝 使用示例

### 示例1：分析代码

```powershell
cd E:\appData\health-manager-system

# 分析单个文件
claude --print "分析 health-user-center/src/main/java/com/health/usercenter/management/controller/PatientController.java 的代码质量"

# 分析整个模块
claude --from-pr --print "分析 health-user-center 模块的架构设计"
```

### 示例2：生成代码

```powershell
# 生成新方法
claude --print "为PatientService生成一个根据风险等级查询患者的方法"

# 生成测试用例
claude --print "为PatientController生成单元测试"
```

### 示例3：修复Bug

```powershell
# 修复问题
claude --print "修复以下代码中的空指针异常：
[粘贴代码]
"
```

### 示例4：代码审查

```powershell
# 审查代码
claude --from-pr --print "审查 health-data-center 模块的代码，指出潜在的安全问题"
```

---

## 🎯 最佳实践

### 1. 项目上下文

**使用 `--from-pr` 选项**：
```powershell
# 从项目根目录执行，Claude会理解整个项目结构
claude --from-pr --print "分析项目依赖关系"
```

### 2. 文件指定

**指定具体文件**：
```powershell
# 分析特定文件
claude --print "优化这个文件" -- path/to/file.java
```

### 3. 输出重定向

**保存输出到文件**：
```powershell
# 保存分析结果
claude --print "分析代码" > analysis-report.md
```

---

## 🔍 验证配置

### 检查Claude Code版本

```powershell
cd E:\appData\health-manager-system
claude --version
```

### 测试API连接

```powershell
# 测试API密钥是否配置正确
claude --print "你好，请确认你已准备好"
```

---

## 📂 项目结构建议

```
E:\appData\health-manager-system\
├── .env                          # API密钥配置（不提交到Git）
├── .claude-config.json           # Claude Code配置（可选）
├── .gitignore                    # 忽略.env文件
├── health-parent/                # 后端代码
├── frontend/                     # 前端代码
└── README.md                     # 项目说明
```

---

## ⚠️ 注意事项

1. **API密钥安全**：
   - 不要将 `.env` 文件提交到Git
   - 在 `.gitignore` 中添加 `.env`

2. **版本限制**：
   - 当前版本：2.1.74
   - 不支持 `--prompt` 选项
   - 使用位置参数或 `--print`

3. **性能考虑**：
   - 长时间任务可能需要增加timeout
   - 复杂分析建议分步进行

---

## 🚀 快速测试

```powershell
# 1. 切换到项目目录
cd E:\appData\health-manager-system

# 2. 设置API密钥（如果有）
$env:ANTHROPIC_API_KEY="your-key"

# 3. 测试Claude Code
claude --print "列出项目的主要模块"
```

---

## 📞 获取帮助

```powershell
# 查看帮助信息
claude --help

# 查看版本
claude --version
```

---

**配置完成后，您可以在项目目录下直接使用Claude Code进行编码任务！** 🚀
