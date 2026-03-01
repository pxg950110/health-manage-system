# 停止或删除Git自动推送定时任务

$TaskName = "HealthManager-GitAutoPush"

Write-Host "================================================" -ForegroundColor Cyan
Write-Host "  Git自动推送定时任务管理" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""

# 检查任务是否存在
$existingTask = Get-ScheduledTask -TaskName $TaskName -ErrorAction SilentlyContinue

if (-not $existingTask) {
    Write-Host "⚠️  定时任务不存在: $TaskName" -ForegroundColor Yellow
    Write-Host ""
    exit 0
}

Write-Host "📋 当前任务状态:" -ForegroundColor Cyan
Write-Host "  名称: $($existingTask.TaskName)" -ForegroundColor White
Write-Host "  状态: $($existingTask.State)" -ForegroundColor White
Write-Host "  下次运行: $($existingTask.NextRunTime)" -ForegroundColor White
Write-Host ""

Write-Host "请选择操作:" -ForegroundColor Yellow
Write-Host "  1. 禁用任务（保留任务配置）" -ForegroundColor White
Write-Host "  2. 启用任务（如果已禁用）" -ForegroundColor White
Write-Host "  3. 删除任务" -ForegroundColor White
Write-Host "  4. 立即运行一次" -ForegroundColor White
Write-Host "  5. 查看详细信息" -ForegroundColor White
Write-Host "  0. 退出" -ForegroundColor White
Write-Host ""

$choice = Read-Host "请输入选项 (0-5)"

switch ($choice) {
    "1" {
        Disable-ScheduledTask -TaskName $TaskName | Out-Null
        Write-Host ""
        Write-Host "✅ 任务已禁用" -ForegroundColor Green
    }
    "2" {
        Enable-ScheduledTask -TaskName $TaskName | Out-Null
        Write-Host ""
        Write-Host "✅ 任务已启用" -ForegroundColor Green
    }
    "3" {
        Unregister-ScheduledTask -TaskName $TaskName -Confirm:$false
        Write-Host ""
        Write-Host "✅ 任务已删除" -ForegroundColor Green
    }
    "4" {
        Start-ScheduledTask -TaskName $TaskName
        Write-Host ""
        Write-Host "✅ 任务已启动" -ForegroundColor Green
        Write-Host "📁 查看日志: E:\appData\health-manager-system\logs\git-auto-push.log" -ForegroundColor Gray
    }
    "5" {
        Write-Host ""
        Write-Host "================================================" -ForegroundColor Cyan
        $task = Get-ScheduledTask -TaskName $TaskName
        $task | Format-List *
    }
    "0" {
        Write-Host ""
        Write-Host "👋 已退出" -ForegroundColor Yellow
    }
    default {
        Write-Host ""
        Write-Host "❌ 无效的选项" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""
