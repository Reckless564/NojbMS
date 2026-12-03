param([switch]$WithClient, [switch]$NoCleanup)

$ErrorActionPreference = 'Stop'
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

$ProjectDir = Split-Path -Parent $PSScriptRoot
$Root       = Split-Path -Parent $ProjectDir
$mysqlDir   = Join-Path $Root 'runtime\mysql'
$serverDir  = Join-Path $ProjectDir 'gms-server'
$pidDir     = Join-Path $Root 'runtime'

# 加载本地环境变量（不提交）：runtime\local.env，每行 KEY=VALUE
$envFile = Join-Path $Root 'runtime\local.env'
if (Test-Path $envFile) {
    foreach ($line in Get-Content $envFile) {
        if ($line -match '^\s*([A-Za-z_][A-Za-z0-9_]*)\s*=\s*(.*)$') {
            Set-Item -Path ("env:" + $matches[1]) -Value $matches[2].Trim()
        }
    }
}

$clientExe = $env:NOJBMS_CLIENT_EXE
$javaExe   = Join-Path $Root 'runtime\jdk21\bin\java.exe'
if (-not (Test-Path $javaExe)) {
    if ($env:JAVA_HOME -and (Test-Path (Join-Path $env:JAVA_HOME 'bin\java.exe'))) {
        $javaExe = Join-Path $env:JAVA_HOME 'bin\java.exe'
    } else {
        $javaCmd = Get-Command java -ErrorAction SilentlyContinue
        if ($javaCmd) { $javaExe = $javaCmd.Source }
    }
}

function Test-Port([int]$Port, [int]$TimeoutMs = 600) {
    $tcp = New-Object System.Net.Sockets.TcpClient
    try {
        $iar = $tcp.BeginConnect('127.0.0.1', $Port, $null, $null)
        if (-not $iar.AsyncWaitHandle.WaitOne($TimeoutMs)) { return $false }
        $tcp.EndConnect($iar)
        return $true
    } catch {
        return $false
    } finally {
        $tcp.Close()
    }
}

function Wait-Port([int]$Port, [int]$Seconds) {
    $end = (Get-Date).AddSeconds($Seconds)
    while ((Get-Date) -lt $end) {
        if (Test-Port $Port) { return $true }
        Start-Sleep -Milliseconds 500
    }
    return (Test-Port $Port)
}

function Find-ProcessByCommand([string]$Pattern) {
    Get-CimInstance Win32_Process | Where-Object { $_.CommandLine -and ($_.CommandLine -match $Pattern) }
}

Write-Host '=== NojbMS一键启动服务端 ===' -ForegroundColor Cyan

# 0. 启动前关闭旧端并清理环境
if ($NoCleanup) {
    Write-Host '[OK] 已跳过旧端清理（-NoCleanup）' -ForegroundColor Yellow
} else {
    $stopScript = Join-Path $PSScriptRoot 'stop-server.ps1'
    if (Test-Path $stopScript) {
        Write-Host '[..] 关闭旧端（客户端 / 服务端 / MySQL）...'
        & $stopScript
    } else {
        Write-Host '[WARN] 未找到 stop-server.ps1，跳过旧端关闭' -ForegroundColor Yellow
    }

    $ports = @(8484, 7575, 7576, 7577, 3306)
    $busy = @($ports | Where-Object { Test-Port $_ })
    if ($busy.Count -gt 0) {
        Write-Host ('[..] 端口仍被占用，等待释放：' + ($busy -join ', ')) -ForegroundColor Yellow
        $end = (Get-Date).AddSeconds(15)
        while ((Get-Date) -lt $end) {
            $busy = @($ports | Where-Object { Test-Port $_ })
            if ($busy.Count -eq 0) { break }
            Start-Sleep -Milliseconds 500
        }
    }
    if ($busy.Count -gt 0) {
        foreach ($port in $busy) {
            $conn = Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue | Select-Object -First 1
            if ($conn) {
                $proc = Get-Process -Id $conn.OwningProcess -ErrorAction SilentlyContinue
                $name = if ($proc) { $proc.ProcessName } else { '?' }
                Write-Host ('      端口 ' + $port + ' 被 PID ' + $conn.OwningProcess + ' (' + $name + ') 占用') -ForegroundColor Yellow
            }
        }
        Write-Host ('[FAIL] 端口未释放：' + ($busy -join ', ') + '。若占用者是 java，请以管理员身份运行一键启动，或手动结束该 PID 后重试') -ForegroundColor Red
        exit 1
    }

    # 双保险：清理临时 PID 与上次运行的控制台日志
    Remove-Item (Join-Path $pidDir 'nojbms.pid') -Force -ErrorAction SilentlyContinue
    Remove-Item (Join-Path $pidDir 'mysql.pid') -Force -ErrorAction SilentlyContinue
    $logDir = Join-Path $serverDir 'logs'
    Remove-Item (Join-Path $logDir 'console.log') -Force -ErrorAction SilentlyContinue
    Remove-Item (Join-Path $logDir 'console-err.log') -Force -ErrorAction SilentlyContinue
    Write-Host '[OK] 旧端已关闭，环境已清理' -ForegroundColor Green
}

