#!/usr/bin/env pwsh
# 健康管理系统全面测试脚本
# 测试范围：前端、后端、数据库、接口性能

param(
    [string]$TestType = "all",  # all, frontend, backend, database, performance
    [string]$ReportPath = "test-results"
)

# 测试配置
$Config = @{
    FrontendUrl = "http://localhost:3000"
    ApiGatewayUrl = "http://localhost:8080"
    AuthServiceUrl = "http://localhost:8081"
    ManagementServiceUrl = "http://localhost:8086"
    AIServiceUrl = "http://localhost:8085"
    KnowledgeServiceUrl = "http://localhost:8087"
    PostgreSQLHost = "localhost"
    PostgreSQLPort = 5432
    RedisHost = "localhost"
    RedisPort = 6379
    Neo4jUrl = "http://localhost:7474"
    Neo4jBoltUrl = "bolt://localhost:7687"
    Neo4jUser = "neo4j"
    Neo4jPassword = "health123"
}

# 测试结果
$TestResults = @{
    TotalTests = 0
    PassedTests = 0
    FailedTests = 0
    Warnings = 0
    StartTime = Get-Date
    EndTime = $null
    Tests = @()
}

# 颜色输出函数
function Write-ColorOutput {
    param(
        [string]$Message,
        [string]$Color = "White"
    )
    Write-Host $Message -ForegroundColor $Color
}

# 测试函数
function Invoke-Test {
    param(
        [string]$TestName,
        [scriptblock]$TestScript,
        [string]$Category
    )
    
    $TestResults.TotalTests++
    $testResult = @{
        Name = $TestName
        Category = $Category
        Status = "Unknown"
        Duration = $null
        Message = ""
        Error = $null
    }
    
    $startTime = Get-Date
    
    try {
        Write-ColorOutput "`n▶ 测试: $TestName" "Cyan"
        $result = & $TestScript
        
        if ($result.Success) {
            $testResult.Status = "Passed"
            $TestResults.PassedTests++
            Write-ColorOutput "✅ 通过: $TestName" "Green"
            if ($result.Message) {
                Write-ColorOutput "  $($_result.Message)" "Gray"
            }
        } else {
            $testResult.Status = "Failed"
            $TestResults.FailedTests++
            Write-ColorOutput "❌ 失败: $TestName" "Red"
            if ($result.Message) {
                Write-ColorOutput "  $($result.Message)" "Red"
            }
        }
        
        $testResult.Message = $result.Message
        $testResult.Error = $result.Error
    } catch {
        $testResult.Status = "Error"
        $TestResults.FailedTests++
        Write-ColorOutput "❌ 错误: $TestName" "Red"
        Write-ColorOutput "  $($_.Exception.Message)" "Red"
        $testResult.Error = $_.Exception.Message
    }
    
    $endTime = Get-Date
    $testResult.Duration = ($endTime - $startTime).TotalMilliseconds
    
    $TestResults.Tests += $testResult
    
    return $testResult
}

# 1. 前端测试
function Test-Frontend {
    Write-ColorOutput "`n==================== 前端测试 ====================" "Yellow"
    
    # 测试前端服务可访问性
    Invoke-Test -TestName "前端服务可访问性" -Category "Frontend" -TestScript {
        try {
            $response = Invoke-WebRequest -Uri $Config.FrontendUrl -Method GET -TimeoutSec 10
            return @{ Success = $true; Message = "前端服务响应正常，状态码: $($response.StatusCode)" }
        } catch {
            return @{ Success = $false; Message = "前端服务不可访问: $($_.Exception.Message)" }
        }
    }
    
    # 测试前端资源加载
    Invoke-Test -TestName "前端静态资源加载" -Category "Frontend" -TestScript {
        try {
            $jsUrl = "$($Config.FrontendUrl)/src/main.ts"
            $response = Invoke-WebRequest -Uri $jsUrl -Method GET -TimeoutSec 10
            return @{ Success = $true; Message = "静态资源加载正常" }
        } catch {
            return @{ Success = $false; Message = "静态资源加载失败" }
        }
    }
    
    # 测试前端页面渲染
    Invoke-Test -TestName "前端HTML页面渲染" -Category "Frontend" -TestScript {
        try {
            $response = Invoke-WebRequest -Uri $Config.FrontendUrl -Method GET -TimeoutSec 10
            $html = $response.Content
            
            if ($html -match "<!DOCTYPE html>" -and $html -match "<div id=") {
                return @{ Success = $true; Message = "HTML页面渲染正常" }
            } else {
                return @{ Success = $false; Message = "HTML页面格式异常" }
            }
        } catch {
            return @{ Success = $false; Message = "页面渲染失败: $($_.Exception.Message)" }
        }
    }
}

