$ErrorActionPreference = 'Continue'
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

$ProjectDir = Split-Path -Parent $PSScriptRoot
$UiDir      = Join-Path $ProjectDir 'gms-ui'
$Port       = 8787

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

Write-Host '=== NojbMS管理后台 gms-ui 一键关闭 ===' -ForegroundColor Cyan

$found = @{}
foreach ($conn in @(Get-NetTCPConnection -LocalPort $Port -State Listen -ErrorAction SilentlyContinue)) {
    $proc = Get-Process -Id $conn.OwningProcess -ErrorAction SilentlyContinue
    if ($proc) { $found[$proc.Id] = $proc }
}

# 端口没监听时，按命令行兜底识别本项目的 vite 进程
if ($found.Count -eq 0) {
    $cim = @(Get-CimInstance Win32_Process | Where-Object {
        ($_.Name -eq 'node.exe') -and $_.CommandLine -and
        ($_.CommandLine -match 'vite') -and ($_.CommandLine -match 'gms-ui')
    })
    foreach ($p in $cim) {
        $proc = Get-Process -Id $p.ProcessId -ErrorAction SilentlyContinue
        if ($proc) { $found[$proc.Id] = $proc }
    }
}

if ($found.Count -eq 0) {
    Write-Host '[OK] 管理后台未在运行' -ForegroundColor Green
} else {
    foreach ($p in $found.Values) {
        Write-Host ('[..] 结束 ' + $p.ProcessName + ' PID ' + $p.Id)
        Stop-Process -Id $p.Id -Force -ErrorAction SilentlyContinue
    }
    $end = (Get-Date).AddSeconds(10)
    while ((Get-Date) -lt $end -and (Test-Port $Port)) {
        Start-Sleep -Milliseconds 300
    }
    if (Test-Port $Port) {
        Write-Host ('[警告] 端口 ' + $Port + ' 仍在监听') -ForegroundColor Yellow
    } else {
        Write-Host '[OK] 管理后台已关闭' -ForegroundColor Green
    }
}
