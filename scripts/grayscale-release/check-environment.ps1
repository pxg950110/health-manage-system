# Environment Check Script for Grayscale Release
# Check old and new service status

Write-Host "================================" -ForegroundColor Cyan
Write-Host "Grayscale Release - Environment Check" -ForegroundColor Cyan
Write-Host "================================" -ForegroundColor Cyan
Write-Host ""

$timestamp = Get-Date -Format "yyyy-MM-dd HH:mm:ss"
Write-Host "Check Time: $timestamp" -ForegroundColor Gray
Write-Host ""

# 1. Check new services
Write-Host "[1] Checking New Services" -ForegroundColor Yellow
$newServices = @(
    @{Name="health-gateway"; Port=8080; Process="GatewayApplication"},
    @{Name="health-auth-service"; Port=8081; Process="AuthApplication"},
    @{Name="health-user-center"; Port=8082; Process="UserCenterApplication"},
    @{Name="health-data-center"; Port=8083; Process="DataCenterApplication"},
    @{Name="health-intelligence"; Port=8084; Process="IntelligenceApplication"},
    @{Name="health-support"; Port=8085; Process="SupportApplication"}
)

$newServiceStatus = @()
foreach ($service in $newServices) {
    $process = Get-Process -Name $service.Process -ErrorAction SilentlyContinue
    $portListening = Get-NetTCPConnection -LocalPort $service.Port -State Listen -ErrorAction SilentlyContinue
    
    $processOk = if ($process) { "[OK]" } else { "[FAIL]" }
    $portOk = if ($portListening) { "[OK]" } else { "[FAIL]" }
    $statusText = if ($process -and $portListening) { "Running" } else { "Stopped" }
    
    $status = [PSCustomObject]@{
        Service = $service.Name
        Port = $service.Port
        ProcessRunning = $processOk
        PortListening = $portOk
        Status = $statusText
    }
    
    $newServiceStatus += $status
    Write-Host "  $($service.Name): Process=$processOk Port=$portOk" -ForegroundColor $(if ($statusText -eq "Running") { "Green" } else { "Red" })
}

Write-Host ""

# 2. Check old services
Write-Host "[2] Checking Old Services" -ForegroundColor Yellow
$oldServices = @(
    @{Name="health-auth-service-old"; Port=9000},
    @{Name="health-user-service-old"; Port=9001},
    @{Name="health-data-service-old"; Port=9002},
    @{Name="health-intelligence-service-old"; Port=9003},
    @{Name="health-support-service-old"; Port=9004},
    @{Name="health-gateway-service-old"; Port=8000}
)

$oldServiceStatus = @()
foreach ($service in $oldServices) {
    $portListening = Get-NetTCPConnection -LocalPort $service.Port -State Listen -ErrorAction SilentlyContinue
    
    $portStatus = if ($portListening) { "[OK] Running" } else { "[--] Stopped" }
    $statusText = if ($portListening) { "Running" } else { "Stopped" }
    
    $status = [PSCustomObject]@{
        Service = $service.Name
        Port = $service.Port
        PortListening = $portStatus
        Status = $statusText
    }
    
    $oldServiceStatus += $status
    Write-Host "  $($service.Name): $portStatus" -ForegroundColor $(if ($statusText -eq "Running") { "Yellow" } else { "Gray" })
}

Write-Host ""

# 3. Check Nacos registration
Write-Host "[3] Checking Nacos Registration" -ForegroundColor Yellow
try {
    $nacosUrl = 'http://localhost:8848/nacos/v1/ns/service/list?pageNo=1&pageSize=20'
    $nacosServices = Invoke-RestMethod -Uri $nacosUrl -Method Get -ErrorAction Stop
    
    Write-Host "  Services registered in Nacos: $($nacosServices.count)" -ForegroundColor Green
    foreach ($serviceName in $nacosServices.doms) {
        $instances = Invoke-RestMethod -Uri "http://localhost:8848/nacos/v1/ns/instance/list?serviceName=$serviceName" -Method Get
        
        if ($instances.hosts) {
            $host = $instances.hosts[0]
            Write-Host "  [OK] $serviceName : $($host.ip):$($host.port) (weight: $($host.weight), healthy: $($host.healthy))" -ForegroundColor Green
        }
    }
} catch {
    Write-Host "  [FAIL] Cannot connect to Nacos: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""

# 4. Check infrastructure
Write-Host "[4] Checking Infrastructure" -ForegroundColor Yellow
$infraServices = @(
    @{Name="PostgreSQL"; Port=5432},
    @{Name="Redis"; Port=6379},
    @{Name="Nacos"; Port=8848}
)

foreach ($infra in $infraServices) {
    $portListening = Get-NetTCPConnection -LocalPort $infra.Port -State Listen -ErrorAction SilentlyContinue
    $status = if ($portListening) { "[OK] Running" } else { "[FAIL] Stopped" }
    Write-Host "  $($infra.Name) ($($infra.Port)): $status" -ForegroundColor $(if ($portListening) { "Green" } else { "Red" })
}

Write-Host ""

# 5. Summary
Write-Host "================================" -ForegroundColor Cyan
Write-Host "Environment Check Summary" -ForegroundColor Cyan
Write-Host "================================" -ForegroundColor Cyan

$newRunningCount = ($newServiceStatus | Where-Object { $_.Status -eq "Running" }).Count
$oldRunningCount = ($oldServiceStatus | Where-Object { $_.Status -eq "Running" }).Count

Write-Host "New services running: $newRunningCount / 6" -ForegroundColor Green
Write-Host "Old services running: $oldRunningCount / 6" -ForegroundColor $(if ($oldRunningCount -gt 0) { "Yellow" } else { "Gray" })

if ($newRunningCount -eq 6 -and $oldRunningCount -eq 0) {
    Write-Host ""
    Write-Host "[PASS] All new services are running, old services stopped" -ForegroundColor Green
    Write-Host "   Traffic is 100% on new services" -ForegroundColor Green
} elseif ($oldRunningCount -gt 0) {
    Write-Host ""
    Write-Host "[WARN] Old services still running, may affect release" -ForegroundColor Yellow
} else {
    Write-Host ""
    Write-Host "[FAIL] Some new services not running" -ForegroundColor Red
}

Write-Host ""

# Save report
$report = @{
    Timestamp = $timestamp
    NewServices = $newServiceStatus
    OldServices = $oldServiceStatus
    Summary = @{
        NewRunning = $newRunningCount
        OldRunning = $oldRunningCount
        Status = if ($newRunningCount -eq 6 -and $oldRunningCount -eq 0) { "PASS" } else { "FAIL" }
    }
} | ConvertTo-Json -Depth 10

$reportPath = "E:\appData\health-manager-system\logs\grayscale-release\environment-check-$(Get-Date -Format 'yyyyMMdd-HHmmss').json"
$reportDir = Split-Path $reportPath -Parent
if (-not (Test-Path $reportDir)) {
    New-Item -Path $reportDir -ItemType Directory -Force | Out-Null
}

$report | Out-File -FilePath $reportPath -Encoding UTF8
Write-Host "Report saved to: $reportPath" -ForegroundColor Gray