# 2. 后端服务测试
function Test-Backend {
    Write-ColorOutput "`n==================== 后端服务测试 ====================" "Yellow"
    
    $services = @(
        @{ Name = "API Gateway"; Url = $Config.ApiGatewayUrl },
        @{ Name = "Auth Service"; Url = $Config.AuthServiceUrl },
        @{ Name = "Management Service"; Url = $Config.ManagementServiceUrl },
        @{ Name = "AI Service"; Url = $Config.AIServiceUrl },
        @{ Name = "Knowledge Service"; Url = $Config.KnowledgeServiceUrl }
    )
    
    foreach ($service in $services) {
        Invoke-Test -TestName "$($service.Name) 健康检查" -Category "Backend" -TestScript {
            try {
                $response = Invoke-RestMethod -Uri "$($service.Url)/actuator/health" -Method GET -TimeoutSec 10
                if ($response.status -eq "UP") {
                    return @{ Success = $true; Message = "$($service.Name) 状态: UP" }
                } else {
                    return @{ Success = $false; Message = "$($service.Name) 状态: $($response.status)" }
                }
            } catch {
                return @{ Success = $false; Message = "$($service.Name) 不可访问: $($_.Exception.Message)" }
            }
        }
    }
}

# 3. 数据库测试
function Test-Database {
    Write-ColorOutput "`n==================== 数据库测试 ====================" "Yellow"
    
    # PostgreSQL测试
    Invoke-Test -TestName "PostgreSQL连接测试" -Category "Database" -TestScript {
        try {
            $connectionString = "Host=$($Config.PostgreSQLHost);Port=$($Config.PostgreSQLPort);Username=postgres;Password=123456;Database=postgres"
            # 这里简化测试，实际应该使用Npgsql或psql命令
            $result = Test-NetConnection -ComputerName $Config.PostgreSQLHost -Port $Config.PostgreSQLPort
            if ($result.TcpTestSucceeded) {
                return @{ Success = $true; Message = "PostgreSQL端口 $($_Config.PostgreSQLPort) 可访问" }
            } else {
                return @{ Success = $false; Message = "PostgreSQL端口不可访问" }
            }
        } catch {
            return @{ Success = $false; Message = "PostgreSQL连接失败: $($_.Exception.Message)" }
        }
    }
    
    # Redis测试
    Invoke-Test -TestName "Redis连接测试" -Category "Database" -TestScript {
        try {
            $result = Test-NetConnection -ComputerName $Config.RedisHost -Port $Config.RedisPort
            if ($result.TcpTestSucceeded) {
                return @{ Success = $true; Message = "Redis端口 $($_Config.RedisPort) 可访问" }
            } else {
                return @{ Success = $false; Message = "Redis端口不可访问" }
            }
        } catch {
            return @{ Success = $false; Message = "Redis连接失败: $($_.Exception.Message)" }
        }
    }
    
    # Neo4j测试
    Invoke-Test -TestName "Neo4j连接测试" -Category "Database" -TestScript {
        try {
            $auth = [Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes("$($Config.Neo4jUser):$($Config.Neo4jPassword)"))
            $headers = @{ Authorization = "Basic $auth" }
            $response = Invoke-RestMethod -Uri "$($Config.Neo4jUrl)/db/neo4j/tx/commit" -Method POST -Headers $headers -Body '{"statements":[]}' -ContentType "application/json" -TimeoutSec 10
            return @{ Success = $true; Message = "Neo4j连接正常" }
        } catch {
            return @{ Success = $false; Message = "Neo4j连接失败: $($_.Exception.Message)" }
        }
    }
    
    # Neo4j数据完整性测试
    Invoke-Test -TestName "Neo4j知识图谱数据完整性" -Category "Database" -TestScript {
        try {
            $auth = [Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes("$($Config.Neo4jUser):$($Config.Neo4jPassword)"))
            $headers = @{ Authorization = "Basic $auth"; "Content-Type" = "application/json" }
            
            # 查询节点总数
            $query = "MATCH (n) RETURN count(n) as totalNodes;"
            $body = @{ statements = @(@{ statement = $query }) } | ConvertTo-Json -Depth 3
            $response = Invoke-RestMethod -Uri "$($Config.Neo4jUrl)/db/neo4j/tx/commit" -Method POST -Headers $headers -Body $body
            $nodeCount = $response.results[0].data[0].row[0]
            
            # 查询关系总数
            $query2 = "MATCH ()-[r]->() RETURN count(r) as totalRelations;"
            $body2 = @{ statements = @(@{ statement = $query2 }) } | ConvertTo-Json -Depth 3
            $response2 = Invoke-RestMethod -Uri "$($Config.Neo4jUrl)/db/neo4j/tx/commit" -Method POST -Headers $headers -Body $body2
            $relCount = $response2.results[0].data[0].row[0]
            
            if ($nodeCount -ge 100 -and $relCount -ge 150) {
                return @{ Success = $true; Message = "知识图谱数据完整: $nodeCount 个节点, $relCount 个关系" }
            } else {
                return @{ Success = $false; Message = "知识图谱数据不完整: $nodeCount 个节点, $relCount 个关系" }
            }
        } catch {
            return @{ Success = $false; Message = "数据完整性检查失败: $($_.Exception.Message)" }
        }
    }
}

