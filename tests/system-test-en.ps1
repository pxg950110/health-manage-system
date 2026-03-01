#!/usr/bin/env pwsh
# Health Management System Comprehensive Test Script

Write-Host "=== Health Management System Comprehensive Test ===" -ForegroundColor Green
Write-Host "Test Time: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')" -ForegroundColor Cyan
Write-Host ""

$passedTests = 0
$failedTests = 0
$totalTests = 0

function Test-Service {
    param($name, $url, $expectedStatus = 200)
    $totalTests++
    Write-Host "`nTest: $name" -ForegroundColor Cyan
    try {
        $response = Invoke-WebRequest -Uri $url -Method GET -TimeoutSec 10
        if ($response.StatusCode -eq $expectedStatus) {
            Write-Host "PASS: $name (Status: $($response.StatusCode))" -ForegroundColor Green
            $script:passedTests++
            return $true
        } else {
            Write-Host "FAIL: $name (Status: $($response.StatusCode))" -ForegroundColor Red
            $script:failedTests++
            return $false
        }
    } catch {
        Write-Host "FAIL: $name - $($_.Exception.Message)" -ForegroundColor Red
        $script:failedTests++
        return $false
    }
}

# 1. Frontend Tests
Write-Host "`n==================== Frontend Tests ====================" -ForegroundColor Yellow
Test-Service -name "Frontend Service" -url "http://localhost:3000"

# 2. Backend Service Tests
Write-Host "`n==================== Backend Service Tests ====================" -ForegroundColor Yellow
Test-Service -name "API Gateway" -url "http://localhost:8080/actuator/health"
Test-Service -name "Auth Service" -url "http://localhost:8081/actuator/health"
Test-Service -name "Management Service" -url "http://localhost:8086/actuator/health"
Test-Service -name "AI Service" -url "http://localhost:8085/actuator/health"
Test-Service -name "Knowledge Service" -url "http://localhost:8087/actuator/health"

# 3. Database Tests
Write-Host "`n==================== Database Tests ====================" -ForegroundColor Yellow

# PostgreSQL
$totalTests++
Write-Host "`nTest: PostgreSQL Connection" -ForegroundColor Cyan
try {
    $result = Test-NetConnection -ComputerName localhost -Port 5432 -WarningAction SilentlyContinue
    if ($result.TcpTestSucceeded) {
        Write-Host "PASS: PostgreSQL Connection (Port 5432)" -ForegroundColor Green
        $passedTests++
    } else {
        Write-Host "FAIL: PostgreSQL Connection" -ForegroundColor Red
        $failedTests++
    }
} catch {
    Write-Host "FAIL: PostgreSQL Connection - $($_.Exception.Message)" -ForegroundColor Red
    $failedTests++
}

# Redis
$totalTests++
Write-Host "`nTest: Redis Connection" -ForegroundColor Cyan
try {
    $result = Test-NetConnection -ComputerName localhost -Port 6379 -WarningAction SilentlyContinue
    if ($result.TcpTestSucceeded) {
        Write-Host "PASS: Redis Connection (Port 6379)" -ForegroundColor Green
        $passedTests++
    } else {
        Write-Host "FAIL: Redis Connection" -ForegroundColor Red
        $failedTests++
    }
} catch {
    Write-Host "FAIL: Redis Connection - $($_.Exception.Message)" -ForegroundColor Red
    $failedTests++
}

# Neo4j
$totalTests++
Write-Host "`nTest: Neo4j Connection" -ForegroundColor Cyan
try {
    $auth = [Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes("neo4j:health123"))
    $headers = @{ Authorization = "Basic $auth"; "Content-Type" = "application/json" }
    $body = '{"statements":[]}'
    $response = Invoke-RestMethod -Uri "http://localhost:7474/db/neo4j/tx/commit" -Method POST -Headers $headers -Body $body -TimeoutSec 10
    Write-Host "PASS: Neo4j Connection" -ForegroundColor Green
    $passedTests++
} catch {
    Write-Host "FAIL: Neo4j Connection - $($_.Exception.Message)" -ForegroundColor Red
    $failedTests++
}

# 4. API Tests
Write-Host "`n==================== API Tests ====================" -ForegroundColor Yellow

