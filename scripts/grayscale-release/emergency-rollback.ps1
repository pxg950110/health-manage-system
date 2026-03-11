# 紧急回滚脚本
# 在新服务出现严重问题时，快速回滚到旧服务

Write-Host "================================" -ForegroundColor Red
Write-Host "⚠️  紧急回滚脚本 ⚠️" -ForegroundColor Red
Write-Host "================================" -ForegroundColor Red
Write-Host ""

# 确认操作
Write-Host "此操作将：" -ForegroundColor Yellow
Write-Host "  1. 停止所有新服务"
Write-Host "  2. 启动所有旧服务"
Write-Host "  3. 将流量切换回旧服务"
Write-Host ""
Write-Host "⚠️  警告：这会导致短暂的服务中断！" -ForegroundColor Red
Write-Host ""

$confirm = Read-Host "确认执行紧急回滚？(输入 YES 确认)"
if ($confirm -ne "YES") {
    Write-Host "操作已取消" -ForegroundColor Yellow
    exit 0
}

$timestamp = Get-Date -Format "yyyy-MM-dd HH:mm:ss"
Write-Host ""
Write-Host "开始紧急回滚: $timestamp" -ForegroundColor Cyan
Write-Host ""

# 1. 停止新服务
Write-Host "【步骤1】停止新服务" -ForegroundColor Yellow

$newServices = @(
    @{Name="health-gateway"; Process="GatewayApplication"},
    @{Name="health-auth-service"; Process="AuthApplication"},
    @{Name="health-user-center"; Process="UserCenterApplication"},
    @{Name="health-data-center"; Process="DataCenterApplication"},
    @{Name="health-intelligence"; Process="IntelligenceApplication"},
    @{Name="health-support"; Process="SupportApplication"}
)

foreach ($service in $newServices) {
    $process = Get-Process -Name $service.Process -ErrorAction SilentlyContinue
    if ($process) {
        Write-Host "  停止 $($service.Name)..." -ForegroundColor Gray
        Stop-Process -Name $service.Process -Force -ErrorAction SilentlyContinue
        Start-Sleep -Seconds 2
        
        # 验证是否已停止
        $process = Get-Process -Name $service.Process -ErrorAction SilentlyContinue
        if ($process) {
            Write-Host "  ❌ $($service.Name) 停止失败" -ForegroundColor Red
        } else {
            Write-Host "  ✅ $($service.Name) 已停止" -ForegroundColor Green
        }
    } else {
        Write-Host "  ⚠️  $($service.Name) 未运行" -ForegroundColor Yellow
    }
}

Write-Host ""

# 2. 启动旧服务
Write-Host "【步骤2】启动旧服务" -ForegroundColor Yellow

$oldServices = @(
    @{Name="health-gateway-service"; Jar="health-gateway-service.jar"; Port=8000},
    @{Name="health-auth-service"; Jar="health-auth-service.jar"; Port=9000},
    @{Name="health-user-service"; Jar="health-user-service.jar"; Port=9001},
    @{Name="health-data-service"; Jar="health-data-service.jar"; Port=9002},
    @{Name="health-intelligence-service"; Jar="health-intelligence-service.jar"; Port=9003},
    @{Name="health-support-service"; Jar="health-support-service.jar"; Port=9004}
)

$oldServicePath = "E:\appData\health-manager-system\old-services"
$logPath = "E:\appData\health-manager-system\logs\grayscale-release\rollback"

# 创建日志目录
if (-not (Test-Path $logPath)) {
    New-Item -Path $logPath -ItemType Directory -Force | Out-Null
}

foreach ($service in $oldServices) {
    $jarPath = Join-Path $oldServicePath $service.Jar
    
    if (Test-Path $jarPath) {
        Write-Host "  启动 $($service.Name)..." -ForegroundColor Gray
        
        $logFile = Join-Path $logPath "$($service.Name)-$(Get-Date -Format 'yyyyMMdd-HHmmss').log"
        
        # 启动服务（后台运行）
        Start-Process -FilePath "java" -ArgumentList "-jar", $jarPath -RedirectStandardOutput $logFile -RedirectStandardError "$logFile.err" -WindowStyle Hidden
        
        Start-Sleep -Seconds 3
        
        # 验证是否启动成功
        $portListening = Get-NetTCPConnection -LocalPort $service.Port -State Listen -ErrorAction SilentlyContinue
        if ($portListening) {
            Write-Host "  ✅ $($service.Name) 启动成功 (端口: $($service.Port))" -ForegroundColor Green
        } else {
            Write-Host "  ⚠️  $($service.Name) 启动中，等待端口监听..." -ForegroundColor Yellow
            
            # 等待最多30秒
            $waited = 0
            while ($waited -lt 30) {
                Start-Sleep -Seconds 5
                $waited += 5
                $portListening = Get-NetTCPConnection -LocalPort $service.Port -State Listen -ErrorAction SilentlyContinue
                if ($portListening) {
                    Write-Host "  ✅ $($service.Name) 启动成功 (端口: $($service.Port))" -ForegroundColor Green
                    break
                }
            }
            
            if (-not $portListening) {
                Write-Host "  ❌ $($service.Name) 启动失败" -ForegroundColor Red
            }
        }
    } else {
        Write-Host "  ❌ 找不到旧服务文件: $jarPath" -ForegroundColor Red
        Write-Host "     请确保旧服务jar包存在于: $oldServicePath" -ForegroundColor Yellow
    }
}