# 4. API接口测试
function Test-API {
    Write-ColorOutput "`n==================== API接口测试 ====================" "Yellow"
    
    # 测试患者API
    Invoke-Test -TestName "患者列表查询API" -Category "API" -TestScript {
        try {
            $response = Invoke-RestMethod -Uri "$($Config.ApiGatewayUrl)/api/management/patients" -Method GET -TimeoutSec 10
            if ($response -and $response.data) {
                return @{ Success = $true; Message = "患者列表查询成功，返回 $($response.data.Count) 条数据" }
            } else {
                return @{ Success = $false; Message = "患者列表查询失败" }
            }
        } catch {
            return @{ Success = $false; Message = "患者列表API调用失败: $($_.Exception.Message)" }
        }
    }
    
    # 测试患者创建API
    Invoke-Test -TestName "患者创建API" -Category "API" -TestScript {
        try {
            $patient = @{
                name = "测试患者"
                gender = "男"
                age = 30
                phone = "13800138000"
            }
            $body = $patient | ConvertTo-Json
            $response = Invoke-RestMethod -Uri "$($Config.ApiGatewayUrl)/api/management/patients" -Method POST -Body $body -ContentType "application/json" -TimeoutSec 10
            if ($response -and $response.id) {
                return @{ Success = $true; Message = "患者创建成功，ID: $($response.id)" }
            } else {
                return @{ Success = $false; Message = "患者创建失败" }
            }
        } catch {
            return @{ Success = $false; Message = "患者创建API调用失败: $($_.Exception.Message)" }
        }
    }
    
    # 测试知识图谱API
    Invoke-Test -TestName "知识图谱查询API" -Category "API" -TestScript {
        try {
            $auth = [Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes("$($Config.Neo4jUser):$($Config.Neo4jPassword)"))
            $headers = @{ Authorization = "Basic $auth"; "Content-Type" = "application/json" }
            $query = "MATCH (d:Disease {code: 'I10'}) RETURN d.name as name LIMIT 1;"
            $body = @{ statements = @(@{ statement = $query }) } | ConvertTo-Json -Depth 3
            $response = Invoke-RestMethod -Uri "$($Config.Neo4jUrl)/db/neo4j/tx/commit" -Method POST -Headers $headers -Body $body
            
            if ($response.results[0].data.Count -gt 0) {
                return @{ Success = $true; Message = "知识图谱查询成功" }
            } else {
                return @{ Success = $false; Message = "知识图谱查询无数据" }
            }
        } catch {
            return @{ Success = $false; Message = "知识图谱API调用失败: $($_.Exception.Message)" }
        }
    }
}

