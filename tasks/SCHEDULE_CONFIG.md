# 任务监控定时配置

## Linux/Mac (Cron)

```bash
# 编辑crontab
crontab -e

# 添加以下配置 (每小时执行一次)
0 * * * * cd /path/to/health-manager-system/tasks && /usr/bin/python3 task_monitor.py >> task_monitor.log 2>&1

# 每15分钟检查一次
*/15 * * * * cd /path/to/health-manager-system/tasks && /usr/bin/python3 task_monitor.py >> task_monitor.log 2>&1

# 每天早上9点生成日报
0 9 * * * cd /path/to/health-manager-system/tasks && /usr/bin/python3 task_monitor.py --report >> daily_report.log 2>&1
```

## Windows (任务计划程序)

### 方法1: 使用任务计划程序GUI

1. 打开"任务计划程序" (Task Scheduler)
2. 创建基本任务:
   - 名称: "健康管理系统任务监控"
   - 描述: "每小时检查任务状态"
   - 触发器: 每天，重复间隔1小时
   - 操作: 启动程序
     - 程序: `python`
     - 参数: `E:\appData\health-manager-system\tasks\task_monitor.py`
     - 起始位置: `E:\appData\health-manager-system\tasks`

### 方法2: 使用PowerShell脚本

```powershell
# create_scheduled_task.ps1

$action = New-ScheduledTaskAction -Execute "python" `
    -Argument "task_monitor.py" `
    -WorkingDirectory "E:\appData\health-manager-system\tasks"

$trigger = New-ScheduledTaskTrigger -Once -At (Get-Date) -RepetitionInterval (New-TimeSpan -Hours 1)

$settings = New-ScheduledTaskSettingsSet -StartWhenAvailable -DontStopOnIdleEnd

Register-ScheduledTask -TaskName "HealthSystem-TaskMonitor" `
    -Action $action `
    -Trigger $trigger `
    -Settings $settings `
    -Description "每小时检查健康管理系统任务状态"
```

### 方法3: 使用Windows批处理

```batch
@echo off
REM run_task_monitor.bat

cd E:\appData\health-manager-system\tasks
python task_monitor.py

REM 如果需要循环执行
REM :loop
REM python task_monitor.py
REM timeout /t 3600
REM goto loop
```

## Docker方式

```yaml
# docker-compose.yml
version: '3.8'

services:
  task-monitor:
    build: .
    volumes:
      - ./tasks:/app/tasks
    environment:
      - CHECK_INTERVAL=3600  # 1小时
    restart: always
```

```dockerfile
# Dockerfile
FROM python:3.11-slim

WORKDIR /app

COPY task_monitor.py .

RUN pip install schedule

CMD ["python", "task_monitor.py"]
```

## 使用Python Schedule库

```python
# scheduled_monitor.py
import schedule
import time
from task_monitor import TaskMonitor

def job():
    monitor = TaskMonitor()
    monitor.check_all_tasks()
    monitor.generate_report()

# 每小时执行
schedule.every().hour.do(job)

# 每15分钟执行
schedule.every(15).minutes.do(job)

# 每天早上9点执行
schedule.every().day.at("09:00").do(job)

while True:
    schedule.run_pending()
    time.sleep(60)
```
