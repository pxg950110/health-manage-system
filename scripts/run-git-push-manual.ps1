# 手动运行Git自动推送脚本

Write-Host "================================================" -ForegroundColor Cyan
Write-Host "  手动运行Git自动推送" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""

$ScriptPath = "E:\appData\health-manager-system\scripts\git-auto-push.js"

if (-not (Test-Path $ScriptPath)) {
    Write-Host "❌ 脚本文件不存在: $ScriptPath" -ForegroundColor Red
    exit 1
}

Write-Host "🚀 启动Git自动推送脚本..." -ForegroundColor Green
Write-Host ""

node $ScriptPath

Write-Host ""
Write-Host "================================================" -ForegroundColor Cyan
Write-Host "✅ 执行完成！" -ForegroundColor Green
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "📁 查看日志: E:\appData\health-manager-system\logs\git-auto-push.log" -ForegroundColor Gray
Write-Host ""
