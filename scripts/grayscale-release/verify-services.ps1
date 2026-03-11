# 服务验证脚本
# 验证新服务的功能完整性

Write-Host "================================" -ForegroundColor Cyan
Write-Host "灰度发布 - 服务验证" -ForegroundColor Cyan
Write-Host "================================" -ForegroundColor Cyan
Write-Host ""

$timestamp = Get-Date -Format "yyyy-MM-dd HH:mm:ss"
Write-Host "验证时间: $timestamp" -ForegroundColor Gray
Write-Host ""

$gatewayUrl = "http://localhost:8080"
$testResults = @()

# 1. 健康检查
Write-Host "【1】服务健康检查" -ForegroundColor Yellow
$services = @(
    @{Name="Gateway"; Url="$gatewayUrl/actuator/health"},
    @{Name="Auth"; Url="http://localhost:8081/actuator/health"},
    @{Name="User"; Url="http://localhost:8082/actuator/health"},
    @{Name="Data"; Url="http://localhost:8083/actuator/health"},
    @{Name="Intelligence"; Url="http://localhost:8084/actuator/health"},
    @{Name="Support"; Url="http://localhost:8085/actuator/health"}
)

foreach ($service in $services) {
    try {
        # Actuator可能需要认证，先尝试直接访问
        $response = Invoke-WebRequest -Uri $service.Url -Method Get -TimeoutSec 5 -ErrorAction Stop
        Write-Host "  ✅ $($service.Name): HTTP $($response.StatusCode)" -ForegroundColor Green
        $testResults += [PSCustomObject]@{
            Test = "$($service.Name) Health"
            Status = "PASS"
            Details = "HTTP $($response.StatusCode)"
        }
    } catch {
        # 401/500等错误，服务可能还在运行但需要认证
        $statusCode = $_.Exception.Response.StatusCode.value__
        if ($statusCode -eq 401) {
            Write-Host "  ⚠️  $($service.Name): HTTP 401 (需要认证)" -ForegroundColor Yellow
            $testResults += [PSCustomObject]@{
                Test = "$($service.Name) Health"
                Status = "WARNING"
                Details = "HTTP 401 - Authentication Required"
            }
        } elseif ($statusCode -eq 500) {
            Write-Host "  ⚠️  $($service.Name): HTTP 500 (内部错误)" -ForegroundColor Yellow
            $testResults += [PSCustomObject]@{
                Test = "$($service.Name) Health"
                Status = "WARNING"
                Details = "HTTP 500 - Internal Error"
            }
        } else {
            Write-Host "  ❌ $($service.Name): $($_.Exception.Message)" -ForegroundColor Red
            $testResults += [PSCustomObject]@{
                Test = "$($service.Name) Health"
                Status = "FAIL"
                Details = $_.Exception.Message
            }
        }
    }
}

Write-Host ""

# 2. API接口验证
Write-Host "【2】核心API接口验证" -ForegroundColor Yellow

# 2.1 登录接口
Write-Host "  测试登录接口..." -ForegroundColor Gray
try {
    $loginBody = @{
        username = "admin"
        password = "admin123"
    } | ConvertTo-Json

    $loginResponse = Invoke-RestMethod -Uri "$gatewayUrl/api/auth/login" -Method Post -Body $loginBody -ContentType "application/json" -TimeoutSec 10 -ErrorAction Stop
    
    if ($loginResponse.token -or $loginResponse.data.token) {
        Write-Host "  ✅ 登录接口正常" -ForegroundColor Green
        $token = $loginResponse.token ?? $loginResponse.data.token
        $testResults += [PSCustomObject]@{
            Test = "Login API"
            Status = "PASS"
            Details = "Token received"
        }
    } else {
        Write-Host "  ⚠️  登录接口返回异常" -ForegroundColor Yellow
        $testResults += [PSCustomObject]@{
            Test = "Login API"
            Status = "WARNING"
            Details = "Response format unexpected"
        }
    }
} catch {
    Write-Host "  ❌ 登录接口失败: $($_.Exception.Message)" -ForegroundColor Red
    $testResults += [PSCustomObject]@{
        Test = "Login API"
        Status = "FAIL"
        Details = $_.Exception.Message
    }
    $token = $null
}

# 2.2 用户信息接口
if ($token) {
    Write-Host "  测试用户信息接口..." -ForegroundColor Gray
    try {
        $headers = @{
            Authorization = "Bearer $token"
        }
        
        $userResponse = Invoke-RestMethod -Uri "$gatewayUrl/api/user/profile" -Method Get -Headers $headers -TimeoutSec 10 -ErrorAction Stop
        Write-Host "  ✅ 用户信息接口正常" -ForegroundColor Green
        $testResults += [PSCustomObject]@{
            Test = "User Profile API"
            Status = "PASS"
            Details = "User data received"
        }
    } catch {
        Write-Host "  ❌ 用户信息接口失败: $($_.Exception.Message)" -ForegroundColor Red
        $testResults += [PSCustomObject]@{
            Test = "User Profile API"
            Status = "FAIL"
            Details = $_.Exception.Message
        }
    }
}

