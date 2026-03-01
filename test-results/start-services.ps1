# 服务启动脚本
# 按依赖顺序启动所有微服务

$ServicesPath = "E:\appData\health-manager-system\health-parent"
$LogsPath = "E:\appData\health-manager-system\logs"

# 创建日志目录
if (-not (Test-Path $LogsPath)) {
    New-Item -ItemType Directory -Path $LogsPath -Force
}

$Services = @(
    @{ Name = "health-common"; Port = $null; Priority = 1 },
    @{ Name = "health-gateway"; Port = 8080; Priority = 2 },
    @{ Name = "health-auth-service"; Port = 8081; Priority = 3 },
    @{ Name = "health-user-service"; Port = 8082; Priority = 3 },
    @{ Name = "health-data-service"; Port = 8083; Priority = 3 },
    @{ Name = "health-questionnaire-service"; Port = 8084; Priority = 3 },
    @{ Name = "health-management-service"; Port = 8086; Priority = 3 },
    @{ Name = "health-alert-service"; Port = 8087; Priority = 4 },
    @{ Name = "health-knowledge-service"; Port = 8088; Priority = 4 },
    @{ Name = "health-gamification-service"; Port = 8089; Priority = 4 }
)

function Start-Service {
    param(
        [string]$ServiceName,
        [int]$Port
    )
    
    if ($null -eq $Port) {
        Write-Host "跳过模块: $ServiceName (公共模块)" -ForegroundColor Gray
        return $true
    }
    
    # 检查端口是否已被占用
    $portInUse = netstat -ano | Select-String ":$Port " | Select-Object -First 1
    if ($portInUse) {
        Write-Host "⚠️  $ServiceName 已在端口 $Port 运行" -ForegroundColor Yellow
        return $true
    }
    
    $JarPath = Join-Path $ServicesPath "$ServiceName\target\$ServiceName.jar"
    
    if (-not (Test-Path $JarPath)) {
        Write-Host "❌ 未找到 JAR 文件: $JarPath" -ForegroundColor Red
        return $false
    }
    
    $LogFile = Join-Path $LogsPath "$ServiceName.log"
    
    Write-Host "🚀 启动 $ServiceName (端口: $Port)..." -ForegroundColor Cyan
    
    Start-Process -FilePath "java" `
        -ArgumentList "-jar", "-Xms256m", "-Xmx512m", $JarPath `
        -RedirectStandardOutput $LogFile `
        -RedirectStandardError "$LogFile.error" `
        -WindowStyle Hidden
    
    # 等待服务启动
    Start-Sleep -Seconds 5
    
    # 检查服务是否启动成功
    $maxRetries = 10
    $retryCount = 0
    
    while ($retryCount -lt $maxRetries) {
        try {
            $response = Invoke-WebRequest -Uri "http://localhost:$Port/actuator/health" -TimeoutSec 2 -ErrorAction SilentlyContinue
            if ($response.StatusCode -eq 200) {
                Write-Host "✅ $ServiceName 启动成功" -ForegroundColor Green
                return $true
            }
        }
        catch {
            # 继续等待
        }
        
        $retryCount++
        Start-Sleep -Seconds 2
    }
    
    Write-Host "❌ $ServiceName 启动失败 (超时)" -ForegroundColor Red
    return $false
}

# 按优先级启动服务
Write-Host "`n========== 启动微服务 ==========`n" -ForegroundColor Cyan

$ServicesByPriority = $Services | Group-Object Priority | Sort-Object Name

foreach ($group in $ServicesByPriority) {
    Write-Host "`n优先级 $($group.Name):" -ForegroundColor Yellow
    
    foreach ($service in $group.Group) {
        Start-Service -ServiceName $service.Name -Port $service.Port
    }
}

Write-Host "`n========== 服务启动完成 ==========`n" -ForegroundColor Green

# 显示服务状态
Write-Host "服务状态:" -ForegroundColor Cyan
netstat -ano | Select-String ":808[0-9] " | ForEach-Object {
    Write-Host $_.ToString()
}
