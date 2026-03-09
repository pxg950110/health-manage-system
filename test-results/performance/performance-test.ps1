# 性能测试脚本 - 健康管理系统
# 测试关键接口的并发性能

param(
    [int]$ConcurrentUsers = 100,
    [int]$DurationSeconds = 60,
    [string]$BaseUrl = "http://localhost:8080",
    [string]$TestUser = "testuser",
    [string]$TestPassword = "password123"
)

$ErrorActionPreference = "Continue"
$ResultsDir = "E:\appData\health-manager-system\test-results\performance"
$Timestamp = Get-Date -Format "yyyyMMdd_HHmmss"

# 测试结果收集
$script:Results = [System.Collections.Concurrent.ConcurrentBag[object]]::new()
$script:ErrorCount = 0
$script:SuccessCount = 0

function Write-Log {
    param([string]$Message)
    $time = Get-Date -Format "HH:mm:ss"
    Write-Host "[$time] $Message"
}

function Test-Endpoint {
    param(
        [string]$Url,
        [string]$Method = "GET",
        [string]$Body = $null,
        [string]$Token = $null,
        [string]$EndpointName
    )
    
    $stopwatch = [System.Diagnostics.Stopwatch]::StartNew()
    $success = $false
    $statusCode = 0
    $errorMessage = ""
    
    try {
        $headers = @{
            "Content-Type" = "application/json"
        }
        if ($Token) {
            $headers["Authorization"] = "Bearer $Token"
        }
        
        $params = @{
            Uri = $Url
            Method = $Method
            Headers = $headers
            TimeoutSec = 30
            UseBasicParsing = $true
        }
        
        if ($Body) {
            $params["Body"] = $Body
        }
        
        $response = Invoke-WebRequest @params
        $statusCode = [int]$response.StatusCode
        $success = $statusCode -ge 200 -and $statusCode -lt 400
        
        if ($success) {
            [System.Threading.Interlocked]::Increment([ref]$script:SuccessCount)
        }
    }
    catch {
        $errorMessage = $_.Exception.Message
        if ($_.Exception.Response) {
            $statusCode = [int]$_.Exception.Response.StatusCode
        }
        [System.Threading.Interlocked]::Increment([ref]$script:ErrorCount)
    }
    
    $stopwatch.Stop()
    
    return @{
        Endpoint = $EndpointName
        ResponseTimeMs = $stopwatch.ElapsedMilliseconds
        StatusCode = $statusCode
        Success = $success
        Error = $errorMessage
        Timestamp = Get-Date -Format "o"
    }
}

function Get-AuthToken {
    param([string]$BaseUrl, [string]$Username, [string]$Password)
    
    Write-Log "Attempting to get auth token..."
    
    # 尝试不同的登录端点
    $loginEndpoints = @(
        "$BaseUrl/api/auth/login",
        "$BaseUrl/api/login",
        "$BaseUrl/auth/login",
        "$BaseUrl/login"
    )
    
    foreach ($endpoint in $loginEndpoints) {
        try {
            $body = @{
                username = $Username
                password = $Password
            } | ConvertTo-Json -Compress
            
            $response = Invoke-WebRequest -Uri $endpoint -Method POST -Body $body -ContentType "application/json" -TimeoutSec 10 -UseBasicParsing
            
            if ($response.StatusCode -eq 200) {
                $content = $response.Content | ConvertFrom-Json
                $token = $content.token ?? $content.access_token ?? $content.accessToken ?? $content.data?.token
                if ($token) {
                    Write-Log "Successfully authenticated via $endpoint"
                    return $token
                }
            }
        }
        catch {
            # 继续尝试下一个端点
        }
    }
    
    Write-Log "Warning: Could not obtain auth token, proceeding without authentication"
    return $null
}

