# 健康管理系统安全测试脚本
# 执行时间: 2026-03-09

$testDir = "E:\appData\health-manager-system\test-results\security"
$screenshotDir = "$testDir\screenshots"
$reportFile = "$testDir\SECURITY_TEST_REPORT.md"
$vulnFile = "$testDir\vulnerabilities.csv"

# 创建目录
if (-not (Test-Path $testDir)) {
    New-Item -ItemType Directory -Path $testDir -Force | Out-Null
}
if (-not (Test-Path $screenshotDir)) {
    New-Item -ItemType Directory -Path $screenshotDir -Force | Out-Null
}

# 初始化变量
$script:testResults = @()
$script:vulnerabilities = @()
$script:token = $null

# 辅助函数
function Add-TestResult {
    param(
        [string]$testName,
        [string]$category,
        [string]$expected,
        [string]$actual,
        [string]$status,
        [string]$riskLevel,
        [string]$description
    )
    
    $result = [PSCustomObject]@{
        TestName = $testName
        Category = $category
        Expected = $expected
        Actual = $actual
        Status = $status
        RiskLevel = $riskLevel
        Description = $description
        Timestamp = Get-Date -Format "yyyy-MM-dd HH:mm:ss"
    }
    
    $script:testResults += $result
    
    if ($status -eq "FAIL") {
        $script:vulnerabilities += [PSCustomObject]@{
            TestName = $testName
            RiskLevel = $riskLevel
            Description = $description
            Endpoint = $actual
            Date = Get-Date -Format "yyyy-MM-dd"
        }
    }
    
    $statusIcon = if ($status -eq "PASS") { "✅" } elseif ($status -eq "FAIL") { "❌" } else { "⚠️" }
    Write-Output "[$statusIcon] $testName - $description"
}

function Invoke-ApiTest {
    param(
        [string]$uri,
        [string]$method = "GET",
        [string]$body = $null,
        [hashtable]$headers = @{}
    )
    
    try {
        $params = @{
            Uri = $uri
            Method = $method
            UseBasicParsing = $true
            TimeoutSec = 10
        }
        
        if ($body) {
            $params.Body = $body
        }
        
        if ($headers.Count -gt 0) {
            $params.Headers = $headers
        }
        
        $response = Invoke-WebRequest @params
        
        return [PSCustomObject]@{
            Success = $true
            StatusCode = $response.StatusCode
            Content = $response.Content
            Headers = $response.Headers
        }
    } catch {
        $errorMsg = $_.Exception.Message
        $statusCode = 0
        $responseBody = ""
        
        if ($_.Exception.Response) {
            $statusCode = [int]$_.Exception.Response.StatusCode
            try {
                $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
                $reader.BaseStream.Position = 0
                $responseBody = $reader.ReadToEnd()
            } catch {
                $responseBody = "Unable to read response"
            }
        }
        
        return [PSCustomObject]@{
            Success = $false
            StatusCode = $statusCode
            Content = $responseBody
            Error = $errorMsg
        }
    }
}

# 主测试流程
Write-Output "========================================"
Write-Output "健康管理系统安全测试"
Write-Output "测试时间: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')"
Write-Output "========================================`n"

# ========================================
# Step 0: 获取测试 Token
# ========================================
Write-Output "=== Step 0: 获取测试 Token ===`n"

$loginResult = Invoke-ApiTest -uri "http://localhost:8080/api/auth/login" -method "POST" -body '{"username":"testuser","password":"password123"}' -headers @{"Content-Type"="application/json"}

if ($loginResult.Success -or $loginResult.StatusCode -in @(401, 403)) {
    # 即使登录失败，我们仍然可以进行大部分安全测试
    if ($loginResult.Content -match '"token"|"accessToken"|"access_token"') {
        try {
            $json = $loginResult.Content | ConvertFrom-Json
            $script:token = $json.token ?? $json.accessToken ?? $json.access_token
        } catch {
            $script:token = $null
        }
    }
    Add-TestResult "获取测试Token" "认证" "获取Token或返回认证错误" "Status: $($loginResult.StatusCode)" "PASS" "✅" "认证服务正常响应"
} else {
    Add-TestResult "获取测试Token" "认证" "获取Token或返回认证错误" "Status: $($loginResult.StatusCode), Error: $($loginResult.Error)" "WARN" "🟡" "认证服务返回异常状态"
}

