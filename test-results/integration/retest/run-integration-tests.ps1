# 健康管理系统集成测试脚本
# 执行时间: 2026-03-20 20:58

$TestResults = @{
    Total = 0
    Passed = 0
    Failed = 0
    Warnings = 0
    Details = @()
}

$BaseUrl = "http://localhost:8080"
$AuthUrl = "http://localhost:8081"
$HealthUrl = "http://localhost:8083"

# 测试用户凭证
$TestUser = @{
    username = "integration_test_$(Get-Date -Format 'HHmmss')"
    email = "test$(Get-Date -Format 'HHmmss')@example.com"
    password = "Test123456"
}

$Token = $null
$RefreshToken = $null

function Write-TestResult {
    param($TestName, $Status, $Message = "", $Data = $null)
    
    $TestResults.Total++
    
    $result = @{
        TestName = $TestName
        Status = $Status
        Message = $Message
        Timestamp = Get-Date -Format "yyyy-MM-dd HH:mm:ss"
        Data = $Data
    }
    
    $TestResults.Details += $result
    
    $statusIcon = switch ($Status) {
        "PASS" { $TestResults.Passed++; "✅" }
        "FAIL" { $TestResults.Failed++; "❌" }
        "WARN" { $TestResults.Warnings++; "⚠️" }
        default { "❓" }
    }
    
    Write-Host "$statusIcon [$Status] $TestName" -ForegroundColor $(switch ($Status) {
        "PASS" { "Green" }
        "FAIL" { "Red" }
        "WARN" { "Yellow" }
        default { "White" }
    })
    
    if ($Message) {
        Write-Host "   $Message" -ForegroundColor Gray
    }
}

function Test-ApiEndpoint {
    param(
        $Method,
        $Url,
        $Headers = @{},
        $Body = $null,
        $ExpectedStatus = 200
    )
    
    try {
        $params = @{
            Uri = $Url
            Method = $Method
            Headers = $Headers
            UseBasicParsing = $true
            ErrorAction = "Stop"
        }
        
        if ($Body) {
            $params.Body = ($Body | ConvertTo-Json -Compress)
            if (-not $Headers.ContainsKey("Content-Type")) {
                $params.Headers["Content-Type"] = "application/json"
            }
        }
        
        $response = Invoke-RestMethod @params
        
        return @{
            Success = $true
            Response = $response
            StatusCode = 200
        }
    }
    catch {
        $statusCode = $_.Exception.Response.StatusCode.value__
        return @{
            Success = $false
            Error = $_.Exception.Message
            StatusCode = $statusCode
        }
    }
}

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "  健康管理系统 - 集成测试" -ForegroundColor Cyan
Write-Host "  $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

# ==================== 阶段1: 认证测试 ====================
Write-Host "`n[阶段1] 认证服务测试" -ForegroundColor Yellow

# 1.1 用户注册
Write-Host "`n测试 1.1: 用户注册" -ForegroundColor White
$result = Test-ApiEndpoint -Method Post -Url "$AuthUrl/auth/register" -Body $TestUser
if ($result.Success -and $result.Response.code -eq 200) {
    $Token = $result.Response.data.accessToken
    $RefreshToken = $result.Response.data.refreshToken
    Write-TestResult "用户注册" "PASS" "用户ID: $($result.Response.data.userId)"
} else {
    Write-TestResult "用户注册" "FAIL" $result.Error
}

# 1.2 用户登录
Write-Host "`n测试 1.2: 用户登录" -ForegroundColor White
$loginBody = @{
    username = $TestUser.username
    password = $TestUser.password
}
$result = Test-ApiEndpoint -Method Post -Url "$AuthUrl/auth/login" -Body $loginBody
if ($result.Success -and $result.Response.code -eq 200) {
    $Token = $result.Response.data.accessToken
    $RefreshToken = $result.Response.data.refreshToken
    Write-TestResult "用户登录" "PASS" "Token获取成功"
} else {
    Write-TestResult "用户登录" "FAIL" $result.Error
}

