# Health Intelligence Service 启动脚本
# 同时启动 Java (知识图谱) 和 Python (AI) 服务

$ErrorActionPreference = "Continue"

# 颜色输出函数
function Write-ColorOutput($ForegroundColor) {
    $fc = $host.UI.RawUI.ForegroundColor
    $host.UI.RawUI.ForegroundColor = $ForegroundColor
    if ($args) {
        Write-Output $args
    }
    $host.UI.RawUI.ForegroundColor = $fc
}

Write-ColorOutput Green "=========================================="
Write-ColorOutput Green "Health Intelligence Service 启动中..."
Write-ColorOutput Green "=========================================="
Write-Output ""

# 获取脚本所在目录
$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $ScriptDir

# 检查端口占用
function Test-Port($Port) {
    $netstat = netstat -ano | Select-String ":$Port " | Select-String "LISTENING"
    if ($netstat) {
        return $true
    }
    return $false
}

# 停止占用端口的进程
function Stop-PortProcess($Port) {
    $netstat = netstat -ano | Select-String ":$Port " | Select-String "LISTENING"
    if ($netstat) {
        $pid = ($netstat -split '\s+')[-1]
        Write-ColorOutput Yellow "端口 $Port 被占用 (PID: $pid)，尝试停止..."
        Stop-Process -Id $pid -Force -ErrorAction SilentlyContinue
        Start-Sleep -Seconds 2
    }
}

# 停止旧进程
Write-ColorOutput Yellow "检查端口占用..."
Stop-PortProcess 8084
Stop-PortProcess 8086

# 确保 logs 目录存在
if (!(Test-Path "logs")) {
    New-Item -ItemType Directory -Path "logs" | Out-Null
}

# 启动 Java 服务 (知识图谱)
Write-ColorOutput Cyan "启动 Java 服务 (知识图谱) - 端口 8084..."
$javaProcess = Start-Process -FilePath "mvn" -ArgumentList "spring-boot:run" -NoNewWindow -PassThru -RedirectStandardOutput "logs/java-service.log" -RedirectStandardError "logs/java-service-error.log"

# 等待 Java 服务启动
Write-ColorOutput Yellow "等待 Java 服务启动..."
$maxWait = 60
$waited = 0
$javaReady = $false

while ($waited -lt $maxWait) {
    try {
        $response = Invoke-WebRequest -Uri "http://localhost:8084/actuator/health" -UseBasicParsing -TimeoutSec 2 -ErrorAction SilentlyContinue
        if ($response.StatusCode -eq 200) {
            $javaReady = $true
            break
        }
    } catch {
        # 继续等待
    }
    Start-Sleep -Seconds 2
    $waited += 2
    Write-Host "." -NoNewline
}

Write-Output ""
if ($javaReady) {
    Write-ColorOutput Green "Java 服务启动成功!"
} else {
    Write-ColorOutput Red "Java 服务启动超时，请检查日志: logs/java-service.log"
}

# 启动 Python 服务 (AI)
Write-ColorOutput Cyan "启动 Python 服务 (AI) - 端口 8086..."

# 检查 Python 环境
$pythonCmd = Get-Command python -ErrorAction SilentlyContinue
if (!$pythonCmd) {
    $pythonCmd = Get-Command python3 -ErrorAction SilentlyContinue
}

if ($pythonCmd) {
    Set-Location "ai-service"

    # 检查虚拟环境
    if (Test-Path "venv") {
        Write-ColorOutput Yellow "激活 Python 虚拟环境..."
        & ".\venv\Scripts\Activate.ps1"
    } else {
        Write-ColorOutput Yellow "创建 Python 虚拟环境..."
        python -m venv venv
        & ".\venv\Scripts\Activate.ps1"
        Write-ColorOutput Yellow "安装依赖..."
        pip install -r requirements.txt
    }

    Set-Location $ScriptDir

    # 启动 Python 服务
    $pythonProcess = Start-Process -FilePath "python" -ArgumentList "ai-service/app/main.py" -NoNewWindow -PassThru -RedirectStandardOutput "logs/python-service.log" -RedirectStandardError "logs/python-service-error.log"

    # 等待 Python 服务启动
    Write-ColorOutput Yellow "等待 Python 服务启动..."
    $maxWait = 30
    $waited = 0
    $pythonReady = $false

    while ($waited -lt $maxWait) {
        try {
            $response = Invoke-WebRequest -Uri "http://localhost:8086/health" -UseBasicParsing -TimeoutSec 2 -ErrorAction SilentlyContinue
            if ($response.StatusCode -eq 200) {
                $pythonReady = $true
                break
            }
        } catch {
            # 继续等待
        }
        Start-Sleep -Seconds 2
        $waited += 2
        Write-Host "." -NoNewline
    }

    Write-Output ""
    if ($pythonReady) {
        Write-ColorOutput Green "Python 服务启动成功!"
    } else {
        Write-ColorOutput Yellow "Python 服务启动超时或未响应，请检查日志: logs/python-service.log"
    }
} else {
    Write-ColorOutput Red "未找到 Python，跳过 Python AI 服务启动"
    $pythonProcess = $null
}

# 显示服务状态
Write-Output ""
Write-ColorOutput Green "=========================================="
Write-ColorOutput Green "Health Intelligence Service 已启动"
Write-ColorOutput Green "=========================================="
Write-Output ""
Write-Output "服务地址:"
Write-Output "  Java 服务 (知识图谱):  http://localhost:8084"
Write-Output "    - API文档:           http://localhost:8084/swagger-ui.html"
Write-Output "    - 健康检查:           http://localhost:8084/actuator/health"
Write-Output ""
Write-Output "  Python 服务 (AI):       http://localhost:8086"
Write-Output "    - API文档:           http://localhost:8086/docs"
Write-Output "    - 健康检查:           http://localhost:8086/health"
Write-Output ""
Write-Output "日志文件:"
Write-Output "  Java 服务:   logs/java-service.log"
Write-Output "  Python 服务: logs/python-service.log"
Write-Output ""
Write-ColorOutput Yellow "按 Ctrl+C 停止所有服务"

# 捕获 Ctrl+C 信号
$windowsTitle = Get-Host | Select-Object -ExpandProperty UI.RawUI
$originalTitle = $windowsTitle.WindowTitle

try {
    # 等待用户中断
    Wait-Process -Id $javaProcess.Id -ErrorAction SilentlyContinue
    if ($pythonProcess) {
        Wait-Process -Id $pythonProcess.Id -ErrorAction SilentlyContinue
    }
} finally {
    Write-ColorOutput Yellow "`n停止所有服务..."

    if ($javaProcess -and !$javaProcess.HasExited) {
        Stop-Process -Id $javaProcess.Id -Force
        Write-ColorOutput Green "Java 服务已停止"
    }

    if ($pythonProcess -and !$pythonProcess.HasExited) {
        Stop-Process -Id $pythonProcess.Id -Force
        Write-ColorOutput Green "Python 服务已停止"
    }

    Stop-PortProcess 8084
    Stop-PortProcess 8086

    Write-ColorOutput Green "所有服务已停止"
}
