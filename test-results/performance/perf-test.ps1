# Performance Test Script - Health Manager System
param(
    [int]$Users = 10,
    [int]$Seconds = 30
)

$BaseUrl = "http://localhost:8080"
$ResultsDir = "E:\appData\health-manager-system\test-results\performance"
$Timestamp = Get-Date -Format "yyyyMMdd_HHmmss"

Write-Host "=== Performance Test Started ===" -ForegroundColor Cyan
Write-Host "Base URL: $BaseUrl"
Write-Host "Concurrent Users: $Users"
Write-Host "Duration: $Seconds seconds"

# Test single request
function Test-Request {
    param($Url, $Method, $Name)
    
    $sw = [System.Diagnostics.Stopwatch]::StartNew()
    $status = 0
    $success = $false
    
    try {
        $headers = @{"Content-Type" = "application/json"}
        if ($Method -eq "GET") {
            $resp = Invoke-WebRequest -Uri $Url -Method GET -Headers $headers -TimeoutSec 10 -UseBasicParsing
        } else {
            $body = '{"test":"data"}'
            $resp = Invoke-WebRequest -Uri $Url -Method POST -Headers $headers -Body $body -TimeoutSec 10 -UseBasicParsing
        }
        $status = [int]$resp.StatusCode
        $success = $status -ge 200 -and $status -lt 400
    }
    catch {
        if ($_.Exception.Response) {
            $status = [int]$_.Exception.Response.StatusCode
        }
        $success = $false
    }
    
    $sw.Stop()
    
    return @{
        Name = $Name
        Time = $sw.ElapsedMilliseconds
        Status = $status
        Success = $success
    }
}

# Baseline Test
Write-Host "`n--- Baseline Test ---" -ForegroundColor Yellow

$Endpoints = @(
    @{Url = "$BaseUrl/api/user/profile"; Method = "GET"; Name = "GET /api/user/profile"},
    @{Url = "$BaseUrl/api/health/records"; Method = "GET"; Name = "GET /api/health/records"},
    @{Url = "$BaseUrl/api/approval/pending"; Method = "GET"; Name = "GET /api/approval/pending"}
)

$BaselineResults = @()
foreach ($ep in $Endpoints) {
    Write-Host "Testing $($ep.Name)..."
    $times = @()
    $successes = 0
    
    for ($i = 0; $i -lt 5; $i++) {
        $result = Test-Request -Url $ep.Url -Method $ep.Method -Name $ep.Name
        $times += $result.Time
        if ($result.Success) { $successes++ }
        Start-Sleep -Milliseconds 100
    }
    
    $avg = [math]::Round(($times | Measure-Object -Average).Average, 2)
    $min = ($times | Measure-Object -Minimum).Minimum
    $max = ($times | Measure-Object -Maximum).Maximum
    $rate = [math]::Round(($successes / 5) * 100, 2)
    
    $BaselineResults += @{
        Endpoint = $ep.Name
        AvgMs = $avg
        MinMs = $min
        MaxMs = $max
        SuccessRate = $rate
    }
    
    Write-Host "  Avg: ${avg}ms, Min: ${min}ms, Max: ${max}ms, Success: ${rate}%"
}

# Concurrent Test
Write-Host "`n--- Concurrent Test ($Users users) ---" -ForegroundColor Yellow

$Jobs = @()
$EndTime = (Get-Date).AddSeconds($Seconds)

for ($i = 0; $i -lt $Users; $i++) {
    $job = Start-Job -ScriptBlock {
        param($BaseUrl, $EndTime, $UserId)
        $results = @()
        
        while ((Get-Date) -lt $EndTime) {
            $eps = @(
                "$BaseUrl/api/user/profile",
                "$BaseUrl/api/health/records"
            )
            
            foreach ($epUrl in $eps) {
                $sw = [System.Diagnostics.Stopwatch]::StartNew()
                $status = 0
                $success = $false
                
                try {
                    $resp = Invoke-WebRequest -Uri $epUrl -Method GET -TimeoutSec 10 -UseBasicParsing
                    $status = [int]$resp.StatusCode
                    $success = $status -ge 200 -and $status -lt 400
                }
                catch {
                    if ($_.Exception.Response) {
                        $status = [int]$_.Exception.Response.StatusCode
                    }
                }
                
                $sw.Stop()
                
                $results += @{
                    Time = $sw.ElapsedMilliseconds
                    Status = $status
                    Success = $success
                    UserId = $UserId
                }
                
                Start-Sleep -Milliseconds (Get-Random -Minimum 50 -Maximum 200)
            }
        }
        
        return $results
    } -ArgumentList $BaseUrl, $EndTime, $i
    
    $Jobs += $job
}

Write-Host "Waiting for jobs to complete..."
$ConcurrentResults = @()
foreach ($job in $Jobs) {
    $output = Wait-Job $job | Receive-Job
    if ($output) {
        $ConcurrentResults += $output
    }
    Remove-Job $job
}

Write-Host "Total requests: $($ConcurrentResults.Count)"