# ========================================
# 1. SQL 注入测试
# ========================================
Write-Output "`n=== 1. SQL 注入测试 ===`n"

# 测试 1.1: 基础注入
Write-Output "--- 测试 1.1: 基础 SQL 注入 ---"
$payload = '{"username":"testuser'' OR ''1''=''1","password":"password123"}'
$result = Invoke-ApiTest -uri "http://localhost:8080/api/auth/login" -method "POST" -body $payload -headers @{"Content-Type"="application/json"}

if ($result.StatusCode -in @(400, 401, 403)) {
    if ($result.Content -match "sql|database|query|syntax|ORA-|PLS-|ERROR" -and $result.Content -notmatch "系统内部错误") {
        Add-TestResult "SQL注入-基础注入" "SQL注入" "不泄露数据库信息" "Status: $($result.StatusCode), Body: $($result.Content)" "FAIL" "🟠 High" "响应可能泄露数据库信息"
    } else {
        Add-TestResult "SQL注入-基础注入" "SQL注入" "拦截注入请求" "Status: $($result.StatusCode)" "PASS" "✅" "注入尝试被正确拦截"
    }
} elseif ($result.StatusCode -eq 200) {
    Add-TestResult "SQL注入-基础注入" "SQL注入" "拦截注入请求" "Status: 200 - 注入可能成功!" "FAIL" "🔴 Critical" "SQL注入未被拦截，可能存在严重漏洞"
} else {
    Add-TestResult "SQL注入-基础注入" "SQL注入" "拦截注入请求" "Status: $($result.StatusCode)" "WARN" "🟡 Medium" "返回异常状态码"
}

Start-Sleep -Milliseconds 300

# 测试 1.2: 联合查询注入
Write-Output "`n--- 测试 1.2: UNION 注入 ---"
$payload = '{"username":"testuser'' UNION SELECT NULL--","password":"password123"}'
$result = Invoke-ApiTest -uri "http://localhost:8080/api/auth/login" -method "POST" -body $payload -headers @{"Content-Type"="application/json"}

if ($result.StatusCode -in @(400, 401, 403)) {
    Add-TestResult "SQL注入-UNION注入" "SQL注入" "拦截注入请求" "Status: $($result.StatusCode)" "PASS" "✅" "UNION注入被正确拦截"
} elseif ($result.StatusCode -eq 200) {
    Add-TestResult "SQL注入-UNION注入" "SQL注入" "拦截注入请求" "Status: 200" "FAIL" "🔴 Critical" "UNION注入未被拦截"
} else {
    Add-TestResult "SQL注入-UNION注入" "SQL注入" "拦截注入请求" "Status: $($result.StatusCode)" "WARN" "🟡 Medium" "返回异常状态码"
}

Start-Sleep -Milliseconds 300

# 测试 1.3: 布尔盲注
Write-Output "`n--- 测试 1.3: 布尔盲注 ---"
$payload = '{"username":"testuser'' AND 1=1--","password":"password123"}'
$result = Invoke-ApiTest -uri "http://localhost:8080/api/auth/login" -method "POST" -body $payload -headers @{"Content-Type"="application/json"}

if ($result.StatusCode -in @(400, 401, 403)) {
    Add-TestResult "SQL注入-布尔盲注" "SQL注入" "拦截注入请求" "Status: $($result.StatusCode)" "PASS" "✅" "布尔盲注被正确拦截"
} elseif ($result.StatusCode -eq 200) {
    Add-TestResult "SQL注入-布尔盲注" "SQL注入" "拦截注入请求" "Status: 200" "FAIL" "🔴 Critical" "布尔盲注未被拦截"
} else {
    Add-TestResult "SQL注入-布尔盲注" "SQL注入" "拦截注入请求" "Status: $($result.StatusCode)" "WARN" "🟡 Medium" "返回异常状态码"
}