# 5. 性能测试
function Test-Performance {
    Write-ColorOutput "`n==================== 性能测试 ====================" "Yellow"
    
    # API响应时间测试
    Invoke-Test -TestName "API Gateway响应时间" -Category "Performance" -TestScript {
        try {
            $times = @()
            for ($i = 0; $i -lt 10; $i++) {
                $start = Get-Date
                $response = Invoke-WebRequest -Uri "$($Config.ApiGatewayUrl)/actuator/health" -Method GET -TimeoutSec 10
                $end = Get-Date
                $times += ($end - $start).TotalMilliseconds
            }
            
            $avgTime = ($times | Measure-Object -Average).Average
            $maxTime = ($times | Measure-Object -Maximum).Maximum
            $minTime = ($times | Measure-Object -Minimum).Minimum
            
            if ($avgTime -lt 500) {
                return @{ Success = $true; Message = "平均响应时间: $([math]::Round($avgTime, 2))ms, 最大: $([math]::Round($maxTime, 2))ms, 最小: $([math]::Round($minTime, 2))ms" }
            } else {
                return @{ Success = $false; Message = "响应时间过长: $([math]::Round($avgTime, 2))ms" }
            }
        } catch {
            return @{ Success = $false; Message = "性能测试失败: $($_.Exception.Message)" }
        }
    }
    
    # 前端加载时间测试
    Invoke-Test -TestName "前端页面加载时间" -Category "Performance" -TestScript {
        try {
            $start = Get-Date
            $response = Invoke-WebRequest -Uri $Config.FrontendUrl -Method GET -TimeoutSec 10
            $end = Get-Date
            $loadTime = ($end - $start).TotalMilliseconds
            
            if ($loadTime -lt 3000) {
                return @{ Success = $true; Message = "页面加载时间: $([math]::Round($loadTime, 2))ms" }
            } else {
                return @{ Success = $false; Message = "页面加载时间过长: $([math]::Round($loadTime, 2))ms" }
            }
        } catch {
            return @{ Success = $false; Message = "前端加载测试失败: $($_.Exception.Message)" }
        }
    }
    
    # 数据库查询性能测试
    Invoke-Test -TestName "Neo4j查询性能" -Category "Performance" -TestScript {
        try {
            $auth = [Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes("$($Config.Neo4jUser):$($Config.Neo4jPassword)"))
            $headers = @{ Authorization = "Basic $auth"; "Content-Type" = "application/json" }
            
            $times = @()
            for ($i = 0; $i -lt 10; $i++) {
                $start = Get-Date
                $query = "MATCH (d:Disease)-[r]->(n) RETURN d.name, type(r), n.name LIMIT 10;"
                $body = @{ statements = @(@{ statement = $query }) } | ConvertTo-Json -Depth 3
                $response = Invoke-RestMethod -Uri "$($Config.Neo4jUrl)/db/neo4j/tx/commit" -Method POST -Headers $headers -Body $body
                $end = Get-Date
                $times += ($end - $start).TotalMilliseconds
            }
            
            $avgTime = ($times | Measure-Object -Average).Average
            
            if ($avgTime -lt 1000) {
                return @{ Success = $true; Message = "平均查询时间: $([math]::Round($avgTime, 2))ms" }
            } else {
                return @{ Success = $false; Message = "查询时间过长: $([math]::Round($avgTime, 2))ms" }
            }
        } catch {
            return @{ Success = $false; Message = "数据库性能测试失败: $($_.Exception.Message)" }
        }
    }
}

