# Git自动推送定时任务 - 快速参考

## ✅ 任务已创建

**任务名称**: HealthManager-GitAutoPush  
**状态**: 运行中 ✅  
**频率**: 每3小时  
**首次运行**: 2026-03-01 18:15:42 ✅  
**下次运行**: 2026-03-01 21:15:38  

---

## 🚀 快速命令

### 查看状态
```powershell
Get-ScheduledTask -TaskName "HealthManager-GitAutoPush"
```

### 手动运行
```powershell
cd E:\appData\health-manager-system\scripts
.\run-git-push-manual.ps1
```

### 查看日志
```powershell
Get-Content E:\appData\health-manager-system\logs\git-auto-push.log -Tail 50
```

### 管理任务
```powershell
cd E:\appData\health-manager-system\scripts
.\manage-git-push-task.ps1
```

---

## 📁 文件位置

- **脚本**: `E:\appData\health-manager-system\scripts\git-auto-push.js`
- **日志**: `E:\appData\health-manager-system\logs\git-auto-push.log`
- **文档**: `E:\appData\health-manager-system\scripts\README-GIT-AUTO-PUSH.md`

---

## ⚙️ 配置飞书通知（可选）

```powershell
$env:FEISHU_WEBHOOK = "https://open.feishu.cn/open-apis/bot/v2/hook/your-token"
```

---

## 📊 执行时间表

每天自动运行8次：
- 00:15, 03:15, 06:15, 09:15
- 12:15, 15:15, 18:15, 21:15

---

*创建时间: 2026-03-01 18:15*