# 1. MySQL
if (Test-Port 3306) {
    Write-Host '[OK] MySQL 已在运行（3306）' -ForegroundColor Green
} else {
    $mysqld = Join-Path $mysqlDir 'bin\mysqld.exe'
    $myini = Join-Path $mysqlDir 'my.ini'
    if (-not (Test-Path $mysqld) -or -not (Test-Path $myini)) {
        Write-Host '[FAIL] 3306 未监听，且找不到 runtime\mysql\bin\mysqld.exe' -ForegroundColor Red
        Write-Host '       请先启动本机 MySQL，或将免安装 MySQL 放到 runtime\mysql' -ForegroundColor Red
        exit 1
    }
    Write-Host '[..] 启动 MySQL ...'
    $arg = '--defaults-file="' + $myini + '"'
    $p = Start-Process -FilePath $mysqld -ArgumentList $arg -WorkingDirectory $mysqlDir -WindowStyle Hidden -PassThru
    if ($p -and $p.Id) { Set-Content -Path (Join-Path $pidDir 'mysql.pid') -Value $p.Id -Encoding ASCII }
    if (-not (Wait-Port 3306 30)) {
        Write-Host '[FAIL] MySQL 启动失败，查看 runtime\mysql\mysql-error.log' -ForegroundColor Red
        $errLog = Join-Path $mysqlDir 'mysql-error.log'
        if (Test-Path $errLog) { Get-Content $errLog -Tail 15 }
        exit 1
    }
    Write-Host '[OK] MySQL 已启动（3306）' -ForegroundColor Green
}

# 2. NojbMS服务端
$nojbms = @(Find-ProcessByCommand 'NojbMS\.jar')
if ($nojbms.Count -gt 0) {
    $ids = ($nojbms | ForEach-Object { $_.ProcessId } | Sort-Object) -join ','
    Write-Host ('[OK] NojbMS服务端已在运行（PID ' + $ids + '）') -ForegroundColor Green
} elseif (Test-Port 8484) {
    Write-Host '[OK] 8484 已在监听，视为NojbMS服务端已启动' -ForegroundColor Green
} else {
    if (-not (Test-Path $javaExe)) {
        Write-Host '[FAIL] 找不到 runtime\jdk21\bin\java.exe' -ForegroundColor Red
        exit 1
    }
    if (-not (Test-Path (Join-Path $serverDir 'target\NojbMS.jar'))) {
        Write-Host '[FAIL] 找不到 gms-server\target\NojbMS.jar，请先运行一键编译打包' -ForegroundColor Red
        exit 1
    }
    if (-not $env:DB_PASSWORD) {
        Write-Host '[FAIL] 未设置 DB_PASSWORD：请在 runtime\local.env 中配置，或设置同名环境变量' -ForegroundColor Red
        exit 1
    }
    if (-not $env:JWT_SECRET) {
        Write-Host '[FAIL] 未设置 JWT_SECRET：请在 runtime\local.env 中配置，或设置同名环境变量' -ForegroundColor Red
        exit 1
    }
    $logDir = Join-Path $serverDir 'logs'
    New-Item -ItemType Directory -Force $logDir | Out-Null
    $stdout = Join-Path $logDir 'console.log'
    $stderr = Join-Path $logDir 'console-err.log'
    Write-Host '[..] 启动NojbMS服务端（监听 8484，最多等待 120 秒）...'
    $p = Start-Process -FilePath $javaExe -ArgumentList @('-jar','target\NojbMS.jar','--gms.service.login-port=8484') -WorkingDirectory $serverDir -WindowStyle Hidden -RedirectStandardOutput $stdout -RedirectStandardError $stderr -PassThru
    if ($p -and $p.Id) { Set-Content -Path (Join-Path $pidDir 'nojbms.pid') -Value $p.Id -Encoding ASCII }
    if (-not (Wait-Port 8484 120)) {
        Write-Host '[FAIL] NojbMS启动失败或超时' -ForegroundColor Red
        $outLog = Join-Path $logDir 'out.log'
        $errLog = Join-Path $logDir 'console-err.log'
        if (Test-Path $outLog) { Write-Host '--- logs\out.log 末尾 ---'; Get-Content $outLog -Tail 20 }
        if (Test-Path $errLog) { Write-Host '--- logs\console-err.log 末尾 ---'; Get-Content $errLog -Tail 20 }
        exit 1
    }
    Write-Host '[OK] NojbMS服务端已启动（8484）' -ForegroundColor Green
}

# 3. 本地客户端（默认不启动，需要时加 -WithClient）
Write-Host ''
if (-not $WithClient) {
    Write-Host '[OK] 已跳过客户端启动（默认只启动服务端，客户端请手动打开）' -ForegroundColor Yellow
} else {
    $clientProc = @(Get-Process -ErrorAction SilentlyContinue | Where-Object { $_.ProcessName -match '^(wms|wms\.bin|WingsMS_launcher|NojbMS)$' })
    if ($clientProc.Count -gt 0) {
        Write-Host '[OK] NojbMS 客户端已在运行' -ForegroundColor Green
    } elseif (-not $clientExe) {
        Write-Host '[WARN] 未设置 NOJBMS_CLIENT_EXE，跳过客户端启动' -ForegroundColor Yellow
    } elseif (Test-Path $clientExe) {
        Write-Host '[..] 启动 NojbMS 登录器 ...'
        Start-Process -FilePath $clientExe
    } else {
        Write-Host ('[WARN] 未找到客户端：' + $clientExe) -ForegroundColor Yellow
    }
}

Write-Host ''
Write-Host '启动完成：MySQL 3306 / NojbMS 8484' -ForegroundColor Cyan
Write-Host ('服务端日志：' + (Join-Path $serverDir 'logs\out.log'))
if ($clientExe) {
    Write-Host ('客户端：' + $clientExe)
} else {
    Write-Host '客户端：未配置 NOJBMS_CLIENT_EXE'
}
