# 集成测试修复验证脚本
# 用于验证P0和P1问题的修复效果

$baseUrl = "http://localhost:8080"
$authUrl = "http://localhost:8081"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "集成测试修复验证" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 测试计数器
$passed = 0
$failed = 0
$total = 0

# 测试函数
function Test-Api {
    param(
        [string]$Name,
        [string]$Url,
        [string]$Token,
        [int]$ExpectedCode = 200
    )
    
    $total++
    Write-Host "测试 $total : $Name" -NoNewline
    
    try {
        $headers = @{}
        if ($Token) {
            $headers["Authorization"] = "Bearer $Token"
        }
        
        $response = Invoke-WebRequest -Uri $Url -Method Get -Headers $headers -ErrorAction Stop
        $code = $response.StatusCode
        
        if ($code -eq $ExpectedCode) {
            Write-Host " ✅ PASS (HTTP $code)" -ForegroundColor Green
            $script:passed++
            return $true
        } else {
            Write-Host " ❌ FAIL (Expected: $ExpectedCode, Got: $code)" -ForegroundColor Red
            $script:failed++
            return $false
        }
    } catch {
        $errorCode = $_.Exception.Response.StatusCode.value__
        if ($errorCode -eq $ExpectedCode) {
            Write-Host " ✅ PASS (HTTP $errorCode)" -ForegroundColor Green
            $script:passed++
            return $true
        } else {
            Write-Host " ❌ FAIL (HTTP $errorCode)" -ForegroundColor Red
            Write-Host "   Error: $($_.Exception.Message)" -ForegroundColor Gray
            $script:failed++
            return $false
        }
    }
}

Write-Host "阶段1: 获取认证Token" -ForegroundColor Yellow
Write-Host "----------------------------------------"

# 测试登录
$loginBody = @{
    username = "testuser_205756"
    password = "Test123456"
} | ConvertTo-Json

try {
    $loginResponse = Invoke-WebRequest -Uri "$authUrl/auth/login" -Method Post -Body $loginBody -ContentType "application/json" -ErrorAction Stop
    $loginData = $loginResponse.Content | ConvertFrom-Json
    $token = $loginData.data.accessToken
    Write-Host "✅ 登录成功，获取Token" -ForegroundColor Green
    Write-Host ""
} catch {
    Write-Host "❌ 登录失败: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "   使用空Token继续测试..." -ForegroundColor Yellow
    $token = $null
    Write-Host ""
}

Write-Host "阶段2: P0问题验证 - API网关用户接口" -ForegroundColor Yellow
Write-Host "----------------------------------------"

Test-Api -Name "用户资料接口 (P0)" -Url "$baseUrl/api/user/profile" -Token $token

Write-Host ""

Write-Host "阶段3: P1问题验证 - 数据中心接口" -ForegroundColor Yellow
Write-Host "----------------------------------------"

Test-Api -Name "疾病类型接口" -Url "$baseUrl/api/health/diseases" -Token $token
Test-Api -Name "健康记录接口" -Url "$baseUrl/api/health/records" -Token $token

Write-Host ""

Write-Host "阶段4: 其他接口验证" -ForegroundColor Yellow
Write-Host "----------------------------------------"

Test-Api -Name "慢病管理接口" -Url "$baseUrl/api/management/chronic/search?page=0&size=1" -Token $token
Test-Api -Name "随访管理接口" -Url "$baseUrl/api/management/follow-ups" -Token $token
Test-Api -Name "仪表盘接口" -Url "$baseUrl/api/dashboard" -Token $token

Write-Host ""

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "测试结果汇总" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "总测试数: $total" -ForegroundColor White
Write-Host "通过: $passed" -ForegroundColor Green
Write-Host "失败: $failed" -ForegroundColor Red
Write-Host "通过率: $([math]::Round(($passed / $total) * 100, 2))%" -ForegroundColor $(if ($passed -eq $total) { "Green" } else { "Yellow" })
Write-Host ""

if ($passed -eq $total) {
    Write-Host "🎉 所有测试通过！修复成功！" -ForegroundColor Green
} else {
    Write-Host "⚠️ 部分测试失败，请检查：" -ForegroundColor Yellow
    Write-Host "  1. 服务是否已重启（health-user-center, health-data-center）" -ForegroundColor Yellow
    Write-Host "  2. 数据库连接是否正常" -ForegroundColor Yellow
    Write-Host "  3. Nacos注册中心是否可用" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "详细修复报告: E:\appData\health-manager-system\test-results\integration\fix\FIX-REPORT.md" -ForegroundColor Cyan