function Invoke-ConcurrentTest {
    param(
        [string]$BaseUrl,
        [string]$Token,
        [int]$Users,
        [int]$DurationSec
    )
    
    Write-Log "Starting concurrent test with $Users users for $DurationSec seconds"
    
    $endpoints = @(
        @{ Name = "GET /api/user/profile"; Url = "$BaseUrl/api/user/profile"; Method = "GET" },
        @{ Name = "GET /api/health/records"; Url = "$BaseUrl/api/health/records"; Method = "GET" }
    )
    
    $runspacePool = [runspacefactory]::CreateRunspacePool(1, $Users)
    $runspacePool.Open()
    
    $jobs = @()
    $endTime = (Get-Date).AddSeconds($DurationSec)
    
    for ($i = 0; $i -lt $Users; $i++) {
        $powershell = [powershell]::Create()
        $powershell.RunspacePool = $runspacePool
        
        $script = {
            param($Endpoints, $Token, $EndTime, $UserId)
            $localResults = @()
            
            while ((Get-Date) -lt $EndTime) {
                foreach ($ep in $Endpoints) {
                    $stopwatch = [System.Diagnostics.Stopwatch]::StartNew()
                    $success = $false
                    $statusCode = 0
                    
                    try {
                        $headers = @{ "Content-Type" = "application/json" }
                        if ($Token) { $headers["Authorization"] = "Bearer $Token" }
                        
                        $response = Invoke-WebRequest -Uri $ep.Url -Method $ep.Method -Headers $headers -TimeoutSec 30 -UseBasicParsing
                        $statusCode = [int]$response.StatusCode
                        $success = $statusCode -ge 200 -and $statusCode -lt 400
                    }
                    catch {
                        if ($_.Exception.Response) {
                            $statusCode = [int]$_.Exception.Response.StatusCode
                        }
                    }
                    
                    $stopwatch.Stop()
                    
                    $localResults += @{
                        Endpoint = $ep.Name
                        ResponseTimeMs = $stopwatch.ElapsedMilliseconds
                        StatusCode = $statusCode
                        Success = $success
                        UserId = $UserId
                    }
                    
                    Start-Sleep -Milliseconds (Get-Random -Minimum 100 -Maximum 500)
                }
            }
            
            return $localResults
        }
        
        $powershell.AddScript($script).AddArgument($endpoints).AddArgument($Token).AddArgument($endTime).AddArgument($i) | Out-Null
        $jobs += @{ PowerShell = $powershell; Handle = $powershell.BeginInvoke() }
    }
    
    Write-Log "Waiting for all users to complete..."
    
    $allResults = @()
    foreach ($job in $jobs) {
        $results = $job.PowerShell.EndInvoke($job.Handle)
        if ($results) {
            $allResults += $results
        }
        $job.PowerShell.Dispose()
    }
    
    $runspacePool.Close()
    $runspacePool.Dispose()
    
    return $allResults
}

function Invoke-BaselineTest {
    param([string]$BaseUrl, [string]$Token)
    
    Write-Log "Running baseline tests..."
    
    $endpoints = @(
        @{ Name = "GET /api/user/profile"; Url = "$BaseUrl/api/user/profile"; Method = "GET" },
        @{ Name = "GET /api/health/records"; Url = "$BaseUrl/api/health/records"; Method = "GET" },
        @{ Name = "POST /api/health/records"; Url = "$BaseUrl/api/health/records"; Method = "POST"; Body = '{"type":"blood_pressure","value":"120/80"}' },
        @{ Name = "GET /api/approval/pending"; Url = "$BaseUrl/api/approval/pending"; Method = "GET" }
    )
    
    $baselineResults = @()
    $iterations = 10
    
    foreach ($ep in $endpoints) {
        Write-Log "Testing $($ep.Name)..."
        $times = @()
        $successes = 0
        
        for ($i = 0; $i -lt $iterations; $i++) {
            $result = Test-Endpoint -Url $ep.Url -Method $ep.Method -Body $ep.Body -Token $Token -EndpointName $ep.Name
            $times += $result.ResponseTimeMs
            if ($result.Success) { $successes++ }
            Start-Sleep -Milliseconds 100
        }
        
        $baselineResults += @{
            Endpoint = $ep.Name
            AvgResponseTimeMs = [math]::Round(($times | Measure-Object -Average).Average, 2)
            MinResponseTimeMs = ($times | Measure-Object -Minimum).Minimum
            MaxResponseTimeMs = ($times | Measure-Object -Maximum).Maximum
            P95ResponseTimeMs = [math]::Round(($times | Sort-Object | Select-Object -Skip ([int]($times.Count * 0.85))) | Measure-Object -Average).Average, 2)
            SuccessRate = [math]::Round(($successes / $iterations) * 100, 2)
        }
    }
    
    return $baselineResults
}

