# 服务监控脚本
# 持续监控新服务的性能指标

param(
    [int]$IntervalSeconds = 10,
    [int]$DurationMinutes = 60
)

Write-Host "================================" -ForegroundColor Cyan
Write-Host "灰度发布 - 服务监控" -ForegroundColor Cyan
Write-Host "================================" -ForegroundColor Cyan
Write-Host ""

$startTime = Get-Date
$endTime = $startTime.AddMinutes($DurationMinutes)

Write-Host "监控配置:" -ForegroundColor Yellow
Write-Host "  采集间隔: $IntervalSeconds 秒"
Write-Host "  监控时长: $DurationMinutes 分钟"
Write-Host "  开始时间: $startTime"
Write-Host "  结束时间: $endTime"
Write-Host ""

# 监控数据收集
$monitorData = @()
$alertCount = 0

function Get-ServiceMetrics {
    param($ServiceName, $Port)
    
    $metrics = [PSCustomObject]@{
        Timestamp = Get-Date -Format "yyyy-MM-dd HH:mm:ss"
        Service = $ServiceName
        Port = $Port
        Status = "Unknown"
        ResponseTime = 0
        CpuUsage = 0
        MemoryUsage = 0
    }
    
    try {
        # 检查端口是否监听
        $portCheck = Get-NetTCPConnection -LocalPort $Port -State Listen -ErrorAction SilentlyContinue
        if ($portCheck) {
            $metrics.Status = "Running"
            
            # 测试响应时间
            $sw = [System.Diagnostics.Stopwatch]::StartNew()
            try {
                $null = Invoke-WebRequest -Uri "http://localhost:$Port/actuator/health" -Method Get -TimeoutSec 5 -ErrorAction Stop
                $sw.Stop()
                $metrics.ResponseTime = $sw.ElapsedMilliseconds
            } catch {
                $sw.Stop()
                $metrics.ResponseTime = -1  # 表示请求失败
            }
            
            # 获取进程信息
            $process = Get-Process -Id $portCheck.OwningProcess -ErrorAction SilentlyContinue
            if ($process) {
                $metrics.CpuUsage = [math]::Round($process.CPU, 2)
                $metrics.MemoryUsage = [math]::Round($process.WorkingSet64 / 1MB, 2)
            }
        } else {
            $metrics.Status = "Stopped"
        }
    } catch {
        $metrics.Status = "Error"
    }
    
    return $metrics
}

function Test-AlertCondition {
    param($Metrics)
    
    $alerts = @()
    
    # 服务停止告警
    if ($Metrics.Status -ne "Running") {
        $alerts += "服务异常: $($Metrics.Service) 状态=$($Metrics.Status)"
    }
    
    # 响应时间告警 (>2000ms)
    if ($Metrics.ResponseTime -gt 2000) {
        $alerts += "响应时间过长: $($Metrics.Service) 响应时间=$($Metrics.ResponseTime)ms"
    }
    
    # 内存使用告警 (>1000MB)
    if ($Metrics.MemoryUsage -gt 1000) {
        $alerts += "内存使用过高: $($Metrics.Service) 内存=$($Metrics.MemoryUsage)MB"
    }
    
    return $alerts
}

$services = @(
    @{Name="health-gateway"; Port=8080},
    @{Name="health-auth-service"; Port=8081},
    @{Name="health-user-center"; Port=8082},
    @{Name="health-data-center"; Port=8083},
    @{Name="health-intelligence"; Port=8084},
    @{Name="health-support"; Port=8085}
)

# 监控循环
$iteration = 0
while ((Get-Date) -lt $endTime) {
    $iteration++
    $currentTime = Get-Date
    
    Write-Host "[$(Get-Date -Format 'HH:mm:ss')] 采集 #$iteration" -ForegroundColor Cyan
    
    foreach ($service in $services) {
        $metrics = Get-ServiceMetrics -ServiceName $service.Name -Port $service.Port
        $monitorData += $metrics
        
        # 检查告警条件
        $alerts = Test-AlertCondition -Metrics $metrics
        if ($alerts.Count -gt 0) {
            $alertCount++
            foreach ($alert in $alerts) {
                Write-Host "  🚨 ALERT: $alert" -ForegroundColor Red
            }
        }
        
        # 显示服务状态
        $statusColor = if ($metrics.Status -eq "Running") { "Green" } else { "Red" }
        $responseColor = if ($metrics.ResponseTime -lt 500) { "Green" } elseif ($metrics.ResponseTime -lt 1000) { "Yellow" } else { "Red" }
        
        Write-Host "  $($service.Name): " -NoNewline
        Write-Host "$($metrics.Status)" -ForegroundColor $statusColor -NoNewline
        Write-Host " | 响应: " -NoNewline
        Write-Host "$($metrics.ResponseTime)ms" -ForegroundColor $responseColor -NoNewline
        Write-Host " | 内存: $($metrics.MemoryUsage)MB" -NoNewline
        Write-Host " | CPU: $($metrics.CpuUsage)s"
    }
    
    Write-Host ""
    
    # 检查是否到达结束时间
    if ((Get-Date) -ge $endTime) {
        break
    }
    
    # 等待下一次采集
    Start-Sleep -Seconds $IntervalSeconds
}

