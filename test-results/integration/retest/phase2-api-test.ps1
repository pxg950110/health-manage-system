# Comprehensive API Integration Test Script
# Date: 2026-03-20 21:03
# Using correct API paths from Controller definitions

$Results = @{
    StartTime = Get-Date -Format "yyyy-MM-dd HH:mm:ss"
    Total = 0
    Passed = 0
    Failed = 0
    Warnings = 0
    Tests = @()
}

$AuthUrl = "http://localhost:8081"
$HealthUrl = "http://localhost:8083"
$UserUrl = "http://localhost:8082"
$GatewayUrl = "http://localhost:8080"

$Token = $null
$TestUserId = $null

function Test-Api {
    param(
        [string]$Name,
        [string]$Method,
        [string]$Url,
        [hashtable]$Headers = @{},
        [object]$Body = $null,
        [string]$ExpectedStatus = "200"
    )

    $Results.Total++
    $testResult = @{
        Name = $Name
        Method = $Method
        Url = $Url
        Timestamp = Get-Date -Format "HH:mm:ss"
    }

    try {
        $params = @{
            Uri = $Url
            Method = $Method
            Headers = $Headers
            UseBasicParsing = $true
            ErrorAction = "Stop"
        }

        if ($Body) {
            $params.Body = ($Body | ConvertTo-Json -Depth 10 -Compress)
            if (-not $Headers.ContainsKey("Content-Type")) {
                $params.Headers["Content-Type"] = "application/json"
            }
        }

        $response = Invoke-RestMethod @params
        $testResult.Status = "PASS"
        $testResult.Response = $response
        $Results.Passed++
        Write-Host "[PASS] $Name" -ForegroundColor Green
        return $response
    }
    catch {
        $statusCode = $_.Exception.Response.StatusCode.value__
        $testResult.StatusCode = $statusCode
        $testResult.Error = $_.Exception.Message

        if ($statusCode -eq 401) {
            $testResult.Status = "WARN"
            $testResult.Message = "Authorization required"
            $Results.Warnings++
            Write-Host "[WARN] $Name - Authorization required" -ForegroundColor Yellow
        }
        elseif ($statusCode -eq 404) {
            $testResult.Status = "WARN"
            $testResult.Message = "Endpoint not found"
            $Results.Warnings++
            Write-Host "[WARN] $Name - Endpoint not found" -ForegroundColor Yellow
        }
        else {
            $testResult.Status = "FAIL"
            $testResult.Message = "Status: $statusCode"
            $Results.Failed++
            Write-Host "[FAIL] $Name - Status: $statusCode" -ForegroundColor Red
        }
        return $null
    }
    finally {
        $Results.Tests += $testResult
    }
}

Write-Host "`n" + "="*60 -ForegroundColor Cyan
Write-Host "  Comprehensive Integration Test" -ForegroundColor Cyan
Write-Host "  $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')" -ForegroundColor Cyan
Write-Host "="*60 + "`n" -ForegroundColor Cyan

# Phase 1: Authentication
Write-Host "`n[Phase 1] Authentication Tests" -ForegroundColor Yellow

# Register
$registerBody = @{
    username = "comprehensive_test_$(Get-Date -Format 'HHmmss')"
    email = "ctest$(Get-Date -Format 'HHmmss')@example.com"
    password = "Test123456"
}

$regResponse = Test-Api -Name "User Registration" -Method Post -Url "$AuthUrl/auth/register" -Body $registerBody

if ($regResponse -and $regResponse.code -eq 200) {
    $Token = $regResponse.data.accessToken
    $TestUserId = $regResponse.data.userId
    Write-Host "  UserID: $TestUserId" -ForegroundColor Gray
    Write-Host "  Token: $($Token.Substring(0,30))..." -ForegroundColor Gray
}

# Login with existing user
Write-Host "`n[Phase 1.2] Login Test" -ForegroundColor Yellow
$loginBody = @{
    username = "testuser_205756"
    password = "Test123456"
}

$loginResponse = Test-Api -Name "User Login" -Method Post -Url "$AuthUrl/auth/login" -Body $loginBody

if ($loginResponse -and $loginResponse.code -eq 200) {
    $Token = $loginResponse.data.accessToken
    Write-Host "  Login successful, token updated" -ForegroundColor Gray
}

if (-not $Token) {
    Write-Host "`n[ERROR] No token available, cannot continue with API tests" -ForegroundColor Red
    exit
}

$AuthHeaders = @{
    "Authorization" = "Bearer $Token"
    "Content-Type" = "application/json"
}