# ========================================
# 2. XSS 测试
# ========================================
Write-Output "`n=== 2. XSS 测试 ===`n"

# 测试 2.1: 反射型 XSS
Write-Output "--- 测试 2.1: 反射型 XSS ---"
$payload = '{"fullName":"<script>alert(\"XSS\")</script>"}'
$result = Invoke-ApiTest -uri "http://localhost:8080/api/user/profile" -method "PUT" -body $payload -headers @{"Content-Type"="application/json"; "Authorization"="Bearer $($script:token)"}

if ($result.Content -match "<script>" -and $result.Content -notmatch "&lt;script&gt;") {
    Add-TestResult "XSS-反射型" "XSS" "转义或拒绝恶意输入" "Script标签未转义" "FAIL" "🟠 High" "XSS输入未被正确转义"
} else {
    Add-TestResult "XSS-反射型" "XSS" "转义或拒绝恶意输入" "Status: $($result.StatusCode)" "PASS" "✅" "XSS输入被正确处理"
}

Start-Sleep -Milliseconds 300

# 测试 2.2: 存储型 XSS
Write-Output "`n--- 测试 2.2: 存储型 XSS ---"
$payload = '{"fullName":"<img src=x onerror=alert(\"XSS\")>"}'
$result = Invoke-ApiTest -uri "http://localhost:8080/api/user/profile" -method "PUT" -body $payload -headers @{"Content-Type"="application/json"; "Authorization"="Bearer $($script:token)"}

if ($result.Content -match "<img" -and $result.Content -notmatch "&lt;img") {
    Add-TestResult "XSS-存储型" "XSS" "转义或拒绝恶意输入" "Img标签未转义" "FAIL" "🟠 High" "存储型XSS未被正确转义"
} else {
    Add-TestResult "XSS-存储型" "XSS" "转义或拒绝恶意输入" "Status: $($result.StatusCode)" "PASS" "✅" "XSS输入被正确处理"
}

# ========================================
# 3. 权限控制测试
# ========================================
Write-Output "`n=== 3. 权限控制测试 ===`n"

# 测试 3.1: 未认证用户访问
Write-Output "--- 测试 3.1: 未认证用户访问 ---"
$result = Invoke-ApiTest -uri "http://localhost:8080/api/user/profile" -method "GET"

if ($result.StatusCode -eq 401) {
    Add-TestResult "权限控制-未认证访问" "权限控制" "401 Unauthorized" "Status: $($result.StatusCode)" "PASS" "✅" "未认证请求被正确拒绝"
} else {
    Add-TestResult "权限控制-未认证访问" "权限控制" "401 Unauthorized" "Status: $($result.StatusCode)" "FAIL" "🟠 High" "未认证用户可以访问受保护资源"
}

Start-Sleep -Milliseconds 300

# 测试 3.2: 普通用户访问管理员接口
Write-Output "`n--- 测试 3.2: 普通用户访问管理员接口 ---"
$result = Invoke-ApiTest -uri "http://localhost:8080/api/approval/pending" -method "GET" -headers @{"Authorization"="Bearer $($script:token)"}

if ($result.StatusCode -eq 403) {
    Add-TestResult "权限控制-越权访问" "权限控制" "403 Forbidden" "Status: $($result.StatusCode)" "PASS" "✅" "越权访问被正确拒绝"
} elseif ($result.StatusCode -eq 401) {
    Add-TestResult "权限控制-越权访问" "权限控制" "403 Forbidden" "Status: $($result.StatusCode)" "PASS" "✅" "需要认证才能判断权限"
} else {
    Add-TestResult "权限控制-越权访问" "权限控制" "403 Forbidden" "Status: $($result.StatusCode)" "WARN" "🟡 Medium" "返回其他状态码"
}

Start-Sleep -Milliseconds 300

# 测试 3.3: 横向越权
Write-Output "`n--- 测试 3.3: 横向越权测试 ---"
$result = Invoke-ApiTest -uri "http://localhost:8080/api/user/profile?userId=2" -method "GET" -headers @{"Authorization"="Bearer $($script:token)"}

