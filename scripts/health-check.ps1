# 健康检查脚本
# 用于检查所有微服务的健康状态

$services = @(
    @{Name="health-gateway"; Port=8080},
    @{Name="health-auth-service"; Port=8081},
    @{Name="health-user-center"; Port=8082},
    @{Name="health-data-center"; Port=8083},
    @{Name="health-intelligence"; Port=8084},
    @{Name="health-support"; Port=8085}
)

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "   Health Manager - 服务健康检查" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

$healthyCount = 0
$unhealthyCount = 0
$results = @()

foreach ($service in $services) {
    $url = "http://localhost:$($service.Port)/actuator/health"
    $serviceName = $service.Name
    
    try {
        $response = Invoke-WebRequest -Uri $url -TimeoutSec 5 -UseBasicParsing
        $healthData = $response.Content | ConvertFrom-Json
        $status = $healthData.status
        
        if ($status -eq "UP") {
            $healthyCount++
            $color = "Green"
            $icon = "✓"
        } else {
            $unhealthyCount++
            $color = "Yellow"
            $icon = "⚠"
        }
        
        $results += [PSCustomObject]@{
            Service = $serviceName
            Port = $service.Port
            Status = $status
            Icon = $icon
        }
        
        Write-Host "[$icon] $serviceName : $status" -ForegroundColor $color
    }
    catch {
        $unhealthyCount++
        $errorMsg = $_.Exception.Message
        
        $results += [PSCustomObject]@{
            Service = $serviceName
            Port = $service.Port
            Status = "FAILED"
            Icon = "✗"
        }
        
        Write-Host "[✗] $serviceName : FAILED - $errorMsg" -ForegroundColor Red
    }
}

Write-Host "`n----------------------------------------" -ForegroundColor Gray
Write-Host "健康服务: $healthyCount / $($services.Count)" -ForegroundColor Green
Write-Host "异常服务: $unhealthyCount / $($services.Count)" -ForegroundColor Red
Write-Host "----------------------------------------`n" -ForegroundColor Gray

# 检查基础设施
Write-Host "基础设施检查:" -ForegroundColor Cyan

# PostgreSQL
try {
    $pgProcess = Get-Process -Name postgres -ErrorAction Stop
    Write-Host "[✓] PostgreSQL: Running (PID: $($pgProcess.Id))" -ForegroundColor Green
} catch {
    Write-Host "[✗] PostgreSQL: Not Running" -ForegroundColor Red
}

# Redis
try {
    $redisProcess = Get-Process -Name redis-server -ErrorAction Stop
    Write-Host "[✓] Redis: Running (PID: $($redisProcess.Id))" -ForegroundColor Green
} catch {
    Write-Host "[✗] Redis: Not Running" -ForegroundColor Red
}

# Nacos
try {
    $nacosResponse = Invoke-WebRequest -Uri "http://localhost:8848/nacos/v1/console/health/readiness" -TimeoutSec 5 -UseBasicParsing
    Write-Host "[✓] Nacos: Running" -ForegroundColor Green
} catch {
    Write-Host "[✗] Nacos: Not Running" -ForegroundColor Red
}

Write-Host "`n========================================`n" -ForegroundColor Cyan

# 返回退出码
if ($unhealthyCount -gt 0) {
    exit 1
} else {
    exit 0
}