function Export-Results {
    param($BaselineResults, $ConcurrentResults, $OutputDir)
    
    # 生成CSV
    $csvPath = "$OutputDir\performance-data-$Timestamp.csv"
    $csvData = @()
    
    # 基准测试结果
    foreach ($r in $BaselineResults) {
        $csvData += [PSCustomObject]@{
            TestType = "Baseline"
            Endpoint = $r.Endpoint
            ConcurrentUsers = 1
            AvgResponseTimeMs = $r.AvgResponseTimeMs
            MinResponseTimeMs = $r.MinResponseTimeMs
            MaxResponseTimeMs = $r.MaxResponseTimeMs
            P95ResponseTimeMs = $r.P95ResponseTimeMs
            SuccessRate = $r.SuccessRate
            ThroughputRPS = [math]::Round(1000 / $r.AvgResponseTimeMs, 2)
        }
    }
    
    # 并发测试结果
    if ($ConcurrentResults) {
        $grouped = $ConcurrentResults | Group-Object Endpoint
        foreach ($group in $grouped) {
            $times = $group.Group.ResponseTimeMs
            $successes = ($group.Group | Where-Object { $_.Success }).Count
            $total = $group.Count
            
            $csvData += [PSCustomObject]@{
                TestType = "Concurrent"
                Endpoint = $group.Name
                ConcurrentUsers = $ConcurrentUsers
                AvgResponseTimeMs = [math]::Round(($times | Measure-Object -Average).Average, 2)
                MinResponseTimeMs = ($times | Measure-Object -Minimum).Minimum
                MaxResponseTimeMs = ($times | Measure-Object -Maximum).Maximum
                P95ResponseTimeMs = [math]::Round(($times | Sort-Object | Select-Object -Skip ([int]($times.Count * 0.85))) | Measure-Object -Average).Average, 2)
                SuccessRate = [math]::Round(($successes / $total) * 100, 2)
                ThroughputRPS = [math]::Round($total / $DurationSeconds, 2)
            }
        }
    }
    
    $csvData | Export-Csv -Path $csvPath -NoTypeInformation -Encoding UTF8
    Write-Log "CSV results saved to: $csvPath"
    
    return $csvData
}

