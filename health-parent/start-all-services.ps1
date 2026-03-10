# 启动所有后端服务
# 2026-03-11

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "启动健康管理系统后端服务" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 设置项目根目录
$projectRoot = "E:\appData\health-manager-system\health-parent"

# 服务列表（按启动顺序）
$services = @(
    @{ Name = "health-gateway"; Port = 8080; Description = "API网关" },
    @{ Name = "health-auth-service"; Port = 8081; Description = "认证服务" },
    @{ Name = "health-user-service"; Port = 8082; Description = "用户服务" },
    @{ Name = "health-data-service"; Port = 8083; Description = "数据服务" },
    @{ Name = "health-alert-service"; Port = 8084; Description = "告警服务" },
    @{ Name = "health-metadata-service"; Port = 8085; Description = "元数据服务" }
)

Write-Host "服务列表:" -ForegroundColor Yellow
foreach ($service in $services) {
    Write-Host "  - $($service.Name) ($($service.Description)) - 端口: $($service.Port)"
}
Write-Host ""

# 检查Maven
Write-Host "检查Maven..." -ForegroundColor Yellow
try {
    $mvnVersion = mvn -version 2>&1 | Select-String "Apache Maven"
    Write-Host "✅ Maven已安装" -ForegroundColor Green
} catch {
    Write-Host "❌ Maven未安装或未配置到PATH" -ForegroundColor Red
    exit 1
}
Write-Host ""

# 编译项目（如果需要）
Write-Host "检查项目编译状态..." -ForegroundColor Yellow
foreach ($service in $services) {
    $targetPath = Join-Path $projectRoot "$($service.Name)\target\$($service.Name)-0.0.1-SNAPSHOT.jar"
    if (-not (Test-Path $targetPath)) {
        Write-Host "⚠️  $($service.Name) 未编译，开始编译..." -ForegroundColor Yellow
        
        # 进入服务目录
        Push-Location (Join-Path $projectRoot $service.Name)
        
        # 编译（跳过测试）
        mvn clean package -DskipTests
        
        Pop-Location
        
        if (Test-Path $targetPath) {
            Write-Host "✅ $($service.Name) 编译成功" -ForegroundColor Green
        } else {
            Write-Host "❌ $($service.Name) 编译失败" -ForegroundColor Red
        }
    } else {
        Write-Host "✅ $($service.Name) 已编译" -ForegroundColor Green
    }
}
Write-Host ""

# 启动服务
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "开始启动服务..." -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$processes = @()

foreach ($service in $services) {
    $jarPath = Join-Path $projectRoot "$($service.Name)\target\$($service.Name)-0.0.1-SNAPSHOT.jar"
    
    if (Test-Path $jarPath) {
        Write-Host "启动 $($service.Name) ($($service.Description))..." -ForegroundColor Yellow
        
        # 启动Java进程
        $process = Start-Process -FilePath "java" `
            -ArgumentList "-jar", $jarPath, `
                          "--server.port=$($service.Port)", `
                          "--spring.profiles.active=dev" `
            -WindowStyle Hidden `
            -PassThru
        
        $processes += @{
            Service = $service.Name
            PID = $process.Id
            Port = $service.Port
        }
        
        Write-Host "✅ $($service.Name) 已启动 (PID: $($process.Id), 端口: $($service.Port))" -ForegroundColor Green
        
        # 等待3秒让服务启动
        Start-Sleep -Seconds 3
    } else {
        Write-Host "❌ $($service.Name) JAR文件不存在: $jarPath" -ForegroundColor Red
    }
    
    Write-Host ""
}

# 输出启动结果
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "启动完成！" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "运行中的服务:" -ForegroundColor Yellow
foreach ($proc in $processes) {
    Write-Host "  - $($proc.Service) (PID: $($proc.PID), 端口: $($proc.Port))" -ForegroundColor Green
}
Write-Host ""

Write-Host "服务地址:" -ForegroundColor Yellow
Write-Host "  - API网关: http://localhost:8080" -ForegroundColor Cyan
Write-Host "  - 认证服务: http://localhost:8081" -ForegroundColor Cyan
Write-Host "  - 用户服务: http://localhost:8082" -ForegroundColor Cyan
Write-Host "  - 数据服务: http://localhost:8083" -ForegroundColor Cyan
Write-Host "  - 告警服务: http://localhost:8084" -ForegroundColor Cyan
Write-Host "  - 元数据服务: http://localhost:8085" -ForegroundColor Cyan
Write-Host ""

Write-Host "Nacos控制台: http://localhost:8848/nacos (用户名: nacos, 密码: nacos)" -ForegroundColor Cyan
Write-Host ""

# 保存进程信息到文件
$processes | ConvertTo-Json | Out-File "$projectRoot\service-processes.json" -Encoding UTF8
Write-Host "进程信息已保存到: $projectRoot\service-processes.json" -ForegroundColor Green
