# Health Management System - Start All Services in Background
$ErrorActionPreference = "Continue"

$ProjectRoot = "F:\python\health-management-system"
$LogDir = "$ProjectRoot\logs"

# Create log directory
if (!(Test-Path $LogDir)) {
    New-Item -ItemType Directory -Path $LogDir -Force | Out-Null
}

Write-Host "========================================"  -ForegroundColor Cyan
Write-Host "  Starting All Backend Services..."      -ForegroundColor Cyan
Write-Host "========================================"  -ForegroundColor Cyan
Write-Host ""

$services = @(
    @{ Name = "Gateway";      Port = 8080; Path = "health-gateway" },
    @{ Name = "Auth";         Port = 8081; Path = "health-auth-service" },
    @{ Name = "User";         Port = 8082; Path = "health-user-service" },
    @{ Name = "Data";         Port = 8083; Path = "health-data-service" },
    @{ Name = "Questionnaire";Port = 8084; Path = "health-questionnaire-service" },
    @{ Name = "Management";   Port = 8086; Path = "health-management-service" },
    @{ Name = "Gamification"; Port = 8087; Path = "health-gamification-service" },
    @{ Name = "Alert";        Port = 8088; Path = "health-alert-service" }
)

foreach ($svc in $services) {
    $logFile = "$LogDir\$($svc.Name.ToLower()).log"
    $servicePath = Join-Path $ProjectRoot "health-parent\$($svc.Path)"

    Write-Host "[$($services.IndexOf($svc) + 1)/$($services.Count)] Starting $($svc.Name) on port $($svc.Port)..." -ForegroundColor Yellow

    # Start service in background
    $scriptBlock = {
        param($path, $log)
        cd $path
        mvn spring-boot:run *>&1 | Out-File -FilePath $log -Encoding UTF8
    }

    Start-Job -ScriptBlock $scriptBlock -ArgumentList $servicePath, $logFile -Name $svc.Name | Out-Null

    Write-Host "  OK - $($svc.Name) started" -ForegroundColor Green
    Start-Sleep -Milliseconds 500
}

Write-Host ""
Write-Host "========================================"  -ForegroundColor Cyan
Write-Host "  All Services Started!"                 -ForegroundColor Green
Write-Host "========================================"  -ForegroundColor Cyan
Write-Host ""
Write-Host "Log Directory: $LogDir" -ForegroundColor Gray
Write-Host ""
Write-Host "Commands:" -ForegroundColor Gray
Write-Host "  View jobs:    Get-Job" -ForegroundColor Gray
Write-Host "  View logs:    Get-Content logs\*.log" -ForegroundColor Gray
Write-Host "  Stop one:     Stop-Job -Name <Name>" -ForegroundColor Gray
Write-Host "  Stop all:     Get-Job | Stop-Job" -ForegroundColor Gray
Write-Host ""
