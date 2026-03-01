# Test Git Auto Push Task

Write-Host "================================================" -ForegroundColor Cyan
Write-Host "  Git Auto Push Task Test" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""

# Check task exists
Write-Host "1. Checking task exists..." -ForegroundColor Yellow
$task = Get-ScheduledTask -TaskName "HealthManager-GitAutoPush" -ErrorAction SilentlyContinue

if (-not $task) {
    Write-Host "   FAIL: Task not found!" -ForegroundColor Red
    Write-Host ""
    exit 1
}

Write-Host "   PASS: Task found" -ForegroundColor Green
Write-Host "   Name: $($task.TaskName)" -ForegroundColor Gray
Write-Host "   State: $($task.State)" -ForegroundColor Gray
Write-Host ""

# Check task info
Write-Host "2. Checking task info..." -ForegroundColor Yellow
$taskInfo = $task | Get-ScheduledTaskInfo

Write-Host "   Last Run: $($taskInfo.LastRunTime)" -ForegroundColor Gray
Write-Host "   Next Run: $($taskInfo.NextRunTime)" -ForegroundColor Gray
Write-Host "   Result: $($taskInfo.LastTaskResult)" -ForegroundColor Gray
Write-Host ""

# Check script exists
Write-Host "3. Checking script file..." -ForegroundColor Yellow
$scriptPath = "E:\appData\health-manager-system\scripts\git-auto-push.js"

if (-not (Test-Path $scriptPath)) {
    Write-Host "   FAIL: Script not found!" -ForegroundColor Red
    Write-Host ""
    exit 1
}

Write-Host "   PASS: Script exists" -ForegroundColor Green
Write-Host "   Path: $scriptPath" -ForegroundColor Gray
Write-Host ""

# Check log directory
Write-Host "4. Checking log directory..." -ForegroundColor Yellow
$logDir = "E:\appData\health-manager-system\logs"

if (-not (Test-Path $logDir)) {
    Write-Host "   Creating log directory..." -ForegroundColor Yellow
    New-Item -ItemType Directory -Path $logDir -Force | Out-Null
}

Write-Host "   PASS: Log directory ready" -ForegroundColor Green
Write-Host "   Path: $logDir" -ForegroundColor Gray
Write-Host ""

# Check recent logs
Write-Host "5. Checking recent logs..." -ForegroundColor Yellow
$logFile = "$logDir\git-auto-push.log"

if (Test-Path $logFile) {
    $lastLog = Get-Content $logFile -Tail 5
    Write-Host "   Recent log entries:" -ForegroundColor Gray
    $lastLog | ForEach-Object { Write-Host "   $_" -ForegroundColor DarkGray }
} else {
    Write-Host "   No log file yet" -ForegroundColor Yellow
}
Write-Host ""

# Summary
Write-Host "================================================" -ForegroundColor Cyan
Write-Host "  Test Summary" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Task Status: OK" -ForegroundColor Green
Write-Host "Next Run: $($taskInfo.NextRunTime)" -ForegroundColor Cyan
Write-Host ""
Write-Host "To manually run: .\run-git-push-manual.ps1" -ForegroundColor Yellow
Write-Host "To view logs: Get-Content $logFile -Tail 50" -ForegroundColor Yellow
Write-Host ""
