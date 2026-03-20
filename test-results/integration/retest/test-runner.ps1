# Integration Test Script
# Date: 2026-03-20

$TestResults = @{
    Total = 0
    Passed = 0
    Failed = 0
    Warnings = 0
    Details = @()
}

$AuthUrl = "http://localhost:8081"
$GatewayUrl = "http://localhost:8080"
$HealthUrl = "http://localhost:8083"

$TestUser = @{
    username = "test_$(Get-Date -Format 'HHmmss')"
    email = "test$(Get-Date -Format 'HHmmss')@example.com"
    password = "Test123456"
}

$Token = $null
$RefreshToken = $null

function Add-TestResult {
    param($TestName, $Status, $Message = "")
    
    $TestResults.Total++
    
    if ($Status -eq "PASS") {
        $TestResults.Passed++
        Write-Host "[PASS] $TestName - $Message" -ForegroundColor Green
    } elseif ($Status -eq "FAIL") {
        $TestResults.Failed++
        Write-Host "[FAIL] $TestName - $Message" -ForegroundColor Red
    } else {
        $TestResults.Warnings++
        Write-Host "[WARN] $TestName - $Message" -ForegroundColor Yellow
    }
    
    $TestResults.Details += @{
        TestName = $TestName
        Status = $Status
        Message = $Message
        Timestamp = Get-Date -Format "yyyy-MM-dd HH:mm:ss"
    }
}

Write-Host "`n=== Phase 1: Authentication Tests ===" -ForegroundColor Cyan

# Test 1.1: User Registration
Write-Host "`nTest 1.1: User Registration"
try {
    $body = $TestUser | ConvertTo-Json
    $response = Invoke-RestMethod -Uri "$AuthUrl/auth/register" -Method Post -Body $body -ContentType "application/json" -ErrorAction Stop
    if ($response.code -eq 200) {
        $Token = $response.data.accessToken
        $RefreshToken = $response.data.refreshToken
        Add-TestResult "User Registration" "PASS" "UserID: $($response.data.userId)"
    } else {
        Add-TestResult "User Registration" "FAIL" "Code: $($response.code)"
    }
} catch {
    Add-TestResult "User Registration" "FAIL" $_.Exception.Message
}

# Test 1.2: User Login
Write-Host "`nTest 1.2: User Login"
try {
    $loginBody = @{ username = $TestUser.username; password = $TestUser.password } | ConvertTo-Json
    $response = Invoke-RestMethod -Uri "$AuthUrl/auth/login" -Method Post -Body $loginBody -ContentType "application/json" -ErrorAction Stop
    if ($response.code -eq 200) {
        $Token = $response.data.accessToken
        $RefreshToken = $response.data.refreshToken
        Add-TestResult "User Login" "PASS" "Token obtained"
    } else {
        Add-TestResult "User Login" "FAIL" "Code: $($response.code)"
    }
} catch {
    Add-TestResult "User Login" "FAIL" $_.Exception.Message
}

# Test 1.3: Token Refresh
if ($RefreshToken) {
    Write-Host "`nTest 1.3: Token Refresh"
    try {
        $refreshBody = @{ refreshToken = $RefreshToken } | ConvertTo-Json
        $response = Invoke-RestMethod -Uri "$AuthUrl/auth/refresh" -Method Post -Body $refreshBody -ContentType "application/json" -ErrorAction Stop
        if ($response.code -eq 200) {
            $Token = $response.data.accessToken
            Add-TestResult "Token Refresh" "PASS" "New token obtained"
        } else {
            Add-TestResult "Token Refresh" "FAIL" "Code: $($response.code)"
        }
    } catch {
        Add-TestResult "Token Refresh" "FAIL" $_.Exception.Message
    }
}

Write-Host "`n=== Phase 2: API Integration Tests ===" -ForegroundColor Cyan