# 6. 集成测试
function Test-Integration {
    Write-ColorOutput "`n==================== 集成测试 ====================" "Yellow"
    
    # 测试完整业务流程
    Invoke-Test -TestName "患者管理完整流程" -Category "Integration" -TestScript {
        try {
            # 1. 创建患者
            $patient = @{
                name = "集成测试患者"
                gender = "女"
                age = 25
                phone = "13900139000"
            }
            $body = $patient | ConvertTo-Json
            $createResponse = Invoke-RestMethod -Uri "$($Config.ApiGatewayUrl)/api/management/patients" -Method POST -Body $body -ContentType "application/json" -TimeoutSec 10
            
            if (-not $createResponse.id) {
                return @{ Success = $false; Message = "患者创建失败" }
            }
            
            # 2. 查询患者
            $getResponse = Invoke-RestMethod -Uri "$($Config.ApiGatewayUrl)/api/management/patients/$($createResponse.id)" -Method GET -TimeoutSec 10
            
            if (-not $getResponse -or $getResponse.id -ne $createResponse.id) {
                return @{ Success = $false; Message = "患者查询失败" }
            }
            
            # 3. 更新患者
            $updatePatient = @{
                id = $createResponse.id
                name = "集成测试患者-已更新"
                gender = "女"
                age = 26
                phone = "13900139001"
            }
            $updateBody = $updatePatient | ConvertTo-Json
            $updateResponse = Invoke-RestMethod -Uri "$($Config.ApiGatewayUrl)/api/management/patients/$($createResponse.id)" -Method PUT -Body $updateBody -ContentType "application/json" -TimeoutSec 10
            
            if (-not $updateResponse -or $updateResponse.name -ne "集成测试患者-已更新") {
                return @{ Success = $false; Message = "患者更新失败" }
            }
            
            # 4. 删除患者
            $deleteResponse = Invoke-RestMethod -Uri "$($Config.ApiGatewayUrl)/api/management/patients/$($createResponse.id)" -Method DELETE -TimeoutSec 10
            
            return @{ Success = $true; Message = "患者CRUD完整流程测试通过" }
        } catch {
            return @{ Success = $false; Message = "集成测试失败: $($_.Exception.Message)" }
        }
    }
    
    # 测试知识图谱应用流程
    Invoke-Test -TestName "知识图谱应用流程" -Category "Integration" -TestScript {
        try {
            $auth = [Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes("$($Config.Neo4jUser):$($Config.Neo4jPassword)"))
            $headers = @{ Authorization = "Basic $auth"; "Content-Type" = "application/json" }
            
            # 1. 查询疾病症状
            $query1 = "MATCH (d:Disease {code: 'I10'})-[:CAUSES_SYMPTOM]->(s:Symptom) RETURN s.name LIMIT 5;"
            $body1 = @{ statements = @(@{ statement = $query1 }) } | ConvertTo-Json -Depth 3
            $response1 = Invoke-RestMethod -Uri "$($Config.Neo4jUrl)/db/neo4j/tx/commit" -Method POST -Headers $headers -Body $body1
            
            if ($response1.results[0].data.Count -eq 0) {
                return @{ Success = $false; Message = "疾病症状查询失败" }
            }
            
            # 2. 查询治疗药物
            $query2 = "MATCH (d:Disease {code: 'I10'})-[:TREATED_BY]->(m:Medication) RETURN m.name LIMIT 5;"
            $body2 = @{ statements = @(@{ statement = $query2 }) } | ConvertTo-Json -Depth 3
            $response2 = Invoke-RestMethod -Uri "$($Config.Neo4jUrl)/db/neo4j/tx/commit" -Method POST -Headers $headers -Body $body2
            
            if ($response2.results[0].data.Count -eq 0) {
                return @{ Success = $false; Message = "治疗药物查询失败" }
            }
            
            # 3. 查询药物相互作用
            $query3 = "MATCH (m1:Medication)-[r:INTERACTS_WITH]->(m2:Medication) RETURN m1.name, m2.name, r.severity LIMIT 5;"
            $body3 = @{ statements = @(@{ statement = $query3 }) } | ConvertTo-Json -Depth 3
            $response3 = Invoke-RestMethod -Uri "$($Config.Neo4jUrl)/db/neo4j/tx/commit" -Method POST -Headers $headers -Body $body3
            
            return @{ Success = $true; Message = "知识图谱应用流程测试通过" }
        } catch {
            return @{ Success = $false; Message = "知识图谱应用流程失败: $($_.Exception.Message)" }
        }
    }
}

