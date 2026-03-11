# Health Check Script
# Check health status of all microservices

$services = @(
    @{Name="health-gateway"; Port=8080},
    @{Name="health-auth-service"; Port=8081},
    @{Name="health-user-center"; Port=8082},
    @{Name="health-data-center"; Port=8083},
    @{Name="health-intelligence"; Port=8084},
    @{Name="health-support"; Port=8085}
)

Write-Host ""
Write-Host "Health Manager - Service Health Check" -ForegroundColor Cyan
Write-Host "=======================================" -ForegroundColor Cyan
Write-Host ""

$healthyCount = 0
$unhealthyCount = 0

foreach ($service in $services) {
    $url = "http://localhost:$($service.Port)/actuator/health"
    $serviceName = $service.Name
    
    try {
        $response = Invoke-WebRequest -Uri $url -TimeoutSec 5 -UseBasicParsing
        $healthData = $response.Content | ConvertFrom-Json
        $status = $healthData.status
        
        if ($status -eq "UP") {
            $healthyCount++
            Write-Host "[OK] $serviceName : $status" -ForegroundColor Green
        } else {
            $unhealthyCount++
            Write-Host "[WARN] $serviceName : $status" -ForegroundColor Yellow
        }
    }
    catch {
        $unhealthyCount++
        Write-Host "[FAIL] $serviceName : Connection Failed" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "Healthy Services: $healthyCount / $($services.Count)" -ForegroundColor Green
Write-Host "Unhealthy Services: $unhealthyCount / $($services.Count)" -ForegroundColor Red
Write-Host ""

# Check Infrastructure
Write-Host "Infrastructure Check:" -ForegroundColor Cyan

# PostgreSQL
try {
    $pgProcess = Get-Process -Name postgres -ErrorAction Stop
    Write-Host "[OK] PostgreSQL: Running" -ForegroundColor Green
} catch {
    Write-Host "[FAIL] PostgreSQL: Not Running" -ForegroundColor Red
}

# Redis
try {
    $redisProcess = Get-Process -Name redis-server -ErrorAction Stop
    Write-Host "[OK] Redis: Running" -ForegroundColor Green
} catch {
    Write-Host "[FAIL] Redis: Not Running" -ForegroundColor Red
}

# Nacos
try {
    $nacosResponse = Invoke-WebRequest -Uri "http://localhost:8848/nacos/v1/console/health/readiness" -TimeoutSec 5 -UseBasicParsing
    Write-Host "[OK] Nacos: Running" -ForegroundColor Green
} catch {
    Write-Host "[FAIL] Nacos: Not Running" -ForegroundColor Red
}

Write-Host ""
Write-Host "=======================================" -ForegroundColor Cyan
Write-Host ""

# Return exit code
if ($unhealthyCount -gt 0) {
    exit 1
} else {
    exit 0
}