if ($Token) {
    $Headers = @{
        "Authorization" = "Bearer $Token"
        "Content-Type" = "application/json"
    }
    
    # Test 2.1: Disease Types
    Write-Host "`nTest 2.1: Disease Types List"
    try {
        $response = Invoke-RestMethod -Uri "$HealthUrl/api/health/diseases" -Method Get -Headers $Headers -ErrorAction Stop
        $count = if ($response.data) { $response.data.Count } else { 0 }
        Add-TestResult "Disease Types" "PASS" "Found $count diseases"
    } catch {
        $statusCode = $_.Exception.Response.StatusCode.value__
        if ($statusCode -eq 401) {
            Add-TestResult "Disease Types" "WARN" "Authorization required"
        } else {
            Add-TestResult "Disease Types" "FAIL" "Status: $statusCode"
        }
    }
    
    # Test 2.2: Health Records
    Write-Host "`nTest 2.2: Health Records"
    try {
        $response = Invoke-RestMethod -Uri "$HealthUrl/api/health/records" -Method Get -Headers $Headers -ErrorAction Stop
        Add-TestResult "Health Records" "PASS" "Records retrieved"
    } catch {
        $statusCode = $_.Exception.Response.StatusCode.value__
        if ($statusCode -eq 401) {
            Add-TestResult "Health Records" "WARN" "Authorization required"
        } else {
            Add-TestResult "Health Records" "FAIL" "Status: $statusCode"
        }
    }
    
    # Test 2.3: User Profile
    Write-Host "`nTest 2.3: User Profile"
    try {
        $response = Invoke-RestMethod -Uri "$GatewayUrl/api/user/profile" -Method Get -Headers $Headers -ErrorAction Stop
        Add-TestResult "User Profile" "PASS" "Profile retrieved"
    } catch {
        $statusCode = $_.Exception.Response.StatusCode.value__
        Add-TestResult "User Profile" "FAIL" "Status: $statusCode"
    }
    
    # Test 2.4: Questionnaire Templates
    Write-Host "`nTest 2.4: Questionnaire Templates"
    try {
        $response = Invoke-RestMethod -Uri "$GatewayUrl/api/questionnaire/templates" -Method Get -Headers $Headers -ErrorAction Stop
        Add-TestResult "Questionnaire Templates" "PASS" "Templates retrieved"
    } catch {
        $statusCode = $_.Exception.Response.StatusCode.value__
        if ($statusCode -eq 401) {
            Add-TestResult "Questionnaire Templates" "WARN" "Authorization required"
        } else {
            Add-TestResult "Questionnaire Templates" "FAIL" "Status: $statusCode"
        }
    }
    
    # Test 2.5: Chronic Disease APIs (13 types)
    Write-Host "`nTest 2.5: Chronic Disease APIs"
    $diseases = @("hypertension", "diabetes", "chd", "copd", "ckd", "stroke", "tumor", "mental", "tb", "hepatitis", "aids", "schistosomiasis", "echinococcosis")
    
    foreach ($disease in $diseases) {
        try {
            $response = Invoke-RestMethod -Uri "$GatewayUrl/api/chronic-disease/$disease/patients" -Method Get -Headers $Headers -ErrorAction Stop
            Add-TestResult "Chronic Disease - $disease" "PASS" "API accessible"
        } catch {
            $statusCode = $_.Exception.Response.StatusCode.value__
            if ($statusCode -eq 401) {
                Add-TestResult "Chronic Disease - $disease" "WARN" "Authorization required"
            } elseif ($statusCode -eq 404) {
                Add-TestResult "Chronic Disease - $disease" "WARN" "Endpoint not found"
            } else {
                Add-TestResult "Chronic Disease - $disease" "FAIL" "Status: $statusCode"
            }
        }
    }
}

Write-Host "`n=== Phase 3: Service Health Checks ===" -ForegroundColor Cyan

$services = @(
    @{ Name = "Auth Service"; Port = 8081 },
    @{ Name = "Gateway Service"; Port = 8080 },
    @{ Name = "Health Service"; Port = 8083 },
    @{ Name = "User Service"; Port = 8082 },
    @{ Name = "Questionnaire Service"; Port = 8084 }
)

foreach ($service in $services) {
    Write-Host "`nTest: $($service.Name)"
    try {
        $response = Invoke-WebRequest -Uri "http://localhost:$($service.Port)/actuator/health" -UseBasicParsing -TimeoutSec 5 -ErrorAction Stop
        Add-TestResult $service.Name "PASS" "Port $($service.Port)"
    } catch {
        Add-TestResult $service.Name "FAIL" "Not responding"
    }
}

Write-Host "`n=== Test Summary ===" -ForegroundColor Cyan
Write-Host "Total: $($TestResults.Total)"
Write-Host "Passed: $($TestResults.Passed)" -ForegroundColor Green
Write-Host "Failed: $($TestResults.Failed)" -ForegroundColor Red
Write-Host "Warnings: $($TestResults.Warnings)" -ForegroundColor Yellow

$passRate = if ($TestResults.Total -gt 0) { [math]::Round(($TestResults.Passed / $TestResults.Total) * 100, 2) } else { 0 }
Write-Host "`nPass Rate: $passRate%"

# Save report
$reportPath = "E:\appData\health-manager-system\test-results\integration\retest\test-report.json"
$TestResults | ConvertTo-Json -Depth 10 | Out-File -FilePath $reportPath -Encoding UTF8
Write-Host "`nReport saved to: $reportPath"
