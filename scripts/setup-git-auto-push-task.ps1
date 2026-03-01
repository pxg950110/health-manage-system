# Create Windows scheduled task - Auto check and push code every 3 hours

$TaskName = "HealthManager-GitAutoPush"
$TaskDescription = "Auto check and push code to Git repository every 3 hours"
$ScriptPath = "E:\appData\health-manager-system\scripts\git-auto-push.js"

# Check if task already exists
$existingTask = Get-ScheduledTask -TaskName $TaskName -ErrorAction SilentlyContinue

if ($existingTask) {
    Write-Host "Task already exists, updating..." -ForegroundColor Yellow
    Unregister-ScheduledTask -TaskName $TaskName -Confirm:$false
}

Write-Host "Creating scheduled task..." -ForegroundColor Cyan

# Create trigger - Run every 3 hours
$Trigger = New-ScheduledTaskTrigger -Once -At (Get-Date) -RepetitionInterval (New-TimeSpan -Hours 3)

# Create action - Run Node.js script
$Action = New-ScheduledTaskAction -Execute "node" -Argument "`"$ScriptPath`"" -WorkingDirectory "E:\appData\health-manager-system"

# Create settings
$Settings = New-ScheduledTaskSettingsSet `
    -StartWhenAvailable `
    -DontStopOnIdleEnd `
    -AllowStartIfOnBatteries `
    -DontStopIfGoingOnBatteries `
    -RunOnlyIfNetworkAvailable `
    -ExecutionTimeLimit (New-TimeSpan -Hours 1)

# Create principal (run as current user)
$Principal = New-ScheduledTaskPrincipal -UserId $env:USERNAME -LogonType Interactive -RunLevel Highest

# Register scheduled task
Register-ScheduledTask `
    -TaskName $TaskName `
    -Description $TaskDescription `
    -Trigger $Trigger `
    -Action $Action `
    -Settings $Settings `
    -Principal $Principal

Write-Host ""
Write-Host "Task created successfully!" -ForegroundColor Green
Write-Host ""
Write-Host "Task Info:" -ForegroundColor Cyan
Write-Host "  Name: $TaskName"
Write-Host "  Description: $TaskDescription"
Write-Host "  Script: $ScriptPath"
Write-Host "  Frequency: Every 3 hours"
Write-Host "  Next Run: $(Get-Date).AddHours(3)"
Write-Host ""
Write-Host "Management Commands:" -ForegroundColor Yellow
Write-Host "  View: Get-ScheduledTask -TaskName '$TaskName'"
Write-Host "  Run: Start-ScheduledTask -TaskName '$TaskName'"
Write-Host "  Disable: Disable-ScheduledTask -TaskName '$TaskName'"
Write-Host "  Delete: Unregister-ScheduledTask -TaskName '$TaskName'"
Write-Host ""
Write-Host "Log: E:\appData\health-manager-system\logs\git-auto-push.log" -ForegroundColor Gray
Write-Host ""

# Run test immediately
Write-Host "Running test..." -ForegroundColor Cyan
Start-ScheduledTask -TaskName $TaskName

Write-Host ""
Write-Host "Test started, check log for results" -ForegroundColor Green
Write-Host ""