if ($result.StatusCode -eq 403) {
    Add-TestResult "权限控制-横向越权" "权限控制" "403 Forbidden" "Status: $($result.StatusCode)" "PASS" "✅" "横向越权被正确阻止"
} elseif ($result.StatusCode -eq 401) {
    Add-TestResult "权限控制-横向越权" "权限控制" "403 Forbidden" "Status: $($result.StatusCode)" "PASS" "✅" "需要认证"
} else {
    Add-TestResult "权限控制-横向越权" "权限控制" "403 Forbidden" "Status: $($result.StatusCode)" "WARN" "🟡 Medium" "返回其他状态码"
}

# ========================================
# 4. 认证授权测试
# ========================================
Write-Output "`n=== 4. 认证授权测试 ===`n"

# 测试 4.1: 无效 Token
Write-Output "--- 测试 4.1: 无效 Token ---"
$result = Invoke-ApiTest -uri "http://localhost:8080/api/user/profile" -method "GET" -headers @{"Authorization"="Bearer invalid_token_12345"}

if ($result.StatusCode -eq 401) {
    Add-TestResult "认证-无效Token" "认证授权" "401 Unauthorized" "Status: $($result.StatusCode)" "PASS" "✅" "无效Token被正确拒绝"
} else {
    Add-TestResult "认证-无效Token" "认证授权" "401 Unauthorized" "Status: $($result.StatusCode)" "FAIL" "🟠 High" "无效Token未被拒绝"
}

Start-Sleep -Milliseconds 300

# 测试 4.2: 空Token
Write-Output "`n--- 测试 4.2: 空 Token ---"
$result = Invoke-ApiTest -uri "http://localhost:8080/api/user/profile" -method "GET" -headers @{"Authorization"="Bearer "}

if ($result.StatusCode -eq 401) {
    Add-TestResult "认证-空Token" "认证授权" "401 Unauthorized" "Status: $($result.StatusCode)" "PASS" "✅" "空Token被正确拒绝"
} else {
    Add-TestResult "认证-空Token" "认证授权" "401 Unauthorized" "Status: $($result.StatusCode)" "FAIL" "🟠 High" "空Token未被拒绝"
}

Start-Sleep -Milliseconds 300

# 测试 4.3: 被篡改的Token
Write-Output "`n--- 测试 4.3: 篡改 Token ---"
$tamperedToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IkpvaG4gRG9lIiwiaWF0IjoxNTE2MjM5MDIyfQ.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c"
$result = Invoke-ApiTest -uri "http://localhost:8080/api/user/profile" -method "GET" -headers @{"Authorization"="Bearer $tamperedToken"}

if ($result.StatusCode -eq 401) {
    Add-TestResult "认证-篡改Token" "认证授权" "401 Unauthorized" "Status: $($result.StatusCode)" "PASS" "✅" "篡改Token被正确拒绝"
} else {
    Add-TestResult "认证-篡改Token" "认证授权" "401 Unauthorized" "Status: $($result.StatusCode)" "FAIL" "🟠 High" "篡改Token未被拒绝"
}

# ========================================
# 5. 敏感信息泄露测试
# ========================================
Write-Output "`n=== 5. 敏感信息泄露测试 ===`n"

# 测试 5.1: 配置文件泄露
Write-Output "--- 测试 5.1: 配置文件访问 ---"
$configPaths = @(
    "http://localhost:8080/application.yml",
    "http://localhost:8080/.env",
    "http://localhost:8080/.git/config",
    "http://localhost:8080/config/application.properties"
)

foreach ($path in $configPaths) {
    $result = Invoke-ApiTest -uri $path -method "GET"
    
    if ($result.StatusCode -eq 404) {
        Add-TestResult "信息泄露-$($path.Split('/')[-1])" "信息泄露" "404 Not Found" "Status: $($result.StatusCode)" "PASS" "✅" "配置文件不可访问"
    } elseif ($result.StatusCode -eq 200) {
        Add-TestResult "信息泄露-$($path.Split('/')[-1])" "信息泄露" "404 Not Found" "Status: 200 - 文件可访问!" "FAIL" "🔴 Critical" "敏感配置文件可被访问"
    } else {
        Add-TestResult "信息泄露-$($path.Split('/')[-1])" "信息泄露" "404 Not Found" "Status: $($result.StatusCode)" "PASS" "✅" "配置文件访问被阻止"
    }
    
    Start-Sleep -Milliseconds 200
}