# 生成监控报告
Write-Host "================================" -ForegroundColor Cyan
Write-Host "监控报告摘要" -ForegroundColor Cyan
Write-Host "================================" -ForegroundColor Cyan
Write-Host ""

$totalSamples = $monitorData.Count
$runningSamples = ($monitorData | Where-Object { $_.Status -eq "Running" }).Count
$avgResponseTime = ($monitorData | Where-Object { $_.ResponseTime -gt 0 } | Measure-Object -Property ResponseTime -Average).Average
$maxResponseTime = ($monitorData | Where-Object { $_.ResponseTime -gt 0 } | Measure-Object -Property ResponseTime -Maximum).Maximum
$avgMemory = ($monitorData | Measure-Object -Property MemoryUsage -Average).Average

Write-Host "总样本数: $totalSamples" -ForegroundColor Gray
Write-Host "运行样本: $runningSamples ($([math]::Round($runningSamples / $totalSamples * 100, 2))%)" -ForegroundColor Green
Write-Host "告警次数: $alertCount" -ForegroundColor $(if ($alertCount -gt 0) { "Red" } else { "Green" })
Write-Host ""

Write-Host "性能指标:" -ForegroundColor Yellow
Write-Host "  平均响应时间: $([math]::Round($avgResponseTime, 2))ms" -ForegroundColor Green
Write-Host "  最大响应时间: $([math]::Round($maxResponseTime, 2))ms" -ForegroundColor $(if ($maxResponseTime -gt 2000) { "Red" } else { "Green" })
Write-Host "  平均内存使用: $([math]::Round($avgMemory, 2))MB" -ForegroundColor Green
Write-Host ""

# 服务可用性
Write-Host "服务可用性:" -ForegroundColor Yellow
foreach ($service in $services) {
    $serviceData = $monitorData | Where-Object { $_.Service -eq $service.Name }
    $runningCount = ($serviceData | Where-Object { $_.Status -eq "Running" }).Count
    $availability = [math]::Round($runningCount / $serviceData.Count * 100, 2)
    
    $color = if ($availability -ge 99.9) { "Green" } elseif ($availability -ge 99) { "Yellow" } else { "Red" }
    Write-Host "  $($service.Name): $availability%" -ForegroundColor $color
}

Write-Host ""

# 保存监控数据
$report = @{
    StartTime = $startTime
    EndTime = Get-Date
    Duration = (Get-Date) - $startTime
    Interval = $IntervalSeconds
    TotalSamples = $totalSamples
    AlertCount = $alertCount
    Metrics = @{
        AvgResponseTime = [math]::Round($avgResponseTime, 2)
        MaxResponseTime = [math]::Round($maxResponseTime, 2)
        AvgMemory = [math]::Round($avgMemory, 2)
    }
    Data = $monitorData
} | ConvertTo-Json -Depth 10

$reportPath = "E:\appData\health-manager-system\logs\grayscale-release\monitoring-$(Get-Date -Format 'yyyyMMdd-HHmmss').json"
$reportDir = Split-Path $reportPath -Parent
if (-not (Test-Path $reportDir)) {
    New-Item -Path $reportDir -ItemType Directory -Force | Out-Null
}

$report | Out-File -FilePath $reportPath -Encoding UTF8
Write-Host "监控数据已保存到: $reportPath" -ForegroundColor Gray

if ($alertCount -eq 0) {
    Write-Host ""
    Write-Host "✅ 监控完成：未发现异常" -ForegroundColor Green
} else {
    Write-Host ""
    Write-Host "⚠️  监控完成：发现 $alertCount 个告警" -ForegroundColor Yellow
}
