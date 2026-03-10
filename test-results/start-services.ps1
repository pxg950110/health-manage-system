# Phase 3 Service Startup Script
# Start all new microservices

$services = @(
    @{Name="health-user-center"; Port=8082},
    @{Name="health-data-center"; Port=8083},
    @{Name="health-intelligence"; Port=8084},
    @{Name="health-support"; Port=8085}
)

$projectRoot = "E:\appData\health-manager-system\health-parent"
$logDir = "E:\appData\health-manager-system\test-results"

Write-Output "========================================" | Tee-Object -FilePath "$logDir\service-startup-report.log"
Write-Output "Phase 3 - Service Startup Test" | Tee-Object -FilePath "$logDir\service-startup-report.log" -Append
Write-Output "Started at: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')" | Tee-Object -FilePath "$logDir\service-startup-report.log" -Append
Write-Output "========================================" | Tee-Object -FilePath "$logDir\service-startup-report.log" -Append
Write-Output "" | Tee-Object -FilePath "$logDir\service-startup-report.log" -Append

foreach ($service in $services) {
    $serviceName = $service.Name
    $port = $service.Port
    $servicePath = "$projectRoot\$serviceName"
    
    Write-Output "Starting $serviceName on port $port..." | Tee-Object -FilePath "$logDir\service-startup-report.log" -Append
    
    # Start service in background
    $job = Start-Job -ScriptBlock {
        param($path, $name, $logDir)
        Set-Location $path
        mvn spring-boot:run 2>&1 | Out-File -FilePath "$logDir\$name-startup.log" -Encoding UTF8
    } -ArgumentList $servicePath, $serviceName, $logDir
    
    Write-Output "  Job ID: $($job.Id)" | Tee-Object -FilePath "$logDir\service-startup-report.log" -Append
    
    # Wait a bit before starting next service
    Start-Sleep -Seconds 5
}

Write-Output "" | Tee-Object -FilePath "$logDir\service-startup-report.log" -Append
Write-Output "All services started. Waiting 60 seconds for initialization..." | Tee-Object -FilePath "$logDir\service-startup-report.log" -Append
Start-Sleep -Seconds 60

# Check service status
Write-Output "" | Tee-Object -FilePath "$logDir\service-startup-report.log" -Append
Write-Output "Checking service status..." | Tee-Object -FilePath "$logDir\service-startup-report.log" -Append
Write-Output "----------------------------------------" | Tee-Object -FilePath "$logDir\service-startup-report.log" -Append

foreach ($service in $services) {
    $port = $service.Port
    $serviceName = $service.Name
    
    $portStatus = netstat -ano | Select-String ":$port" | Select-Object -First 1
    
    if ($portStatus) {
        Write-Output "✓ $serviceName (port $port): LISTENING" | Tee-Object -FilePath "$logDir\service-startup-report.log" -Append
    } else {
        Write-Output "✗ $serviceName (port $port): NOT STARTED" | Tee-Object -FilePath "$logDir\service-startup-report.log" -Append
    }
}

Write-Output "" | Tee-Object -FilePath "$logDir\service-startup-report.log" -Append
Write-Output "Startup test completed at: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')" | Tee-Object -FilePath "$logDir\service-startup-report.log" -Append