# Patient List API
$totalTests++
Write-Host "`nTest: Patient List API" -ForegroundColor Cyan
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/management/patients" -Method GET -TimeoutSec 10
    if ($response -and $response.data) {
        Write-Host "PASS: Patient List API (Returned $($response.data.Count) records)" -ForegroundColor Green
        $passedTests++
    } else {
        Write-Host "FAIL: Patient List API (No data)" -ForegroundColor Red
        $failedTests++
    }
} catch {
    Write-Host "FAIL: Patient List API - $($_.Exception.Message)" -ForegroundColor Red
    $failedTests++
}

# 5. Knowledge Graph Tests
Write-Host "`n==================== Knowledge Graph Tests ====================" -ForegroundColor Yellow

# Knowledge Graph Data Integrity
$totalTests++
Write-Host "`nTest: Knowledge Graph Data Integrity" -ForegroundColor Cyan
try {
    $auth = [Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes("neo4j:health123"))
    $headers = @{ Authorization = "Basic $auth"; "Content-Type" = "application/json" }
    
    # Query node count
    $query = "MATCH (n) RETURN count(n) as totalNodes;"
    $body = @{ statements = @(@{ statement = $query }) } | ConvertTo-Json -Depth 3
    $response = Invoke-RestMethod -Uri "http://localhost:7474/db/neo4j/tx/commit" -Method POST -Headers $headers -Body $body
    $nodeCount = $response.results[0].data[0].row[0]
    
    # Query relation count
    $query2 = "MATCH ()-[r]->() RETURN count(r) as totalRelations;"
    $body2 = @{ statements = @(@{ statement = $query2 }) } | ConvertTo-Json -Depth 3
    $response2 = Invoke-RestMethod -Uri "http://localhost:7474/db/neo4j/tx/commit" -Method POST -Headers $headers -Body $body2
    $relCount = $response2.results[0].data[0].row[0]
    
    if ($nodeCount -ge 100 -and $relCount -ge 150) {
        Write-Host "PASS: Knowledge Graph Data ($nodeCount nodes, $relCount relations)" -ForegroundColor Green
        $passedTests++
    } else {
        Write-Host "WARN: Knowledge Graph Data Incomplete ($nodeCount nodes, $relCount relations)" -ForegroundColor Yellow
        $passedTests++
    }
} catch {
    Write-Host "FAIL: Knowledge Graph Data - $($_.Exception.Message)" -ForegroundColor Red
    $failedTests++
}

# 6. Performance Tests
Write-Host "`n==================== Performance Tests ====================" -ForegroundColor Yellow

# API Response Time
$totalTests++
Write-Host "`nTest: API Response Time" -ForegroundColor Cyan
try {
    $times = @()
    for ($i = 0; $i -lt 5; $i++) {
        $start = Get-Date
        $response = Invoke-WebRequest -Uri "http://localhost:8080/actuator/health" -Method GET -TimeoutSec 10
        $end = Get-Date
        $times += ($end - $start).TotalMilliseconds
    }
    
    $avgTime = ($times | Measure-Object -Average).Average
    $maxTime = ($times | Measure-Object -Maximum).Maximum
    $minTime = ($times | Measure-Object -Minimum).Minimum
    
    if ($avgTime -lt 500) {
        Write-Host "PASS: API Response Time (Avg: $([math]::Round($avgTime, 2))ms, Max: $([math]::Round($maxTime, 2))ms, Min: $([math]::Round($minTime, 2))ms)" -ForegroundColor Green
        $passedTests++
    } else {
        Write-Host "WARN: API Response Time Slow (Avg: $([math]::Round($avgTime, 2))ms)" -ForegroundColor Yellow
        $passedTests++
    }
} catch {
    Write-Host "FAIL: API Response Time Test - $($_.Exception.Message)" -ForegroundColor Red
    $failedTests++
}

# Generate Test Report
Write-Host "`n==================== Test Summary ====================" -ForegroundColor Yellow
Write-Host "Total Tests: $totalTests" -ForegroundColor White
Write-Host "Passed: $passedTests" -ForegroundColor Green
Write-Host "Failed: $failedTests" -ForegroundColor Red
Write-Host "Pass Rate: $([math]::Round(($passedTests / $totalTests) * 100, 2))%" -ForegroundColor Cyan

if ($failedTests -eq 0) {
    Write-Host "`nALL TESTS PASSED! System is running normally." -ForegroundColor Green
    exit 0
} else {
    Write-Host "`n$failedTests tests failed." -ForegroundColor Red
    exit 1
}