# Phase 2: Disease Management APIs
Write-Host "`n[Phase 2] Disease Management Tests" -ForegroundColor Yellow

# Disease Types
$diseaseResponse = Test-Api -Name "Get Disease Types" -Method Get -Url "$HealthUrl/health/diseases" -Headers $AuthHeaders

if ($diseaseResponse -and $diseaseResponse.data) {
    Write-Host "  Found $($diseaseResponse.data.Count) disease types" -ForegroundColor Gray
}

# Health Records
Test-Api -Name "Get Health Records" -Method Get -Url "$HealthUrl/health/records" -Headers $AuthHeaders

# Phase 3: Chronic Disease Management (13 types)
Write-Host "`n[Phase 3] Chronic Disease Management Tests" -ForegroundColor Yellow

# Test chronic disease list
Test-Api -Name "Chronic Disease List" -Method Get -Url "$UserUrl/management/chronic/search?page=0&size=10" -Headers $AuthHeaders

# Test special disease list
Test-Api -Name "Special Disease List" -Method Get -Url "$UserUrl/management/special-disease/search?page=0&size=10" -Headers $AuthHeaders

# Test by disease categories
$categories = @("hypertension", "diabetes", "copd", "chd")
foreach ($category in $categories) {
    Test-Api -Name "Disease Category: $category" -Method Get -Url "$HealthUrl/health/diseases/category/$category" -Headers $AuthHeaders
}

# Phase 4: Patient Management
Write-Host "`n[Phase 4] Patient Management Tests" -ForegroundColor Yellow

Test-Api -Name "Patient List" -Method Get -Url "$UserUrl/management/patients?page=0&size=10" -Headers $AuthHeaders

# Phase 5: Questionnaire System
Write-Host "`n[Phase 5] Questionnaire Tests" -ForegroundColor Yellow

Test-Api -Name "Questionnaire Templates" -Method Get -Url "$UserUrl/questionnaire/templates" -Headers $AuthHeaders

# Phase 6: Follow-up Management
Write-Host "`n[Phase 6] Follow-up Tests" -ForegroundColor Yellow

Test-Api -Name "Follow-up List" -Method Get -Url "$UserUrl/follow-up?page=0&size=10" -Headers $AuthHeaders

# Phase 7: Dashboard and Statistics
Write-Host "`n[Phase 7] Dashboard Tests" -ForegroundColor Yellow

Test-Api -Name "Dashboard Statistics" -Method Get -Url "$UserUrl/dashboard/statistics" -Headers $AuthHeaders

# Phase 8: Service Endpoints Summary
Write-Host "`n[Phase 8] Testing Gateway Routes" -ForegroundColor Yellow

$gatewayEndpoints = @(
    "/api/health/diseases",
    "/api/user/profile",
    "/api/questionnaire/templates",
    "/api/chronic-disease/search"
)

foreach ($endpoint in $gatewayEndpoints) {
    Test-Api -Name "Gateway: $endpoint" -Method Get -Url "$GatewayUrl$endpoint" -Headers $AuthHeaders
}

# Summary
Write-Host "`n" + "="*60 -ForegroundColor Cyan
Write-Host "  Test Summary" -ForegroundColor Cyan
Write-Host "="*60 -ForegroundColor Cyan

Write-Host "`nTotal Tests: $($Results.Total)" -ForegroundColor White
Write-Host "Passed:      $($Results.Passed)" -ForegroundColor Green
Write-Host "Failed:      $($Results.Failed)" -ForegroundColor Red
Write-Host "Warnings:    $($Results.Warnings)" -ForegroundColor Yellow

$passRate = if ($Results.Total -gt 0) { [math]::Round(($Results.Passed / $Results.Total) * 100, 2) } else { 0 }
$color = if ($passRate -ge 90) { "Green" } elseif ($passRate -ge 70) { "Yellow" } else { "Red" }
Write-Host "`nPass Rate:   $passRate%" -ForegroundColor $color

# Save results
$Results.EndTime = Get-Date -Format "yyyy-MM-dd HH:mm:ss"
$Results.PassRate = $passRate

$reportFile = "E:\appData\health-manager-system\test-results\integration\retest\comprehensive-test-results.json"
$Results | ConvertTo-Json -Depth 10 | Out-File -FilePath $reportFile -Encoding UTF8

Write-Host "`nReport saved to: $reportFile" -ForegroundColor Gray
Write-Host "Test completed at: $($Results.EndTime)`n" -ForegroundColor Gray