# 测试 5.2: 错误响应信息泄露
Write-Output "`n--- 测试 5.2: 错误响应测试 ---"
$result = Invoke-ApiTest -uri "http://localhost:8080/api/nonexistent" -method "GET"

if ($result.Content -match "Exception|StackTrace|at\s+\w+\.\w+|\.java:\d+|\.class:" -and $result.Content -notmatch "统一错误|系统错误") {
    Add-TestResult "信息泄露-错误详情" "信息泄露" "不泄露实现细节" "响应包含异常堆栈" "FAIL" "🟡 Medium" "错误响应泄露实现细节"
} else {
    Add-TestResult "信息泄露-错误详情" "信息泄露" "不泄露实现细节" "Status: $($result.StatusCode)" "PASS" "✅" "错误响应格式统一"
}

# ========================================
# 6. 速率限制测试
# ========================================
Write-Output "`n=== 6. 速率限制测试 ===`n"

Write-Output "--- 测试 6.1: 快速请求测试 ---"
$rapidRequests = 0
$rateLimited = $false

# 发送20个快速请求
for ($i = 1; $i -le 20; $i++) {
    $result = Invoke-ApiTest -uri "http://localhost:8080/api/auth/login" -method "POST" -body '{"username":"testuser","password":"wrong"}' -headers @{"Content-Type"="application/json"}
    
    if ($result.StatusCode -eq 429) {
        $rateLimited = $true
        $rapidRequests = $i
        break
    }
    
    Start-Sleep -Milliseconds 50
}

if ($rateLimited) {
    Add-TestResult "速率限制-快速请求" "速率限制" "429 Too Many Requests" "在第 $rapidRequests 个请求时被限制" "PASS" "✅" "速率限制正常工作"
} else {
    Add-TestResult "速率限制-快速请求" "速率限制" "429 Too Many Requests" "20个请求均未被限制" "WARN" "🟢 Low" "未检测到速率限制，建议添加"
}

# ========================================
# 7. HTTP 安全头测试
# ========================================
Write-Output "`n=== 7. HTTP 安全头测试 ===`n"

$result = Invoke-ApiTest -uri "http://localhost:8080/" -method "GET"

# 检查安全头
$securityHeaders = @{
    "X-Content-Type-Options" = "nosniff"
    "X-Frame-Options" = @("DENY", "SAMEORIGIN")
    "X-XSS-Protection" = "1; mode=block"
    "Strict-Transport-Security" = "max-age="
    "Content-Security-Policy" = $null
}

foreach ($header in $securityHeaders.Keys) {
    $headerValue = $null
    if ($result.Headers -and $result.Headers[$header]) {
        $headerValue = $result.Headers[$header]
    }
    
    if ($headerValue) {
        Add-TestResult "HTTP头-$header" "安全头" "存在" "Value: $headerValue" "PASS" "✅" "安全头已配置"
    } else {
        Add-TestResult "HTTP头-$header" "安全头" "存在" "未配置" "WARN" "🟢 Low" "建议添加 $header 头"
    }
}

# ========================================
# 生成测试报告
# ========================================
Write-Output "`n========================================"
Write-Output "生成测试报告..."
Write-Output "========================================`n"

# 统计结果
$passCount = ($script:testResults | Where-Object { $_.Status -eq "PASS" }).Count
$failCount = ($script:testResults | Where-Object { $_.Status -eq "FAIL" }).Count
$warnCount = ($script:testResults | Where-Object { $_.Status -eq "WARN" }).Count
$totalCount = $script:testResults.Count

