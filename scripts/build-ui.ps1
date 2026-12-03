$ErrorActionPreference = 'Stop'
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

if (-not (Test-Path $UiDir)) {
    Write-Host "[错误] 找不到前端目录: $UiDir" -ForegroundColor Red
    exit 1
}

Push-Location $UiDir
try {
    Write-Host '=== NojbMS管理后台 gms-ui 一键编译打包 ===' -ForegroundColor Cyan

    $node = Get-Command node -ErrorAction SilentlyContinue
    if (-not $node) {
        Write-Host '[错误] 未找到 Node.js，请先安装 Node.js 20 LTS 或更高版本。' -ForegroundColor Red
        exit 1
    }
    Write-Host ('[环境] Node.js ' + (& node -v)) -ForegroundColor Gray

    # 选择包管理器
    $pm = @()
    if (Get-Command yarn -ErrorAction SilentlyContinue) {
        $pm = @('yarn')
    } elseif (Get-Command corepack -ErrorAction SilentlyContinue) {
        $pm = @('corepack', 'yarn')
    } else {
        Write-Host '[提示] 未找到 yarn，尝试通过 npm 全局安装 ...'
        & npm install -g yarn
        if ($LASTEXITCODE -ne 0) {
            Write-Host '[错误] yarn 安装失败，请手动执行: npm install -g yarn' -ForegroundColor Red
            exit 1
        }
        $pm = @('yarn')
    }
    $pmExe  = $pm[0]
    $pmArgs = @()
    if ($pm.Count -gt 1) { $pmArgs = @($pm[1..($pm.Count - 1)]) }

    # 1. 关闭旧端并清理构建产物
    Write-Host '[1/3] 关闭旧的管理后台并清理 dist ...'
    $stopScript = Join-Path $PSScriptRoot 'stop-ui.ps1'
    if (Test-Path $stopScript) {
        & $stopScript
        $end = (Get-Date).AddSeconds(15)
        while ((Get-Date) -lt $end -and (Test-Port $Port)) { Start-Sleep -Milliseconds 300 }
    }
    if (Test-Port $Port) {
        $conn = Get-NetTCPConnection -LocalPort $Port -State Listen -ErrorAction SilentlyContinue | Select-Object -First 1
        if ($conn) {
            $proc = Get-Process -Id $conn.OwningProcess -ErrorAction SilentlyContinue
            $name = if ($proc) { $proc.ProcessName } else { '?' }
            Write-Host ('      端口 ' + $Port + ' 被 PID ' + $conn.OwningProcess + ' (' + $name + ') 占用') -ForegroundColor Yellow
        }
        Write-Host ('[失败] 端口 ' + $Port + ' 未释放，无法安全打包。') -ForegroundColor Red
        exit 1
    }
    $dist = Join-Path $UiDir 'dist'
    Remove-Item $dist -Recurse -Force -ErrorAction SilentlyContinue
    Write-Host '[OK] 旧端已关闭，dist 已清理' -ForegroundColor Green

    # 2. 依赖
    if (-not (Test-Path (Join-Path $UiDir 'node_modules'))) {
        Write-Host '[2/3] 首次运行，正在安装依赖，请稍候 ...'
        & $pmExe @pmArgs install
        if ($LASTEXITCODE -ne 0) {
            Write-Host '[错误] 依赖安装失败，请检查网络后重试。' -ForegroundColor Red
            exit 1
        }
    } else {
        Write-Host '[2/3] 依赖已存在，跳过安装。'
    }

    # 3. 构建（vue-tsc 类型检查 + vite build）
    Write-Host '[3/3] 正在构建（类型检查 + 打包）...'
    & $pmExe @pmArgs build
    if ($LASTEXITCODE -ne 0) {
        Write-Host '[失败] 构建失败，请查看上方输出（vue-tsc 类型错误或 Vite 报错）。' -ForegroundColor Red
        exit 1
    }

    if (-not (Test-Path $dist)) {
        Write-Host '[警告] 构建命令成功，但未找到 dist 目录。' -ForegroundColor Yellow
        exit 0
    }
    $size = (Get-ChildItem $dist -Recurse -File | Measure-Object Length -Sum).Sum
    Write-Host '[完成] 打包成功' -ForegroundColor Green
    Write-Host ('  目录: ' + $dist)
    Write-Host ('  大小: ' + [math]::Round($size / 1MB, 1) + ' MB')
} finally {
    Pop-Location
}