# 生成测试报告
function Generate-TestReport {
    param(
        [string]$ReportPath
    )
    
    Write-ColorOutput "`n==================== 生成测试报告 ====================" "Yellow"
    
    $TestResults.EndTime = Get-Date
    $duration = ($TestResults.EndTime - $TestResults.StartTime).TotalSeconds
    
    # 创建报告目录
    if (-not (Test-Path $ReportPath)) {
        New-Item -Path $ReportPath -ItemType Directory -Force | Out-Null
    }
    
    # 生成Markdown报告
    $reportFile = Join-Path $ReportPath "SYSTEM-TEST-REPORT-$(Get-Date -Format 'yyyy-MM-dd-HHmmss').md"
    
    $report = @"
# 健康管理系统全面测试报告

**测试时间**: $($TestResults.StartTime.ToString('yyyy-MM-dd HH:mm:ss'))  
**测试时长**: $([math]::Round($duration, 2)) 秒  
**测试总数**: $($TestResults.TotalTests)  
**通过**: $($TestResults.PassedTests) ✅  
**失败**: $($TestResults.FailedTests) ❌  
**通过率**: $([math]::Round(($TestResults.PassedTests / $TestResults.TotalTests) * 100, 2))%

---

## 📊 测试概览

| 指标 | 数值 |
|------|------|
| 总测试数 | $($TestResults.TotalTests) |
| 通过数 | $($TestResults.PassedTests) |
| 失败数 | $($TestResults.FailedTests) |
| 通过率 | $([math]::Round(($TestResults.PassedTests / $TestResults.TotalTests) * 100, 2))% |
| 测试时长 | $([math]::Round($duration, 2)) 秒 |

---

## 📝 详细测试结果

"@

    # 按类别分组
    $categories = $TestResults.Tests | Group-Object -Property Category
    
    foreach ($category in $categories) {
        $report += "`n### $($category.Name) ($($category.Count)个测试)`n`n"
        $report += "| 测试名称 | 状态 | 耗时(ms) | 消息 |`n"
        $report += "|---------|------|---------|------|`n"
        
        foreach ($test in $category.Group) {
            $status = if ($test.Status -eq "Passed") { "✅ 通过" } else { "❌ 失败" }
            $duration = if ($test.Duration) { [math]::Round($test.Duration, 2) } else { "N/A" }
            $message = if ($test.Message) { $test.Message.Substring(0, [Math]::Min(50, $test.Message.Length)) } else { "" }
            
            $report += "| $($test.Name) | $status | $duration | $message |`n"
        }
    }
    
    # 失败测试详情
    $failedTests = $TestResults.Tests | Where-Object { $_.Status -ne "Passed" }
    if ($failedTests) {
        $report += "`n---`n`n## ❌ 失败测试详情`n`n"
        
        foreach ($test in $failedTests) {
            $report += "### $($test.Name)`n`n"
            $report += "- **类别**: $($test.Category)`n"
            $report += "- **状态**: $($test.Status)`n"
            $report += "- **消息**: $($test.Message)`n"
            if ($test.Error) {
                $report += "- **错误**: $($test.Error)`n"
            }
            $report += "`n"
        }
    }
    
    # 建议
    $report += @"
---

## 💡 测试建议

"@

    if ($TestResults.FailedTests -gt 0) {
        $report += @"
1. **失败测试修复**: 有 $($TestResults.FailedTests) 个测试失败，建议优先修复
2. **性能优化**: 检查响应时间较长的接口
3. **数据完整性**: 验证数据库数据的完整性
4. **服务稳定性**: 确保所有服务运行正常

"@
    } else {
        $report += @"
1. **✅ 所有测试通过**: 系统运行正常
2. **性能监控**: 持续监控系统性能指标
3. **定期测试**: 建议定期执行完整测试
4. **持续集成**: 将测试集成到CI/CD流程

"@
    }
    
    $report += @"
---

## 🎯 测试结论

**系统状态**: $(if ($TestResults.FailedTests -eq 0) { "🟢 正常" } else { "🔴 异常" })  
**建议**: $(if ($TestResults.FailedTests -eq 0) { "系统可以投入生产使用" } else { "需要修复失败项后再部署" })

---

**报告生成时间**: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')  
**报告路径**: $reportFile

---

*此报告由健康管理系统自动测试脚本生成*
"@
    
    # 保存报告
    $report | Out-File -FilePath $reportFile -Encoding UTF8
    
    Write-ColorOutput "✅ 测试报告已生成: $reportFile" "Green"
    
    # 生成JSON报告（用于CI/CD）
    $jsonReport = @{
        summary = @{
            total = $TestResults.TotalTests
            passed = $TestResults.PassedTests
            failed = $TestResults.FailedTests
            passRate = [math]::Round(($TestResults.PassedTests / $TestResults.TotalTests) * 100, 2)
            duration = [math]::Round($duration, 2)
            startTime = $TestResults.StartTime.ToString('yyyy-MM-dd HH:mm:ss')
            endTime = $TestResults.EndTime.ToString('yyyy-MM-dd HH:mm:ss')
        }
        tests = $TestResults.Tests
    }
    
    $jsonReportFile = Join-Path $ReportPath "test-results-$(Get-Date -Format 'yyyy-MM-dd-HHmmss').json"
    $jsonReport | ConvertTo-Json -Depth 10 | Out-File -FilePath $jsonReportFile -Encoding UTF8
    
    Write-ColorOutput "✅ JSON报告已生成: $jsonReportFile" "Green"
    
    return $reportFile
}

