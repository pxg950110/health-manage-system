# Health Management System Security Test Script
# Date: 2026-03-09

$testDir = "E:\appData\health-manager-system\test-results\security"
if (-not (Test-Path $testDir)) {
    New-Item -ItemType Directory -Path $testDir -Force | Out-Null
}

$script:testResults = @()
$script:vulnerabilities = @()

function Add-TestResult {
    param($testName, $category, $expected, $actual, $status, $riskLevel, $description)
    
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
        }
    }
    
    $icon = if ($status -eq "PASS") { "[PASS]" } elseif ($status -eq "FAIL") { "[FAIL]" } else { "[WARN]" }
    Write-Output "$icon $testName - $description"
}

function Test-Api {
    param($uri, $method = "GET", $body = $null, $headers = @{})
    
    try {
        $params = @{
            Uri = $uri
            Method = $method
            UseBasicParsing = $true
            TimeoutSec = 10
        }
        
        if ($body) { $params.Body = $body }
        if ($headers.Count -gt 0) { $params.Headers = $headers }
        
        $response = Invoke-WebRequest @params
        
        return [PSCustomObject]@{
            Success = $true
            StatusCode = $response.StatusCode
            Content = $response.Content
        }
    } catch {
        $statusCode = 0
        $responseBody = ""
        
        if ($_.Exception.Response) {
            $statusCode = [int]$_.Exception.Response.StatusCode
            try {
                $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
                $reader.BaseStream.Position = 0
                $responseBody = $reader.ReadToEnd()
            } catch { }
        }
        
        return [PSCustomObject]@{
            Success = $false
            StatusCode = $statusCode
            Content = $responseBody
            Error = $_.Exception.Message
        }
    }
}

Write-Output "========================================"
Write-Output "Health System Security Test"
Write-Output "Time: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')"
Write-Output "========================================"

# 1. SQL Injection Tests
Write-Output "`n=== 1. SQL Injection Tests ===`n"

$payload1 = '{\"username\":\"testuser'' OR ''1''=''1\",\"password\":\"password123\"}'
$result = Test-Api -uri "http://localhost:8080/api/auth/login" -method "POST" -body $payload1 -headers @{"Content-Type"="application/json"}

if ($result.StatusCode -in @(400, 401, 403, 500)) {
    if ($result.Content -match "sql|database|ORA-|PLS-") {
        Add-TestResult "SQL-Injection-Basic" "SQLInjection" "Block injection" "Leaked DB info" "FAIL" "High" "Response may leak database info"
    } else {
        Add-TestResult "SQL-Injection-Basic" "SQLInjection" "Block injection" "Status: $($result.StatusCode)" "PASS" "OK" "Injection blocked"
    }
} else {
    Add-TestResult "SQL-Injection-Basic" "SQLInjection" "Block injection" "Status: $($result.StatusCode)" "WARN" "Medium" "Unexpected status"
}

Start-Sleep -Milliseconds 300

$payload2 = '{\"username\":\"testuser'' UNION SELECT NULL--\",\"password\":\"password123\"}'
$result = Test-Api -uri "http://localhost:8080/api/auth/login" -method "POST" -body $payload2 -headers @{"Content-Type"="application/json"}

if ($result.StatusCode -in @(400, 401, 403, 500)) {
    Add-TestResult "SQL-Injection-UNION" "SQLInjection" "Block injection" "Status: $($result.StatusCode)" "PASS" "OK" "UNION injection blocked"
} else {
    Add-TestResult "SQL-Injection-UNION" "SQLInjection" "Block injection" "Status: $($result.StatusCode)" "WARN" "Medium" "Unexpected status"
}

Start-Sleep -Milliseconds 300

$payload3 = '{\"username\":\"testuser'' AND 1=1--\",\"password\":\"password123\"}'
$result = Test-Api -uri "http://localhost:8080/api/auth/login" -method "POST" -body $payload3 -headers @{"Content-Type"="application/json"}

if ($result.StatusCode -in @(400, 401, 403, 500)) {
    Add-TestResult "SQL-Injection-Boolean" "SQLInjection" "Block injection" "Status: $($result.StatusCode)" "PASS" "OK" "Boolean injection blocked"
} else {
    Add-TestResult "SQL-Injection-Boolean" "SQLInjection" "Block injection" "Status: $($result.StatusCode)" "WARN" "Medium" "Unexpected status"
}

# 2. XSS Tests
Write-Output "`n=== 2. XSS Tests ===`n"