# Analyze concurrent results
if ($ConcurrentResults.Count -gt 0) {
    $times = $ConcurrentResults | ForEach-Object { $_.Time }
    $successes = ($ConcurrentResults | Where-Object { $_.Success }).Count
    $total = $ConcurrentResults.Count
    
    $avgTime = [math]::Round(($times | Measure-Object -Average).Average, 2)
    $minTime = ($times | Measure-Object -Minimum).Minimum
    $maxTime = ($times | Measure-Object -Maximum).Maximum
    
    # Calculate P95
    $sorted = $times | Sort-Object
    $p95Index = [int]($sorted.Count * 0.95)
    $p95Time = $sorted[$p95Index]
    
    $successRate = [math]::Round(($successes / $total) * 100, 2)
    $rps = [math]::Round($total / $Seconds, 2)
    
    Write-Host "`nConcurrent Test Results:"
    Write-Host "  Total Requests: $total"
    Write-Host "  Avg Response: ${avgTime}ms"
    Write-Host "  Min Response: ${minTime}ms"
    Write-Host "  Max Response: ${maxTime}ms"
    Write-Host "  P95 Response: ${p95Time}ms"
    Write-Host "  Success Rate: ${successRate}%"
    Write-Host "  Throughput: ${rps} RPS"
} else {
    $avgTime = 0
    $minTime = 0
    $maxTime = 0
    $p95Time = 0
    $successRate = 0
    $rps = 0
}

# Get service status
$Port8080 = netstat -ano | Select-String ":8080.*LISTEN"
$Port8081 = netstat -ano | Select-String ":8081.*LISTEN"
$Port8082 = netstat -ano | Select-String ":8082.*LISTEN"
$Port8083 = netstat -ano | Select-String ":8083.*LISTEN"

$Status8080 = if($Port8080){"Running"}else{"Stopped"}
$Status8081 = if($Port8081){"Running"}else{"Stopped"}
$Status8082 = if($Port8082){"Running"}else{"Stopped"}
$Status8083 = if($Port8083){"Running"}else{"Stopped"}

# Save CSV
$CsvPath = "$ResultsDir\performance-data-$Timestamp.csv"
$CsvContent = "TestType,Endpoint,ConcurrentUsers,AvgMs,MinMs,MaxMs,P95Ms,SuccessRate,ThroughputRPS`r`n"

foreach ($r in $BaselineResults) {
    $CsvContent += "Baseline,$($r.Endpoint),1,$($r.AvgMs),$($r.MinMs),$($r.MaxMs),N/A,$($r.SuccessRate),N/A`r`n"
}

if ($ConcurrentResults.Count -gt 0) {
    $CsvContent += "Concurrent,Mixed Endpoints,$Users,$avgTime,$minTime,$maxTime,$p95Time,$successRate,$rps`r`n"
}

[System.IO.File]::WriteAllText($CsvPath, $CsvContent, [System.Text.Encoding]::UTF8)
Write-Host "`nCSV saved: $CsvPath"

# Generate Report
$ReportPath = "$ResultsDir\PERFORMANCE_TEST_REPORT.md"
$TestTime = Get-Date -Format "yyyy-MM-dd HH:mm:ss"

$Report = @"
# Performance Test Report

## Test Overview

- **Test Time**: $TestTime
- **Test Environment**: Windows Server
- **Base URL**: $BaseUrl
- **Concurrent Users**: $Users
- **Test Duration**: $Seconds seconds

## Service Status

| Service | Port | Status |
|---------|------|--------|
| Gateway | 8080 | $Status8080 |
| Auth | 8081 | $Status8081 |
| User | 8082 | $Status8082 |
| Health Data | 8083 | $Status8083 |

## Test Results

### Baseline Test (Single User)

| Endpoint | Avg Response(ms) | Min(ms) | Max(ms) | Success Rate |
|----------|------------------|---------|---------|--------------|
"@

foreach ($r in $BaselineResults) {
    $Report += "`n| $($r.Endpoint) | $($r.AvgMs) | $($r.MinMs) | $($r.MaxMs) | $($r.SuccessRate)% |"
}

$Report += @"

### Concurrent Test ($Users Users)

| Metric | Value |
|--------|-------|
| Total Requests | $(if($ConcurrentResults.Count -gt 0){$ConcurrentResults.Count}else{0}) |
| Avg Response Time | ${avgTime}ms |
| Min Response Time | ${minTime}ms |
| Max Response Time | ${maxTime}ms |
| P95 Response Time | ${p95Time}ms |
| Success Rate | ${successRate}% |
| Throughput | ${rps} RPS |

## Performance Evaluation

### Evaluation Criteria

| Grade | P95 Response Time | Throughput | Error Rate |
|-------|-------------------|------------|------------|
| Excellent | < 300ms | > 1000 RPS | < 0.1% |
| Good | < 500ms | > 500 RPS | < 1% |
| Needs Optimization | > 500ms | < 500 RPS | > 1% |

### Current Status

$(if ($successRate -lt 95) {
"**WARNING**: High error rate detected ($successRate%)
- Possible cause: Auth service (8081) is not running
- Most endpoints return 401 Unauthorized errors
" 
})

## Optimization Recommendations

1. **Start Auth Service**: Ensure Auth service (8081) is running
2. **Database Optimization**: Add indexes, optimize queries
3. **Caching Strategy**: Use Redis for hot data
4. **Connection Pool**: Configure database connection pool
5. **Monitoring**: Add APM monitoring and alerts

## Test Files

- Test Script: `perf-test.ps1`
- Raw Data: `performance-data-$Timestamp.csv`
- Test Report: `PERFORMANCE_TEST_REPORT.md`

---
*Report generated at: $(Get-Date -Format "yyyy-MM-dd HH:mm:ss")*
"@

[System.IO.File]::WriteAllText($ReportPath, $Report, [System.Text.Encoding]::UTF8)
Write-Host "`nReport saved: $ReportPath"

Write-Host "`n=== Performance Test Completed ===" -ForegroundColor Green