# 主测试函数
function Start-SystemTest {
    Write-ColorOutput @"
╔══════════════════════════════════════════════════════════════╗
║                健康管理系统全面测试                          ║
║                                                            ║
║  测试范围: 前端、后端、数据库、API、性能、集成测试         ║
║  测试时间: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')                          ║
╚══════════════════════════════════════════════════════════════╝
"@ "Yellow"

    # 根据测试类型执行不同测试
    switch ($TestType.ToLower()) {
        "frontend" {
            Test-Frontend
        }
        "backend" {
            Test-Backend
        }
        "database" {
            Test-Database
        }
        "performance" {
            Test-Performance
        }
        "all" {
            Test-Frontend
            Test-Backend
            Test-Database
            Test-API
            Test-Performance
            Test-Integration
        }
        default {
            Write-ColorOutput "未知的测试类型: $TestType" "Red"
            Write-ColorOutput "支持的测试类型: all, frontend, backend, database, performance" "Yellow"
            return
        }
    }
    
    # 生成测试报告
    $reportFile = Generate-TestReport -ReportPath $ReportPath
    
    # 显示测试摘要
    Write-ColorOutput "`n==================== 测试摘要 ====================" "Yellow"
    Write-ColorOutput "总测试数: $($TestResults.TotalTests)" "White"
    Write-ColorOutput "通过: $($TestResults.PassedTests)" "Green"
    Write-ColorOutput "失败: $($TestResults.FailedTests)" "Red"
    Write-ColorOutput "通过率: $([math]::Round(($TestResults.PassedTests / $TestResults.TotalTests) * 100, 2))%" "Cyan"
    Write-ColorOutput "测试报告: $reportFile" "Cyan"
    
    if ($TestResults.FailedTests -eq 0) {
        Write-ColorOutput "`n✅ 所有测试通过！系统运行正常。" "Green"
    } else {
        Write-ColorOutput "`n❌ 有 $($TestResults.FailedTests) 个测试失败，请查看报告。" "Red"
    }
}

# 执行测试
Start-SystemTest