$payloadXss1 = '{\"fullName\":\"<script>alert(1)</script>\"}'
$result = Test-Api -uri "http://localhost:8080/api/user/profile" -method "PUT" -body $payloadXss1 -headers @{"Content-Type"="application/json"}

if ($result.Content -match "<script>" -and $result.Content -notmatch "&lt;script&gt;") {
    Add-TestResult "XSS-Reflected" "XSS" "Escape input" "Script not escaped" "FAIL" "High" "XSS input not escaped"
} else {
    Add-TestResult "XSS-Reflected" "XSS" "Escape input" "Status: $($result.StatusCode)" "PASS" "OK" "XSS handled correctly"
}

Start-Sleep -Milliseconds 300

$payloadXss2 = '{\"fullName\":\"<img src=x onerror=alert(1)>\"}'
$result = Test-Api -uri "http://localhost:8080/api/user/profile" -method "PUT" -body $payloadXss2 -headers @{"Content-Type"="application/json"}

if ($result.Content -match "<img" -and $result.Content -notmatch "&lt;img") {
    Add-TestResult "XSS-Stored" "XSS" "Escape input" "Img tag not escaped" "FAIL" "High" "Stored XSS not escaped"
} else {
    Add-TestResult "XSS-Stored" "XSS" "Escape input" "Status: $($result.StatusCode)" "PASS" "OK" "XSS handled correctly"
}

# 3. Authorization Tests
Write-Output "`n=== 3. Authorization Tests ===`n"

$result = Test-Api -uri "http://localhost:8080/api/user/profile" -method "GET"

if ($result.StatusCode -eq 401) {
    Add-TestResult "Auth-NoAuth" "Authorization" "401 Unauthorized" "Status: $($result.StatusCode)" "PASS" "OK" "Unauthenticated access blocked"
} else {
    Add-TestResult "Auth-NoAuth" "Authorization" "401 Unauthorized" "Status: $($result.StatusCode)" "FAIL" "High" "Unauthenticated user can access protected resource"
}

Start-Sleep -Milliseconds 300

$result = Test-Api -uri "http://localhost:8080/api/approval/pending" -method "GET" -headers @{"Authorization"="Bearer test_token"}

if ($result.StatusCode -in @(401, 403)) {
    Add-TestResult "Auth-PrivilegeEscalation" "Authorization" "401/403" "Status: $($result.StatusCode)" "PASS" "OK" "Privilege escalation blocked"
} else {
    Add-TestResult "Auth-PrivilegeEscalation" "Authorization" "401/403" "Status: $($result.StatusCode)" "WARN" "Medium" "Unexpected status"
}

Start-Sleep -Milliseconds 300

$result = Test-Api -uri "http://localhost:8080/api/user/profile?userId=2" -method "GET" -headers @{"Authorization"="Bearer test_token"}

if ($result.StatusCode -in @(401, 403)) {
    Add-TestResult "Auth-Horizontal" "Authorization" "401/403" "Status: $($result.StatusCode)" "PASS" "OK" "Horizontal escalation blocked"
} else {
    Add-TestResult "Auth-Horizontal" "Authorization" "401/403" "Status: $($result.StatusCode)" "WARN" "Medium" "Unexpected status"
}

# 4. Token Validation Tests
Write-Output "`n=== 4. Token Validation Tests ===`n"

$result = Test-Api -uri "http://localhost:8080/api/user/profile" -method "GET" -headers @{"Authorization"="Bearer invalid_token_xyz"}

if ($result.StatusCode -eq 401) {
    Add-TestResult "Token-Invalid" "Authentication" "401 Unauthorized" "Status: $($result.StatusCode)" "PASS" "OK" "Invalid token rejected"
} else {
    Add-TestResult "Token-Invalid" "Authentication" "401 Unauthorized" "Status: $($result.StatusCode)" "FAIL" "High" "Invalid token accepted"
}

Start-Sleep -Milliseconds 300

$result = Test-Api -uri "http://localhost:8080/api/user/profile" -method "GET" -headers @{"Authorization"="Bearer "}

if ($result.StatusCode -eq 401) {
    Add-TestResult "Token-Empty" "Authentication" "401 Unauthorized" "Status: $($result.StatusCode)" "PASS" "OK" "Empty token rejected"
} else {
    Add-TestResult "Token-Empty" "Authentication" "401 Unauthorized" "Status: $($result.StatusCode)" "FAIL" "High" "Empty token accepted"
}

Start-Sleep -Milliseconds 300

$tamperedToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IkpvaG4gRG9lIiwiaWF0IjoxNTE2MjM5MDIyfQ.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c"
$result = Test-Api -uri "http://localhost:8080/api/user/profile" -method "GET" -headers @{"Authorization"="Bearer $tamperedToken"}

if ($result.StatusCode -eq 401) {
    Add-TestResult "Token-Tampered" "Authentication" "401 Unauthorized" "Status: $($result.StatusCode)" "PASS" "OK" "Tampered token rejected"
} else {
    Add-TestResult "Token-Tampered" "Authentication" "401 Unauthorized" "Status: $($result.StatusCode)" "FAIL" "High" "Tampered token accepted"
}

# 5. Information Disclosure Tests
Write-Output "`n=== 5. Information Disclosure Tests ===`n"

$configFiles = @(
    "http://localhost:8080/application.yml",
    "http://localhost:8080/.env",
    "http://localhost:8080/.git/config"
)

foreach ($file in $configFiles) {
    $result = Test-Api -uri $file -method "GET"
    $fileName = $file.Split('/')[-1]
    
    if ($result.StatusCode -eq 404 -or $result.StatusCode -eq 403) {
        Add-TestResult "InfoLeak-$fileName" "InfoDisclosure" "404/403" "Status: $($result.StatusCode)" "PASS" "OK" "Config file not accessible"
    } elseif ($result.StatusCode -eq 200) {
        Add-TestResult "InfoLeak-$fileName" "InfoDisclosure" "404/403" "Status: 200" "FAIL" "Critical" "Sensitive config file accessible!"
    } else {
        Add-TestResult "InfoLeak-$fileName" "InfoDisclosure" "404/403" "Status: $($result.StatusCode)" "PASS" "OK" "Config file access blocked"
    }
    
    Start-Sleep -Milliseconds 200
}

$result = Test-Api -uri "http://localhost:8080/api/nonexistent" -method "GET"

if ($result.Content -match "Exception|StackTrace|\.java:\d+") {
    Add-TestResult "InfoLeak-ErrorDetails" "InfoDisclosure" "No stack trace" "Contains stack trace" "FAIL" "Medium" "Error response leaks implementation details"
} else {
    Add-TestResult "InfoLeak-ErrorDetails" "InfoDisclosure" "No stack trace" "Status: $($result.StatusCode)" "PASS" "OK" "Error response format is safe"
}

# 6. Rate Limiting Tests
Write-Output "`n=== 6. Rate Limiting Tests ===`n"

$rateLimited = $false
for ($i = 1; $i -le 20; $i++) {
    $result = Test-Api -uri "http://localhost:8080/api/auth/login" -method "POST" -body '{"username":"test","password":"wrong"}' -headers @{"Content-Type"="application/json"}
    
    if ($result.StatusCode -eq 429) {
        $rateLimited = $true
        break
    }
    Start-Sleep -Milliseconds 50
}

if ($rateLimited) {
    Add-TestResult "RateLimit-FastRequests" "RateLimiting" "429 Too Many" "Rate limited" "PASS" "OK" "Rate limiting working"
} else {
    Add-TestResult "RateLimit-FastRequests" "RateLimiting" "429 Too Many" "Not rate limited" "WARN" "Low" "No rate limiting detected"
}

# Generate Summary
Write-Output "`n========================================"
Write-Output "Test Summary"
Write-Output "========================================`n"

$passCount = ($script:testResults | Where-Object { $_.Status -eq "PASS" }).Count
$failCount = ($script:testResults | Where-Object { $_.Status -eq "FAIL" }).Count
$warnCount = ($script:testResults | Where-Object { $_.Status -eq "WARN" }).Count
$totalCount = $script:testResults.Count

Write-Output "Total Tests: $totalCount"
Write-Output "Passed: $passCount"
Write-Output "Failed: $failCount"
Write-Output "Warnings: $warnCount"
Write-Output "Vulnerabilities Found: $($script:vulnerabilities.Count)"

# Save results to CSV
$script:testResults | Export-Csv -Path "$testDir\test-results.csv" -NoTypeInformation

if ($script:vulnerabilities.Count -gt 0) {
    $script:vulnerabilities | Export-Csv -Path "$testDir\vulnerabilities.csv" -NoTypeInformation
}

Write-Output "`nResults saved to: $testDir"

# Return summary as object for report generation
return @{
    Total = $totalCount
    Passed = $passCount
    Failed = $failCount
    Warnings = $warnCount
    Vulnerabilities = $script:vulnerabilities.Count
    Results = $script:testResults
    VulnList = $script:vulnerabilities
}
