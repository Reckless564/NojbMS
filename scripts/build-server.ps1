$ErrorActionPreference = 'Stop'
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

$ProjectDir  = Split-Path -Parent $PSScriptRoot
$Root        = Split-Path -Parent $ProjectDir
$Gms         = Join-Path $ProjectDir 'gms-server'
$Jdk         = Join-Path $Root 'runtime\jdk21'
$Mvn         = Join-Path $Root 'runtime\maven\bin\mvn.cmd'
$StopScript  = Join-Path $PSScriptRoot 'stop-server.ps1'
$ServerPorts = @(8484, 7575, 7576, 7577)
$Offline     = $true

# 优先使用仓库同级 runtime 目录；不存在时回退系统 JDK / Maven
if (-not (Test-Path $Jdk)) {
    if ($env:JAVA_HOME -and (Test-Path $env:JAVA_HOME)) {
        $Jdk = $env:JAVA_HOME
    } else {
        $javaCmd = Get-Command java -ErrorAction SilentlyContinue
        if ($javaCmd) { $Jdk = Split-Path -Parent (Split-Path -Parent $javaCmd.Source) }
    }
}
if (-not (Test-Path $Mvn)) {
    $mvnCmd = Get-Command mvn.cmd -ErrorAction SilentlyContinue
    if (-not $mvnCmd) { $mvnCmd = Get-Command mvn -ErrorAction SilentlyContinue }
    if ($mvnCmd) {
        $Mvn = $mvnCmd.Source
        $Offline = $false   # 系统 Maven 使用在线模式，避免本地仓库缺少依赖
    }
}

foreach ($p in @($Gms, $StopScript)) {
    if (-not (Test-Path $p)) {
        Write-Host "[错误] 找不到路径: $p" -ForegroundColor Red
        exit 1
    }
}
if (-not $Jdk -or -not (Test-Path $Jdk)) {
    Write-Host "[错误] 未找到 JDK：请安装 JDK 21 并设置 JAVA_HOME，或放置到 runtime\jdk21" -ForegroundColor Red
    exit 1
}
if (-not (Test-Path $Mvn)) {
    Write-Host "[错误] 未找到 Maven：请安装 Maven 并加入 PATH，或放置到 runtime\maven" -ForegroundColor Red
    exit 1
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

# ---------- 1. 关闭客户端 / 服务端 / MySQL 并清理环境 ----------
Write-Host "== 1/4 关闭客户端 / 服务端 / MySQL 并清理环境 ==" -ForegroundColor Cyan
& $StopScript

Write-Host "  等待服务端端口释放 ..."
$end = (Get-Date).AddSeconds(20)
while ((Get-Date) -lt $end) {
    $busy = @($ServerPorts | Where-Object { Test-Port $_ })
    if ($busy.Count -eq 0) { break }
    Start-Sleep -Milliseconds 500
}

$busy = @($ServerPorts | Where-Object { Test-Port $_ })
if ($busy.Count -gt 0) {
    foreach ($port in $busy) {
        $conn = Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue | Select-Object -First 1
        if ($conn) {
            $proc = Get-Process -Id $conn.OwningProcess -ErrorAction SilentlyContinue
            $name = if ($proc) { $proc.ProcessName } else { '?' }
            Write-Host ("      端口 " + $port + " 仍被 PID " + $conn.OwningProcess + " (" + $name + ") 占用") -ForegroundColor Yellow
        }
    }
    Write-Host "[错误] 服务端端口未释放，无法安全打包。请以管理员身份运行本脚本，或手动结束占用进程后重试。" -ForegroundColor Red
    exit 1
}
Write-Host "  服务端端口已全部释放" -ForegroundColor Green

# ---------- 2. 清理环境 ----------
Write-Host "== 2/4 清理环境（mvn clean）==" -ForegroundColor Cyan
$env:JAVA_HOME = $Jdk
$offlineArg = @()
if ($Offline) { $offlineArg = @('-o') }
Push-Location $Gms
try {
    & $Mvn @offlineArg clean
    $cleanCode = $LASTEXITCODE
} finally {
    Pop-Location
}
if ($cleanCode -ne 0) {
    Write-Host "[失败] 清理失败，请查看上方 Maven 输出。" -ForegroundColor Red
    exit 1
}

# ---------- 3. 打包 ----------
Write-Host "== 3/4 打包（mvn package）==" -ForegroundColor Cyan
Push-Location $Gms
try {
    & $Mvn @offlineArg -DskipTests package
    $buildCode = $LASTEXITCODE
} finally {
    Pop-Location
}
if ($buildCode -ne 0) {
    Write-Host "[失败] 打包失败，请查看上方 Maven 输出。" -ForegroundColor Red
    exit 1
}

# ---------- 4. 完成 ----------
Write-Host "== 4/4 完成 ==" -ForegroundColor Cyan
$jar = Join-Path $Gms 'target\NojbMS.jar'
$item = Get-Item $jar
Write-Host "[完成] 打包成功" -ForegroundColor Green
Write-Host ("  文件: " + $jar)
Write-Host ("  大小: " + [math]::Round($item.Length / 1MB, 1) + " MB   时间: " + $item.LastWriteTime)
