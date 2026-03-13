# 集成测试执行脚本
# 执行时间: 2026-03-01

$TestResults = @{
    Total = 0
    Passed = 0
    Failed = 0
    Skipped = 0
    Tests = @()
}

function Test-API {
    param(
        [string]$Name,
        [string]$Method,
        [string]$Url,
        [object]$Body = $null,
        [hashtable]$Headers = @{},
        [int]$ExpectedStatus = 200
    )
    
    $TestResults.Total++
    
    try {
        $params = @{
            Uri = $Url
            Method = $Method
            Headers = $Headers
            ContentType = "application/json"
            TimeoutSec = 10
        }
        
        if ($Body) {
            $params.Body = ($Body | ConvertTo-Json -Depth 10)
        }
        
        $response = Invoke-RestMethod @params
        
        $TestResults.Passed++
        $TestResults.Tests += @{
            Name = $Name
            Status = "✅ PASS"
            Url = $Url
            Method = $Method
        }
        
        Write-Host "✅ PASS: $Name" -ForegroundColor Green
        return $response
    }
    catch {
        $TestResults.Failed++
        $TestResults.Tests += @{
            Name = $Name
            Status = "❌ FAIL"
            Url = $Url
            Method = $Method
            Error = $_.Exception.Message
        }
        
        Write-Host "❌ FAIL: $Name - $($_.Exception.Message)" -ForegroundColor Red
        return $null
    }
}

function Write-TestReport {
    param([string]$OutputPath)
    
    $report = @"
# 集成测试报告

**执行时间**: $(Get-Date -Format "yyyy-MM-dd HH:mm:ss")
**总数**: $($TestResults.Total)
**通过**: $($TestResults.Passed)
**失败**: $($TestResults.Failed)
**跳过**: $($TestResults.Skipped)

## 测试结果

| 测试名称 | 状态 | 方法 | URL |
|---------|------|------|-----|
"@

    foreach ($test in $TestResults.Tests) {
        $report += "`n| $($test.Name) | $($test.Status) | $($test.Method) | $($test.Url) |"
    }
    
    $report | Out-File -FilePath $OutputPath -Encoding UTF8
    Write-Host "`n测试报告已保存到: $OutputPath" -ForegroundColor Cyan
}

# 测试用例
Write-Host "`n========== 开始集成测试 ==========`n" -ForegroundColor Cyan

# 阶段 1: 健康检查
Write-Host "阶段 1: 服务健康检查" -ForegroundColor Yellow
Test-API -Name "Gateway健康检查" -Method GET -Url "http://localhost:8080/actuator/health"
Test-API -Name "Auth服务健康检查" -Method GET -Url "http://localhost:8081/actuator/health"
Test-API -Name "AI服务健康检查" -Method GET -Url "http://localhost:8085/actuator/health"

# 阶段 2: 认证服务测试
Write-Host "`n阶段 2: 认证服务测试" -ForegroundColor Yellow
$registerBody = @{
    username = "testuser_$(Get-Random)"
    password = "Test@123456"
    email = "test$(Get-Random)@example.com"
    phone = "13800138000"
}
Test-API -Name "用户注册" -Method POST -Url "http://localhost:8081/api/auth/register" -Body $registerBody

# 生成报告
Write-TestReport -OutputPath "E:\appData\health-manager-system\test-results\test-report-$(Get-Date -Format 'yyyyMMdd-HHmmss').md"