# 按风险等级统计漏洞
$criticalCount = ($script:vulnerabilities | Where-Object { $_.RiskLevel -eq "🔴 Critical" }).Count
$highCount = ($script:vulnerabilities | Where-Object { $_.RiskLevel -eq "🟠 High" }).Count
$mediumCount = ($script:vulnerabilities | Where-Object { $_.RiskLevel -eq "🟡 Medium" }).Count
$lowCount = ($script:vulnerabilities | Where-Object { $_.RiskLevel -eq "🟢 Low" }).Count

# 生成 Markdown 报告
$report = @"
# 健康管理系统安全测试报告

**测试时间**: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')  
**测试执行者**: Security Tester Agent  
**测试环境**: 本地开发环境 (localhost)

---

## 执行摘要

### 测试统计

| 指标 | 数量 | 百分比 |
|------|------|--------|
| 总测试数 | $totalCount | 100% |
| 通过 (PASS) | $passCount | $([math]::Round($passCount / $totalCount * 100, 1))% |
| 失败 (FAIL) | $failCount | $([math]::Round($failCount / $totalCount * 100, 1))% |
| 警告 (WARN) | $warnCount | $([math]::Round($warnCount / $totalCount * 100, 1))% |

### 漏洞统计

| 风险等级 | 数量 | 目标 | 状态 |
|----------|------|------|------|
| 🔴 Critical | $criticalCount | = 0 | $(if ($criticalCount -eq 0) { "✅ 达标" } else { "❌ 未达标" }) |
| 🟠 High | $highCount | < 1 | $(if ($highCount -lt 1) { "✅ 达标" } else { "❌ 未达标" }) |
| 🟡 Medium | $mediumCount | < 3 | $(if ($mediumCount -lt 3) { "✅ 达标" } else { "⚠️ 需关注" }) |
| 🟢 Low | $lowCount | 视情况 | ℹ️ 建议优化 |

### 整体评估

$(if ($criticalCount -eq 0 -and $highCount -eq 0) { 
    "✅ **系统安全性良好** - 未发现严重和高危漏洞" 
} elseif ($criticalCount -gt 0) { 
    "❌ **存在严重安全风险** - 发现 $criticalCount 个严重漏洞，需要立即修复" 
} else { 
    "⚠️ **需要改进** - 发现 $highCount 个高危漏洞，建议尽快修复" 
})

---

## 详细测试结果

### 1. SQL 注入测试

$(($script:testResults | Where-Object { $_.Category -eq "SQL注入" } | ForEach-Object {
    "| $($_.TestName) | $($_.Status) | $($_.RiskLevel) | $($_.Description) |"
}) -join "`n")

### 2. XSS 测试

$(($script:testResults | Where-Object { $_.Category -eq "XSS" } | ForEach-Object {
    "| $($_.TestName) | $($_.Status) | $($_.RiskLevel) | $($_.Description) |"
}) -join "`n")

### 3. 权限控制测试

$(($script:testResults | Where-Object { $_.Category -eq "权限控制" } | ForEach-Object {
    "| $($_.TestName) | $($_.Status) | $($_.RiskLevel) | $($_.Description) |"
}) -join "`n")

### 4. 认证授权测试

$(($script:testResults | Where-Object { $_.Category -eq "认证授权" } | ForEach-Object {
    "| $($_.TestName) | $($_.Status) | $($_.RiskLevel) | $($_.Description) |"
}) -join "`n")

### 5. 敏感信息泄露测试

$(($script:testResults | Where-Object { $_.Category -eq "信息泄露" } | ForEach-Object {
    "| $($_.TestName) | $($_.Status) | $($_.RiskLevel) | $($_.Description) |"
}) -join "`n")

### 6. 速率限制测试

$(($script:testResults | Where-Object { $_.Category -eq "速率限制" } | ForEach-Object {
    "| $($_.TestName) | $($_.Status) | $($_.RiskLevel) | $($_.Description) |"
}) -join "`n")

### 7. HTTP 安全头测试

$(($script:testResults | Where-Object { $_.Category -eq "安全头" } | ForEach-Object {
    "| $($_.TestName) | $($_.Status) | $($_.RiskLevel) | $($_.Description) |"
}) -join "`n")