function New-PerformanceReport {
    param($BaselineResults, $ConcurrentResults, $CsvData, $OutputDir)
    
    $reportPath = "$OutputDir\PERFORMANCE_TEST_REPORT.md"
    
    $report = @"
# 性能测试报告

## 测试概述

- **测试时间**: $(Get-Date -Format "yyyy-MM-dd HH:mm:ss")
- **测试环境**: Windows Server
- **基础URL**: $BaseUrl
- **并发用户数**: $ConcurrentUsers
- **测试持续时间**: $DurationSeconds 秒

## 服务状态

| 服务 | 端口 | 状态 |
|------|------|------|
| Gateway | 8080 | $(if((netstat -ano | Select-String ":8080.*LISTEN")){"✅ 运行中"}else{"❌ 未运行"}) |
| Auth | 8081 | $(if((netstat -ano | Select-String ":8081.*LISTEN")){"✅ 运行中"}else{"❌ 未运行"}) |
| User | 8082 | $(if((netstat -ano | Select-String ":8082.*LISTEN")){"✅ 运行中"}else{"❌ 未运行"}) |
| Health Data | 8083 | $(if((netstat -ano | Select-String ":8083.*LISTEN")){"✅ 运行中"}else{"❌ 未运行"}) |

## 测试场景

### 场景1: 基准测试

单用户顺序请求，测试每个接口的基准响应时间。

| 接口 | 平均响应时间(ms) | 最小(ms) | 最大(ms) | P95(ms) | 成功率 |
|------|------------------|----------|----------|---------|--------|
$(foreach ($r in $BaselineResults) {
    "| $($r.Endpoint) | $($r.AvgResponseTimeMs) | $($r.MinResponseTimeMs) | $($r.MaxResponseTimeMs) | $($r.P95ResponseTimeMs) | $($r.SuccessRate)% |"
})

### 场景2: 并发测试

**并发用户数**: $ConcurrentUsers  
**持续时间**: $DurationSeconds 秒

| 接口 | 平均响应时间(ms) | 最小(ms) | 最大(ms) | P95(ms) | 成功率 | 吞吐量(RPS) |
|------|------------------|----------|----------|---------|--------|-------------|
$(foreach ($row in ($CsvData | Where-Object { $_.TestType -eq "Concurrent" })) {
    "| $($row.Endpoint) | $($row.AvgResponseTimeMs) | $($row.MinResponseTimeMs) | $($row.MaxResponseTimeMs) | $($row.P95ResponseTimeMs) | $($row.SuccessRate)% | $($row.ThroughputRPS) |"
})

## 性能评估

### 性能标准

| 等级 | P95响应时间 | 吞吐量 | 错误率 |
|------|-------------|--------|--------|
| 优秀 | < 300ms | > 1000 RPS | < 0.1% |
| 良好 | < 500ms | > 500 RPS | < 1% |
| 需优化 | > 500ms | < 500 RPS | > 1% |

### 评估结果

$(foreach ($row in $CsvData) {
    $grade = "需优化"
    if ($row.P95ResponseTimeMs -lt 300 -and $row.ThroughputRPS -gt 1000 -and $row.SuccessRate -gt 99.9) {
        $grade = "✅ 优秀"
    } elseif ($row.P95ResponseTimeMs -lt 500 -and $row.ThroughputRPS -gt 500 -and $row.SuccessRate -gt 99) {
        $grade = "✅ 良好"
    } else {
        $grade = "⚠️ 需优化"
    }
    "- **$($row.Endpoint)** ($($row.TestType)): $grade"
})

## 性能瓶颈分析

$(if ($CsvData | Where-Object { $_.SuccessRate -lt 95 }) {
    "### ⚠️ 高错误率检测到
部分接口返回错误率较高，可能原因:
- 认证服务(Auth 8081)未运行，导致需要认证的接口返回401
- 数据库连接问题
- 服务配置问题
"
})

$(if ($CsvData | Where-Object { $_.AvgResponseTimeMs -gt 500 }) {
    "### ⚠️ 响应时间过长
部分接口平均响应时间超过500ms，建议检查:
- 数据库查询优化
- 添加缓存层
- 异步处理耗时操作
"
})

## 优化建议

1. **认证服务**: 确保Auth服务(8081)正常运行
2. **数据库优化**: 
   - 添加索引优化查询
   - 使用连接池
   - 考虑读写分离
3. **缓存策略**: 
   - 为频繁访问的数据添加Redis缓存
   - 使用CDN加速静态资源
4. **并发处理**: 
   - 增加线程池大小
   - 使用异步非阻塞IO
5. **监控告警**: 
   - 添加APM监控
   - 设置性能阈值告警

## 测试文件

- 测试脚本: `performance-test.ps1`
- 原始数据: `performance-data-$Timestamp.csv`
- 测试报告: `PERFORMANCE_TEST_REPORT.md`

---
*报告生成时间: $(Get-Date -Format "yyyy-MM-dd HH:mm:ss")*
"@

    $report | Out-File -FilePath $reportPath -Encoding UTF8
    Write-Log "Report saved to: $reportPath"
}

# 主测试流程
Write-Log "========================================"
Write-Log "健康管理系统性能测试"
Write-Log "========================================"

# 获取认证Token
$token = Get-AuthToken -BaseUrl $BaseUrl -Username $TestUser -Password $TestPassword

# 基准测试
Write-Log "`n--- 基准测试 ---"
$baselineResults = Invoke-BaselineTest -BaseUrl $BaseUrl -Token $token

# 并发测试
Write-Log "`n--- 并发测试 ($ConcurrentUsers 用户, $DurationSeconds 秒) ---"
$concurrentResults = Invoke-ConcurrentTest -BaseUrl $BaseUrl -Token $token -Users $ConcurrentUsers -DurationSec $DurationSeconds

# 导出结果
Write-Log "`n--- 生成报告 ---"
$csvData = Export-Results -BaselineResults $baselineResults -ConcurrentResults $concurrentResults -OutputDir $ResultsDir

# 生成报告
New-PerformanceReport -BaselineResults $baselineResults -ConcurrentResults $concurrentResults -CsvData $csvData -OutputDir $ResultsDir

Write-Log "`n========================================"
Write-Log "性能测试完成!"
Write-Log "========================================"

# 返回汇总
return @{
    BaselineTests = $baselineResults.Count
    ConcurrentRequests = $concurrentResults.Count
    SuccessRate = if ($concurrentResults.Count -gt 0) { 
        [math]::Round((($concurrentResults | Where-Object { $_.Success }).Count / $concurrentResults.Count) * 100, 2) 
    } else { 0 }
}