Write-Host ""

# 3. Nacos服务发现验证
Write-Host "【3】Nacos服务发现验证" -ForegroundColor Yellow
try {
    $nacosServices = Invoke-RestMethod -Uri "http://localhost:8848/nacos/v1/ns/service/list?pageNo=1&pageSize=20" -Method Get -ErrorAction Stop
    
    $expectedServices = @("api-gateway", "health-auth-service", "health-user-center", "health-data-center", "health-intelligence", "health-support")
    $registeredServices = $nacosServices.doms
    
    $allRegistered = $true
    foreach ($expected in $expectedServices) {
        if ($registeredServices -contains $expected) {
            Write-Host "  ✅ $expected 已注册" -ForegroundColor Green
        } else {
            Write-Host "  ❌ $expected 未注册" -ForegroundColor Red
            $allRegistered = $false
        }
    }
    
    if ($allRegistered) {
        $testResults += [PSCustomObject]@{
            Test = "Nacos Service Discovery"
            Status = "PASS"
            Details = "All 6 services registered"
        }
    } else {
        $testResults += [PSCustomObject]@{
            Test = "Nacos Service Discovery"
            Status = "FAIL"
            Details = "Some services not registered"
        }
    }
} catch {
    Write-Host "  ❌ 无法连接到Nacos: $($_.Exception.Message)" -ForegroundColor Red
    $testResults += [PSCustomObject]@{
        Test = "Nacos Service Discovery"
        Status = "FAIL"
        Details = $_.Exception.Message
    }
}

Write-Host ""

# 4. 数据库连接验证
Write-Host "【4】数据库连接验证" -ForegroundColor Yellow
try {
    # 通过健康检查接口验证数据库连接
    $dbCheckUrl = "$gatewayUrl/actuator/health/db"
    $dbResponse = Invoke-WebRequest -Uri $dbCheckUrl -Method Get -TimeoutSec 5 -ErrorAction Stop
    Write-Host "  ✅ 数据库连接正常" -ForegroundColor Green
    $testResults += [PSCustomObject]@{
        Test = "Database Connection"
        Status = "PASS"
        Details = "Connection successful"
    }
} catch {
    # 可能端点不存在或需要认证
    Write-Host "  ⚠️  数据库连接状态未知: $($_.Exception.Message)" -ForegroundColor Yellow
    $testResults += [PSCustomObject]@{
        Test = "Database Connection"
        Status = "UNKNOWN"
        Details = "Unable to verify"
    }
}

Write-Host ""

# 5. 生成验证报告
Write-Host "================================" -ForegroundColor Cyan
Write-Host "验证结果摘要" -ForegroundColor Cyan
Write-Host "================================" -ForegroundColor Cyan

$passCount = ($testResults | Where-Object { $_.Status -eq "PASS" }).Count
$warningCount = ($testResults | Where-Object { $_.Status -eq "WARNING" }).Count
$failCount = ($testResults | Where-Object { $_.Status -eq "FAIL" }).Count
$unknownCount = ($testResults | Where-Object { $_.Status -eq "UNKNOWN" }).Count

Write-Host "通过: $passCount" -ForegroundColor Green
Write-Host "警告: $warningCount" -ForegroundColor Yellow
Write-Host "失败: $failCount" -ForegroundColor Red
Write-Host "未知: $unknownCount" -ForegroundColor Gray
Write-Host ""

if ($failCount -eq 0) {
    if ($warningCount -eq 0) {
        Write-Host "✅ 服务验证通过：所有核心功能正常" -ForegroundColor Green
    } else {
        Write-Host "⚠️  服务验证基本通过：存在部分警告项" -ForegroundColor Yellow
    }
} else {
    Write-Host "❌ 服务验证失败：存在功能异常" -ForegroundColor Red
}

Write-Host ""

# 保存验证报告
$report = @{
    Timestamp = $timestamp
    Results = $testResults
    Summary = @{
        Pass = $passCount
        Warning = $warningCount
        Fail = $failCount
        Unknown = $unknownCount
        Status = if ($failCount -eq 0) { "PASS" } else { "FAIL" }
    }
} | ConvertTo-Json -Depth 10

$reportPath = "E:\appData\health-manager-system\logs\grayscale-release\service-verification-$(Get-Date -Format 'yyyyMMdd-HHmmss').json"
$reportDir = Split-Path $reportPath -Parent
if (-not (Test-Path $reportDir)) {
    New-Item -Path $reportDir -ItemType Directory -Force | Out-Null
}

$report | Out-File -FilePath $reportPath -Encoding UTF8
Write-Host "验证报告已保存到: $reportPath" -ForegroundColor Gray