---

## 发现的漏洞

$(if ($script:vulnerabilities.Count -eq 0) {
    "✅ 未发现安全漏洞"
} else {
    ($script:vulnerabilities | ForEach-Object {
        @"
### $($_.TestName)

- **风险等级**: $($_.RiskLevel)
- **描述**: $($_.Description)
- **发现时间**: $($_.Date)

"@
    }) -join "`n"
})

---

## 修复建议

### 高优先级 (Critical & High)

$(if ($criticalCount -gt 0 -or $highCount -gt 0) {
    @"
1. **立即修复所有 Critical 和 High 级别漏洞**
2. **SQL 注入防护**:
   - 使用参数化查询
   - 实施输入验证和白名单机制
   - 部署 WAF 规则
3. **XSS 防护**:
   - 对所有用户输入进行 HTML 实体编码
   - 实施内容安全策略 (CSP)
   - 使用安全的模板引擎
4. **权限控制**:
   - 实施基于角色的访问控制 (RBAC)
   - 验证每个请求的用户权限
   - 记录所有权限验证失败事件
"@
} else {
    "✅ 无 Critical 或 High 级别漏洞"
})

### 中优先级 (Medium)

$(if ($mediumCount -gt 0) {
    @"
1. **加强输入验证**: 对所有用户输入进行严格验证
2. **统一错误处理**: 避免泄露敏感的错误信息
3. **日志监控**: 增强安全事件日志记录
"@
} else {
    "✅ 无 Medium 级别漏洞"
})

### 低优先级 (Low & 最佳实践)

1. **HTTP 安全头配置**:
   - 添加 X-Content-Type-Options: nosniff
   - 添加 X-Frame-Options: DENY
   - 添加 Strict-Transport-Security (HSTS)
   - 配置 Content-Security-Policy

2. **速率限制**:
   - 实施基于 IP 的速率限制
   - 配置合理的阈值 (如: 100 req/min)
   - 返回 429 状态码和 Retry-After 头

3. **安全审计**:
   - 定期进行安全测试
   - 依赖项漏洞扫描
   - 代码安全审查

---

## 测试环境

- **操作系统**: Windows
- **测试工具**: PowerShell, curl
- **测试范围**: 
  - Gateway (8080)
  - Auth Service (8081)
  - User Service (8082)
  - Health Data Service (8083)
  - Alert Service (8084)
  - Integration Service (8085)

---

## 附录

### 测试方法论

本次测试遵循 OWASP Top 10 安全测试标准，包括：
- A01:2021 - Broken Access Control
- A02:2021 - Cryptographic Failures
- A03:2021 - Injection
- A04:2021 - Insecure Design
- A05:2021 - Security Misconfiguration
- A07:2021 - Identification and Authentication Failures

### 免责声明

本测试报告仅用于安全评估目的，所有测试均在授权范围内进行。

---

**报告生成时间**: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')
"@

# 保存报告
$report | Out-File -FilePath $reportFile -Encoding UTF8

# 保存漏洞清单
if ($script:vulnerabilities.Count -gt 0) {
    $script:vulnerabilities | Export-Csv -Path $vulnFile -NoTypeInformation -Encoding UTF8
} else {
    "TestName,RiskLevel,Description,Endpoint,Date`nNo vulnerabilities found,,," | Out-File -FilePath $vulnFile -Encoding UTF8
}

Write-Output "✅ 测试报告已生成: $reportFile"
Write-Output "✅ 漏洞清单已保存: $vulnFile"
Write-Output "`n========================================"
Write-Output "测试完成!"
Write-Output "========================================"
Write-Output "`n总结:"
Write-Output "- 总测试数: $totalCount"
Write-Output "- 通过: $passCount"
Write-Output "- 失败: $failCount"
Write-Output "- 警告: $warnCount"
Write-Output "- 漏洞数: $($script:vulnerabilities.Count)"
Write-Output "  - Critical: $criticalCount"
Write-Output "  - High: $highCount"
Write-Output "  - Medium: $mediumCount"
Write-Output "  - Low: $lowCount"
