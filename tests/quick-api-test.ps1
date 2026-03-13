# Quick API Test for Health Management System
# Simple test without encoding issues

$ErrorActionPreference = "Continue"
$passed = 0
$failed = 0
$results = @()

function Test-API {
    param($name, $url, $method = "GET", $body = $null)

    Write-Host "Testing: $name" -ForegroundColor Cyan
    try {
        if ($body) {
            $response = Invoke-RestMethod -Uri $url -Method $method -Body $body -ContentType "application/json" -TimeoutSec 10
        } else {
            $response = Invoke-RestMethod -Uri $url -Method $method -TimeoutSec 10
        }
        Write-Host "  PASS: $name" -ForegroundColor Green
        $script:passed++
        $results += [PSCustomObject]@{
            Test = $name
            Status = "PASS"
            URL = $url
        }
        return $response
    } catch {
        Write-Host "  FAIL: $name - $($_.Exception.Message)" -ForegroundColor Red
        $script:failed++
        $results += [PSCustomObject]@{
            Test = $name
            Status = "FAIL"
            URL = $url
            Error = $_.Exception.Message
        }
        return $null
    }
}

Write-Host "=== Health Management System API Test ===" -ForegroundColor Yellow
Write-Host "Time: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')" -ForegroundColor Cyan
Write-Host ""

# Test 1: Frontend
Write-Host "`n--- Frontend Tests ---" -ForegroundColor Yellow
Test-API -name "Frontend Service" -url "http://localhost:3000"

# Test 2: Backend Services
Write-Host "`n--- Backend Services ---" -ForegroundColor Yellow
Test-API -name "API Gateway" -url "http://localhost:8080/actuator/health"
Test-API -name "Auth Service" -url "http://localhost:8081/actuator/health"

# Test 3: Login API (may need CSRF handling)
Write-Host "`n--- Auth Tests ---" -ForegroundColor Yellow
try {
    $loginBody = @{
        username = "admin"
        password = "admin123"
    } | ConvertTo-Json

    $token = Test-API -name "Login API" -url "http://localhost:8080/api/auth/login" -method "POST" -body $loginBody

    if ($token) {
        Write-Host "  Login successful, token received" -ForegroundColor Green
    }
} catch {
    Write-Host "  Login test requires CSRF token handling" -ForegroundColor Yellow
}

# Summary
Write-Host "`n=== Test Summary ===" -ForegroundColor Yellow
Write-Host "Passed: $passed" -ForegroundColor Green
Write-Host "Failed: $failed" -ForegroundColor Red
Write-Host "Total: $($passed + $failed)" -ForegroundColor Cyan

# Export results
$results | Export-Csv -Path "test-results/quick-api-test-$(Get-Date -Format 'yyyyMMdd-HHmmss').csv" -NoTypeInformation
Write-Host "`nResults saved to: test-results/quick-api-test-*.csv" -ForegroundColor Cyan