# 1.3 Token刷新
if ($RefreshToken) {
    Write-Host "`n测试 1.3: Token刷新" -ForegroundColor White
    $refreshBody = @{ refreshToken = $RefreshToken }
    $result = Test-ApiEndpoint -Method Post -Url "$AuthUrl/auth/refresh" -Body $refreshBody
    if ($result.Success) {
        $Token = $result.Response.data.accessToken
        Write-TestResult "Token刷新" "PASS" "新Token获取成功"
    } else {
        Write-TestResult "Token刷新" "FAIL" $result.Error
    }
}

# ==================== 阶段2: API集成测试 ====================
Write-Host "`n[阶段2] API集成测试" -ForegroundColor Yellow

if ($Token) {
    $AuthHeaders = @{
        "Authorization" = "Bearer $Token"
        "Content-Type" = "application/json"
    }
    
    # 2.1 测试疾病类型接口
    Write-Host "`n测试 2.1: 疾病类型列表" -ForegroundColor White
    $result = Test-ApiEndpoint -Method Get -Url "$HealthUrl/api/health/diseases" -Headers $AuthHeaders
    if ($result.Success) {
        $diseaseCount = if ($result.Response.data) { $result.Response.data.Count } else { 0 }
        Write-TestResult "疾病类型列表" "PASS" "获取到 $diseaseCount 种疾病"
    } else {
        Write-TestResult "疾病类型列表" "FAIL" "状态码: $($result.StatusCode)"
    }
    
    # 2.2 测试健康记录接口
    Write-Host "`n测试 2.2: 健康记录列表" -ForegroundColor White
    $result = Test-ApiEndpoint -Method Get -Url "$HealthUrl/api/health/records" -Headers $AuthHeaders
    if ($result.Success) {
        Write-TestResult "健康记录列表" "PASS"
    } else {
        if ($result.StatusCode -eq 401) {
            Write-TestResult "健康记录列表" "WARN" "需要特殊授权"
        } else {
            Write-TestResult "健康记录列表" "FAIL" "状态码: $($result.StatusCode)"
        }
    }
    
    # 2.3 测试问卷模板接口
    Write-Host "`n测试 2.3: 问卷模板列表" -ForegroundColor White
    $result = Test-ApiEndpoint -Method Get -Url "$BaseUrl/api/questionnaire/templates" -Headers $AuthHeaders
    if ($result.Success) {
        Write-TestResult "问卷模板列表" "PASS"
    } else {
        if ($result.StatusCode -eq 401) {
            Write-TestResult "问卷模板列表" "WARN" "需要特殊授权"
        } else {
            Write-TestResult "问卷模板列表" "FAIL" "状态码: $($result.StatusCode)"
        }
    }
    
    # 2.4 测试用户信息接口
    Write-Host "`n测试 2.4: 用户信息获取" -ForegroundColor White
    $result = Test-ApiEndpoint -Method Get -Url "$BaseUrl/api/user/profile" -Headers $AuthHeaders
    if ($result.Success) {
        Write-TestResult "用户信息获取" "PASS"
    } else {
        Write-TestResult "用户信息获取" "FAIL" "状态码: $($result.StatusCode)"
    }
    
    # 2.5 测试专病管理接口（13种专病）
    $chronicDiseases = @(
        "高血压", "糖尿病", "冠心病", "慢阻肺", "慢性肾病",
        "脑卒中", "肿瘤", "精神障碍", "结核病", "肝炎",
        "艾滋病", "血吸虫病", "包虫病"
    )
    
    Write-Host "`n测试 2.5: 专病管理接口" -ForegroundColor White
    foreach ($disease in $chronicDiseases) {
        # 测试专病患者列表
        $result = Test-ApiEndpoint -Method Get -Url "$BaseUrl/api/chronic-disease/patients?type=$disease" -Headers $AuthHeaders
        if ($result.Success) {
            Write-TestResult "$disease - 患者列表" "PASS"
        } else {
            if ($result.StatusCode -eq 401) {
                Write-TestResult "$disease - 患者列表" "WARN" "需要授权"
            } elseif ($result.StatusCode -eq 404) {
                Write-TestResult "$disease - 患者列表" "WARN" "接口不存在"
            } else {
                Write-TestResult "$disease - 患者列表" "FAIL" "状态码: $($result.StatusCode)"
            }
        }
    }
} else {
    Write-Host "`n⚠️  跳过API测试 - 未获取到Token" -ForegroundColor Yellow
}