Write-Host ""

# 3. 验证服务状态
Write-Host "【步骤3】验证回滚结果" -ForegroundColor Yellow

Start-Sleep -Seconds 10  # 等待服务完全启动

$runningOldServices = 0
foreach ($service in $oldServices) {
    $portListening = Get-NetTCPConnection -LocalPort $service.Port -State Listen -ErrorAction SilentlyContinue
    if ($portListening) {
        $runningOldServices++
        Write-Host "  ✅ $($service.Name) 运行中" -ForegroundColor Green
    } else {
        Write-Host "  ❌ $($service.Name) 未运行" -ForegroundColor Red
    }
}

Write-Host ""

# 4. 检查Nacos注册
Write-Host "【步骤4】检查Nacos注册" -ForegroundColor Yellow
try {
    Start-Sleep -Seconds 5  # 等待服务注册到Nacos
    
    $nacosServices = Invoke-RestMethod -Uri "http://localhost:8848/nacos/v1/ns/service/list?pageNo=1&pageSize=20" -Method Get -ErrorAction Stop
    Write-Host "  Nacos中注册的服务数: $($nacosServices.count)" -ForegroundColor Green
    
    # 检查旧服务是否注册
    $oldServiceNames = @("health-gateway-service", "health-auth-service", "health-user-service", "health-data-service", "health-intelligence-service", "health-support-service")
    foreach ($serviceName in $oldServiceNames) {
        if ($nacosServices.doms -contains $serviceName) {
            Write-Host "  ✅ $serviceName 已注册到Nacos" -ForegroundColor Green
        } else {
            Write-Host "  ⚠️  $serviceName 未注册到Nacos" -ForegroundColor Yellow
        }
    }
} catch {
    Write-Host "  ❌ 无法连接到Nacos: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""

# 5. 生成回滚报告
Write-Host "================================" -ForegroundColor Red
Write-Host "回滚完成" -ForegroundColor Red
Write-Host "================================" -ForegroundColor Red
Write-Host ""

Write-Host "回滚摘要:" -ForegroundColor Yellow
Write-Host "  回滚时间: $timestamp"
Write-Host "  旧服务启动: $runningOldServices / 6"
Write-Host ""

if ($runningOldServices -eq 6) {
    Write-Host "✅ 回滚成功：所有旧服务已启动" -ForegroundColor Green
    Write-Host "   请验证业务功能是否正常" -ForegroundColor Yellow
} else {
    Write-Host "❌ 回滚不完整：部分旧服务启动失败" -ForegroundColor Red
    Write-Host "   请检查日志文件: $logPath" -ForegroundColor Yellow
}

Write-Host ""

# 保存回滚记录
$rollbackReport = @{
    Timestamp = $timestamp
    Action = "Emergency Rollback"
    NewServices = $newServices | ForEach-Object { $_.Name }
    OldServices = $oldServices | ForEach-Object { 
        @{
            Name = $_.Name
            Port = $_.Port
            Status = if (Get-NetTCPConnection -LocalPort $_.Port -State Listen -ErrorAction SilentlyContinue) { "Running" } else { "Stopped" }
        }
    }
    Summary = @{
        OldServicesRunning = $runningOldServices
        TotalOldServices = 6
        Status = if ($runningOldServices -eq 6) { "SUCCESS" } else { "PARTIAL" }
    }
} | ConvertTo-Json -Depth 10

$reportPath = "$logPath\rollback-report-$(Get-Date -Format 'yyyyMMdd-HHmmss').json"
$rollbackReport | Out-File -FilePath $reportPath -Encoding UTF8
Write-Host "回滚报告已保存到: $reportPath" -ForegroundColor Gray
Write-Host ""
Write-Host "⚠️  后续操作:" -ForegroundColor Yellow
Write-Host "  1. 验证所有业务功能"
Write-Host "  2. 检查服务日志"
Write-Host "  3. 监控服务性能"
Write-Host "  4. 通知相关团队"
