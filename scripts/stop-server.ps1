$ErrorActionPreference = 'Continue'
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

$ProjectDir = Split-Path -Parent $PSScriptRoot
$Root       = Split-Path -Parent $ProjectDir
$mysqlDir   = Join-Path $Root 'runtime\mysql'
$serverDir  = Join-Path $ProjectDir 'gms-server'
$pidDir     = Join-Path $Root 'runtime'

# 加载本地环境变量（不提交）：runtime\local.env
$envFile = Join-Path $Root 'runtime\local.env'
if (Test-Path $envFile) {
    foreach ($line in Get-Content $envFile) {
        if ($line -match '^\s*([A-Za-z_][A-Za-z0-9_]*)\s*=\s*(.*)$') {
            Set-Item -Path ("env:" + $matches[1]) -Value $matches[2].Trim()
        }
    }
}

$clientDir = $env:NOJBMS_CLIENT_DIR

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

function Wait-PortClosed([int]$Port, [int]$Seconds) {
    $end = (Get-Date).AddSeconds($Seconds)
    while ((Get-Date) -lt $end) {
        if (-not (Test-Port $Port)) { return $true }
        Start-Sleep -Milliseconds 500
    }
    return (-not (Test-Port $Port))
}

function Wait-PortsClosed([int[]]$Ports, [int]$Seconds) {
    $end = (Get-Date).AddSeconds($Seconds)
    while ((Get-Date) -lt $end) {
        $busy = @($Ports | Where-Object { Test-Port $_ })
        if ($busy.Count -eq 0) { return $true }
        Start-Sleep -Milliseconds 500
    }
    return (@($Ports | Where-Object { Test-Port $_ }).Count -eq 0)
}

function Show-PortOwners([int[]]$Ports) {
    foreach ($port in $Ports) {
        $conn = Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue | Select-Object -First 1
        if ($conn) {
            $proc = Get-Process -Id $conn.OwningProcess -ErrorAction SilentlyContinue
            $name = if ($proc) { $proc.ProcessName } else { '?' }
            Write-Host ('      端口 ' + $port + ' 仍被 PID ' + $conn.OwningProcess + ' (' + $name + ') 占用') -ForegroundColor Yellow
        }
    }
}

function Get-ServerProcesses {
    $found = @{}
    # 1) 按端口占用反查（不依赖命令行/路径权限）
    foreach ($port in @(8484, 7575, 7576, 7577)) {
        $conns = @(Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue)
        foreach ($conn in $conns) {
            $proc = Get-Process -Id $conn.OwningProcess -ErrorAction SilentlyContinue
            if ($proc -and ($proc.ProcessName -match '^java')) {
                $found[$proc.Id] = $proc
            }
        }
    }
    # 2) 按 JDK 路径 / 命令行补充识别
    $cim = @(Get-CimInstance Win32_Process | Where-Object {
        ($_.Name -eq 'java.exe' -or $_.Name -eq 'javaw.exe') -and
        ($_.CommandLine -and $_.CommandLine -match 'NojbMS\.jar')
    })
    foreach ($p in $cim) {
        $proc = Get-Process -Id $p.ProcessId -ErrorAction SilentlyContinue
        if ($proc) { $found[$proc.Id] = $proc }
    }
    return @($found.Values)
}

Write-Host '=== NojbMS一键关闭服务端 ===' -ForegroundColor Cyan

# 1. 客户端与补丁进程
$targets = @()
if ($clientDir) {
    $targets = @(Get-CimInstance Win32_Process | Where-Object {
        ($_.ExecutablePath -and $_.ExecutablePath -like ($clientDir + '\*')) -or
        ($_.CommandLine -and ($_.CommandLine -match '_final_try\.py|unhook_connect|start_local\.vbs'))
    })
}
if ($targets.Count -eq 0) {
    Write-Host '[OK] 没有发现本地客户端/补丁进程' -ForegroundColor Green
} else {
    foreach ($proc in $targets) {
        Write-Host ('[..] 结束 ' + $proc.Name + ' PID ' + $proc.ProcessId)
        Stop-Process -Id $proc.ProcessId -Force -ErrorAction SilentlyContinue
    }
    Start-Sleep -Seconds 1
}
$left = @()
if ($clientDir) {
    $left = @(Get-CimInstance Win32_Process | Where-Object { $_.ExecutablePath -and $_.ExecutablePath -like ($clientDir + '\*') })
}
if ($left.Count -gt 0) {
    Write-Host '[WARN] 仍有客户端进程残留（可能是 wms.bin 僵尸进程），必要时请重启机器' -ForegroundColor Yellow
} else {
    Write-Host '[OK] 客户端已关闭' -ForegroundColor Green
}

# 2. NojbMS服务端（按端口占用 + JDK 路径识别，避免命令行权限不足时漏杀）
$serverPorts = @(8484, 7575, 7576, 7577)
$java = @(Get-ServerProcesses)
if ($java.Count -eq 0) {
    Write-Host '[OK] NojbMS服务端未在运行' -ForegroundColor Green
} else {
    foreach ($p in $java) {
        Write-Host ('[..] 结束NojbMS Java PID ' + $p.Id)
        try {
            Stop-Process -Id $p.Id -Force -ErrorAction Stop
        } catch {
            Write-Host ('[WARN] 结束 PID ' + $p.Id + ' 失败：' + $_.Exception.Message + '（请以管理员身份运行）') -ForegroundColor Yellow
        }
    }
    if (Wait-PortsClosed $serverPorts 20) {
        Write-Host '[OK] NojbMS服务端已关闭' -ForegroundColor Green
    } else {
        Write-Host '[WARN] 服务端端口仍在监听：' -ForegroundColor Yellow
        Show-PortOwners $serverPorts
    }
}

# 3. MySQL
if (-not (Test-Port 3306)) {
    Write-Host '[OK] MySQL 未在运行' -ForegroundColor Green
} else {
    $admin = Join-Path $mysqlDir 'bin\mysqladmin.exe'
    if (Test-Path $admin) {
        Write-Host '[..] 正在关闭 MySQL ...'
        $adminArgs = @('-uroot')
        if ($env:DB_PASSWORD) { $adminArgs += ('-p' + $env:DB_PASSWORD) }
        & $admin @adminArgs shutdown 2>$null | Out-Null
    }
    if (-not (Wait-PortClosed 3306 20)) {
        $mysqld = @(Get-CimInstance Win32_Process -Filter "Name='mysqld.exe'" | Where-Object {
            ($_.ExecutablePath -and $_.ExecutablePath -like ($mysqlDir + '\*')) -or
            ($_.CommandLine -and $_.CommandLine -match 'runtime\\mysql')
        })
        foreach ($p in $mysqld) {
            Write-Host ('[..] 强制结束 MySQL PID ' + $p.ProcessId)
            Stop-Process -Id $p.ProcessId -Force -ErrorAction SilentlyContinue
        }
        Start-Sleep -Seconds 2
    }
    if (Test-Port 3306) {
        Write-Host '[WARN] 3306 仍在监听' -ForegroundColor Yellow
    } else {
        Write-Host '[OK] MySQL 已关闭' -ForegroundColor Green
    }
}

# 4. 清理临时 PID
Remove-Item (Join-Path $pidDir 'nojbms.pid') -Force -ErrorAction SilentlyContinue
Remove-Item (Join-Path $pidDir 'mysql.pid') -Force -ErrorAction SilentlyContinue
Write-Host ''
Write-Host '清理完成。' -ForegroundColor Cyan
