# Git自动推送定时任务

自动检查代码变更并推送到Git仓库的定时任务。

## 📋 功能特性

- ✅ 自动检测代码变更
- ✅ 自动提交和推送
- ✅ 每3小时自动运行
- ✅ 飞书通知（可选）
- ✅ 详细日志记录
- ✅ 失败重试机制

## 🚀 快速开始

### 1. 创建定时任务

```powershell
cd E:\appData\health-manager-system\scripts
.\setup-git-auto-push-task.ps1
```

### 2. 手动测试

```powershell
.\run-git-push-manual.ps1
```

### 3. 管理任务

```powershell
.\manage-git-push-task.ps1
```

## 📁 文件说明

| 文件 | 说明 |
|------|------|
| git-auto-push.js | 核心脚本 - 检查和推送代码 |
| setup-git-auto-push-task.ps1 | 创建Windows定时任务 |
| run-git-push-manual.ps1 | 手动运行脚本 |
| manage-git-push-task.ps1 | 管理定时任务 |

## ⚙️ 配置

### 飞书通知（可选）

设置环境变量：
```powershell
$env:FEISHU_WEBHOOK = "https://open.feishu.cn/open-apis/bot/v2/hook/your-webhook-token"
```

或在系统中永久设置：
```powershell
[Environment]::SetEnvironmentVariable("FEISHU_WEBHOOK", "your-webhook-url", "User")
```

### 修改推送频率

编辑 `setup-git-auto-push-task.ps1`：
```powershell
# 修改为每小时
$Trigger = New-ScheduledTaskTrigger -Once -At (Get-Date) -RepetitionInterval (New-TimeSpan -Hours 1)

# 修改为每6小时
$Trigger = New-ScheduledTaskTrigger -Once -At (Get-Date) -RepetitionInterval (New-TimeSpan -Hours 6)
```

## 📊 查看日志

```powershell
# 查看最新日志
Get-Content E:\appData\health-manager-system\logs\git-auto-push.log -Tail 50

# 实时监控日志
Get-Content E:\appData\health-manager-system\logs\git-auto-push.log -Wait
```

## 🔧 管理命令

### PowerShell命令

```powershell
# 查看任务状态
Get-ScheduledTask -TaskName "HealthManager-GitAutoPush"

# 手动运行
Start-ScheduledTask -TaskName "HealthManager-GitAutoPush"

# 禁用任务
Disable-ScheduledTask -TaskName "HealthManager-GitAutoPush"

# 启用任务
Enable-ScheduledTask -TaskName "HealthManager-GitAutoPush"

# 删除任务
Unregister-ScheduledTask -TaskName "HealthManager-GitAutoPush"
```

### 查看任务历史

```powershell
# 查看最近的运行记录
Get-ScheduledTask -TaskName "HealthManager-GitAutoPush" | Get-ScheduledTaskInfo
```

## 📝 提交信息格式

自动提交的信息格式：
```
chore: 自动提交 - 2026-03-01 18:15
```

## ⚠️ 注意事项

1. **首次运行**: 需要先手动提交代码，确保Git仓库配置正确
2. **网络要求**: 需要稳定的网络连接
3. **权限要求**: 需要有Git仓库的写权限
4. **冲突处理**: 如果有冲突，需要手动解决后提交

## 🐛 故障排查

### 任务无法运行

检查：
1. Node.js是否安装：`node --version`
2. 脚本路径是否正确
3. Git配置是否正确

### 推送失败

检查：
1. 网络连接
2. Git凭证配置
3. 仓库权限

### 查看详细错误

```powershell
# 查看完整日志
Get-Content E:\appData\health-manager-system\logs\git-auto-push.log
```

## 📅 执行时间表

- **频率**: 每3小时
- **首次运行**: 创建任务后立即运行一次
- **后续运行**: 每3小时自动运行

## 💡 最佳实践

1. **定期检查日志**: 每周检查一次日志，确保任务正常运行
2. **配置飞书通知**: 及时了解推送状态
3. **保留足够日志**: 定期清理旧日志，保留最近30天
4. **监控磁盘空间**: 日志文件可能占用磁盘空间

---

*创建日期: 2026-03-01*