# ==================== 阶段3: 前端组件测试 ====================
Write-Host "`n[阶段3] 前端组件验证" -ForegroundColor Yellow

# 检查前端服务
$frontendRunning = $false
try {
    $response = Invoke-WebRequest -Uri "http://localhost:5173" -UseBasicParsing -TimeoutSec 5 -ErrorAction Stop
    $frontendRunning = $response.StatusCode -eq 200
} catch {}

if ($frontendRunning) {
    Write-TestResult "前端服务状态" "PASS" "运行在 http://localhost:5173"
    
    # 统计组件数量
    $componentPath = "E:\appData\health-manager-system\frontend\web-admin\src\components"
    if (Test-Path $componentPath) {
        $components = Get-ChildItem -Path $componentPath -Recurse -Filter "*.vue"
        Write-TestResult "前端组件数量" "PASS" "共 $($components.Count) 个组件"
    }
} else {
    Write-TestResult "前端服务状态" "WARN" "未运行"
}

# ==================== 阶段4: 服务健康检查 ====================
Write-Host "`n[阶段4] 服务健康检查" -ForegroundColor Yellow

$services = @(
    @{ Name = "认证服务"; Port = 8081 },
    @{ Name = "网关服务"; Port = 8080 },
    @{ Name = "健康服务"; Port = 8083 },
    @{ Name = "用户服务"; Port = 8082 },
    @{ Name = "问卷服务"; Port = 8084 }
)

foreach ($service in $services) {
    try {
        $response = Invoke-WebRequest -Uri "http://localhost:$($service.Port)/actuator/health" -UseBasicParsing -TimeoutSec 5 -ErrorAction Stop
        if ($response.StatusCode -eq 200) {
            Write-TestResult "$($service.Name)健康检查" "PASS" "端口 $($service.Port)"
        } else {
            Write-TestResult "$($service.Name)健康检查" "WARN" "返回状态码: $($response.StatusCode)"
        }
    } catch {
        Write-TestResult "$($service.Name)健康检查" "FAIL" "无法连接"
    }
}

# ==================== 生成测试报告 ====================
Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "  测试执行完成" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

Write-Host "`n测试统计:" -ForegroundColor White
Write-Host "  总计: $($TestResults.Total)" -ForegroundColor White
Write-Host "  ✅ 通过: $($TestResults.Passed)" -ForegroundColor Green
Write-Host "  ❌ 失败: $($TestResults.Failed)" -ForegroundColor Red
Write-Host "  ⚠️  警告: $($TestResults.Warnings)" -ForegroundColor Yellow

$passRate = if ($TestResults.Total -gt 0) { [math]::Round(($TestResults.Passed / $TestResults.Total) * 100, 2) } else { 0 }
Write-Host "`n通过率: $passRate%" -ForegroundColor $(if ($passRate -ge 90) { "Green" } elseif ($passRate -ge 70) { "Yellow" } else { "Red" })

# 保存详细报告
$reportPath = "E:\appData\health-manager-system\test-results\integration\retest\test-report-$(Get-Date -Format 'yyyyMMdd-HHmmss').json"
$TestResults | ConvertTo-Json -Depth 10 | Out-File -FilePath $reportPath -Encoding UTF8
Write-Host "`n详细报告已保存到: $reportPath" -ForegroundColor Gray
